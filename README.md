# Seamless Loading Screen Reborn (26.4 port)

When you leave a world or server, this mod takes a screenshot. The next time you load it, that screenshot is shown behind the loading screen, then fades smoothly into the game. For Minecraft 26.4 on **Fabric** and **NeoForge**.

This is a port by **MohgWorks** of Minenash's [Seamless Loading Screen](https://modrinth.com/mod/seamless-loading-screen), which stopped updating at 1.21. The idea and original code are by Minenash and contributors, released under MIT (see `LICENSE`). This port is not affiliated with or endorsed by Minenash.

## Features

- Screenshot taken when you leave a singleplayer world or a server (saved in `screenshots/worlds/`).
- Shown behind the loading screen the next time you join, held for a moment so chunks can render, then faded into the game.
- Options: on/off, servers on/off, hold time, fade time, tint strength, archive every screenshot, use the screenshot as the world icon.
- Options screen from the NeoForge mod list, or from Mod Menu on Fabric (optional). Settings are in `config/seamless_loading_screen.json`.

Realms are skipped.

## Requirements

- Minecraft 26.4 or 26.4.1, Java 25
- Fabric Loader 0.20.1+ (Fabric API not needed; Mod Menu optional), or NeoForge 26.4.1.0-beta+
- Client only. Not needed on servers.

## Building

```
./gradlew build
```

Jars end up in `fabric/build/libs` and `neoforge/build/libs`.

## License

MIT, the same as the original mod.
