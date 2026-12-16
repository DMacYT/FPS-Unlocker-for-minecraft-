# FPS Unlocker for Minecraft

A lightweight, client-side NeoForge mod for Minecraft 26.2.

## Features

- FPS limit presets: 60 / 120 / 144 / 165 / 240 / 360 FPS and Unlimited.
- VSync toggle.
- Dedicated settings screen, opened from **Options → FPS Unlocker**.
- Settings saved to `config/fpsunlocker-client.properties`.
- Applies the selected FPS limit and VSync state to Minecraft's video options.

## Compatibility

- Minecraft 26.2
- NeoForge 26.2.0.95
- Java 25

Version 0.1.1 is an early preview. The latest source passes the automated Gradle build, but in-game behavior still needs player testing.

## Install

1. Install NeoForge for Minecraft 26.2.
2. Download `fpsunlocker-0.1.1.jar` from [Releases](https://github.com/DMacYT/FPS-Unlocker-for-minecraft-/releases/latest).
3. Put the JAR in your Minecraft `mods` folder.
4. Launch the NeoForge profile.
5. Open **Options → FPS Unlocker** to change the settings.

## Build from source

Requires Java 25 and Gradle 9.2.1 or newer.

```bash
gradle --no-daemon build
```

The JAR is created in `build/libs/`. GitHub Actions builds every push to `main`.

## Notes

Unlimited removes Minecraft's configured FPS cap; it does not guarantee a particular frame rate. Actual FPS depends on hardware, world load, graphics settings, and display refresh rate.

FPS Unlocker is an unofficial community project and is not affiliated with Mojang or Microsoft.
