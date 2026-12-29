# Third-party notices

Cozy Home 9-in-1 is an unofficial fork of Comforts that combines nine mods in one file. It is not made, endorsed or
supported by the authors of the original mods. Please report problems to
https://github.com/mrleungstudent6-max/Comforts-/issues and not to them.

| Part | Copyright | License | Source | Where it is |
|---|---|---|---|---|
| Comforts | Copyright (C) 2017-2022 Illusive Soulworks | LGPL-3.0-or-later | https://github.com/illusivesoulworks/comforts | `com.illusivesoulworks.comforts`, `comforts` namespace |
| Decorative Blocks | Copyright (c) 2021 lilypuree (models by Stohun) | MIT | https://github.com/lilypuree/Decorative-Blocks | `lilypuree.decorative_blocks`, `decorative_blocks` namespace |
| Simply Light | Copyright (c) 2018 Flanks255 | MIT | https://github.com/Flanks255/simplylight | `com.flanks255.simplylight`, `simplylight` namespace |
| Red Sandstone Upper | Copyright (c) 2026 mrleungstudent6-max | MIT | https://github.com/mrleungstudent6-max/Comforts- | `net.mcreator.upper`, `upper` namespace; license in `META-INF/licenses` |
| Ultimate Doors (the bundle and its integrations) | Copyright (c) 2026 Ultimate Doors contributors | MIT | https://github.com/mrleungstudent6-max/Door | `ultimatedoors` |
| Macaw's Doors | Copyright (c) 2023 Sketch Macaw | MIT | https://github.com/sketchmacaw/MacawsDoors | `com.mcwdoors`, `mcwdoors` namespace |
| Malisis Doors Revived | Copyright (c) 2026 Modern Mods, Copyright (c) 2014 Ordinastie | MIT | https://github.com/NadienDevMC/Malisis-Doors-Revived | `nadiendev.malisisdoorsrevived`, `malisisdoors` namespace |
| Malisis Core Revived | Copyright (c) 2026 Modern Mods, Copyright (c) 2014 PaleoCrafter, Ordinastie | MIT | https://github.com/Modern-Mods/Malisis-Core-Revived | `nadiendev.malisiscorerevived` |
| Dramatic Doors | FizzWare, Kitteh6660, WenXin2 | MIT | https://github.com/Kitteh6660/DramaticDoors | `com.fizzware.dramaticdoors`, `dramaticdoors` namespace |
| Extra Doors | Copyright (c) 2019 ExtraCrafTX | MIT | https://github.com/ExtraCrafTX/ExtraDoors | `com.extracraftx.minecraft`, `extradoors` namespace |
| Door Knocking | Copyright (c) 2024 Blodhgarm (from Door Knocker, 2020, froyo4u) | MIT | https://github.com/Dragon-Seeker/door-knocking | `door_knocking` |
| SpectreLib (bundled) | Copyright (C) 2022 Illusive Soulworks | LGPL-2.1-or-later | https://github.com/illusivesoulworks/spectrelib | nested jar |

## How the licenses fit together

- The combined mod is distributed under the GNU Lesser General Public License, version 3 or later
  (see `LICENSE`, `COPYING` and `COPYING.LESSER`), because Comforts is under that license.
- The parts taken from Decorative Blocks and Simply Light stay available under the MIT License. Their
  copyright and permission notices are reproduced below and must be kept in all copies.
- The five door mods and Ultimate Doors also stay available under the MIT License. Their license files are in
  `META-INF/licenses` in the jar and in the `licensing` folder of Ultimate Doors.
- Comforts itself is **not** under the MIT License.
- The complete source code is at https://github.com/mrleungstudent6-max/Comforts- and, for the doors,
  https://github.com/mrleungstudent6-max/Door

## Changes made to the original mods

Changed in December 2026:

- Decorative Blocks: joined to the Comforts project and its registration code, data generators
  removed, REI plugin and Soul Fire'd support removed, a missing item model and the fall damage reduction of
  thatch on Forge fixed, code and data ported from Minecraft 1.20.1 to 1.21.11 and to NeoForge.
- Simply Light: joined to the Comforts project, data generators removed, code and data ported from Minecraft
  1.21.1 to 1.21.11, the server checks the reach of the
  player before it changes an edge light.
- Ultimate Doors: its published jar is added by `tools/merge_doors.py`. The metadata, access transformers and tags that
  both jars have are combined. Up to four of its classes ask `cozyhome.CozyNamespaces` which mod a block is from.
- All mods: blocks, items, recipes, tags and sounds have the namespace `cozyhome`, their files are moved to it, and nine
  doors are renamed. The idea to rewrite ids when they are read is from BMC Pale Garden Patcher by MuonR (MIT License).
  The code is new.
- Comforts: build files, metadata and documentation changed to include the two mods.

## Decorative Blocks: MIT License

```text
MIT License

Copyright (c) 2021 lilypuree

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## Simply Light: MIT License

```text
MIT License

Copyright (c) 2018 Flanks255

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
