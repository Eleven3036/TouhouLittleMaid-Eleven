package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.block.BlockGarageKit;
import com.github.tartaricacid.touhoulittlemaid.datagen.EnchantmentKeys;
import com.github.tartaricacid.touhoulittlemaid.item.ItemChair;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import com.github.tartaricacid.touhoulittlemaid.fabric.PortPlatform;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import vazkii.patchouli.common.item.ItemModBook;

import java.util.Optional;

import static com.github.tartaricacid.touhoulittlemaid.init.InitItems.*;

public class InitCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TouhouLittleMaid.MOD_ID);

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register("main", () -> net.minecraft.world.item.CreativeTabBridge.displayItems(CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("item_group.touhou_little_maid_eleven.main"))
            .icon(() -> InitItems.HAKUREI_GOHEI.get().getDefaultInstance())
            , (par, output) -> {
                if (ModList.get().isLoaded("patchouli")) {
                    Identifier book = Identifier.fromNamespaceAndPath(TouhouLittleMaid.MOD_ID, "memorizable_gensokyo");
                    output.accept(ItemModBook.forBook(book).create());
                }
                output.accept(MAID_SPAWN_EGG.get().getDefaultInstance());
                output.accept(FAIRY_SPAWN_EGG.get().getDefaultInstance());
                output.accept(HAKUREI_GOHEI.get().getDefaultInstance());
                output.accept(SANAE_GOHEI.get().getDefaultInstance());
                output.accept(POWER_POINT.get().getDefaultInstance());
                output.accept(SMART_SLAB_EMPTY.get().getDefaultInstance());
                output.accept(SMART_SLAB_INIT.get().getDefaultInstance());
                output.accept(MAID_BACKPACK_SMALL.get().getDefaultInstance());
                output.accept(MAID_BACKPACK_MIDDLE.get().getDefaultInstance());
                output.accept(MAID_BACKPACK_BIG.get().getDefaultInstance());
                output.accept(SUBSTITUTE_JIZO.get().getDefaultInstance());
                output.accept(ULTRAMARINE_ORB_ELIXIR.get().getDefaultInstance());
                output.accept(EXPLOSION_PROTECT_BAUBLE.get().getDefaultInstance());
                output.accept(FIRE_PROTECT_BAUBLE.get().getDefaultInstance());
                output.accept(PROJECTILE_PROTECT_BAUBLE.get().getDefaultInstance());
                output.accept(MAGIC_PROTECT_BAUBLE.get().getDefaultInstance());
                output.accept(FALL_PROTECT_BAUBLE.get().getDefaultInstance());
                output.accept(DROWN_PROTECT_BAUBLE.get().getDefaultInstance());
                output.accept(NIMBLE_FABRIC.get().getDefaultInstance());
                output.accept(ITEM_MAGNET_BAUBLE.get().getDefaultInstance());
                output.accept(MUTE_BAUBLE.get().getDefaultInstance());
                output.accept(WIRELESS_IO.get().getDefaultInstance());
                output.accept(TRUMPET.get().getDefaultInstance());
                output.accept(RED_FOX_SCROLL.get().getDefaultInstance());
                output.accept(WHITE_FOX_SCROLL.get().getDefaultInstance());
                output.accept(SERVANT_BELL.get().getDefaultInstance());
                output.accept(KAPPA_COMPASS.get().getDefaultInstance());
                output.accept(EXTINGUISHER.get().getDefaultInstance());
                output.accept(GOMOKU.get().getDefaultInstance());
                output.accept(CCHESS.get().getDefaultInstance());
                output.accept(WCHESS.get().getDefaultInstance());
                output.accept(KEYBOARD.get().getDefaultInstance());
                output.accept(BOOKSHELF.get().getDefaultInstance());
                output.accept(COMPUTER.get().getDefaultInstance());
                output.accept(FAVORABILITY_TOOL_ADD.get().getDefaultInstance());
                output.accept(FAVORABILITY_TOOL_REDUCE.get().getDefaultInstance());
                output.accept(FAVORABILITY_TOOL_FULL.get().getDefaultInstance());
                output.accept(CAMERA.get().getDefaultInstance());
                output.accept(PHOTO.get().getDefaultInstance());
                output.accept(FILM.get().getDefaultInstance());
                output.accept(CHISEL.get().getDefaultInstance());
                output.accept(PINK_MAID_BED.get().getDefaultInstance());
                output.accept(WHITE_MAID_BED.get().getDefaultInstance());
                output.accept(BLACK_MAID_BED.get().getDefaultInstance());
                output.accept(YELLOW_MAID_BED.get().getDefaultInstance());
                output.accept(BLUE_MAID_BED.get().getDefaultInstance());
                output.accept(GREEN_MAID_BED.get().getDefaultInstance());
                output.accept(PURPLE_MAID_BED.get().getDefaultInstance());
                output.accept(PICNIC_BASKET.get().getDefaultInstance());
                output.accept(MAID_BEACON.get().getDefaultInstance());
                output.accept(SNACK_CABINET.get().getDefaultInstance());
                output.accept(SHRINE.get().getDefaultInstance());
                output.accept(MODEL_SWITCHER.get().getDefaultInstance());
                output.accept(CHAIR_SHOW.get().getDefaultInstance());
                output.accept(BROOM.get().getDefaultInstance());
                output.accept(SCARECROW.get().getDefaultInstance());
                output.accept(ENTITY_ID_COPY.get().getDefaultInstance());
                output.accept(OWNER_CONVERSION_TOOL.get().getDefaultInstance());
                par.holders().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
                    addEnchantmentBook(reg.get(EnchantmentKeys.IMPEDING), output);
                    addEnchantmentBook(reg.get(EnchantmentKeys.SPEEDY), output);
                    addEnchantmentBook(reg.get(EnchantmentKeys.ENDERS_ENDER), output);
                });
            }).build());

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> GARAGE_KIT_TAB = TABS.register("chair", () -> net.minecraft.world.item.CreativeTabBridge.displayItems(CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("item_group.touhou_little_maid_eleven.chair"))
            .icon(() -> InitItems.CHAIR.get().getDefaultInstance())
            , (par, output) -> {
                if (PortPlatform.isClient()) {
                    ItemChair.fillItemCategory(output::accept);
                }
            }).build());

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> CHAIR_TAB = TABS.register("garage_kit", () -> net.minecraft.world.item.CreativeTabBridge.displayItems(CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("item_group.touhou_little_maid_eleven.garage_kit"))
            .icon(() -> InitItems.GARAGE_KIT.get().getDefaultInstance())
            , (par, output) -> {
                if (PortPlatform.isClient()) {
                    BlockGarageKit.fillItemCategory(output::accept);
                }
            }).build());

    private static void addEnchantmentBook(Optional<Holder.Reference<Enchantment>> holder, java.util.function.Consumer<net.minecraft.world.item.ItemStack> output) {
        holder.ifPresent(ref -> {
            EnchantmentInstance instance = new EnchantmentInstance(ref, ref.value().getMaxLevel());
            output.accept(EnchantmentHelper.createBook(instance));
        });
    }
}
