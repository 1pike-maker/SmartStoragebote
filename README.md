# WarehouseBot

A Fabric client mod starter for Minecraft **1.21.11**. This repository provides
configuration, key bindings, a conservative item classifier, and a safe assistant
state machine.

## Current scope

- `P`: enable/disable the assistant's ready state.
- `U`: stop the assistant.
- Config: `config/warehousebot.json`.
- Categories include FunTime spheres, talismans, special items, and vanilla groups.
- Unknown items are never assigned to a risky transfer action.

## Important

This starter does **not** implement autonomous player movement, container traversal,
or unattended item transfers. Use automation only in single-player or on servers
where it is explicitly permitted. It does not attempt to hide automation or bypass
anti-cheat/server rules.

FunTime custom item names are starter matching rules only. Verify exact visible
names and item metadata in-game before relying on classification. Server resource
packs and custom item implementations may change between wipes.

## Build

Requirements: JDK 21 and Git.

```bash
git clone <your-repository-url>
cd WarehouseBot
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

The built JAR will be in `build/libs/`.

## GitHub

1. Create a new empty GitHub repository named `WarehouseBot`.
2. Upload this project or push it with Git.
3. Open it in IntelliJ IDEA or VS Code with Java support.
4. Run the Gradle `build` task.

## Next development steps

1. Add an in-game category preview screen.
2. Add verified item-name aliases for each FunTime wipe.
3. Add container scanning and sorting previews in permitted worlds.
4. Add opt-in transfer execution only where server rules allow it.
