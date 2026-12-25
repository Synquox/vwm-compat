# Changelog

## 0.5.0

- Big rework for MCA Reborn, Vampirism and Witchery (JAWR) villagers. They still stay real MCA villagers (names, families, chat, homes etc.).
- Added witch & coven stuff: fortune-teller awakening, inheritance, coven recruitment with golden ritual chalk, optional witch curing, brewing near cauldrons/altars, ally buffs, hexes and minor curses.
- Added hunter MCA villagers (enlist with stake/garlic), vampire hunting/feeding at night, fleeing AI, active sanguinare progression, optional 3-step curing, natural spawn alignment in faction villages, and vampire leveling up to 5.
- Added faction-based commands, dynamic emerald trade prices, bonus faction trades (with higher-tier offers at level 4+), and new overlays for hunter, witch, curing and cursed villagers.
- Moved vampire shade-seeking, nocturnal resting/waking, night hunting, fleeing, guard alerts and witch cauldron/altar brewing into MCA's Brain system.
- Added 3-way faction dialogue and romance lines (EN & DE), pulsing curing/cursed auras, a slim 3D witch hat and vampire collar, and drop-protected gear for hunter guards/archers and fighting witches.
- Added `easy_villagers` detection, an optional pick-up lock while infected with Sanguinare, and proper coven cleanup when a recruited MCA witch is removed or dies.
- All 13 JAWR curses now tick properly on villagers.
- Fixed a bunch of bugs from 0.2.3 (tick throttles, poppet blood loss ID, sun damage & shade search, offer price drift, `MoveState` bypass, unloaded parent inheritance, `ForbiddenMagicHandler` registration, `werewolves` dep range, and more).
- Added regression tests (`BugFixRegressionTest`, `VillagerRelationPolicyTest`) and updated lang/gift files.

## 0.2.3

- Updated compatibility for Just Another Witchery Remake `0.6.6+mc26.1.2`, MCA Reborn `8.2.3+26.1.2`, Witchery: Forbidden Magic `0.6.6+mc26.1.2`, Modonomicon `26.1.2-2.27.1` and Werewolves `26.1.2-2.0.0-beta.1`.
- Rebuilt against the updated mods; mixin targets and APIs verified unchanged (only MCA `GuardEnemiesSensor` gained an additive `hasPlayerInRange` method, no breaking changes).
- Bumped bridge mod version to `0.2.3`.

## 0.2.2

- Updated compatibility for Just Another Witchery Remake `0.6.4+mc26.1.2`, MCA Reborn `8.2.2+26.1.2` and Curios API `15.0.1+26.1.2`.
- Rebuilt against the updated mods; the existing mixin targets and APIs are unchanged, so no source changes were needed.

## 0.2.1

- Updated compatibility for Vampirism `26.1.2-2.0.0-beta.5` and FactionApi `26.1.2-1.0.0-beta.5`, and raised the minimum dependency versions to match.
- Updated the Vampirism Blood Crucible exchange to beta.5's `100 mB` per blood unit (`VReference.FOOD_TO_FLUID_BLOOD`), so two blood units trade for 200 mB instead of the old 150 mB.

## 0.2.0

- Updated compatibility for Just Another Witchery Remake `0.6.3+mc26.1.2`, MCA Reborn `8.2.1+26.1.2`, Kotlin for Forge `6.6.0` and Modonomicon `26.1.2-2.25.0`.
- Updated MCA guard target mixin to hook `GuardEnemiesSensor.getPriority` for MCA 8.2+.
- Updated MCA villager overlay layer to render on MCA 8.2+'s `PlayerModel` / `AvatarRenderState` pipeline.
- Added support for Vampirism vampires (level 10+) charging Blood Crucible temporary abilities (`bat_swarm`, `call_storm`, `crucible_teleport`).
- Fixed the `V` keybind conflict filter so players with learned Witchery abilities can still open `AbilitySelectionScreen`.
- Expanded curse handling for MCA villagers (`fragility`, `walking_nightmare`) and updated entity/weapon/blood-pool tags.
- Fixed invisible transformed werewolves when Werewolves and MCA Reborn run together by skipping MCA's player model only for transformed werewolf players and suppressing the stale one-time MCA warning from Werewolves.

## 0.1.0

First release.