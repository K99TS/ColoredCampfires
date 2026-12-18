# ColoredCampfires

ColoredCampfires adds 16 animated campfires to Spout for Paper 26.4. The flame changes color while the front and back faces keep the vanilla wood grain. The blocks use Minecraft's campfire behavior for cooking, smoke, waterlogging and contact damage. They don't set entities on fire or grant potion effects.

## Build and install

Use Java 25 and run `./gradlew clean build` on macOS or Linux, or `.\gradlew.bat clean build` in PowerShell. Gradle resolves the Spout 2.11 API from JitPack. You can build this repository on its own.

1. Stop your Spout server and back up your world.
2. Copy `build/libs/ColoredCampfires-1.0.0.jar` into `plugins/`. Remove any experimental test plugin build that also registers colored campfires.
3. Start the server and join with a matching Spoutcraft client to see the colors. Vanilla clients see standard campfires.
4. As an operator, run `/give @s colored_fire:purple_campfire`. There are no crafting recipes yet.

Replace `purple` with red, orange, yellow, lime, green, cyan, light_blue, blue, magenta, pink, white, light_gray, gray, black or brown.

## How it works

The plugin keeps the original `colored_fire` IDs so existing demo worlds can resolve placed blocks. Keep the plugin installed when opening those worlds.

The bootstrap registers a data pack and a resource pack through Paper and Spout. Gradle generates the definitions from `src/campfire` and the palette in `build.gradle.kts`. Each color has 32 vanilla fallback states covering orientation, lighting, signal smoke and waterlogging. The lit model references Minecraft's campfire template and assigns a generated texture only to the flame. Unlit blocks use the vanilla off model.

## Credits and license

The bootstrap and pack generation are adapted from the [ModernSpout test plugin](https://github.com/ModernSpout/Spout/tree/2.11/spout/paper/test-plugin). This project is released under the [complemented GPL v3](LICENSE). Flame sprites are generated during the build. Minecraft supplies the wood textures at runtime.
