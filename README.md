# SteelPact SuperbWarfare (`v0.3.7-beta-stable`)

**[Português (BR)](./README.md)** | [English](./README-en.md)

**SteelPact SuperbWarfare** é a fork oficial de veículos, aviação e combate pesado do modpack **SteelPact** (Minecraft **Forge 1.20.1**), construída sobre o SuperbWarfare `0.8.9-1.20`.

> **Destaque principal:** **esta fork do SBW tem novos veículos embutidos nativamente** (via Jar-in-Jar) — você não precisa baixar nenhum pacote de veículos separado.

---

## O que esta fork tem que o SuperbWarfare original não tem?

| Recurso | SuperbWarfare Original | SteelPact SuperbWarfare |
| :--- | :---: | :---: |
| **Novos veículos embutidos nativamente (Jar-in-Jar)** | Não | **Sim** (blindados, IFVs, SPAAs, helicópteros e caças adicionais prontos no `.jar`) |
| **Mira estilo *War Thunder* (*Mouse Aim*)** | Não | **Sim** (asa fixa com *Mouse Aim* e câmera de cockpit dedicada) |
| **Controle de Tiro (FCS) & CCIP** | Básico | **Sim** (mira desacoplada com indicador de *lead*, zero geométrico a laser e CCIP contínuo para bombas) |
| **Belt System com UI própria** | Não | **Sim** (seleção visual de fitas/munições coloridas e recarga por depleção) |
| **Cockpit MFDs 3D & Radar** | Não | **Sim** (telas interativas no cockpit com páginas trocáveis em **`[`** / **`]`** e escala em **`;`**) |
| **Miras históricas (73 famílias) & Moldura CRT** | Retículo genérico | **Sim** (cores por nação/época, sem halo branco em miras pretas e moldura CRT dinâmica seguindo o retículo) |
| **NVG verde granulado vs Termal real (`K`)** | Só térmico genérico | **Sim** (NVG fósforo verde P43 em todos os veículos; termal apenas onde existe na vida real) |
| **Overpressure & Desmaio de tripulação** | Não | **Sim** (HE em sequência ou grosso calibre fere, desmaia com tela preta + som abafado ou mata a tripulação) |
| **Troca direta de armas (`1`–`9`)** | Scroll/ciclo | **Sim** (números fixos no HUD para cada arma, sem embaralhar) |
| **Pilões, Casulos (Pods), ECM & Contramedidas** | Básico | **Sim** (gerenciamento de loadout aéreo, Flares/Chaff com modos *Single/Salvo/Auto/Mixed* e RWR/MAW) |
| **Terreno Distante (`Voxy` / `Distant Horizons`)** | Não | **Sim** (veículos, jogadores e bots visíveis além da render distance vanilla + balística de longo alcance) |
| **IFF integrado às facções (`SteelPact-Mod`)** | Só time vanilla | **Sim** (radar, RWR e marcadores reconhecem facções, alianças, PNA e bots) |
| **Áudio espacial & Shaders dedicados** | Básico | **Sim** (áudio distante dinâmico, loops contínuos, iluminação de explosões/pós-combustão) |

### Outros diferenciais desta edição
- **Blindagem direcional & limpeza de arsenal:** MBTs nativos (`M1A2`, `T-90A`, `ZTZ-99A`) usam blindagem frontal/lateral/traseira; IFVs e antiaéreas pesadas (`Bradley`, `Puma`, `Tunguska`, `Gepard`, `BMPT`, `2S19`) recebem classificação de blindagem pesada; veículos fictícios/meme e duplicatas foram ocultados.
- **Armamento de infantaria focado no TaCZ:** As armas de mão nativas do SBW foram ocultadas (mantendo apenas os lançadores **Javelin** e **Igla 9K38** com HUD limpo em texto e áudio 3D exclusivo por estágio).
- **M163 VADS:** Carregador de **800 tiros** com rajada contínua e sem superaquecimento/cooldown.
- **Estabilidade:** Física de destroços e desmembramento de aeronaves, colisões em convés e aviso de 8 GB de RAM desativado por padrão.

---

## Instalação

1. **Minecraft `1.20.1`** com **Forge `47.2.0+`**.
2. Instale **Curios API `5.4.2+`**, **GeckoLib `4.4.6+`**, **Kotlin for Forge**, **Komodo `1.2.3+`** e **Flywheel `1.0.5+`**.
3. Coloque o `.jar` da última release (`v0.3.7-beta-stable`) na pasta `mods/` — **os veículos adicionais já vêm embutidos nativamente**.
4. *(Recomendado)* Use junto com **SteelPact GunsPack & Tweaks** (que inclui o mesh loader de veículos e `SBW Optimized`) e **SteelPact-Mod** para a experiência completa.

## Licença & Links

- Código sob licença **GPL-3.0**. Modelos, texturas e demais recursos pertencem aos respectivos autores originais.
- [Releases (GitHub)](https://github.com/pietromiranda9378/SteelPact-SuperbWarfare/releases)
- [SuperbWarfare Original](https://github.com/Mercurows/SuperbWarfare)
