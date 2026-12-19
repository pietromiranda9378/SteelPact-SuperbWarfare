# SteelPact SuperbWarfare (`v0.3.7-beta-stable`)

[Português (BR)](./README.md) | **[English](./README-en.md)**

**SteelPact SuperbWarfare** is the official vehicle, aviation, and heavy-combat fork for the **SteelPact** Minecraft **Forge 1.20.1** modpack, built on top of SuperbWarfare `0.8.9-1.20`.

> **Highlight:** **this SBW fork has new vehicles embedded natively** (via Jar-in-Jar) — no separate vehicle pack download is required.

---

## What this fork adds compared to upstream SuperbWarfare

| Feature | Upstream SuperbWarfare | SteelPact SuperbWarfare |
| :--- | :---: | :---: |
| **New vehicles embedded natively (Jar-in-Jar)** | No | **Yes** (tanks, IFVs, SPAAs, helicopters, and jets built right into the `.jar`) |
| ***War Thunder*-style *Mouse Aim*** | No | **Yes** (fixed-wing Mouse Aim + dedicated cockpit camera) |
| **Fire Control System (FCS) & CCIP** | Basic | **Yes** (decoupled aim with lead indicator, laser geometric zeroing, and continuous CCIP for bombs) |
| **Belt System UI** | No | **Yes** (color-coded ammo belt selection screen and depletion reload) |
| **3D Cockpit MFDs & Radar** | No | **Yes** (interactive cockpit displays cycled with **`[`** / **`]`**, radar range on **`;`**) |
| **Historical Reticles (73 families) & CRT Frame** | Generic | **Yes** (nation/era colors, halo-free black reticles, and reticle-tracking CRT bezel) |
| **Grainy Green NVG vs Real Thermal (`K`)** | Generic thermal only | **Yes** (P43 green grainy NVG on all vehicles; real thermal only on thermal-equipped vehicles) |
| **Crew Overpressure & Blackout** | No | **Yes** (heavy/sustained HE injures, knocks out with blackout + muffled audio, or kills crews) |
| **Direct Weapon Selection (`1`–`9`)** | Scroll/cycle | **Yes** (fixed slot numbers `1`–`9` in the HUD without scrambling) |
| **Pylons, Weapon Pods, ECM & Countermeasures** | Basic | **Yes** (air loadout screen, Flares/Chaff modes *Single/Salvo/Auto/Mixed*, RWR/MAW) |
| **Far Terrain (`Voxy` / `Distant Horizons`)** | No | **Yes** (vehicles, players, and bots rendered beyond vanilla distance + long-range ballistics) |
| **Faction-Aware IFF (`SteelPact-Mod`)** | Vanilla team only | **Yes** (radar, RWR, and overlays recognize factions, alliances, NAPs, and bots) |
| **Spatial Audio & Custom Shaders** | Basic | **Yes** (dynamic distant vehicle audio, continuous gun loops, blast/afterburner shaders) |

Additional improvements include directional MBT armor (`M1A2`, `T-90A`, `ZTZ-99A`), heavy-armor classification for `Bradley`/`Puma`/`Tunguska`/`Gepard`/`BMPT`/`2S19`, hidden fictional/meme and duplicate vehicles, tuned `M163 VADS` (`800`-round continuous burst), aircraft wreck breakup & deck collisions, and disabled default 8 GB RAM startup warning.

---

## Installation

1. **Minecraft `1.20.1`** with **Forge `47.2.0+`**.
2. Install **Curios API `5.4.2+`**, **GeckoLib `4.4.6+`**, **Kotlin for Forge**, **Komodo `1.2.3+`**, and **Flywheel `1.0.5+`**.
3. Place the latest `.jar` from [Releases](https://github.com/pietromiranda9378/SteelPact-SuperbWarfare/releases) into `mods/` — **the extra vehicles are already embedded natively**.
4. *(Recommended)* Pair with **SteelPact GunsPack & Tweaks** and **SteelPact-Mod**.

## License

- Code licensed under **GPL-3.0**. Models, textures, and assets belong to their respective authors.
- [Upstream SuperbWarfare](https://github.com/Mercurows/SuperbWarfare)
