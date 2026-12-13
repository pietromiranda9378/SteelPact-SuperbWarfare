# Laudo Técnico — SPVP (`SteelPact-SuperbWarfare`)

> **Resumo Enciclopédico**  
> **SteelPact-SuperbWarfare (SPVP)** é uma reconstrução e manutenção em código-fonte aberto para **Minecraft Forge 1.20.1** do núcleo estendido do mod *SuperbWarfare* (`0.8.9`), desenvolvida especificamente para o servidor **Steel Pact** e projetada para operar com compatibilidade binária (ABI) de 100% junto ao pacote de veículos e módulos externos (`BVP-COREv1.0eval-hf5.jar`), além de incorporar patches dedicados de estabilidade, compatibilidade com mods de performance e ajustes de HUD para o modpack do servidor.

| Ficha Técnica | Valor |
| :--- | :--- |
| **Repositório** | `pietromiranda9378/SteelPact-SuperbWarfare` (branch `main`) |
| **Versão / Release** | `v0.8.9-spvp.1` (`SteelPact-SuperbWarfare-0.8.9-spvp.1-mc1.20.1.jar`) |
| **Plataforma** | Minecraft 1.20.1 / Forge `47.4.x` / Java 17 / Kotlin + Mixin |
| **Contrato ABI** | 387 classes, 1.070 métodos e 295 campos verificados (`0` ausentes) |
| **Linguagem da Base** | Híbrida: ~823 arquivos `.kt` originais + classes estendidas reconstruídas em `.java` |

---

## 1. O que é o Projeto e Contexto Técnico

O modpack do servidor **Steel Pact** utiliza uma variante modificada do *SuperbWarfare 0.8.9-1.20* como dependência de motor para veículos, aviônica, balística de longo alcance e sistemas de armamento usados pelo `BVP-COREv1.0eval-hf5.jar`. Como o binário distribuído originalmente não possuía código-fonte público nem suporte nativo às necessidades do servidor (como compatibilidade com Radium/Lithium, remoção do aviso de 8 GB de RAM e ajustes de HUD), o objetivo do projeto foi **reconstruir um repositório compilável, auditável e 100% compatível na ABI**, preservando o máximo possível do código Kotlin original.

### Principais Subsistemas Presentes no SPVP
- **Aviônica e Controle de Voo:** mira assistida estilo *War Thunder* (`FixedWingMouseAimInput`, `AircraftHud`), HUD de helicóptero (`HelicopterWtHud`, `HelicopterWtCamera`), displays de cabine/instrumentos (`FlightDisplayState`, `FlightDisplays`) e contramedidas (`AircraftCountermeasures`, `IncomingMissileOverlay`).
- **Sistemas de Armas e Balística:** sistema de cintos de munição (*belt system*), cálculo de CCIP/impacto em terreno distante (`FarTerrain`, `RoundManager`, `ServerImpactLookahead`, `ProjectileProfileTable`) e integração com projéteis do *TACZ* (`EntityKineticBulletMixin`) e *Gunfire Overhaul*.
- **Infraestrutura e Rede:** serialização binária via `kotlinx.serialization` e protocolo de pacotes próprio (`NetworkRegistry`, `ServerPacketPayload`).

---

## 2. Arquitetura Escolhida e Comparação com Alternativas

Durante o projeto, avaliou-se como estruturar o código-fonte. A tabela abaixo resume por que a **arquitetura híbrida** foi escolhida em vez das alternativas:

| Abordagem | Como funciona | Por que foi escolhida / descartada |
| :--- | :--- | :--- |
| **1. Híbrida (Escolhida)** | Mantém os **~823 arquivos `.kt` originais** do *SuperbWarfare 0.8.9-1.20* intactos e reconstrói apenas os ~387 arquivos novos/alterados com validação estrita de ABI. | **Melhor equilíbrio:** preserva 100% da legibilidade e estabilidade do código Kotlin original (armas, blocos, containers, menus, configs) sem artefatos de decompilação, reduzindo a superfície de bugs apenas às classes estendidas. |
| **2. Decompilação Java integral** | Decompilar o `.jar` inteiro para `.java` com Vineflower e renomear símbolos para Mojmap. | **Descartada:** o *SuperbWarfare* é majoritariamente escrito em **Kotlin**. Decompilar Kotlin para Java perde `@Metadata` e gera dezenas de bugs estruturais (variáveis `var10000` reaproveitadas, casts inválidos, unboxing de anuláveis). Fazer isso no mod inteiro multiplicaria os erros por ~3x. |
| **3. Decompilação Kotlin direta** | Usar ferramentas experimentais como `Earthcomputer/kotlin-decompiler` para gerar `.kt`. | **Descartada:** útil apenas como consulta pontual; em funções `inline`, lambdas aninhadas, delegates e `$default` masks, o `.kt` gerado não compila sem reescrita manual extensa. |
| **4. Patches binários em `.jar` fechado** | Manter o `.jar` fechado e injetar apenas mixins externos. | **Descartada:** inviabiliza manutenção aberta no GitHub, auditoria de segurança e evolução de recursos próprios do servidor Steel Pact. |

---

## 3. Histórico de Engenharia: Problemas Encontrados e Soluções na Raiz

Após atingir **0 erros de compilação** e **0 divergências na verificação de ABI** (`VerifyContractFromTxt`: 387 classes, 1.070 métodos, 295 campos), os testes em runtime no modpack `steelpact 1.20.1` revelaram padrões recorrentes causados pela interação entre código decompilado (Kotlin -> Java via Vineflower), remapping SRG e mods externos. Cada classe de erro foi tratada com **varredura global no repositório**:

### 3.1. Inicialização e Carregamento do Jogo
1. **Mixin em SRG (`EntityKineticBulletMixin`):** `tick()V` duplicado com `remap = false` impedia a injeção no *TACZ* em produção -> corrigido para `{"m_8119_()V", "tick()V"}` (e auditados todos os mixins do diretório).
2. **Ordem de inicialização estática:** `DeferredRegister` e listas em `ModPerks`, `ModMobEffects`, `ModParticleTypes` e `VehicleHudLayout` eram inicializados em bloco `static {}` após campos que os referenciavam -> movidos para inicialização inline antes dos dependentes.
3. **`@EventBusSubscriber` em classes Java sem `@Metadata` Kotlin:** o `AutoKotlinEventBusSubscriber` do *KotlinForForge* ignora classes sem anotação `@Metadata`. Solução definitiva: adição de forwarders `public static` (`__sub_*`) em **130 classes** (315 métodos) e geração do registro central `JavaEventSubscriberRegistry.java` cobrindo todas as **134 classes** (`MOD=18`, `FORGE=116`, respeitando `Dist.CLIENT`).

### 3.2. Carregamento de Mundo, Datapacks e Inventário
4. **Reflection em singletons Java (`StringToObject` / `NetworkRegistry`):** `KClass.getObjectInstance()` retorna `null` em classes Java decompiladas -> adicionado fallback para o campo estático `INSTANCE` e tornados `public` os construtores dos builders de munição/projétil/modo de tiro.
5. **Parâmetro não-nulo Kotlin recebendo `null`:** `new StringValue(this.gunDataTag, "Override", null)` em `GunData` causava NPE ao abrir o inventário (`ModTabs.GUN_TAB`) -> corrigido para `""` após varredura de todas as chamadas `new *Value(..., null)`.
6. **Compatibilidade com `Gunfire Overhaul`:** `AmmoConsumer.type` estava `private`, causando `IllegalAccessError` no mixin `GunItemMixin` ao disparar armas -> alterado para `public`.
7. **Desserialização de pacote (`ProjectileImpactPointMessage`):** construtor sintético de `kotlinx.serialization` atribuía `Object var9 = null` antes de chamar `((Boolean)var9).booleanValue()` -> corrigido para usar o parâmetro `var10` após varredura de todos os `$serializer`.

### 3.3. Padrões de Decompilação do Vineflower (Varreduras Globais)
8. **Casts `(java.util.List<T>)` em `Set`/`Collection`:** substituídas **80 ocorrências** em **59 arquivos** por `(java.lang.Iterable<T>)` (incluindo `PhysicalBoundsIndex`).
9. **Reúso de `var10000` com tipo incompatível:** corrigidos casts inválidos em `PhysicalBoundsIndex`, `WarDiagnostics` e `AircraftArmamentManager`.
10. **Casts `(Entry)` em `.getValue()` / `.getKey()`:** corrigidos em `AircraftArmamentRegistry` (destravando 50+ armamentos de aeronaves) e `AircraftWheelSupportService` (destravando o spawn do MiG-21).
11. **Casts inválidos em blocos `getOrPut` (`value$iv`):** corrigidos **6 arquivos** (`VehicleFireLoopAudio`, `BasicProjectileRenderer`, `AircraftLoadoutScreen`, `VehicleAimPresentationController`, `RoundManager` e `ProjectileProfileTable`).
12. **Casts `(ResourceLocation)` em `VehicleConfig.COLLISION_ENTITY_WHITELIST`:** corrigidos todos os **4 pontos** em `VehicleMotionUtils` e `SteelCoilEntity`.
13. **Casts `(Iterator)` em `.next()`:** corrigidos todos os **8 pontos** em `VehicleEntity.sendHitFeedback`, `ProjectileTargetIndex`, `RoundManager`, `ProjectileEntity` e `RoundParityScenario`.
14. **Unboxing inseguro de `Double?` (`((Number)varN).doubleValue()`):** corrigidos **5 pontos** em `FlightDisplayState` (`rotorRpm`, `torque`, `fuel`) e `VehicleCrosshairOverlay` (`zeroRange`, `zeroElevation`).

---

## 4. Customizações Específicas do Servidor Steel Pact

1. **Compatibilidade Radium / Lithium:** preservada via `MixinPlugin.java` + `EntityTrackingIndex.kt`.
2. **Política de Aviso de Memória (8 GB RAM):** aviso de inicialização desativado por padrão via `RamWarningPolicy.java`.
3. **Ajuste de HUD de Contramedidas (`FLARES` / `CHAFF` / `CM`):** movido do canto superior direito para o canto superior esquerdo em `IncomingMissileOverlay.java` para evitar sobreposição com o minimapa do *JourneyMap* no modpack.
4. **Identidade e Distribuição:** documentação (`README.md`) e release (`v0.8.9-spvp.1`) em português, exclusivas para o servidor **Steel Pact**.
