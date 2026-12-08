package net.neoforged.neoforge.event.entity.player;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import java.util.List;

public class ItemTooltipEvent extends Event {
    private final ItemStack itemStack;
    private final List<Component> toolTip;
    @Nullable
    private final Player entity;
    private final TooltipFlag flags;

    public ItemTooltipEvent(ItemStack itemStack, @Nullable Player entity, List<Component> toolTip, TooltipFlag flags) {
        this.itemStack = itemStack;
        this.entity = entity;
        this.toolTip = toolTip;
        this.flags = flags;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public List<Component> getToolTip() {
        return toolTip;
    }

    @Nullable
    public Player getEntity() {
        return entity;
    }

    public TooltipFlag getFlags() {
        return flags;
    }
}
