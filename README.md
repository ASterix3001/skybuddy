# SkyBuddy

A client-side Fabric companion mod for Minecraft Java 26.2.

## Implemented in 0.2.0

- `/skybuddy` opens a radial-style quick-access menu.
- `/skybuddy settings` opens companion settings.
- `/skybuddy on`, `/skybuddy off`, and `/skybuddy toggle` control the companion.
- A local-only 3D companion entity follows beside the player. It is never spawned on the server and sends no entity packets.
- Three companion appearances: Cloud (Allay), Star (Vex), and Slime.
- The companion follows smoothly with a small bobbing motion and can be repositioned with commands.
- Settings are saved in `.minecraft/config/skybuddy.properties`.

## Commands

| Command | Result |
| --- | --- |
| `/skybuddy` | Open radial quick access |
| `/skybuddy settings` | Open settings |
| `/skybuddy on` | Show companion |
| `/skybuddy off` | Hide companion |
| `/skybuddy toggle` | Toggle companion |
| `/skybuddy left` / `right` | Move companion sideways |
| `/skybuddy up` / `down` | Move companion higher/lower |
| `/skybuddy resetposition` | Reset its follow position |

## Quick-access actions

The menu currently sends these server commands when clicked: Backpack `/storage`, Bazaar `/bz`, Profile `/profile`, Skills `/skills`, Fast Travel `/warp`. These aliases depend on the server and may differ outside Hypixel SkyBlock.

## Build and install

Requirements: Java 25, Minecraft 26.2, Fabric Loader 0.19.3 or newer, and Fabric API for 26.2.

Run `gradle build`. The output JAR is in `build/libs/`.

GitHub Actions is configured to build the project on pushes to `main` and upload the JAR as the `SkyBuddy-Minecraft-26.2` artifact. The build still needs a successful CI run before this repository can be considered a verified release.

## Notes

This is a client-side visual companion. It is not visible to other players and does not change server state. Shortcut commands are sent only when the user clicks their menu button; command availability is server-specific.
