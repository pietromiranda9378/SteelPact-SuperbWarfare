# SteelPact SuperbWarfare (`v0.3.6-beta-stable`)

**[Português (BR)](./README.md)** | [English](./README-en.md)

O **SteelPact SuperbWarfare** é a edição oficial de veículos e combate pesado do modpack **SteelPact** (Minecraft **Forge 1.20.1**). Ele transforma blindados, helicópteros, caças e antiaéreas em uma experiência militar tática — com miras históricas, visão noturna/térmica realista, pressão interna (overpressure), radar/IFF integrado às facções e combate além da render distance.

---

## O que muda para você como jogador?

### 🛡️ Blindados, Combate Pesado & Overpressure
- **Blindagem realista:** MBTs nativos (`M1A2`, `T-90A`, `ZTZ-99A`) usam blindagem direcional (frontal, lateral e traseira). IFVs e antiaéreas pesadas (`Bradley`, `Puma`, `Tunguska`, `Gepard`, `BMPT`, `2S19`) não tomam dano de fuzis como se fossem carros leves.
- **Overpressure e desmaio de tripulação:** Tiros explosivos (HE) em sequência ou de grosso calibre podem ferir, desmaiar (tela preta + som abafado + perda temporária de controle) ou matar a tripulação mesmo sem furar a blindagem.
- **Foco em veículos realistas:** Veículos futuristas/meme e duplicatas foram ocultados da aba criativa e das receitas (mantendo o arsenal histórico e moderno coerente).
- **M163 VADS ajustado:** Carregador de **800 tiros** com rajada contínua e sem superaquecimento/cooldown.

### 🎯 Miras Históricas, Ópticas (NVG / Termal) & HUD
- **Miras autênticas por nação e época (73 famílias):**
  - Russos modernos (`BMP-2M`, `T-90A`, `BTR-82A`, `Tunguska`): retículo vermelho **`#E05D5B`** sem contorno.
  - Soviéticos Guerra Fria (`BMP-1`, `BMP-2`, `BRDM-2`, `BTR-60/70`): retículo âmbar **`#FFAF5B`** sem contorno.
  - Ocidentais/britânicos/chineses modernos com suas cores características (verde CRT, preto puro sem halo branco no `LAV-25`, cruz fixa no `LAV-3`).
- **Moldura CRT dinâmica:** Artilheiros de veículos com câmera/tela digital veem a moldura CRT (`tv_frame`) acompanhando o movimento do retículo em tempo real.
- **Visão Noturna (NVG) & Termal na tecla `K`:**
  - **Todos os veículos** possuem **NVG verde granulado** (fósforo P43, scanlines e vinheta).
  - Veículos da Guerra Fria sem termal real (ex.: `BMP-2`, `T-80B`, `T-72A/B`, `BTR-60/80A`) usam apenas NVG.
  - Veículos modernos com termal real (ex.: `BMP-2M`, `T-90A`, `M1A2`, `Bradley`) ciclam **`Desligado → NVG verde → Termal → Desligado`**.
- **Troca direta de armas (`1`–`9`):** Dentro de veículos, troque direto entre canhão, coaxial, ATGM e secundárias pelas teclas **`1` a `9`** — cada slot mantém seu número fixo no HUD sem embaralhar.
- **Belt System visual:** Interface reformulada com pílulas coloridas por tipo de munição.

### 🚀 Aviação, Mísseis & Guerra a Longa Distância
- **MANPADS `Igla 9K38` (alcance de 2 km):** Lock-on em até `2.000 metros` (inclusive em veículos no LOD distante), HUD limpo em texto (`SEEKING` / `LOCKING` / `LOCKED`) abaixo da mira e áudio 3D posicional exclusivo por estágio (sem sons sobrepostos).
- **MFD / Radar em caças (1ª pessoa):** Alterne páginas dos painéis do cockpit com **`[`** e **`]`**, e mude a escala do radar com **`;`**.
- **IFF integrado às facções (`SteelPact-Mod`):** Radar, RWR e marcadores de equipe reconhecem automaticamente facções, alianças e pactos de não agressão (incluindo bots).
- **Jogadores e veículos no LOD (`Voxy` / `Distant Horizons`):** Visualize veículos, jogadores e bots muito além da render distance vanilla, com movimento suavizado e culling automático acima de `2.000m`.
- **Contramedidas & Física Aérea:** Flares, Chaff, CCIP para bombas, mira estilo *War Thunder* para asa fixa e destruição/destroços de aeronaves.

---

## Instalação

1. **Minecraft `1.20.1`** com **Forge `47.2.0+`**.
2. Instale **Curios API `5.4.2+`**, **GeckoLib `4.4.6+`** e **Kotlin for Forge**.
3. Coloque o `.jar` da última release (`v0.3.6-beta-stable`) na pasta `mods/`.
4. *(Recomendado)* Use junto com **SteelPact GunsPack & Tweaks** e **SteelPact-Mod** para a experiência completa.

## Licença & Links

- Código sob licença **GPL-3.0**. Recursos originais pertencem aos respectivos autores.
- [Releases (GitHub)](https://github.com/pietromiranda9378/SteelPact-SuperbWarfare/releases)
- [SuperbWarfare Original](https://github.com/Mercurows/SuperbWarfare)
