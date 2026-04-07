import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Generates blockstate and item model JSON files for all bell materials.
 *
 * Usage: java BellResourceGenerator [resourceDir]
 *   resourceDir defaults to ../src/main/resources/assets/bellsbellsbells
 */
public class BellResourceGenerator {

    private static final String[] MATERIALS = {
        "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
        "mangrove", "cherry", "bamboo", "crimson", "warped",
        "stone", "deepslate", "granite", "diorite", "andesite",
        "sandstone", "red_sandstone", "blackstone", "end_stone", "prismarine",
        "copper", "iron",
        "diamond", "netherite"
    };

    // Vanilla-correct blockstate — note the wall rotations differ from floor/ceiling
    private static final String BLOCKSTATE = """
            {
              "variants": {
                "attachment=ceiling,facing=east": {"model": "minecraft:block/bell_ceiling", "y": 90},
                "attachment=ceiling,facing=north": {"model": "minecraft:block/bell_ceiling"},
                "attachment=ceiling,facing=south": {"model": "minecraft:block/bell_ceiling", "y": 180},
                "attachment=ceiling,facing=west": {"model": "minecraft:block/bell_ceiling", "y": 270},
                "attachment=double_wall,facing=east": {"model": "minecraft:block/bell_between_walls"},
                "attachment=double_wall,facing=north": {"model": "minecraft:block/bell_between_walls", "y": 270},
                "attachment=double_wall,facing=south": {"model": "minecraft:block/bell_between_walls", "y": 90},
                "attachment=double_wall,facing=west": {"model": "minecraft:block/bell_between_walls", "y": 180},
                "attachment=floor,facing=east": {"model": "minecraft:block/bell_floor", "y": 90},
                "attachment=floor,facing=north": {"model": "minecraft:block/bell_floor"},
                "attachment=floor,facing=south": {"model": "minecraft:block/bell_floor", "y": 180},
                "attachment=floor,facing=west": {"model": "minecraft:block/bell_floor", "y": 270},
                "attachment=single_wall,facing=east": {"model": "minecraft:block/bell_wall"},
                "attachment=single_wall,facing=north": {"model": "minecraft:block/bell_wall", "y": 270},
                "attachment=single_wall,facing=south": {"model": "minecraft:block/bell_wall", "y": 90},
                "attachment=single_wall,facing=west": {"model": "minecraft:block/bell_wall", "y": 180}
              }
            }
            """;

    private static final String LOOT_TABLE = """
            {
              "type": "minecraft:block",
              "pools": [
                {
                  "bonus_rolls": 0.0,
                  "conditions": [
                    {
                      "condition": "minecraft:survives_explosion"
                    }
                  ],
                  "entries": [
                    {
                      "type": "minecraft:item",
                      "name": "bellsbellsbells:%s_bell"
                    }
                  ],
                  "rolls": 1.0
                }
              ]
            }
            """;

    private static final String ITEM_MODEL = """
            {
              "parent": "minecraft:item/generated",
              "textures": {
                "layer0": "bellsbellsbells:item/%s_bell"
              }
            }
            """;

    public static void main(String[] args) throws IOException {
        String resourceDir = args.length > 0 ? args[0]
            : "../src/main/resources";

        File blockstatesDir = new File(resourceDir, "assets/bellsbellsbells/blockstates");
        File modelsDir = new File(resourceDir, "assets/bellsbellsbells/models/item");
        File lootDir = new File(resourceDir, "data/bellsbellsbells/loot_table/blocks");
        blockstatesDir.mkdirs();
        modelsDir.mkdirs();
        lootDir.mkdirs();

        for (String mat : MATERIALS) {
            // Blockstate
            File bs = new File(blockstatesDir, mat + "_bell.json");
            writeFile(bs, BLOCKSTATE);
            System.out.println("Generated blockstate:  " + bs.getName());

            // Item model
            File im = new File(modelsDir, mat + "_bell.json");
            writeFile(im, String.format(ITEM_MODEL, mat));
            System.out.println("Generated item model:  " + im.getName());

            // Loot table
            File lt = new File(lootDir, mat + "_bell.json");
            writeFile(lt, String.format(LOOT_TABLE, mat));
            System.out.println("Generated loot table:  " + lt.getName());
        }

        System.out.println("Done. Generated " + MATERIALS.length + " blockstates + item models + loot tables.");
    }

    private static void writeFile(File file, String content) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content.stripLeading());
        }
    }
}
