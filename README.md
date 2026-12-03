# Austral

**Cada juego de Switch, en su mejor versión posible en tu Android.**

Austral es un emulador de Nintendo Switch para Android basado en [Eden](https://eden-emu.dev) (que a su vez continúa el trabajo de Yuzu) y con mejoras traídas de [Lemon](https://github.com/Ghael-V/Lemon-Project). Su objetivo: que cada juego corra con la mejor configuración para tu equipo sin que tengas que tocar nada.

> Estado: **Fase 0 (cimientos)**. Todavía es el código de Eden con otro nombre; las mejoras propias empiezan en la Fase 1.

## Descargar

Las versiones se publican automáticamente en [Releases](../../releases). Solo arm64, Android 11 o superior.

## Reglas del proyecto

- **Código abierto GPL-3.0**, con crédito a Yuzu, Eden y Lemon (ver [austral/CREDITS.md](austral/CREDITS.md)).
- **Nada de Nintendo dentro:** Austral no incluye llaves, firmware ni juegos. Debes usar los de tu propia consola.
- **Sin piratería:** no se aceptan enlaces ni guías para conseguir juegos o llaves.
- Austral no está afiliado ni respaldado por Nintendo.

## Cómo se construye

| Qué | Dónde |
| --- | --- |
| Código del motor (de Eden) | raíz del repositorio; la versión importada está en `austral/EDEN_COMMIT` |
| Lo propio de Austral | `austral/` |
| Compilación y publicación | `.github/workflows/austral-*.yml` (GitHub Actions) |
| Plan del proyecto | `docs/superpowers/` |

Cada lunes un proceso automático trae los cambios nuevos de Eden en un Pull Request.
