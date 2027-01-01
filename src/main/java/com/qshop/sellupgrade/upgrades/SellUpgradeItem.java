package com.qshop.sellupgrade.upgrades;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem.UpgradeConflictDefinition;
import net.minecraft.world.item.Item;

import javax.annotation.Nullable;
import java.util.List;

public class SellUpgradeItem extends UpgradeItemBase<SellUpgradeWrapper> {
    public static final int FILTER_SLOTS = 15;
    public static final UpgradeType<SellUpgradeWrapper> TYPE = new UpgradeType<>(SellUpgradeWrapper::new);
    public static final UpgradeGroup UPGRADE_GROUP =
            new UpgradeGroup("sell_upgrade", "gui.qshop_sell_upgrade.upgrades.sell_group");

    private static final IUpgradeCountLimitConfig LIMIT_CONFIG = new IUpgradeCountLimitConfig() {
        @Override
        public int getMaxUpgradesPerStorage(String storageType, @Nullable net.minecraft.resources.Identifier upgradeRegistryName) {
            return 1;
        }

        @Override
        public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup upgradeGroup) {
            return 1;
        }
    };

    public SellUpgradeItem() {
        super(LIMIT_CONFIG, new Item.Properties());
    }

    public int getFilterSlotCount() {
        return FILTER_SLOTS;
    }

    @Override
    public UpgradeType<SellUpgradeWrapper> getType() {
        return TYPE;
    }

    @Override
    public UpgradeGroup getUpgradeGroup() {
        return UPGRADE_GROUP;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }
}
