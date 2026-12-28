# BiomeBlocks

Grass, leaves, ferns and vines keep their biome color in your hand, in your inventory and on the ground.

- Held and inventory items match the biome you're in.
- Dropped items match the biome they're lying in.
- Modded blocks that use biome colors should work too.

It is client-side only, so servers don't need it. No other mods are required.

## Versions

| Folder | Loader | Minecraft |
|---|---|---|
| [fabric](fabric) | Fabric Loader 0.20.1 or newer | 26.4.1 |
| [neoforge](neoforge) | NeoForge 26.4.1 (beta) | 26.4.1 |
| [fabric-1.21.1](fabric-1.21.1) | Fabric Loader 0.16.0 or newer | 1.21.1 |
| [neoforge-1.21.1](neoforge-1.21.1) | NeoForge 21.1 | 1.21.1 |

Each folder is a separate project. To build one, run `gradlew build` inside it (JDK 25 for 26.4.1, JDK 21 for 1.21.1). The jar will be in `build/libs`.

## Author

Made by catalanimal. Versions up to 1.0.1 are credited to "Keyur", which is the same person. Later versions will say "catalanimal".

## License

[MIT](LICENSE). This mod was developed with the help of AI (Claude).