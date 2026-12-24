The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

This is a copy of the changelog for the most recent version. For the full version history, see [CHANGELOG.md](CHANGELOG.md).

## [18.1.0+26.4.1] - 2026.12.24
Unofficial port, not released or supported by Illusive Soulworks.
### Added
- Added Forge support
### Changed
- Updated to Minecraft 26.4 / 26.4.1
- SpectreLib is now built from the ported source in `spectrelib/` and bundled in the jar
- Fabric: sleep data is now stored with the Fabric API attachments instead of Cardinal Components, saved sleep data from
  older Fabric versions is not carried over
- Recipes, loot tables, tags and models are now maintained by hand, the data generators were removed
### Removed
- Fabric: Mod Menu integration for the SpectreLib config screens
### Fixed
- Fixed the optional shapeless Rope and Nail recipe and its advancement using different load conditions, which stopped
  worlds from loading on this Minecraft version
