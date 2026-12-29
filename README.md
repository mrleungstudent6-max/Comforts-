# Cozy Home 9-in-1 安樂窩九合一 [![License: LGPL v3](https://img.shields.io/badge/License-LGPL%20v3-blue.svg?&style=flat-square)](https://www.gnu.org/licenses/lgpl-3.0) [![ko-fi](https://img.shields.io/badge/Support%20Me-Ko--fi-%23FF5E5B?style=flat-square)](https://ko-fi.com/C0C1NL4O)

> **非官方移植版 / Unofficial port**
>
> 呢個 branch 係 [Comforts](https://github.com/illusivesoulworks/comforts)（作者 Illusive Soulworks）嘅
> Minecraft **26.4.1** 移植版，支援 Fabric, Forge 同 NeoForge（NeoForge 亦可以用喺 26.4）。有問題請喺呢個 repo 報告，唔好搵原作者。
>
> This branch is an unofficial port of Comforts by Illusive Soulworks to Minecraft **26.4.1** (Fabric, Forge and NeoForge; the NeoForge file also runs on 26.4).
> Please report problems with it here, not to the original author. The download and support links below are for the
> official releases. Changes are listed in [CHANGELOG.md](CHANGELOG.md).
>
> Build: `./gradlew build` with JDK 25. Jars are written to `<loader>/build/libs`.

Comforts is a mod that adds sleeping bags and hammocks to Minecraft. These items can be used just
like beds except they do not set a player's spawn point on use, safely preserving a player's spawn
point at their home base. Just like beds, they also come in 16 different colors! The difference is
that sleeping bags can be stacked and are more convenient to use on adventures and hammocks are like
an inverse bed, turning day to night.

## Unofficial nine-in-one fork

Cozy Home 9-in-1 is an unofficial fork of Comforts. It combines nine mods in one file, with one id: `cozyhome`.

| Mod | Authors |
|---|---|
| [Comforts](https://github.com/illusivesoulworks/comforts) | Illusive Soulworks |
| [Decorative Blocks](https://github.com/lilypuree/Decorative-Blocks) | Lilypuree, Stohun |
| [Simply Light](https://github.com/Flanks255/simplylight) | Flanks255 |
| Red Sandstone Upper | mrleungstudent6-max |
| [Macaw's Doors](https://github.com/sketchmacaw/MacawsDoors) | Sketch Macaw, Sketch Peachy |
| [Malisis Doors Revived](https://github.com/NadienDevMC/Malisis-Doors-Revived) | Ordinastie, NadienDev, Modern Mods |
| [Dramatic Doors](https://github.com/Kitteh6660/DramaticDoors) | FizzWare, Kitteh6660, WenXin2 |
| [Extra Doors](https://github.com/ExtraCrafTX/ExtraDoors) | ExtraCrafTX |
| [Door Knocking](https://github.com/Dragon-Seeker/door-knocking) | Blodhgarm, froyo4u |

All blocks and items have an ID that starts with `cozyhome:`. Worlds made with the original mods, or with an older file of
this fork, are converted when you open them. This cannot be undone: the original mods cannot read a converted world. Back
up your worlds first, and remove the original mods and Ultimate Doors.

Nine doors have a new name, because another mod had the same: the `*_glass_door` doors of Extra Doors are now
`extra_*_glass_door`, and the `jail_door` of Malisis Doors is now `malisis_jail_door`.

The old IDs still work in commands, data packs and resource packs. Only `/gamerule` needs the new ID:
`cozyhome:disable_thatch`. `common/src/main/java/cozyhome/CozyIds.java` has the
rules. The idea is from BMC Pale Garden Patcher by MuonR.

The five door mods come from [Ultimate Doors](https://github.com/mrleungstudent6-max/Door), where their source code is.
To build the combined jars, build this branch and then add the doors. The result is in `build/merged`:

```bash
./gradlew build
```

```bash
python3 tools/merge_doors.py
```

## Features

### Lift Pillar
Put a lift pillar between two containers. It moves items from the container below to the container above, one item
every 8 ticks like a hopper. Pillars on top of each other work as one. The recipe is a red sandstone wall between two
stripped logs, from top to bottom, and gives two pillars.

Red sandstone walls do the same, but in survival mode you have to buy this ability first with the Fast Trade mod.

### Sleeping Bag
The recipe for the sleeping bag is simply three pieces of matching color wool in a straight line.

![](https://i.ibb.co/7WZn6Dn/sleeping-bag-recipes.gif)

You can also dye a regular White Sleeping Bag into any of the other colors! As well as re-dye other colored sleeping bags.

![](https://i.ibb.co/R24frvM/sleepingbagrecipe2.gif)

### Hammock
The recipe for the hammock cloth is simply a piece of colored wool in the center, sticks to the top
and bottom, and the rest of the slots are strings.

![](https://i.ibb.co/vLFnSVN/hammock-recipes.gif)

You can also dye a regular White Hammock Cloth into any of the other colors! As well as re-dye other colored hammocks.

![](https://i.ibb.co/Jd5JcWf/hammockrecipe2.gif)

**Please refer to [this](https://github.com/TheIllusiveC4/Comforts/wiki/Hammocks#building) guide for
instructions on how to build the hammock.**

**Configuration Options**
- Auto-Use Sleeping Bag
- Well-Rested Mechanic
- Sleepiness Factor
- Hammocks at Night
- Sleeping Bag Break Chance
- Sleeping Bag Debuffs
- Insulated Sleeping Bags

## Downloads

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/comforts/files/all?page=1&pageSize=20&showAlphaFiles=hide)
- [Modrinth](https://modrinth.com/mod/comforts/versions)

## Support

Please report all bugs, issues, and feature requests to the
[issue tracker](https://github.com/TheIllusiveC4/Comforts/issues).

For non-technical support and questions, join the developer's [Discord](https://discord.gg/JWgrdwt).

## License

The combined mod is licensed under LGPL 3.0 or later, the license of Comforts.

It contains code and assets of Decorative Blocks (Copyright (c) 2021 lilypuree) and Simply Light
(Copyright (c) 2018 Flanks255), which are licensed under the MIT License. See
[THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) for their full license texts.

## Donations

Donations to the developer can be sent through [Ko-fi](https://ko-fi.com/C0C1NL4O).

## Affiliates

[![BisectHosting](https://i.ibb.co/1G4QPdc/bh-illusive.png)](https://bisecthosting.com/illusive)
