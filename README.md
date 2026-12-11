# Death Queue

Mod de servidor para **Minecraft 1.20.1 / Forge 47.4.10**. Pone en cola los audios de eliminación para que, cuando mueren varios jugadores a la vez, cada secuencia suene completa una tras otra y no se mezclen.

Los jugadores **no necesitan** tener el mod instalado. Los sonidos salen del resource pack (`sounds.json`).

## Comandos (requieren permiso 2 o consola)

| Comando | Qué hace |
|---|---|
| `/deathqueue add eliminado <numero>` | Encola la secuencia: `audio.jugador` → `audio.<numero>` → `audio.eliminado` → `sfx.eliminar` |
| `/deathqueue add pasa` | Encola el audio de "jugador pasa" |
| `/deathqueue status` | Muestra si algo suena y cuántas secuencias esperan |
| `/deathqueue clear` | Vacía la cola |

## Uso en ConditionalEvents

En el evento `CorpsePlayer`, quita los `playsound` de `audio.jugador`, del número, de `audio.eliminado` y de `sfx.eliminar` (junto con sus `wait`) y agrega:

```yaml
- 'console_command: deathqueue add eliminado %player_level%'
```

`playsound_resource_pack: minecraft:sfx.death;0.6;1` se queda como está.

Para "jugador pasa":

```yaml
- 'console_command: deathqueue add pasa'
```

## Config

`config/deathqueue-common.toml` (se crea al primer arranque). Todos los tiempos están en ticks (20 = 1 s):

- IDs de los sonidos, volumen y pitch.
- Cuándo suena cada audio dentro de la secuencia de eliminación y cuánto dura el turno.
- Duración del turno de "pasa".
- Pausa entre secuencias y tamaño máximo de la cola.
- Modo corto opcional (`[short] enabled`): si ya hay algo sonando o en espera, la nueva eliminación solo reproduce número + eliminado.

## Compilar

Con GitHub Actions: sube el repo y el workflow `build` genera el `.jar` como artefacto.

En local: copia `gradlew`, `gradlew.bat` y la carpeta `gradle/` de tu MDK de Forge 1.20.1 y ejecuta `./gradlew build`. El jar queda en `build/libs/`.
