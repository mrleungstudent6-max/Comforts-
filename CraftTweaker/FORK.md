# CraftTweaker fork：來源同 roadmap

非官方 fork，原作者係 CraftTweaker team（MIT）。請保留各個 `LICENSE`；問題唔好報去 upstream。
正式發佈前要改名、改 mod id 顯示名同 logo，避免令人以為係官方版。

## 來源

| 路徑 | Upstream | Commit |
|---|---|---|
| `.` | CraftTweaker/CraftTweaker `1.21.1` | `c0467befe01d83632929378a337b64d44a0cbe67` |
| `ZenCode/` | ZenCodeLang/ZenCode | `e643a466d6c165497a9b4eaf6cbe8251cb58dbec` |
| `ZenCode/StdLibs/` | ZenCodeLang/StdLibs | `08927818c710ae6e68c5a6dae675873622062d84` |

Submodule 已經變成普通檔案，唔使再行 `git submodule update`。

## Roadmap

Issue 編號全部指 CraftTweaker/CraftTweaker。

### 0. 基礎
- [ ] 喺 1.21.1 原封不動 build 到、test 過（未做）
- [ ] GitHub Actions：build、`check`、gametest（upstream 嘅 Jenkinsfile 註明 1.21 gametest 停用咗）

### 1. 修 1.21.1 已知問題
- [ ] `IData.copy()` 唔係獨立副本（#1896 報喺 1.16.5；1.21.1 嘅 `MapData`、`ListData` 同 array 類仍然共用內部資料）
- [ ] 還原 NeoForge Brewing API（#1769；`CTBrewing.java` 成個檔被 comment 咗），再加 Fabric 版
- [ ] Replacer 遇到 null tag 會 crash（#1840，未重現）
- [ ] 自訂村民交易重複（#1884，未重現）

### 2. 移植 26.4（Fabric + NeoForge）
- [ ] 先移植核心：script loader、recipes、tags、commands
- [ ] 再移植 events、loot、villager trades、JEI/REI

### 3. 超越 upstream 嘅功能
- [ ] 進服時通知玩家／OP script 有錯（#1508）
- [ ] 由 datapack 載入 scripts（#1729）
- [ ] 直接加減 loot table 內容（#1283）
- [ ] VS Code 自動完成同錯誤提示
- [ ] Reload 計時：先量度，後優化
