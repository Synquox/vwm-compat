# Changelog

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