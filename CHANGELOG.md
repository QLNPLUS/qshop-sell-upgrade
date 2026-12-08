# Changelog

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

## 1.1.0

- Fixed Sell Upgrade and Advanced Sell Upgrade being rejected by Sophisticated Backpacks.
- Added optional Confluence Currency Combat price compatibility.
- Updated the resource pack version for Minecraft 1.21.1.

## 1.0.1

- Fixed the Sell Upgrade and Advanced Sell Upgrade textures.
- Removed both upgrades from the Sophisticated Backpacks upgrade tag.

## 1.0.0

- Initial release of QShop Sell Upgrade.
- Added Sell Upgrade and Advanced Sell Upgrade.
- Added whitelist and blacklist filtering with direct conversion to QShop currency.
- Added Forge 1.20.1, NeoForge 1.21.1, and NeoForge 26.1.2 branches.
