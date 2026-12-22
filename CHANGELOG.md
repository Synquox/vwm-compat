# Changelog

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