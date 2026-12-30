# Modpack Change & Resolve 5-in-1 3.0.0 — Copyright notices / 版權頁

Modpack Change & Resolve 5-in-1 puts five features in one mod: CraftTweaker (scripts), LootTweaker (loot table changes), TmCrashes
(the mod conflict report), Custom Main Menu (your own title screen), and BMC Pale Garden Patcher (keeps blocks of old
worlds when a mod renamed them).
將五個功能放入一個模組：CraftTweaker（script）、LootTweaker（改戰利品表）、TmCrashes（模組衝突報告）、
Custom Main Menu（自訂標題畫面）、BMC Pale Garden Patcher（模組改名後，保留舊世界的方塊）。

**This is an unofficial fork.** It is not made, endorsed, or supported by the authors of CraftTweaker, ZenCode,
LootTweaker, Custom Main Menu, or BMC Pale Garden Patcher. Please report problems at <https://github.com/mrleungstudent6-max/Comforts-/issues>, not to them.
**非官方版本。** 與原作者無關，問題請到以上網址回報，不要報給原作者。

| Part 部分 | Copyright 版權 | License 授權 | Text 全文 |
|---|---|---|---|
| CraftTweaker | Copyright (c) 2024 CraftTweaker | MIT | `licenses/CraftTweaker.txt` |
| ZenCode | Copyright (c) 2022 ZenCode language team | MIT | `licenses/ZenCode.txt` |
| ZenCode StdLibs | Copyright (c) 2018 Stan Hebben | MIT | `licenses/ZenCode-StdLibs.txt` |
| LootTweaker | Copyright (c) 2019 Daomephsta | MIT | `licenses/LootTweaker.txt` |
| Custom Main Menu | Copyright 2019 lumien | MIT | `licenses/CustomMainMenu.txt` |
| BMC Pale Garden Patcher | Copyright (c) MuonR | MIT, as declared in its metadata 按其 metadata 聲明 | `licenses/BMC-Pale-Garden-Patcher.txt` |
| TmCrashes (Too Many Crashes) | Copyright (c) 2026 mrleungstudent6-max | All Rights Reserved, allowed in modpacks 准許放入 modpack | `licenses/TmCrashes.txt` |
| Changes of this fork 本 fork 的改動 | Copyright (c) 2026 mrleungstudent6-max | MIT | `LICENSE` |
| Reflections 0.10.2 (Fabric only 只限 Fabric) | Its authors 原作者 | Apache 2.0 | `licenses/Apache-2.0.txt` |
| Javassist 3.28.0-GA (Fabric only 只限 Fabric) | Shigeru Chiba and contributors 及貢獻者 | Apache 2.0 | `licenses/Apache-2.0.txt` |

## Details / 說明

- **CraftTweaker / ZenCode**: the main part of this mod, based on the official version for this Minecraft version. The mod id is still
  `crafttweaker`, so that existing scripts and addons work. This does not make it an official version.
  本模組的主體；模組 id 不變，方便現有 script 和附加模組，並不代表是官方版。
- **LootTweaker**: the features and names follow the original; the code was written anew.
  功能和名稱跟原版設計，程式碼重新編寫。
- **Custom Main Menu**: a port of the mod by lumien231, in the package `lumien.custommainmenu`.
  移植自 lumien231 的模組，程式在 `lumien.custommainmenu`。
- **BMC Pale Garden Patcher**: the tables of renamed IDs are by MuonR, with corrections; the code around them was written
  anew, in the package `com.modpackresolve.oldids`.
  改名對照表來自 MuonR，並作修正；其餘程式重新編寫，在 `com.modpackresolve.oldids`。
- **Change & Fix 5-in-1** (the workshop with the mouse interface): written for this fork, in the package
  `com.modpackresolve.workshop`, under the MIT license.
  工作坊（滑鼠介面）為本 fork 編寫，在 `com.modpackresolve.workshop`，以 MIT 授權。
- **TmCrashes**: an original mod, added by its own author. It is the package `com.tmcrashes` and
  `tmcrashes.mixins.json`. The MIT license does not cover this part.
  原創模組，由原作者放入；MIT 不適用於這部分。
- **Modpacks**: you may put the official, unmodified jar in modpacks without asking. Because it contains TmCrashes, you
  may not upload it on its own.
  准許將未經修改的官方 jar 放入 modpack，不用另外問；但不可單獨重新上載。
- Keep these notices and license texts when you share or change the MIT parts.
  轉載或修改 MIT 部分時，必須保留以上聲明和授權全文。

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
