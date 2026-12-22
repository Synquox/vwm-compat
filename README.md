# Vampirism x Witchery x MCA Compat

A NeoForge mod for Minecraft 26.1.2 that makes Vampirism 2.0, Just Another Witchery Remake and MCA Reborn work together, built for the modpack I'm soon releasing. All three mods are optional. The mod starts with any mix of them and only turns on the parts whose mods are installed.

- Mod ID: `vwm_compat`
- License: `JSAL-1.0.0` (JustPixel Source-Available License v1.0.0 — source-available, not open-source; see [LICENSE](LICENSE))

## Versions

Tested with:

- Vampirism `26.1.2-2.0.0-beta.5` and FactionApi `26.1.2-1.0.0-beta.5`
- Just Another Witchery Remake `0.6.4+mc26.1.2`. When it is installed it also needs Kotlin for Forge 6.6.0, Curios 15.0.1+26.1.2, Modonomicon 26.1.2-2.25.0 and Lithostitched 1.8.1.
- MCA Reborn `8.2.2+26.1.2`

## What it changes

### Vampirism and JAWR

Vampirism is the only source of player vampirism. JAWR's own vampire levels, blood bar, sunburn and blood healing are turned off for those players.

Vampires and werewolves stay exclusive by default, so you cannot become both. Vampires can still practise witchcraft. Both rules have config toggles.

Blood from JAWR items and blood events ends up in Vampirism's blood stats, including Bottle of Blood, wine glasses and the Blood Crucible.

Poppets cannot redirect or cancel vampire DBNO, staking, blood loss or leaving a faction.

In Bat Form you cannot mount a broom, the flight from Light Infusion is kept when you leave Bat Form, and Bat Form ends when you enter a Witchery dimension.

Vampirism hunters attack JAWR werewolves but leave peaceful witches alone. JAWR witch hunters do not ambush Vampirism hunters. Holy water and stakes do extra damage to JAWR vampire mobs.

The mod also fills a few data gaps: merged garlic tags, JAWR weapons on the vampire slayer enchantment tag, and Vampirism plants and logs registered with JAWR NaturePower.

If both mods bind the `V` key, JAWR's ability wheel does not take the key from pure Vampirism vampires, and the player gets a one-time chat hint about the collision.

### MCA villagers

MCA villagers keep their identity. Becoming a vampire or werewolf stores the state on the villager instead of replacing it, so names, families, genetics, hearts and chat keep working.

Feeding and curing happen in place. A vampire villager can be cured with a garlic injection or weakness plus a golden apple. Vampire villagers can marry and have children, and you can set the chance that a child inherits vampirism.

Vampire villagers look for shade and burn in direct sunlight. Werewolf villagers transform at full moon. Fangs and eyes are drawn as an overlay on the normal MCA model.

Tombstones and revival items keep the supernatural state across death.

Guards work with faction totems, leave owned familiars and neutral coven witches alone, and can fight hostile vampires or werewolves. JAWR curses can be placed on MCA villagers and removed again. Brews change MCA mood and hearts.

### Werewolves and MCA

MCA and the Werewolves addon both take over player rendering, which can leave transformed werewolves invisible. The bridge keeps MCA's villager-style player model for everyone else and skips it only for players who are currently transformed into a werewolf, so the werewolf form is drawn normally. It also stops Werewolves from showing its outdated one-time MCA warning. If an earlier build or a manual workaround added `"werewolves": "block_player"` to `playerRendererBlacklist` in `config/mca.json`, the bridge removes that global entry again. Turn the whole behavior off with `fixWerewolvesMcaPlayerRenderer` in the `addons` section; while it is off, the bridge leaves MCA's config alone.

## Configuration

The config is written to `config/vwm_compat-common.toml` with the sections `core`, `vampirism_jawr`, `vampirism_mca`, `jawr_mca`, `three_way` and `addons`. Each integration has its own toggle.

## Building

```powershell
# Compile, run the unit tests and build build/libs/vwm_compat-0.2.2.jar
.\gradlew.bat clean test jar

# Run the client with all three mods and the bridge
.\gradlew.bat runClient
```
