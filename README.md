# SteelPact-SuperbWarfare — SPVP (SteelPactVehiclesPack)

**[Português](./README.md)** | [English](./README-en.md)

## Introdução

Edição **SPVP (SteelPactVehiclesPack)** baseada no mod militar **SuperbWarfare** para Minecraft Forge 1.20.1, com código-fonte aberto, melhorias de compatibilidade e suporte completo ao pacote de veículos e armamentos do SteelPact.

## Guia de Instalação

1. Certifique-se de estar usando o **Minecraft 1.20.1**;
2. Instale o **Minecraft Forge 47.2.0** ou superior;
3. Instale o mod **Curios API 5.4.2-1.20.1** ou superior;
4. Instale o mod **GeckoLib 4.4.6-1.20.1** ou superior;
5. Coloque o arquivo `.jar` do mod (e o núcleo do **SPVP** correspondente) na pasta `mods`.

## Integrações e Melhorias do SPVP

- **Cloth Config (opcional):** instale a versão **11.1.106-1.20.1** ou superior para ajustar configurações dentro do jogo;
- **Compatibilidade com Radium / Lithium:** desativação automática dos mixins conflitantes de rastreamento de entidades quando Radium ou Lithium estão presentes;
- **Aviso de memória RAM:** o alerta inicial de 8 GB mínimos de RAM vem desativado por padrão (`hide_low_memory_warning=true`).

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
