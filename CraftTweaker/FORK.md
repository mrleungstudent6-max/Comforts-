# Modpack Change & Resolve 5-in-1：Minecraft 1.16.5

非官方 fork，一個模組五個功能：CraftTweaker、LootTweaker、TmCrashes、Custom Main Menu、BMC Pale Garden Patcher。版權睇 [NOTICE.md](NOTICE.md)，請保留 `licenses/`。

- 來源係 upstream CraftTweaker `1.16.5` 分支，script 寫法同官方 1.16.5 版一樣；新版 fork 對 CraftTweaker 本身嘅修正冇移植到呢度。
- 頭四個功能嘅寫法、設定同限制，睇 `claude/3in1-1.21.3` 分支嘅 `FORK.md`。
- 呢個 Minecraft 版本嘅物品仲係用 NBT，所以 `setNBT` 直接寫入物品 NBT，冇 `setComponents`。
- 只有 Forge 版，因為官方 CraftTweaker 1.16.5 都只有 Forge。
- 1.16.5 官方嘅寫法係 `craftingTable.removeRecipe(...)`；fork 加咗新版嘅 `remove(...)`，兩種都得。
- `Conditions.of({...})` 入面有小數（例如 `chance: 0.5`）要寫成 `Conditions.of({...} as IData)`，唔係嘅話小數會變成文字而出錯。所有 Minecraft 版本都一樣。

## BMC Pale Garden Patcher（舊 ID 轉換）

程式喺 `com.modpackresolve.oldids`。模組更新改咗方塊、物品、生物或者生態域嘅 ID，舊世界讀取嗰陣會換成新 ID，唔使設定。

- Biomes We've Gone 1.7.0 或以上：`skyrise_vale` → `skyris_vale`
- Wetland Whimsy 2.0 或以上：`limestone` → `lemonstone` 等（只限呢版真係改咗嘅 ID）
- 裝咗 Vanilla Backport 而冇裝 Pale Garden（`palegarden`）：`palegarden:*` → `minecraft:*`；Vanilla Backport 1.1.4.3 或以下係 `vanillabackport:*`
- 冇裝 DTKUPD，而裝咗 Pale Garden 或者 Vanilla Backport：`dtkupd:*` → 嗰個模組嘅 ID

裝咗獨立版（`bmcpalegardenpatcher`）就會自動停用內置版。冇相關模組就完全唔會改動遊戲。

## Build

先裝好 JDK 8 同 JDK 17，再用 JDK 8 行 `bash ./gradlew assemble`；jar 喺 `build/libs/`。TmCrashes 同 Custom Main Menu 喺 `fork-parts/`，主 build 會自動用 JDK 17（環境變數 `JAVA17_HOME`）建好再合併。

## 測試

`dev_scripts/verify/loot.zs`、`extra.zs` 同 `basic.zs` 放入 `scripts/`，再喺平坦世界嘅專用伺服器逐行打 `loot.txt`、`extra.txt` 同 `basic.txt` 嘅指令。
