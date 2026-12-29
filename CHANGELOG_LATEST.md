The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

This is a copy of the changelog for the most recent version. For the full version history, go [here](https://github.com/illusivesoulworks/comforts/blob/1.21.x/CHANGELOG.md).

## [14.3.0+1.21.11] - 2026.12.29
### Added
- Added Red Sandstone Upper as the ninth mod. Its red sandstone walls lift items from the container below to the container above. As before, survival players have to buy this ability with the Fast Trade mod
- Added lift pillars in 11 kinds of wood. They lift items without Fast Trade. Pillars on top of each other work as one
### Changed
- The combined mod is now called Cozy Home 9-in-1
- The mod id is now `cozyhome`, and all blocks and items have an ID that starts with `cozyhome:`. The old IDs still work in commands and data packs. Only `/gamerule` needs the new ID: `cozyhome:disable_thatch`
- Worlds with the old IDs are converted when you open them. This cannot be undone, so back up your world first
- The `*_glass_door` doors of Extra Doors are now `cozyhome:extra_*_glass_door`, and the `jail_door` of Malisis Doors is now `cozyhome:malisis_jail_door`, because other doors had the same names
- Remove the old file, whose name starts with `cozy-home-8in1-` or `comforts-`, and Red Sandstone Upper before using this version. Worlds, settings and bought abilities are kept
