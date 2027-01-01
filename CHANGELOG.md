# Changelog

## 2.3.0

- Unified Forge 1.20.1, NeoForge 1.21.1 and NeoForge 26.1.2 into a single Stonecutter source tree, so all three versions are released together from one branch.
- Performance: optional Confluence mod detection, bound player lookup and contents filter matching are now cached instead of being recomputed on every sale attempt.
- 将 Forge 1.20.1、NeoForge 1.21.1 与 NeoForge 26.1.2 统一到同一个 Stonecutter 源码树，三个版本从同一分支统一发布。
- 性能优化：可选 Confluence 模组检测、绑定玩家解析与筛选匹配结果已改为缓存，不再每次尝试出售都重复计算。

## 2.1.0

- Sell Upgrade filter grid expanded from 3x3 (9 slots) to 3x5 (15 slots); Advanced Sell Upgrade from 4x4 (16 slots) to 4x7 (28 slots).
- Basic and Advanced Sell Upgrade now share a single per-backpack limit, so only one of them can be installed in the same backpack.
- 普通售卖升级筛选格从 3x3（9 格）扩展至 3x5（15 格），高级售卖升级从 4x4（16 格）扩展至 4x7（28 格）。
- 普通与高级售卖升级现在共享每个背包 1 个的上限，同一背包只能安装其中一个。

## 2.0.0

- Updated compatibility for QShop 2.0.0 and QShop Sell Box 2.0.0 (`[2.0.0,3.0)`).
- 适配 QShop 2.0.0 与 QShop Sell Box 2.0.0（依赖范围更新为 `[2.0.0,3.0)`）。

## 1.2.1

- Sell Upgrade can now be bound to a player by sneak-right-clicking the upgrade item.
- Bound upgrades sell items inserted by hoppers, pipes, and manual insertion, depositing to the bound player even when offline.
- The Sell Upgrade now intercepts storage insertions, making selling independent of pickup upgrade order.
- Items already inside the backpack are not sold automatically.

## 1.2.0

- The Magnet Upgrade now checks the Sell Upgrade in the same backpack before storing items it pulls in.
- Fixed the mod failing to load with Sophisticated Core 1.5.1 because of an invalid version range.
- Added Mixin support for Forge 1.20.1.

## 1.1.0

- Fixed Sell Upgrade and Advanced Sell Upgrade being rejected by Sophisticated Backpacks.
- Added optional Confluence Currency Combat price compatibility.

## 1.0.1

- Fixed the Sell Upgrade and Advanced Sell Upgrade textures.
- Removed both upgrades from the Sophisticated Backpacks upgrade tag.

## 1.0.0

- Initial release of QShop Sell Upgrade.
- Added Sell Upgrade and Advanced Sell Upgrade.
- Added whitelist and blacklist filtering with direct conversion to QShop currency.
- Added Forge 1.20.1, NeoForge 1.21.1, and NeoForge 26.1.2 branches.
