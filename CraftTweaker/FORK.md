# Modpack Change & Resolve 4-in-1：Minecraft 1.17.1

非官方 fork，一個模組四個功能：CraftTweaker、LootTweaker、TmCrashes、Custom Main Menu。版權睇 [NOTICE.md](NOTICE.md)，請保留 `licenses/`。

- 來源係 upstream CraftTweaker `1.17.1` 分支，script 寫法同官方 1.17.1 版一樣；新版 fork 對 CraftTweaker 本身嘅修正冇移植到呢度。
- 四個功能嘅寫法、設定同限制，睇 `claude/3in1-1.21.3` 分支嘅 `FORK.md`。
- 呢個 Minecraft 版本嘅物品仲係用 NBT，所以 `setNBT` 直接寫入物品 NBT，冇 `setComponents`。
- Fabric 版要另外安裝 [Ingredient Extension API](https://github.com/FauxMC/IngredientExtensionAPI)（LGPL 2.1，冇放入 jar）。

## Build

`./gradlew` 行 `:Fabric:build` 等 module，Gradle 用 JDK 17；jar 喺各 module 嘅 `build/libs/`。

## 測試

`dev_scripts/verify/loot.zs` 同 `basic.zs` 放入 `scripts/`，再喺平坦世界嘅專用伺服器逐行打 `loot.txt` 同 `basic.txt` 嘅指令。
