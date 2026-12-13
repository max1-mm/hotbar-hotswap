# Hotbar Hotswap (Fabric, Minecraft 26.3, client-side)

Press the keybind (default **R**) to swap your *selected* hotbar slot with the
inventory slot directly above it (same column, bottom inventory row).
Rebind it in Options > Controls > Key Binds > "Hotbar Hotswap".

## Build
Requires JDK 25.

    gradle wrapper --gradle-version 9.8.2   # only if you don't have gradlew yet
    ./gradlew build

The jar is in build/libs/ (use the one without -sources). Put it in your mods
folder with Fabric API 0.166.2+26.3 (or newer for 26.3). Client only: do not
install it on a server.
