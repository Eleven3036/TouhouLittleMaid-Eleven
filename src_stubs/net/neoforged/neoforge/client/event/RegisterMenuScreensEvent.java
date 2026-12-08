package net.neoforged.neoforge.client.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.Event;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * 容器界面注册事件（Fabric 适配）。
 *
 * <p>26.3 的 {@code MenuScreens#register} 为私有，这里把工厂包装成
 * {@code MenuScreens.ScreenConstructor} 代理后写入静态 {@code SCREENS} 映射。
 * {@code fromPacket} 是默认方法（服务端下发打开界面时实际走的分支），
 * 通过 {@link InvocationHandler#invokeDefault} 复用原版逻辑。</p>
 */
public class RegisterMenuScreensEvent extends Event {
    private static Field screensField;
    private static Class<?> screenConstructorType;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends AbstractContainerMenu, U extends Screen> void register(MenuType<T> type,
                                                                            ScreenFactory<T, U> factory) {
        try {
            Map screens = (Map) screensField().get(null);
            Class<?> constructorType = screenConstructorType();
            Object constructor = Proxy.newProxyInstance(
                    constructorType.getClassLoader(),
                    new Class<?>[]{constructorType},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "create":
                                return factory.create((T) args[0], (Inventory) args[1], (Component) args[2]);
                            case "fromPacket":
                                // 等价于 ScreenConstructor#fromPacket 的默认实现。
                                Minecraft minecraft = (Minecraft) args[2];
                                AbstractContainerMenu menu = ((MenuType) args[1])
                                        .create((Integer) args[3], minecraft.player.getInventory());
                                U screen = factory.create((T) menu, minecraft.player.getInventory(), (Component) args[0]);
                                minecraft.player.containerMenu = ((MenuAccess<AbstractContainerMenu>) screen).getMenu();
                                minecraft.gui.setScreen(screen);
                                return null;
                            case "toString":
                                return "TLM-MenuScreen(" + type + ")";
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return proxy == args[0];
                            default:
                                throw new UnsupportedOperationException(method.getName());
                        }
                    });
            screens.put(type, constructor);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("无法注册 MenuScreen: " + type, e);
        }
    }

    private static Field screensField() throws ReflectiveOperationException {
        if (screensField == null) {
            Field field = MenuScreens.class.getDeclaredField("SCREENS");
            field.setAccessible(true);
            screensField = field;
        }
        return screensField;
    }

    private static Class<?> screenConstructorType() throws ClassNotFoundException {
        if (screenConstructorType == null) {
            screenConstructorType = Class.forName("net.minecraft.client.gui.screens.MenuScreens$ScreenConstructor");
        }
        return screenConstructorType;
    }

    @FunctionalInterface
    public interface ScreenFactory<T extends AbstractContainerMenu, U extends Screen> {
        U create(T menu, Inventory inventory, Component title);
    }
}
