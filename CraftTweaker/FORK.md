# Modpack Change & Resolve 5-in-1（CraftTweaker fork）：來源、移植紀錄同 roadmap

由 2.2.0 開始,一個模組包五個功能(2.1.0 係四個,2.0.0 係三個)。非官方;版權睇 [NOTICE.md](NOTICE.md),請保留 `licenses/` 入面嘅檔案。
模組 id 仍然係 `crafttweaker`,等現有 script 同附加模組用得返。因為版本號由 26.4.1.0 改做 2.0.0,
要求「crafttweaker 版本 ≥ 26」嘅附加模組可能會唔肯載入。

## 五個功能

| 功能 | 喺邊 | 點用 |
|---|---|---|
| CraftTweaker | `com.blamejared.crafttweaker` | `scripts/*.zs`、`/ct` |
| LootTweaker | `api/loot/tweak`、`impl/loot/tweak` | `import mods.loottweaker.LootTweaker;`、`/ct loot_table <id>` 睇 pool 同 entry 名 |
| TmCrashes | `com.tmcrashes`,各 loader 嘅部分喺 `com.tmcrashes.platform` | `/tmcrashes scan`、工作坊同暫停畫面左上角嘅掣、標題畫面嘅掣(3.0.0 起預設關)、`tmcrashes/report.txt` |
| Custom Main Menu | `lumien.custommainmenu`,各 loader 嘅部分喺各自嘅 `lumien.custommainmenu.loader` | 標題畫面右上角嘅掣;`config/custommainmenu.json`、`config/CustomMainMenu/*.json` |

### 改戰利品表

```zenscript
import mods.loottweaker.LootTweaker;
import mods.loottweaker.Functions;
import mods.loottweaker.Conditions;

val dungeon = LootTweaker.getTable("minecraft:chests/simple_dungeon");
dungeon.removePool("pool2");
dungeon.getPool("pool0").removeEntry("minecraft:golden_apple").setEntryWeight("minecraft:name_tag", 50).setRolls(2, 4);
dungeon.addPool("extra", 1, 2).addItemEntry(<item:minecraft:diamond> * 3, 5, 0, [Functions.enchantRandomly()], [Conditions.randomChance(0.5)]);

LootTweaker.newTable("mypack:reward", "minecraft:chest").addPool("main", 1, 1).addItemEntry(<item:minecraft:apple>, 1);
```

- 冇名嘅 pool 叫 `pool0`、`pool1`……;entry 名係物品、表或者 `#tag` 嘅 id,重複就加 `#2`。
- 寫錯嘅改動會喺 log 報錯(連行數),嗰個 pool 會保持原樣;`/reload` 會由原本嘅表重新開始。
- 原版 LootTweaker 嘅 `setMetadata` 冇咗(新版冇 metadata),用 `setComponents`;`setNBT` 寫入 `custom_data`。
- 測試:`dev_scripts/verify/loot.zs` 同 `loot.txt`。

### Change & Fix 5-in-1（工作坊,3.0.0 起,暫時只有 26.4.1）

- 程式喺 `com.modpackresolve.workshop`,mixin 喺 `changefix.mixins.json`,文字喺 `assets/changefix/lang`。
- 三個入口:標題畫面嘅掣(`custommainmenu.json` 嘅 `workshop_button`,可以熄)、Custom Main Menu 設定頁嘅「工作坊」、
  「建立世界」嘅遊戲模式。世界資料夾有 `change_and_fix.txt` 就係工作坊世界。
- 改動儲存喺 `config/change_and_fix/changes.json`,再產生 `scripts/change_and_fix/recipes.zs` 同 `loot.zs`
  (`#priority -100`,喺玩家自己嘅 script 之後行)。冇 `changes.json` 就唔會掂嗰兩個檔案。
- 模組冇裝:用 `#onlyif modloaded` 略過;物品已經唔存在:開遊戲時重新產生 script 並略過,唔會令其他 script 失效。
- 伺服器:要將 `scripts/change_and_fix` 抄去伺服器同每個玩家。
- 順手修正咗原版嘅問題:1.21.2 起 `recipes.removeByName` 同 `recipes.removeByRegex` 比較錯咗 id,前者乜都刪唔到。

### Custom Main Menu 同獨立版 2.2.0 嘅分別

- 來源:<https://github.com/mrleungstudent6-max/MC> 嘅 `custom-main-menu`;嗰邊用 `//#if` 出各版本,呢度放已處理好嘅 code。
- 冇自己嘅 mod id,設定畫面掛喺 `crafttweaker`(Mod Menu、Forge 同 NeoForge 嘅模組列表都開到)。
- 自訂標題畫面預設關閉;`config/CustomMainMenu` 已經存在(舊用戶、modpack)就會自動開。
- 唔可以同獨立版 Custom Main Menu 一齊裝(Fabric 同 NeoForge 會提示)。
- `MenuScreen` 靠文字「TmCrashes」搵標題畫面嘅掣,改字要兩邊一齊改。

### TmCrashes 同獨立版 0.3.2 嘅分別

- 多咗 NeoForge 同 Forge;檔案擁有者、mixin 設定都由各 loader 自己嘅方法讀。Forge 唔會講 jar 入面嘅 jar 屬於邊個 mod。
- 指令擁有者由自己嘅 `CommandDispatcher` 子類記錄,因為 NeoForge 同 Forge 唔准改 Brigadier。
- 本模組嘅 CraftTweaker 部分會同其他 mod 一樣俾佢檢查。
- 唔可以同獨立版 TmCrashes 一齊裝(Fabric 會提示)。

## BMC Pale Garden Patcher（舊 ID 轉換）

程式喺 `com.modpackresolve.oldids`。模組更新改咗方塊、物品、生物或者生態域嘅 ID，舊世界讀取嗰陣會換成新 ID，唔使設定。

- Biomes We've Gone 2.5／3.2／4.1 或以上：`skyrise_vale` → `skyris_vale`
- Wetland Whimsy 2.0 或以上：`limestone` → `lemonstone` 等

裝咗獨立版（`bmcpalegardenpatcher`）就會自動停用內置版。冇相關模組就完全唔會改動遊戲。

## 來源

| 路徑 | Upstream | Commit |
|---|---|---|
| `.` | CraftTweaker/CraftTweaker `1.21.1` | `c0467befe01d83632929378a337b64d44a0cbe67` |
| `ZenCode/` | ZenCodeLang/ZenCode | `e643a466d6c165497a9b4eaf6cbe8251cb58dbec` |
| `ZenCode/StdLibs/` | ZenCodeLang/StdLibs | `08927818c710ae6e68c5a6dae675873622062d84` |

Submodule 已經變成普通檔案，唔使再行 `git submodule update`。

## 分支

每個 Minecraft 版本一條分支 `claude/crafttweaker-<版本>`，入面有 `common`、`fabric`、`neoforge`、`forge` 四個 module。
`claude/crafttweaker-fork` 係未改過嘅 upstream 1.21.1。

## Build

- JDK 25 行 Gradle；ForgeGradle 嘅 mavenizer 仲要 JDK 8（設 `JAVA_HOME_8`，或者俾 Gradle 自己下載）。
- `./gradlew :fabric:build :neoforge:build :forge:build`，jar 喺各 module 嘅 `build/libs/`。
- Forge 嘅 Mixin 0.8.7 最高只識 `JAVA_21` 級別，所以 Forge jar 入面嘅 mixin 設定會自動由 `JAVA_25` 改低。
- 1.21.1 原版 build 唔到驗證：parchment 會轉址去一個當時網絡唔准連嘅 host。

## 點樣驗證

`dev_scripts/verify/verify.zs` 放入 `scripts/`，再喺平坦世界嘅專用伺服器逐行打 `verify.txt` 嘅指令，會實際測試：
無序／有序配方、`reuse`、`transformDamage`、配方 function、刪除配方、熔爐配方同燃料、loot modifier、script 加嘅 tag、
改 item 預設 component、堆肥桶、釀造（加、刪、原版不變）、`/reload`、`IData.copy()`。

`dev_scripts/verify/client.zs` 要用真 client 連入伺服器睇：script 同步、`addTooltip`、`modifyTooltip`、名牌、村民交易（普通同 function）。
以上兩份喺 Fabric、NeoForge、Forge 都試過。

**未驗證**：鐵砧、切石機、鍛造台喺遊戲入面嘅操作、設定畫面、JEI/REI 整合、同其他 mod 一齊用。

## 比 upstream 好咗嘅地方

- **釀造**：upstream NeoForge 版成個檔 comment 咗（#1769），Fabric 從來冇。而家全域 `brewing` 喺三個 loader 都用得，
  加刪即時生效，`/reload` 會還原。寫法照舊 Forge 版。限制：input 唔係藥水或者玻璃樽嘅話，要逐個擺入去，shift-click 唔會放入。
- `IData.copy()` 真係獨立副本（#1896）。
- Script 加嘅 tag 即時生效，指令同 JSON 都認得。
- `<entitytype:…>.setNameTag(...)` 喺三個 loader 都用得（upstream 只有 Forge 系）。
- NeoForge 同 Forge 嘅 `/ct` dump 多咗 block entity type。
- 專用伺服器上，某個 class 引用咗 client 專用 class 時，唔會再令成個 script 執行失敗。

## Script API 嘅改動（由 1.21.1 script 升級要睇）

Minecraft 本身改咗好多嘢，以下係冇辦法保留舊寫法嘅。

**配方同物品**
- JSON ingredient 而家係純字串（`"minecraft:diamond"`、`"#minecraft:wool"`），舊嘅 `{item: …}` 會失敗。
- 空 ingredient 或者空 output 會報錯；同一個 id 再加一次會覆蓋。
- 切石機配方冇 group；鍛造紋飾配方一定要有 pattern。
- `InteractionResultHolder`、`ItemInteractionResult` 冇咗，統一用 `InteractionResult`。
- `ArmorItem`、`TieredItem`、`SwordItem`、`Equipable`、`Tiers` 冇咗；`Tier` 變 `ToolMaterial`。
- `Recipe` 冇 `canCraftInDimensions`、`toastSymbol`。

**Component**
- 個別 component 冇 `showInTooltip`，改用 `hideComponentTooltip(type, hidden)`；`hideAdditionalTooltip` 改用 `withHiddenComponentTooltip`。
- `unbreakable` 而家係 `definition.unbreakable = true`／`isUnbreakable`。
- `withEntityData`、`withBlockEntityData` 要俾 type。
- `FoodProperties.create` 得三個參數；食用時間同效果搬去 `Consumable`。
- `CustomModelData` 係四個 list；`LockCode` 用 predicate。
- Attribute 名冇 `generic.`、`player.`、`zombie.` 開頭。
- Forge 嘅液體冇 data component，只可以用 `minecraft:custom_data`（即係舊 NBT tag），用第二啲會報錯。

**世界同生物**
- 改天氣同時間嘅 method 搬咗去 `ServerLevel`；`Explosion` 用 `Explosion.create(...)`。
- `Player.respawn`、`Player.sweepAttack`、`LivingEntity.isDamageSourceBlocked`、`FoodData.lastFoodLevel` 冇咗。

**村民交易**
- 交易而家係 data pack 資料。`crafttweaker.api.villager.trade.VillagerTrade` 取代舊 `ItemListing` 各個 class 同 plugin converter。
- 用 function 寫嘅交易唔會被「刪除配對交易」揀中。

**NeoForge**
- Capability 跟新 transfer API：`ResourceHandler`、`EnergyHandler`、`ItemAccess`；有 `asItemHandler()`、`asFluidHandler()`、`asEnergyStorage()` 轉返舊式。
- `AnvilRepairEvent` 變 `AnvilCraftEvent.Post`，冇 `breakChance`；`TriState` 搬去 `crafttweaker.api.util.TriState`。

**Forge**（EventBus 7）
- 事件基類 `Event` 冇咗：可取消嘅事件用 `event.cancel()`／`event.canceled`，取消咗唔可以反悔；有結果嘅用 `event.result`。
- `TickEvent` 嘅 `phase`、`type` 改做 `event.isStart`／`event.isEnd`。
- `ItemAttributeModifierEvent` 同 `EntityInteractEvent` 喺 Forge 已經唔存在，後者用 `EntityInteractSpecificEvent`。
- `PlayerDestroyItemEvent.hand` 改做 `slot`；掉落事件冇 `lootingLevel`；`FinalizeMobSpawnEvent` 冇 `spawnTag`。
- Forge 冇假玩家 class：`isFakePlayer` 靠「唔係原版 ServerPlayer class」判斷。

**由 26.1.2 升去 26.2**
- NeoForge 冇咗 `EntityInteractSpecificEvent`，用 `EntityInteractEvent`，佢多咗 `localPos`。
- `InstantenousMobEffect`、`SlimePredicate` 喺遊戲入面改咗名，script 名照舊。

**由 26.2 升去 26.3**
- 釀造而家係正式配方：`brewing` 同其他 recipe manager 一樣，可以 `remove(...)`、按名刪除，`addRecipe` 可以加名做第一個參數。
- 燃料同堆肥而家係物品 component。`burnTime`、`composter.setValue` 寫法照舊；堆肥機率除咗 0.3／0.5／0.65／0.85／1 之外都得。
- NeoForge 冇咗 `FurnaceFuelBurnTimeEvent`，直接用 `burnTime`。
- Loot：`NumberProvider`、`IntRange` 背後換咗 class，script 名同寫法照舊；`ConditionReference` 每次用先查 data pack。
- `new BlockPos(vector)` 改做 `BlockPos.of(vector)`。
- 冇咗：`MapItemColor` 同 `setMapColor`、`DisplayInfo` 嘅 `x`／`y`／`setLocation`、`MapDecorationType` 嘅顏色相關 getter、`PlayerList.isAllowCommandsForAllPlayers`。
- NeoForge 刪咗 `IItemHandler`、`IFluidHandler`、`IEnergyStorage`，本 fork 自己補返同名 script 類型，寫法照舊；`IFluidHandlerItem` 冇咗。`PotionBrewEvent.setItem` 只有 `Pre` 用得。
- Forge 冇咗 `BlockToolModificationEvent`、`EnderEntityTeleportEvent`。

**由 26.3 升去 26.4.1**
- 方塊聲音而家喺 data pack：`SoundType` 名照舊，但係各個聲音可以係 `null`。
- `Explosion.playerKnockbackMap` 冇咗；`LevelEvent` 冇 `SOUND_DISPENSER_PROJECTILE_LAUNCH`、`SOUND_FIREWORK_SHOOT`、`SOUND_WIND_CHARGE_SHOOT`。
- NeoForge 嘅 `ArrowLooseEvent` 冇 `ammo`。
- NeoForge 26.4.1 只有 beta（26.4.1.5-beta），正式版出咗要再試。

Game test 冇移植。

## Roadmap

Issue 編號全部指 CraftTweaker/CraftTweaker。

- [ ] GitHub Actions：三個 loader build 加自動行 `verify`
- [ ] Replacer 遇到 null tag 會 crash（#1840，未重現）
- [ ] 自訂村民交易重複（#1884，未重現）
- [ ] 進服時通知玩家／OP script 有錯（#1508）
- [ ] 由 datapack 載入 scripts（#1729）
- [ ] 直接加減 loot table 內容（#1283）
- [ ] 一個 script 出錯唔好連累其他 script
- [ ] VS Code 自動完成同錯誤提示
- [ ] Reload 計時：先量度，後優化
