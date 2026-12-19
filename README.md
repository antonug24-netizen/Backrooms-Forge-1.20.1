# BACKROOMS: THE YELLOW ROOM

Minecraft Java Edition **1.20.1** · **Forge 47.2.x** · Java 17

## Install in Millida Launcher

1. In Millida, create or open an instance for **Minecraft 1.20.1 + Forge** (not Fabric).
2. Open that instance's folder from its settings.
3. Open or create the `mods` folder.
4. Copy `BackroomsForge-1.20.1-1.0.0.jar` into `mods`.
5. Launch that same Forge 1.20.1 instance.

On Android, the instance folder path is shown in the modpack's **Options → Folder** line. Not every PC mod works on Android; this mod's mobile compatibility has not been separately tested.

## Gameplay

- On first login, a yellow patch appears near the player.
- Stepping on it removes the patch and teleports the player into a generated yellow maze.
- The maze has yellow walls, carpet flooring, a ceiling and sea-lantern lights.
- Seven hostile entities spawn in the maze. They currently use vanilla zombie models as placeholders.

## Download the build

The latest successful GitHub Actions build is available under **Actions → Build Forge mod → Artifacts**. The artifact ZIP contains the mod JAR.

## Build from source

Requires Java 17 and Gradle 8.8:

```bash
gradle build
```

The compiled JAR will be in `build/libs/`.

> Note: This is an early prototype. Custom monster models and textures have not yet been added, and the mod has not yet been separately play-tested in Millida.
