# SkyBuddy

A client-side Fabric companion project for Minecraft Java 26.2.

## Current milestone (0.1.0)

- Fabric client mod metadata and Java 25 toolchain.
- Client-side command: `/skybuddy`.
- Subcommands: `/skybuddy on`, `/skybuddy off`, and `/skybuddy toggle`.
- Commands execute locally and do not send custom server packets or automate gameplay.

This is the foundation milestone, not the finished 3D pet/radial menu yet. The companion renderer, radial screen, appearance settings, and SkyBlock shortcut integrations remain planned work.

## Controls

Open chat and run `/skybuddy` to enable SkyBuddy. Use `/skybuddy off` to hide/disable it, `/skybuddy on` to enable it, or `/skybuddy toggle` to switch its state.

## Build locally

1. Install a Java 25 JDK.
2. Open this repository in IntelliJ IDEA or another Gradle IDE.
3. Run `gradle build`.
4. Find the mod JAR in `build/libs/skybuddy-0.1.0.jar`.
5. Install Fabric Loader for Minecraft 26.2, then put the JAR in `.minecraft/mods`.

Fabric API is required and must also be installed.

## Roadmap

- [ ] Render a small companion beside the HUD/player.
- [ ] Clickable radial menu.
- [ ] Inventory settings screen.
- [ ] Buddy skins, scale, colors, and idle animations.
- [ ] Safe shortcut links for supported SkyBlock menus.
