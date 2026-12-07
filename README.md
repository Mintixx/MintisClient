# Mintis Client

Fabric client mod for Minecraft 1.21.11 (also set up for 1.21.1, 1.21.10, 26.1, 26.2, 26.3).
Press **Right Shift** in game for the mod menu.

## Get the jar (no setup)
1. Unzip all parts into one place, then publish the `mintis-client` folder with GitHub Desktop (the website upload only takes 100 files). Keep the hidden `.github` folder.
2. Open the **Actions** tab and wait for "Build Mintis Client".
3. Download the `mintis-client` artifact. Use the jar that does not end in `-sources`.

## Build on your PC
Install JDK 25, then run `./gradlew :1.21.11:build` (Windows: `gradlew.bat :1.21.11:build`).
The jar lands in `versions/1.21.11/build/libs/`.

## Install
Put the jar and Fabric API into `.minecraft/mods` with Fabric Loader installed.

## Online features
Friends, Store, Cloud Sync and World Hosting need a server, so they are hidden. No server is configured.
Links that pointed to the original project now point to `mintis.invalid`, which resolves nowhere.

## Credits
Based on Velo Client, MIT licensed. The original copyright notice is in `LICENSE` and has to stay there.
Third-party fonts and icons: see `NOTICE.md`.
