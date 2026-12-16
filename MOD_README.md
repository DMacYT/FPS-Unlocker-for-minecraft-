# FPS Unlocker

A client-side NeoForge mod for Minecraft 26.2.

## Features

- FPS presets: 60 / 120 / 144 / 165 / 240 / 360 FPS and Unlimited.
- VSync on/off switch.
- In-game settings screen available from **Options → FPS Unlocker**.
- Persistent settings in `config/fpsunlocker-client.properties`.
- The selected values are applied to Minecraft's native video options.

## Requirements

- Minecraft 26.2
- NeoForge 26.2.0.95
- Java 25

## Installation

1. Install the matching NeoForge client.
2. Copy the mod JAR into the instance's `mods` directory.
3. Start the game and open **Options → FPS Unlocker**.

## Build

`gradle --no-daemon build`

The output JAR is in `build/libs/`. GitHub Actions runs the build on pushes to `main`.

## Current status

The latest source compiles successfully in GitHub Actions. The mod has not yet been verified in a live Minecraft client; please treat this build as an early preview and report any in-game issues.

Unlimited removes the configured Minecraft FPS cap, but actual performance remains limited by the system and game workload.
