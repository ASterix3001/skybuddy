# SkyBuddy

A client-side Fabric helper for Minecraft Java 26.2.

## Implemented in 0.2.0

- `/skybuddy` opens the SkyBuddy quick-access screen.
- `/skybuddy settings` opens its settings view.
- `/skybuddy on`, `/skybuddy off`, and `/skybuddy toggle` control visibility.
- An animated, blocky HUD mascot appears above the hotbar.
- Settings are saved in `.minecraft/config/skybuddy.properties`.
- Backpack shortcut can be disabled; buddy visibility, size and skin selection are configurable.
- Quick-access buttons send the corresponding command to the connected server.

## Commands

| Command | Result |
| --- | --- |
| `/skybuddy` | Open quick access |
| `/skybuddy settings` | Open settings |
| `/skybuddy on` | Show HUD buddy |
| `/skybuddy off` | Hide HUD buddy |
| `/skybuddy toggle` | Toggle HUD buddy |

## Quick-access actions

The menu currently sends these server commands when clicked: Backpack `/storage`, Bazaar `/bz`, Profile `/profile`, Skills `/skills`, Fast Travel `/warp`. These aliases depend on the server and may differ outside Hypixel SkyBlock.

## Build

Requirements: Java 25, Minecraft 26.2, Fabric Loader 0.19.3 or newer, and Fabric API for 26.2.

Run `gradle build`. The output JAR is in `build/libs/`.

GitHub Actions builds the project on pushes to `main` and uploads the JAR as the `SkyBuddy-Minecraft-26.2` artifact.

## Current scope

This release is a working HUD companion and quick-access UI foundation. The mascot is currently a 2D HUD sprite with a bobbing animation; it is not yet a 3D entity walking beside the player in the world. The radial wheel, actual 3D follower model, richer skin textures/animations, and finer position/color controls are still in development.
