# Changelog

## 0.1.0

First release.

### Vampirism and Just Another Witchery Remake

- Vampirism is the only source of player vampirism. JAWR's own vampire levels, blood bar, sunburn and blood healing are disabled for those players.
- Vampires and werewolves are exclusive by default. Vampires can still use witchcraft. Both rules have config toggles.
- Blood from JAWR items and events goes into Vampirism's blood stats, including Bottle of Blood, wine glasses and the Blood Crucible.
- Poppets no longer redirect or cancel vampire DBNO, staking, blood loss or leaving a faction.
- Bat Form blocks brooms, keeps Light Infusion flight when you leave it, and ends when you enter a Witchery dimension.
- Vampirism hunters attack hostile werewolves and leave peaceful witches alone. Holy water and stakes deal extra damage to JAWR vampire mobs.
- The mod fills a few data gaps: the silver ingot tag, merged garlic tags, JAWR weapons on the vampire slayer enchantment tag, and Vampirism plants and logs for JAWR NaturePower.
- If both mods use the `V` key, JAWR's ability wheel does not take it from pure Vampirism vampires, and the player gets a one-time chat hint.

### MCA villagers

- MCA villagers keep their identity. Vampirism and werewolf state is stored on the villager instead of replacing it, so names, families, genetics, hearts and chat keep working.
- Feeding and curing happen in place. Garlic injection or weakness plus a golden apple cures a vampire villager.
- Vampire villagers can marry and have children, with a configurable inheritance chance.
- Vampire villagers seek shade and burn in direct sunlight. Werewolf villagers transform at full moon.
- Fangs and eyes are drawn as an overlay on the normal MCA model.
- Tombstones and revival items keep the supernatural state across death.
- Guards follow faction totems, leave owned familiars and neutral coven witches alone, and can fight hostile vampires or werewolves.
- JAWR curses can be applied to and removed from MCA villagers. Brews change MCA mood and hearts.

### Configuration

- Config is written to `config/vwm_compat-common.toml` with the sections `core`, `vampirism_jawr`, `vampirism_mca`, `jawr_mca` and `three_way`.
- Every integration has its own toggle.
