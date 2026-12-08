package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.locale.Language;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.SavedDataStorage;

import java.awt.Desktop;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 26.3 移植期访问工具。集中处理已经被原版私有化、移除或挪动的成员。
 * <p>
 * 所有反射查找都带缓存，避免运行时反复解析。
 */
public final class PortAccess {
    private static final Map<String, Field> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    private PortAccess() {
    }

    private static Field field(Class<?> owner, String name) {
        String key = owner.getName() + '#' + name;
        return FIELD_CACHE.computeIfAbsent(key, k -> {
            Class<?> current = owner;
            while (current != null) {
                try {
                    Field f = current.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {
                    current = current.getSuperclass();
                }
            }
            throw new IllegalStateException("Field not found: " + key);
        });
    }

    private static Method method(Class<?> owner, String name, Class<?>... params) {
        String key = owner.getName() + '#' + name;
        return METHOD_CACHE.computeIfAbsent(key, k -> {
            Class<?> current = owner;
            while (current != null) {
                try {
                    Method m = current.getDeclaredMethod(name, params);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException ignored) {
                    current = current.getSuperclass();
                }
            }
            throw new IllegalStateException("Method not found: " + key);
        });
    }

    @SuppressWarnings("unchecked")
    public static <T> T getField(Object target, Class<?> owner, String name) {
        try {
            return (T) field(owner, name).get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void setField(Object target, Class<?> owner, String name, Object value) {
        try {
            field(owner, name).set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T invoke(Object target, Class<?> owner, String name, Class<?>[] params, Object... args) {
        try {
            return (T) method(owner, name, params).invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T newInstance(Class<T> type, Class<?>[] params, Object... args) {
        try {
            Constructor<T> ctor = type.getDeclaredConstructor(params);
            ctor.setAccessible(true);
            return ctor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 26.3 中 partialTick 已从 render state 全局化。 */
    public static float partialTick() {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
    }

    public static boolean hideGui() {
        try {
            Options options = Minecraft.getInstance().options;
            return getField(options, Options.class, "hideGui");
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static boolean i18nExists(String key) {
        return Language.getInstance().has(key);
    }

    public static void openUri(URI uri) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(uri);
            }
        } catch (Exception ignored) {
        }
    }

    public static void openFile(File file) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ignored) {
        }
    }

    public static int refreshRate() {
        return 60;
    }

    public static Activity newActivity(String name) {
        return newInstance(Activity.class, new Class<?>[]{String.class}, name);
    }

    @SuppressWarnings("unchecked")
    public static <U extends Sensor<?>> SensorType<U> newSensorType(Supplier<U> supplier) {
        return (SensorType<U>) newInstance(SensorType.class, new Class<?>[]{Supplier.class}, supplier);
    }

    public static long getLastScheduleUpdate(Brain<?> brain) {
        return getField(brain, Brain.class, "lastScheduleUpdate");
    }

    public static void setLastScheduleUpdate(Brain<?> brain, long value) {
        setField(brain, Brain.class, "lastScheduleUpdate", value);
    }

    public static Path savedDataFolder(SavedDataStorage storage) {
        return getField(storage, SavedDataStorage.class, "dataFolder");
    }

    public static float xpRepairRatio(ItemStack stack) {
        // TODO port: 26.3 移除了 ItemStack#getXpRepairRatio，暂时使用原版默认值
        return 2.0f;
    }

    public static void setExperienceOrbValue(net.minecraft.world.entity.ExperienceOrb orb, int value) {
        // TODO port: 26.3 ExperienceOrb#setValue 已私有化
        try {
            invoke(orb, net.minecraft.world.entity.ExperienceOrb.class, "setValue",
                    new Class<?>[]{int.class}, value);
        } catch (RuntimeException e) {
            setField(orb, net.minecraft.world.entity.ExperienceOrb.class, "value", value);
        }
    }

    public static float frictionInfluencedSpeed(LivingEntity entity, float friction) {
        return invoke(entity, LivingEntity.class, "getFrictionInfluencedSpeed",
                new Class<?>[]{float.class}, friction);
    }

    public static net.minecraft.world.phys.Vec3 handleOnClimbable(LivingEntity entity, net.minecraft.world.phys.Vec3 motion) {
        return invoke(entity, LivingEntity.class, "handleOnClimbable",
                new Class<?>[]{net.minecraft.world.phys.Vec3.class}, motion);
    }

    public static void breakItem(LivingEntity entity, ItemStack stack) {
        invoke(entity, LivingEntity.class, "breakItem",
                new Class<?>[]{ItemStack.class}, stack);
    }

    public static int equipmentSlotCountLimit(net.minecraft.world.entity.EquipmentSlot slot) {
        return getField(slot, net.minecraft.world.entity.EquipmentSlot.class, "countLimit");
    }

    public static void narratorSay(net.minecraft.client.GameNarrator narrator, String message, boolean interrupt, float pitch) {
        Object target = getField(narrator, net.minecraft.client.GameNarrator.class, "narrator");
        invoke(target, target.getClass(), "say", new Class<?>[]{String.class, boolean.class, float.class}, message, interrupt, pitch);
    }

    @SuppressWarnings("unchecked")
    public static java.util.List<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.Palette> getPalettes(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template) {
        return getField(template, net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.class, "palettes");
    }

    public static net.minecraft.world.item.component.ItemAttributeModifiers attributeModifiers(ItemStack stack) {
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
    }

    public static net.minecraft.world.item.context.BlockPlaceContext newBlockPlaceContext(
            net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, ItemStack stack,
            net.minecraft.world.phys.BlockHitResult hit) {
        return newInstance(net.minecraft.world.item.context.BlockPlaceContext.class,
                new Class<?>[]{net.minecraft.world.level.Level.class, net.minecraft.world.entity.player.Player.class,
                        net.minecraft.world.InteractionHand.class, ItemStack.class, net.minecraft.world.phys.BlockHitResult.class},
                level, player, hand, stack, hit);
    }
}
