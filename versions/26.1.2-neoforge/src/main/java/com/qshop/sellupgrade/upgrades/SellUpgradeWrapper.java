package com.qshop.sellupgrade.upgrades;

import com.qshop.api.CurrencyService;
import com.qshop.api.QShopAddonApi;
import com.qshop.sellbox.PriceQuote;
import com.qshop.sellupgrade.QShopSellUpgradeMod;
import com.qshop.sellupgrade.compat.ConfluenceCurrencyCombatCompat;
import com.qshop.sellupgrade.events.PickupContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.settings.memory.MemorySettingsCategory;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ContentsFilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ContentsFilterType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IContentsFilteredUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IInsertResponseUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IPickupResponseUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Consumer;

public final class SellUpgradeWrapper extends UpgradeWrapperBase<SellUpgradeWrapper, SellUpgradeItem>
        implements IPickupResponseUpgrade, IInsertResponseUpgrade, IContentsFilteredUpgrade {
    private static final double EPSILON = 1.0E-9D;
    private static final int FILTER_CACHE_SIZE = 4;

    private final ContentsFilterLogic filterLogic;
    private final ItemResource[] filterCacheResources = new ItemResource[FILTER_CACHE_SIZE];
    private final boolean[] filterCacheMatches = new boolean[FILTER_CACHE_SIZE];
    private int filterCacheCursor;
    private CustomData boundPlayerSource;
    private @Nullable SellUpgradeItem.BoundPlayer boundPlayer;

    public SellUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        int filterSlotCount = upgrade.getItem() instanceof SellUpgradeItem sellUpgradeItem
                ? sellUpgradeItem.getFilterSlotCount()
                : SellUpgradeItem.FILTER_SLOTS;
        filterLogic = new ContentsFilterLogic(upgrade, stack -> save(), filterSlotCount,
                storageWrapper::getInventoryHandler,
                storageWrapper.getSettingsHandler().getTypeCategory(MemorySettingsCategory.class),
                ModCoreDataComponents.FILTER_ATTRIBUTES);
    }

    @Override
    public int pickup(Level world, ItemResource resource, int amount, TransactionContext transaction) {
        if (world.isClientSide()) {
            return 0;
        }
        return trySell(resource, amount, PickupContext.currentPlayer());
    }

    @Override
    public int onBeforeInsert(InventoryHandler inventoryHandler, ItemResource resource, int amount) {
        return trySell(resource, amount, PickupContext.currentPlayer());
    }

    @Override
    public int onBeforeInsert(InventoryHandler inventoryHandler, int slot, ItemResource resource, int amount) {
        return trySell(resource, amount, PickupContext.currentPlayer());
    }

    /**
     * Attempts to sell the given resource amount. The recipient is resolved in this order: the player bound to this
     * upgrade, the supplied fallback player, then the current pickup context.
     *
     * @return the amount that was sold, or 0 when nothing was sold
     */
    public int trySell(ItemResource resource, int amount, @Nullable ServerPlayer fallbackPlayer) {
        if (!isEnabled() || resource.isEmpty() || amount <= 0
                || !matchesFilter(resource)) {
            return 0;
        }
        return sellStack(resource.toStack(amount), fallbackPlayer, amount);
    }

    /**
     * Attempts to sell the full given stack (used by the magnet upgrade hook).
     *
     * @return {@code true} when the stack was sold
     */
    public boolean trySell(ItemStack stack, @Nullable ServerPlayer fallbackPlayer) {
        if (!isEnabled() || stack.isEmpty() || stack.getMaxStackSize() <= 0
                || !matchesFilter(stack)) {
            return false;
        }
        return sellStack(stack, fallbackPlayer, stack.getCount()) > 0;
    }

    private int sellStack(ItemStack stack, @Nullable ServerPlayer fallbackPlayer, int amount) {
        SellTarget target = resolveTarget(fallbackPlayer);
        if (target == null) {
            return 0;
        }

        PriceQuote quote = ConfluenceCurrencyCombatCompat.resolve(stack);
        if (quote == null || quote.currency() == null || quote.currency().isBlank()
                || !Double.isFinite(quote.price()) || quote.price() <= 0) {
            return 0;
        }

        double total = quote.price() * amount;
        if (!Double.isFinite(total) || total <= 0) {
            return 0;
        }

        CurrencyService currency = QShopAddonApi.currency();
        double before = currency.getBalance(target.server(), target.playerId(), quote.currency());
        double after = currency.deposit(target.server(), target.playerId(), quote.currency(), total,
                QShopSellUpgradeMod.AUTO_SELL_SOURCE, null);
        if (!Double.isFinite(after) || after + EPSILON < before + total) {
            return 0;
        }
        return amount;
    }

    private @Nullable SellTarget resolveTarget(@Nullable ServerPlayer fallbackPlayer) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) {
            return null;
        }

        SellUpgradeItem.BoundPlayer bound = resolveBoundPlayer();
        if (bound != null) {
            return new SellTarget(server, bound.uuid());
        }

        ServerPlayer player = fallbackPlayer == null ? PickupContext.currentPlayer() : fallbackPlayer;
        return player == null ? null : new SellTarget(server, player.getUUID());
    }

    /**
     * The bound player only changes when the upgrade's custom data changes, so the parsed value is reused while the
     * custom data instance stays the same instead of copying and parsing it again for every sale attempt.
     */
    private @Nullable SellUpgradeItem.BoundPlayer resolveBoundPlayer() {
        CustomData source = upgrade.get(DataComponents.CUSTOM_DATA);
        if (source == boundPlayerSource) {
            return boundPlayer;
        }
        boundPlayer = SellUpgradeItem.getBoundPlayer(upgrade);
        boundPlayerSource = source;
        return boundPlayer;
    }

    /**
     * Filter matching is repeated for every pickup and insert attempt. Cache the outcome per item type (item and
     * components) and clear it whenever the filter changes. The storage-backed filter mode depends on the current
     * backpack contents, so it always matches directly.
     */
    private boolean matchesFilter(ItemResource resource) {
        if (filterLogic.getFilterType() == ContentsFilterType.STORAGE) {
            return filterLogic.matchesFilter(resource);
        }
        for (int i = 0; i < FILTER_CACHE_SIZE; i++) {
            ItemResource cached = filterCacheResources[i];
            if (cached != null && cached.equals(resource)) {
                return filterCacheMatches[i];
            }
        }
        return storeFilterMatch(resource, filterLogic.matchesFilter(resource));
    }

    private boolean matchesFilter(ItemStack stack) {
        if (filterLogic.getFilterType() == ContentsFilterType.STORAGE) {
            return filterLogic.matchesFilter(stack);
        }
        ItemResource key = ItemResource.of(stack);
        for (int i = 0; i < FILTER_CACHE_SIZE; i++) {
            ItemResource cached = filterCacheResources[i];
            if (cached != null && cached.equals(key)) {
                return filterCacheMatches[i];
            }
        }
        return storeFilterMatch(key, filterLogic.matchesFilter(stack));
    }

    private boolean storeFilterMatch(ItemResource key, boolean matches) {
        int slot = filterCacheCursor;
        filterCacheCursor = (slot + 1) % FILTER_CACHE_SIZE;
        filterCacheResources[slot] = key;
        filterCacheMatches[slot] = matches;
        return matches;
    }

    @Override
    protected void save() {
        for (int i = 0; i < FILTER_CACHE_SIZE; i++) {
            filterCacheResources[i] = null;
        }
        super.save();
    }

    @Override
    public ContentsFilterLogic getFilterLogic() {
        return filterLogic;
    }

    private record SellTarget(MinecraftServer server, UUID playerId) {
    }
}
