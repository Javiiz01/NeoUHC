# NeoUHC

NeoUHC organiza una partida UHC completa en tu servidor: los jugadores forman equipos, se reparten por el
mapa y luchan hasta que queda uno, mientras el plugin se encarga de los tiempos, el borde y la scoreboard.

English version: [README.md](README.md)

| | |
|---|---|
| Versión del plugin | 1.1.1 |
| Servidores | Spigot, Paper, Purpur |
| Minecraft | 1.21.x (compilado contra 1.21.11) |
| Java | 21 o superior |
| Idiomas | Inglés, español |

## Instalación

1. Descarga `NeoUHC-1.1.1.jar`.
2. Cópialo en la carpeta `plugins/` de tu servidor.
3. Enciende el servidor. El plugin crea su configuración en `plugins/NeoUHC/config.yml`.
4. Para usarlo en español, pon `language: es` en ese archivo y usa `/uhc reload`.

Para jugar tu primera partida, los jugadores crean equipos con `/team create <nombre>` y luego un
administrador usa `/uhc check` y `/uhc party start`.

## Comandos

### Jugadores

| Comando | Descripción |
|---|---|
| `/uhc help` | Comandos que puedes usar |
| `/uhc version` | Versión del plugin y del servidor |
| `/team create <nombre>` | Crear un equipo (3 a 16 caracteres) |
| `/team invite <jugador>`, `/team accept` | Invitar y entrar |
| `/team leave` | Salir del equipo (el líder usa `disband`) |
| `/team disband` | Disolver el equipo (líder) |
| `/team leader <jugador>` | Pasar el liderazgo (líder) |
| `/team kick`, `rename`, `color` | Administrar tu equipo (líder) |
| `/team list`, `/team info` | Ver los equipos |
| `/tc`, `/tl` | Chat y coordenadas del equipo |
| `/leaderboard kills` (`/lb`) | Ranking de kills |
| `/spectate` (`/spec`) | Ir a los jugadores vivos (espectadores) |

Con la partida en curso los equipos quedan bloqueados.

### Administradores (`uhc.admin`, OP por defecto)

| Comando | Descripción |
|---|---|
| `/uhc party start` | Reparte los equipos y empieza la partida |
| `/uhc party stop` | Detiene la partida |
| `/uhc party reset` | Reinicia partida, tiempos, kills, borde y scoreboard (mantiene los equipos) |
| `/uhc check` | Qué falta antes de empezar |
| `/uhc resume` | Continúa una partida guardada |
| `/uhc teams random [tamaño]` | Mete en equipos al azar a quienes no tienen |
| `/uhc pvp <on\|off>` | Activa o desactiva el PvP |
| `/uhc pvp time <tiempo>` | Cuándo se activa el PvP |
| `/uhc regen <on\|off>` | Activa o desactiva la regeneración natural |
| `/uhc regen time <tiempo>` | Cuándo se desactiva la regeneración natural |
| `/uhc border <start\|speed\|size\|center\|reset>` | Control del borde |
| `/uhc scenario <nombre> [on\|off]` | Escenarios |
| `/uhc tprandom` | Teletransporte aleatorio por equipos |
| `/uhc reset <kills\|teams>` | Borra kills o equipos |
| `/uhc reload` | Recarga la configuración |

Los tiempos se escriben como `30s`, `10m` o `1h`. Un número solo son minutos. En partida cuentan desde que
usas el comando.

## Escenarios

Los escenarios son reglas extra para la partida. `/uhc scenario` muestra cuáles están activos.

| Escenario | Efecto |
|---|---|
| `cutclean` | Los minerales salen fundidos y los animales sueltan la comida cocida |
| `timebomb` | El cofre de la muerte explota a los 30 segundos |

`/uhc scenario cutclean` lo cambia; agrega `on` u `off` para fijarlo. El cambio dura hasta un reload o
reinicio. Para que quede fijo, edita `scenarios` en `config.yml`.

## Funciones

- **Temporizador de regeneración:** se desactiva 10 minutos después de empezar. La scoreboard muestra la
  cuenta atrás y un título avisa a todos. Se configura con `game.regen-disable-minutes` / `seconds` o
  `/uhc regen time`.
- **Caña UHC:** al pegarle a un jugador con el anzuelo, recibe el golpe y sale empujado, como en el combate
  de la 1.8. Funciona con PvP activo, no afecta a compañeros (salvo con fuego amigo) y cuenta para el combat
  log. Se ajusta en `fishing-rod` en `config.yml`. Al recoger no acerca al jugador y la caña dura 1,5 veces
  más.
- **Protección inicial:** 30 segundos sin daño.
- **Rastreador:** cabeza de jugador con brújula. Clic derecho muestra al enemigo más cercano.
- **Anti-camping:** si un equipo no sale de 30 bloques durante 5 minutos (con PvP activo), se revela.
- **Victoria:** los integrantes vivos del equipo ganador reciben fuegos artificiales.
- **Equipos automáticos:** pon `teams.auto-on-start: true`.
- **Guardado:** la partida se guarda cada 5 segundos. Tras un reinicio usa `/uhc resume`. No se recuperan
  las cuentas atrás de TimeBomb ni el combat log.

## Scoreboard

Edita la sección `scoreboard` de `config.yml`: título, refresco, colores, líneas y textos. Los placeholders
están listados en el archivo. `%regen_timer%` muestra la cuenta atrás de regeneración.

## Compilar

`mvn package` con Java 21.

## Historial de versiones

### 1.1.1
- Al recoger el anzuelo ya no se acerca al jugador.
- La caña dura 1,5 veces más.
- Los golpes del anzuelo se registran mejor.
- El anzuelo ahora sale más rápido al lanzarlo (`cast-speed`).

### 1.1.0
- Añadida la caña UHC: el anzuelo ahora golpea y empuja al jugador.

### 1.0.0
- Primera versión.
