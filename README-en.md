# SteelPact SuperbWarfare (`v0.3.6-beta-stable`)

[Português (BR)](./README.md) | **[English](./README-en.md)**

**SteelPact SuperbWarfare** is the official vehicle and heavy-combat edition for the **SteelPact** Minecraft **Forge 1.20.1** modpack. It turns tanks, IFVs, SPAAs, helicopters, and jets into a cohesive tactical warfare experience with authentic era-accurate sights, realistic night vision vs thermal optics, crew overpressure, faction-aware IFF/radar, and long-range LOD combat.

---

## Key Features for Players

- **Realistic Armor & Cleanup:** Directional armor on MBTs (`M1A2`, `T-90A`, `ZTZ-99A`), heavy-armor classification for `Bradley`, `Puma`, `Tunguska`, `Gepard`, `BMPT`, and `2S19`, fictional/meme & duplicate vehicles hidden from creative tabs/recipes, and **M163 VADS** tuned to an **800-round** continuous burst with zero overheat cooldown.
- **Crew Overpressure & Blackout:** Sustained or heavy HE impacts can injure, knock out (blackout + muffled audio + input lock), or kill vehicle crews even without full armor penetration.
- **Nation/Era Reticles (73 families) & CRT Vignette:** Outline-free modern Russian red (`#E05D5B`), Cold War amber (`#FFAF5B`), British CRT green, black halo-free `LAV-25`, fixed center cross on `LAV-3`, and reticle-tracking `tv_frame` CRT bezel on digital-screen gunners.
- **Universal Green Grainy NVG & Real Thermal (`K`):** Every vehicle has a dedicated grainy green phosphor (`P43`) NVG shader on **`K`**. Cold War vehicles without real thermal use NVG only; modern thermal-equipped vehicles cycle **`Off → NVG → Thermal → Off`**.
- **Direct Weapon Selection (`1`–`9`) & Belt UI:** Fixed slot numbers `1`–`9` in the HUD (no more yellow secondary scroll cycling) and a redesigned color-coded ammo belt screen.
- **2 km MANPADS (`Igla 9K38`):** 2,000 m lock range (works against far LOD vehicles), clean centered text HUD (`SEEKING` / `LOCKING` / `LOCKED`), and mutually exclusive 3D positional audio stages.
- **Fighter Radar/MFDs & Faction IFF:** Cockpit MFDs controlled with **`[`** / **`]`** (radar range on **`;`**) and automatic friend/neutral/hostile classification integrated with **SteelPact-Mod** factions, alliances, and bots.
- **Long-Range LOD Combat (`Voxy` / `Distant Horizons`):** Far vehicles, players, and bots rendered beyond vanilla view distance with dead-reckoning smoothing and `>= 2,000m` culling.

---

## Installation

1. **Minecraft `1.20.1`** with **Forge `47.2.0+`**.
2. Install **Curios API `5.4.2+`**, **GeckoLib `4.4.6+`**, and **Kotlin for Forge**.
3. Drop the latest `.jar` from [Releases](https://github.com/pietromiranda9378/SteelPact-SuperbWarfare/releases) into `mods/`.

## License

- Code licensed under **GPL-3.0**. Original assets belong to their respective authors.
- [SuperbWarfare Upstream](https://github.com/Mercurows/SuperbWarfare)
