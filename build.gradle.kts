import groovy.json.JsonOutput
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlin.math.*

plugins {
    java
}

group = "io.github.k99ts"
version = "1.0.0"

java.toolchain.languageVersion.set(JavaLanguageVersion.of(25))

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        content { excludeGroup("com.github.ModernSpout") }
    }
    maven("https://jitpack.io") {
        content { includeGroup("com.github.ModernSpout") }
    }
}

dependencies {
    compileOnly("com.github.ModernSpout:Spout:2.11")
}

val fireColors = mapOf(
    "red" to 0xff2420, "orange" to 0xff8410, "yellow" to 0xffe128,
    "lime" to 0x94ef22, "green" to 0x189938, "cyan" to 0x00b7ac,
    "light_blue" to 0x64d9ff, "blue" to 0x2846ef, "purple" to 0x8e35e6,
    "magenta" to 0xe328c8, "pink" to 0xff91b7, "white" to 0xf2f7ff,
    "light_gray" to 0xb5b9bc, "gray" to 0x606574, "black" to 0x1b1823,
    "brown" to 0x80483b
)

val generateCampfires = tasks.register("generateCampfires") {
    val colors = fireColors
    val templates = layout.projectDirectory.dir("src/campfire")
    val output = layout.buildDirectory.dir("generated/campfires")
    inputs.property("colors", colors)
    inputs.dir(templates).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(output)

    doLast {
        fun fileFor(path: String) = output.get().file(path).asFile.apply { parentFile.mkdirs() }
        fun json(path: String, value: Any) = fileFor(path).writeText(JsonOutput.toJson(value))
        val data = "data_pack/data/colored_fire"
        val assets = "resource_pack/assets/colored_fire"
        val block = templates.file("block.json.in").asFile.readText()
        val loot = templates.file("loot.json").asFile.readText()
        val rotations = mapOf("south" to 0, "west" to 90, "north" to 180, "east" to 270)
        val flags = listOf(false, true)
        val names = mutableMapOf<String, String>()

        for ((color, rgb) in colors) {
            val name = "${color}_campfire"
            val id = "colored_fire:$name"
            val model = "colored_fire:block/$name"
            val variants = mutableMapOf<String, Any>()
            val mappings = buildList {
                for ((facing, angle) in rotations) for (lit in flags) {
                    val variant = "facing=$facing,lit=$lit"
                    variants[variant] = mapOf("model" to if (lit) model else "minecraft:block/campfire_off", "y" to angle)
                    // Keep the entire state for viewers that only understand vanilla blocks.
                    for (signal in flags) for (water in flags) {
                        val state = "[$variant,signal_fire=$signal,waterlogged=$water]"
                        add(mapOf("targets" to listOf(id + state), "operation" to mapOf("to" to "minecraft:campfire$state")))
                    }
                }
            }
            fileFor("$data/block/$name.json").writeText(block.replace("@mappings@", JsonOutput.toJson(mappings)))
            fileFor("$data/loot_table/blocks/$name.json").writeText(loot.replace("@id@", id))
            json("$data/item/$name.json", mapOf(
                "type" to "minecraft:block",
                "block" to id,
                "mappings" to listOf(mapOf("operation" to mapOf("to" to "minecraft:campfire")))
            ))
            json("$assets/items/$name.json", mapOf("model" to mapOf("type" to "minecraft:model", "model" to model)))
            json("$assets/blockstates/$name.json", mapOf("variants" to variants))
            json("$assets/models/block/$name.json", mapOf(
                "parent" to "minecraft:block/template_campfire",
                // The template uses lit_log on the front and back wooden faces as well as the coal bed.
                "textures" to mapOf("fire" to "${model}_flame", "lit_log" to "#log")
            ))
            // Animate three rising tongues on a seamless loop, with a bright core and a darker edge.
            val frames = 32
            val flame = BufferedImage(16, 16 * frames, BufferedImage.TYPE_INT_ARGB)
            for (frame in 0 until frames) {
                val phase = 2 * PI * frame / frames
                for (y in 0..15) for (x in 0..15) {
                    val h = 15 - y
                    var heat = 0.0
                    for (tongue in 0..2) {
                        val angle = phase + tongue * 2.1
                        val height = (if (tongue == 1) 13 else 9) + 2 * sin(angle * 2) + cos(angle * 3)
                        val rise = h / height
                        val center = 3.0 + 4.5 * tongue + rise * (1.7 * sin(angle - h * 0.48) + cos(phase))
                        val edge = abs(x - center) / (4.8 + 0.6 * sin(phase * 2 - h))
                        heat = max(heat, 1.0 - rise * rise - edge)
                    }
                    if (heat <= 0) continue
                    val level = (heat * 7).toInt()
                    fun channel(shift: Int): Int {
                        val base = (rgb ushr shift) and 255
                        return if (level <= 4) base * (level + 4) / 8 else base + (255 - base) * (level - 4) / 4
                    }
                    flame.setRGB(x, frame * 16 + y, (255 shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0))
                }
            }
            val sprite = "$assets/textures/block/${name}_flame.png"
            ImageIO.write(flame, "png", fileFor(sprite))
            json("$sprite.mcmeta", mapOf("animation" to mapOf("frametime" to 1)))
            names["block.colored_fire.$name"] = name.split('_').joinToString(" ") { it.replaceFirstChar(Char::uppercaseChar) }
        }
        json("$assets/lang/en_us.json", names)
        val tag = mapOf("values" to colors.keys.map { "colored_fire:${it}_campfire" })
        json("$data/tags/block/campfires.json", tag)
    }
}

tasks.processResources {
    from(generateCampfires)
    inputs.property("version", project.version)
    filesMatching("paper-plugin.yml") { expand("version" to project.version) }
}

tasks.jar { from("LICENSE") }
