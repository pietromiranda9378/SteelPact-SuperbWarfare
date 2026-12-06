# SteelPact-SuperbWarfare — SPVP (SteelPactVehiclesPack)

**[Português](./README.md)** | [English](./README-en.md)

## Introdução

O **SteelPact-SuperbWarfare** é o fork oficial do **SPVP (SteelPactVehiclesPack)** baseado no mod militar **SuperbWarfare** para Minecraft Forge 1.20.1, com foco em combate veicular avançado, aviônica moderna, balística de longa distância e compatibilidade aprimorada.

## Diferenças em relação ao SuperbWarfare padrão

Esta fork adiciona e expande diversos sistemas sobre o SuperbWarfare `0.8.9-1.20`:

- **Mira estilo War Thunder e Controle de Tiro (FCS):**
  - Mira por mouse (*Mouse Aim*) para aeronaves de asa fixa (`FixedWingMouseAimController`) e câmera de cockpit dedicada (`FixedWingCockpitCamera`);
  - Sistema de mira desacoplada com indicador de *lead*, zero geométrico por telêmetro laser e alinhamento independente da torre (`VehicleAimController`, `VehicleAimLead`, `VehicleGeometricZeroDistanceTransport`);
  - **CCIP** (ponto de impacto calculado continuamente) para bombas e armamentos de ataque ao solo (`VehicleCcipPresentation`, `AircraftBombTargeting`).
- **Sistema de Cintos de Munição (*Belt System*):**
  - Configuração e seleção de cintos de munição por veículo diretamente em interface própria (`VehicleBeltScreen`, `ProjectileBelt`), com suporte a projéteis traçantes e recarga por depleção (`DepletionReload`).
- **Armamentos, Pilões e Contramedidas Aéreas:**
  - Tela de loadout para gerenciamento de pilões, casulos (*pods*) de armas e ECM (`AircraftLoadoutScreen`, `AircraftPylonRacks`, `AircraftEcmPods`, `StoresDisplayPainter`);
  - Sistema cinemático de contramedidas (**Flares** e **Chaff**) com modos *Single*, *Salvo*, *Periodic Auto* e *Mixed*, integrado a RWR/MAW (`AircraftCountermeasures`);
  - Lançadores dedicados para mísseis ar-ar/ar-superfície, mísseis de cruzeiro e baterias SAM terrestres (`AircraftMissileLauncher`, `AircraftCruiseLauncher`, `GroundSamLauncher`);
  - Mostradores de cockpit em tempo real (`CockpitGauges`, `CockpitHudPainter`) e retículas configuráveis por veículo (`VehicleReticles`).
- **Terreno Distante (*Far Terrain*) e Balística de Longo Alcance:**
  - Renderização de malhas de terreno à distância (`FarTerrainMeshes`) e simulação/reprodução suavizada de projéteis de longo alcance (`RoundManager`, `FlightRoundReplay`, `FarProjectilePlayback`);
  - Desmembramento e física de destroços de aeronaves (`AircraftWreckBreakup`, `AircraftDebrisMotion`) e colisões em convés (`DeckCollisions`).
- **Áudio Espacial, Efeitos Visuais e Estabilidade:**
  - Áudio dinâmico para veículos distantes, loops de disparo contínuo e compatibilidade de barreira sônica (`DistantVehicleAudio`, `VehicleAudioController`, `VehicleGunAudioService`, `SoundBarrierCompat`);
  - Shaders e iluminação dinâmica para explosões e pós-combustores (`BlastShaders`, `BlastEffects`, `FxLights`);
  - Compatibilidade automática com **Radium / Lithium** (`MixinPlugin`) e aviso inicial de 8 GB mínimos de RAM desativado por padrão (`RamWarningPolicy`).

## Guia de Instalação

1. Certifique-se de estar usando o **Minecraft 1.20.1**;
2. Instale o **Minecraft Forge 47.2.0** ou superior;
3. Instale o mod **Curios API 5.4.2-1.20.1** ou superior;
4. Instale o mod **GeckoLib 4.4.6-1.20.1** ou superior;
5. Coloque o arquivo `.jar` deste mod (junto com o núcleo do **SPVP**) na pasta `mods`.

## Integrações

- **Cloth Config (opcional):** instale a versão **11.1.106-1.20.1** ou superior para ajustar configurações dentro do jogo.

## Compilação a partir do Código-Fonte

Requer **JDK 17**:

```powershell
.\gradlew.bat compileKotlin compileJava jar reobfJar
```

O arquivo `.jar` final será gerado em `build/libs/`.

## Licença

- A parte de **código** deste mod é open-source sob a licença **GPL-3.0**.
- Modelos, texturas e demais recursos pertencem aos respectivos autores originais (SuperbWarfare / SteelPactVehiclesPack).

## Links

- [Repositório SteelPact-SuperbWarfare (GitHub)](https://github.com/pietromiranda9378/SteelPact-SuperbWarfare)
- [SuperbWarfare Original (GitHub)](https://github.com/Mercurows/SuperbWarfare)
- [CurseForge (SuperbWarfare)](https://www.curseforge.com/minecraft/mc-mods/superb-warfare)
- [Modrinth (SuperbWarfare)](https://modrinth.com/mod/superb-warfare)
- [Discord (SuperbWarfare)](https://discord.gg/g7RVnHFDh9)
