package com.qshop.sellupgrade.events;

import net.minecraft.server.level.ServerPlayer;
//? if forge {
/*import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?} else {
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
//?}

public final class PickupContextEvents {
//? if forge {
/*    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforePickup(EntityItemPickupEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PickupContext.set(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterPickup(EntityItemPickupEvent event) {
        PickupContext.clear();
    }
*///?} else {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforePickup(ItemEntityPickupEvent.Pre event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            PickupContext.set(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterPickup(ItemEntityPickupEvent.Post event) {
        PickupContext.clear();
    }
//?}
}
