# TaCZ Golem Compat (1.21.1 NeoForge)

Port of [TaCZGolemCompat](https://github.com/Minecraft-LightLand/TaCZGolemCompat) (1.20.1 Forge) to Minecraft 1.21.1 NeoForge.

Compat layer between TaCZ (Timeless and Classics Zero) and ModularGolems:
Allows Modular Golems to wield guns from Timeless and Classics Zero.

## Features

- Humanoid golems equipped with TaCZ guns will use them in ranged combat
  (aiming, shooting, reloading, bolting, melee bayonet attacks), driven by a
  custom `TaczSmartGoal` adapted to mob_weapon_api 3.x.
- Friendly-fire prevention mixins on TaCZ:
  - `EntityKineticBulletMixin` — bullets skip entities the golem cannot attack
  - `EntityUtilMixin` — entity path hit-scan skips golem-allied entities
  - `LivingEntityAmmoCheckMixin` — golems ignore ammo checks when hostile

## Compatibility

| TaCZ build | Status |
|---|---|
| Official NeoForge 1.21.1 `1.2.0-hotfix` (and newer) | Supported |
| Unofficial NeoForge 1.21.1 port `1.1.8-hotfix` | Supported |

TaCZ 1.2.0 replaced `System.currentTimeMillis()` with its own monotonic gun clock
(`com.tacz.guns.util.time.GunTime`) for every timestamp stored on
`ShooterDataHolder`. Writing a wall-clock timestamp into the holder — the draw
timestamp this mod forces so golems do not have to play the draw animation — makes
TaCZ believe the golem is still drawing its gun, so it never fires or reloads.
`GunClock` resolves that clock at runtime and falls back to the wall clock on builds
that do not have it, so both TaCZ lines keep working.

## Dependencies (required)

| Mod | Version |
|---|---|
| NeoForge | 21.1.249 |
| Minecraft | 1.21.1 |
| L2Library | 3.0.0+ |
| Modular Golems | 3.1.0+ |
| TaCZ (Timeless and Classics Zero) | 1.2.0-hotfix (official) or 1.1.8-hotfix (unofficial port) |
| mob_weapon_api | 3.0.0+ (bundled with Modular Golems via JarJar) |

## Building

Local dependency jars used for compilation live in `./libs`:

- `tacz-neoforge-1.21.1-1.2.0-hotfix.jar` (official TaCZ NeoForge 1.21.1 build)
- `modulargolems-3.1.40.jar` (built from ModularGolems-1.21 sources)
- `l2library-3.0.4-slim.jar`, `l2core-3.0.8+8.jar`, `l2serial-3.1.1.jar`
- `mob_weapon_api-3.0.20.jar`
- `mixinextras-neoforge-0.5.3.jar` (extracted from the NeoForge universal jar)

```shell
gradlew build
```

The output jar is `build/libs/taczgolemcompat-1.0.2.jar`.

## Changelog

### 1.0.2

- Ported the upstream fix for golems failing to replenish ammo on weapons with long
  reload times: when ModularGolems reassesses weapon goals while a reload is in
  progress, the goal now resumes in its reloading state instead of calling
  `draw()`, which reset TaCZ's reload timestamp and state and discarded the reload
  before ammo could be fed into the magazine.

### 1.0.1

- Fixed golems never firing or reloading on the official TaCZ 1.21.1 release
  (`1.2.0-hotfix`): gun timestamps are now taken from TaCZ's `GunTime` clock
  instead of the wall clock, with an automatic fallback for TaCZ builds that
  still use `System.currentTimeMillis()`.
