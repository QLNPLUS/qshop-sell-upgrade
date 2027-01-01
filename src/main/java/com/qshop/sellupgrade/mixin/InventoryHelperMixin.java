package com.qshop.sellupgrade.mixin;

import com.qshop.sellupgrade.events.PickupContext;
import com.qshop.sellupgrade.upgrades.SellUpgradeItem;
import com.qshop.sellupgrade.upgrades.SellUpgradeWrapper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;
import net.p3pp3rf1y.sophisticatedcore.util.InventoryHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sells picked-up items before the regular pickup response upgrades run, so the sell upgrade does not depend on
 * upgrade slot order.
 */
@Mixin(InventoryHelper.class)
public abstract class InventoryHelperMixin {
    @Inject(method = "runPickupOnPickupResponseUpgrades", at = @At("HEAD"), cancellable = true, remap = false)
    private static void qshopSellUpgrade$sellBeforePickupUpgrades(Level level, UpgradeHandler upgradeHandler,
            ItemResource resource, int amount, TransactionContext transaction, CallbackInfoReturnable<Integer> cir) {
        if (amount <= 0 || resource.isEmpty()) {
            return;
        }

        ServerPlayer player = PickupContext.currentPlayer();
        if (player == null || player.level() != level) {
            return;
        }

        for (SellUpgradeWrapper sellUpgrade : upgradeHandler.getTypeWrappers(SellUpgradeItem.TYPE)) {
            int sold = sellUpgrade.trySell(resource, amount, player);
            if (sold > 0) {
                cir.setReturnValue(sold);
                return;
            }
        }
    }
}
