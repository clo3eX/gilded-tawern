import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class GenerateAssets {
    private static final Path ASSETS_ROOT = Path.of("src/main/resources/assets/gilded_tavern");

    public static void main(String[] args) throws IOException {
        Files.createDirectories(ASSETS_ROOT.resolve("blockstates"));
        Files.createDirectories(ASSETS_ROOT.resolve("models/block"));
        Files.createDirectories(ASSETS_ROOT.resolve("models/item"));
        Files.createDirectories(ASSETS_ROOT.resolve("textures/block"));
        Files.createDirectories(ASSETS_ROOT.resolve("textures/item"));
        Files.createDirectories(ASSETS_ROOT.resolve("textures/entity/patron"));
        Files.createDirectories(ASSETS_ROOT.resolve("lang"));

        generateBlockstates();
        generateBlockModels();
        generateItemModels();
        generateBlockTextures();
        generateItemTextures();
        generatePatronSkins();
        generateLangFiles();

        System.out.println("Generated all Gilded Tavern assets cleanly under " + ASSETS_ROOT.toAbsolutePath());
    }

    private static void generateBlockstates() throws IOException {
        writeText("blockstates/tavern_sign.json", """
                {
                  "variants": {
                    "facing=north,open=false": { "model": "gilded_tavern:block/tavern_sign_closed" },
                    "facing=east,open=false": { "model": "gilded_tavern:block/tavern_sign_closed", "y": 90 },
                    "facing=south,open=false": { "model": "gilded_tavern:block/tavern_sign_closed", "y": 180 },
                    "facing=west,open=false": { "model": "gilded_tavern:block/tavern_sign_closed", "y": 270 },
                    "facing=north,open=true": { "model": "gilded_tavern:block/tavern_sign_open" },
                    "facing=east,open=true": { "model": "gilded_tavern:block/tavern_sign_open", "y": 90 },
                    "facing=south,open=true": { "model": "gilded_tavern:block/tavern_sign_open", "y": 180 },
                    "facing=west,open=true": { "model": "gilded_tavern:block/tavern_sign_open", "y": 270 }
                  }
                }
                """);

        writeText("blockstates/dining_table.json", """
                {
                  "variants": {
                    "": { "model": "gilded_tavern:block/dining_table" }
                  }
                }
                """);

        writeText("blockstates/cutting_board.json", horizontalVariants("gilded_tavern:block/cutting_board"));
        writeText("blockstates/keg.json", horizontalVariants("gilded_tavern:block/keg"));
        writeText("blockstates/dish_washer.json", horizontalVariants("gilded_tavern:block/dish_washer"));

        writeText("blockstates/stove.json", """
                {
                  "variants": {
                    "facing=north,lit=false": { "model": "gilded_tavern:block/stove" },
                    "facing=east,lit=false": { "model": "gilded_tavern:block/stove", "y": 90 },
                    "facing=south,lit=false": { "model": "gilded_tavern:block/stove", "y": 180 },
                    "facing=west,lit=false": { "model": "gilded_tavern:block/stove", "y": 270 },
                    "facing=north,lit=true": { "model": "gilded_tavern:block/stove_lit" },
                    "facing=east,lit=true": { "model": "gilded_tavern:block/stove_lit", "y": 90 },
                    "facing=south,lit=true": { "model": "gilded_tavern:block/stove_lit", "y": 180 },
                    "facing=west,lit=true": { "model": "gilded_tavern:block/stove_lit", "y": 270 }
                  }
                }
                """);
    }

    private static String horizontalVariants(String model) {
        return """
                {
                  "variants": {
                    "facing=north": { "model": "%s" },
                    "facing=east": { "model": "%s", "y": 90 },
                    "facing=south": { "model": "%s", "y": 180 },
                    "facing=west": { "model": "%s", "y": 270 }
                  }
                }
                """.formatted(model, model, model, model);
    }

    private static void generateBlockModels() throws IOException {
        writeText("models/block/tavern_sign_open.json", tavernSignModel("gilded_tavern:block/tavern_sign_open"));
        writeText("models/block/tavern_sign_closed.json", tavernSignModel("gilded_tavern:block/tavern_sign_closed"));

        writeText("models/block/dining_table.json", """
                {
                  "parent": "minecraft:block/block",
                  "textures": {
                    "top": "gilded_tavern:block/dining_table_top",
                    "side": "gilded_tavern:block/dining_table_side",
                    "particle": "gilded_tavern:block/dining_table_top"
                  },
                  "elements": [
                    {
                      "from": [0, 12, 0],
                      "to": [16, 16, 16],
                      "faces": {
                        "up": { "texture": "#top", "cullface": "up" },
                        "down": { "texture": "#side" },
                        "north": { "texture": "#side", "cullface": "north" },
                        "south": { "texture": "#side", "cullface": "south" },
                        "east": { "texture": "#side", "cullface": "east" },
                        "west": { "texture": "#side", "cullface": "west" }
                      }
                    },
                    {
                      "from": [1, 0, 1],
                      "to": [3, 12, 3],
                      "faces": {
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [13, 0, 1],
                      "to": [15, 12, 3],
                      "faces": {
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [1, 0, 13],
                      "to": [3, 12, 15],
                      "faces": {
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [13, 0, 13],
                      "to": [15, 12, 15],
                      "faces": {
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    }
                  ]
                }
                """);

        writeText("models/block/cutting_board.json", """
                {
                  "parent": "minecraft:block/block",
                  "textures": {
                    "top": "gilded_tavern:block/cutting_board_top",
                    "side": "gilded_tavern:block/cutting_board_side",
                    "particle": "gilded_tavern:block/cutting_board_top"
                  },
                  "elements": [
                    {
                      "from": [2, 0, 2],
                      "to": [15, 1, 14],
                      "faces": {
                        "up": { "texture": "#top" },
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [1, 0, 6],
                      "to": [2, 1, 10],
                      "faces": {
                        "up": { "texture": "#side" },
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    }
                  ]
                }
                """);

        writeText("models/block/stove.json", """
                {
                  "parent": "minecraft:block/orientable",
                  "textures": {
                    "top": "gilded_tavern:block/stove_top",
                    "bottom": "gilded_tavern:block/stove_side",
                    "side": "gilded_tavern:block/stove_side",
                    "front": "gilded_tavern:block/stove_front"
                  }
                }
                """);

        writeText("models/block/stove_lit.json", """
                {
                  "parent": "minecraft:block/orientable",
                  "textures": {
                    "top": "gilded_tavern:block/stove_top",
                    "bottom": "gilded_tavern:block/stove_side",
                    "side": "gilded_tavern:block/stove_side",
                    "front": "gilded_tavern:block/stove_front_lit"
                  }
                }
                """);

        writeText("models/block/keg.json", """
                {
                  "parent": "minecraft:block/block",
                  "textures": {
                    "top": "gilded_tavern:block/keg_top",
                    "side": "gilded_tavern:block/keg_side",
                    "front": "gilded_tavern:block/keg_front",
                    "particle": "gilded_tavern:block/keg_side"
                  },
                  "elements": [
                    {
                      "from": [2, 0, 2],
                      "to": [14, 16, 14],
                      "faces": {
                        "up": { "texture": "#top", "cullface": "up" },
                        "down": { "texture": "#top", "cullface": "down" },
                        "north": { "texture": "#front" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [1, 3, 1],
                      "to": [15, 5, 15],
                      "faces": {
                        "up": { "texture": "#top" },
                        "down": { "texture": "#top" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [1, 11, 1],
                      "to": [15, 13, 15],
                      "faces": {
                        "up": { "texture": "#top" },
                        "down": { "texture": "#top" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [7, 6, 0],
                      "to": [9, 8, 2],
                      "faces": {
                        "up": { "texture": "#front" },
                        "down": { "texture": "#front" },
                        "north": { "texture": "#front" },
                        "east": { "texture": "#front" },
                        "west": { "texture": "#front" }
                      }
                    },
                    {
                      "from": [7, 4, 0],
                      "to": [9, 6, 1],
                      "faces": {
                        "down": { "texture": "#front" },
                        "north": { "texture": "#front" },
                        "south": { "texture": "#front" },
                        "east": { "texture": "#front" },
                        "west": { "texture": "#front" }
                      }
                    }
                  ]
                }
                """);

        writeText("models/block/dish_washer.json", """
                {
                  "parent": "minecraft:block/block",
                  "textures": {
                    "top": "gilded_tavern:block/dish_washer_top",
                    "side": "gilded_tavern:block/dish_washer_side",
                    "front": "gilded_tavern:block/dish_washer_front",
                    "water": "gilded_tavern:block/dish_washer_water",
                    "particle": "gilded_tavern:block/dish_washer_side"
                  },
                  "elements": [
                    {
                      "from": [0, 0, 0],
                      "to": [16, 10, 16],
                      "faces": {
                        "up": { "texture": "#water" },
                        "down": { "texture": "#side", "cullface": "down" },
                        "north": { "texture": "#front", "cullface": "north" },
                        "south": { "texture": "#side", "cullface": "south" },
                        "east": { "texture": "#side", "cullface": "east" },
                        "west": { "texture": "#side", "cullface": "west" }
                      }
                    },
                    {
                      "from": [0, 10, 0],
                      "to": [16, 14, 2],
                      "faces": {
                        "up": { "texture": "#top" },
                        "north": { "texture": "#front", "cullface": "north" },
                        "south": { "texture": "#side" },
                        "east": { "texture": "#side", "cullface": "east" },
                        "west": { "texture": "#side", "cullface": "west" }
                      }
                    },
                    {
                      "from": [0, 10, 14],
                      "to": [16, 14, 16],
                      "faces": {
                        "up": { "texture": "#top" },
                        "north": { "texture": "#side" },
                        "south": { "texture": "#side", "cullface": "south" },
                        "east": { "texture": "#side", "cullface": "east" },
                        "west": { "texture": "#side", "cullface": "west" }
                      }
                    },
                    {
                      "from": [0, 10, 2],
                      "to": [2, 14, 14],
                      "faces": {
                        "up": { "texture": "#top" },
                        "east": { "texture": "#side" },
                        "west": { "texture": "#side", "cullface": "west" }
                      }
                    },
                    {
                      "from": [14, 10, 2],
                      "to": [16, 14, 14],
                      "faces": {
                        "up": { "texture": "#top" },
                        "east": { "texture": "#side", "cullface": "east" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [9, 10, 2],
                      "to": [14, 13, 14],
                      "faces": {
                        "up": { "texture": "#top" },
                        "west": { "texture": "#side" }
                      }
                    },
                    {
                      "from": [7, 14, 13],
                      "to": [9, 16, 15],
                      "faces": {
                        "up": { "texture": "#top" },
                        "north": { "texture": "#front" },
                        "south": { "texture": "#front" },
                        "east": { "texture": "#front" },
                        "west": { "texture": "#front" }
                      }
                    },
                    {
                      "from": [7, 15, 10],
                      "to": [9, 16, 13],
                      "faces": {
                        "up": { "texture": "#top" },
                        "down": { "texture": "#front" },
                        "north": { "texture": "#front" },
                        "east": { "texture": "#front" },
                        "west": { "texture": "#front" }
                      }
                    }
                  ]
                }
                """);
    }

    private static String tavernSignModel(String plaqueTexture) {
        return """
                {
                  "parent": "minecraft:block/block",
                  "textures": {
                    "plaque": "%s",
                    "frame": "gilded_tavern:block/tavern_sign_frame",
                    "particle": "%s"
                  },
                  "elements": [
                    {
                      "from": [0, 14, 6],
                      "to": [16, 16, 10],
                      "faces": {
                        "up": { "texture": "#frame", "cullface": "up" },
                        "down": { "texture": "#frame" },
                        "north": { "texture": "#frame" },
                        "south": { "texture": "#frame" },
                        "east": { "texture": "#frame", "cullface": "east" },
                        "west": { "texture": "#frame", "cullface": "west" }
                      }
                    },
                    {
                      "from": [3, 12, 7],
                      "to": [4, 14, 9],
                      "faces": {
                        "north": { "texture": "#frame" },
                        "south": { "texture": "#frame" },
                        "east": { "texture": "#frame" },
                        "west": { "texture": "#frame" }
                      }
                    },
                    {
                      "from": [12, 12, 7],
                      "to": [13, 14, 9],
                      "faces": {
                        "north": { "texture": "#frame" },
                        "south": { "texture": "#frame" },
                        "east": { "texture": "#frame" },
                        "west": { "texture": "#frame" }
                      }
                    },
                    {
                      "from": [1, 2, 7],
                      "to": [15, 12, 9],
                      "faces": {
                        "up": { "texture": "#frame" },
                        "down": { "texture": "#frame" },
                        "north": { "texture": "#plaque" },
                        "south": { "texture": "#plaque" },
                        "east": { "texture": "#frame" },
                        "west": { "texture": "#frame" }
                      }
                    }
                  ]
                }
                """.formatted(plaqueTexture, plaqueTexture);
    }

    private static void generateItemModels() throws IOException {
        writeBlockItemModel("tavern_sign", "gilded_tavern:block/tavern_sign_open");
        writeBlockItemModel("dining_table", "gilded_tavern:block/dining_table");
        writeBlockItemModel("cutting_board", "gilded_tavern:block/cutting_board");
        writeBlockItemModel("stove", "gilded_tavern:block/stove");
        writeBlockItemModel("keg", "gilded_tavern:block/keg");
        writeBlockItemModel("dish_washer", "gilded_tavern:block/dish_washer");

        writeText("models/item/kitchen_knife.json", """
                {
                  "parent": "minecraft:item/handheld",
                  "textures": {
                    "layer0": "gilded_tavern:item/kitchen_knife"
                  }
                }
                """);

        writeText("models/item/tavern_patron_spawn_egg.json", """
                {
                  "parent": "minecraft:item/template_spawn_egg"
                }
                """);

        String[] generatedItems = {
                "tavern_coin", "clean_plate", "dirty_plate", "empty_mug", "burnt_slag", "serving_tray",
                "sliced_potato", "sliced_beef", "sliced_porkchop", "chopped_mushrooms", "sliced_salmon",
                "sliced_chicken", "chopped_mutton", "nether_spice_mix", "chopped_chorus", "golden_veggie_medley",
                "roasted_potatoes", "herbed_steak", "crispy_bacon_platter", "golden_mushroom_soup",
                "seared_salmon_fillet", "glazed_chicken_skewer", "tavern_shepherds_pie", "spicy_nether_stew",
                "ender_pudding", "royal_gilded_feast",
                "berry_mors", "golden_mead", "amber_ale", "crimson_mulled_wine"
        };
        for (String id : generatedItems) {
            writeText("models/item/" + id + ".json", """
                    {
                      "parent": "minecraft:item/generated",
                      "textures": {
                        "layer0": "gilded_tavern:item/%s"
                      }
                    }
                    """.formatted(id));
        }
    }

    private static void writeBlockItemModel(String itemId, String blockModel) throws IOException {
        writeText("models/item/" + itemId + ".json", """
                {
                  "parent": "%s"
                }
                """.formatted(blockModel));
    }

    private static void generateBlockTextures() throws IOException {
        writePng("textures/block/tavern_sign_frame.png", makeWoodPlank(0xFF4A2A16, 0xFF3A2010, 0xFF5A371E, true));
        writePng("textures/block/tavern_sign_open.png", makeSignPlaque(true));
        writePng("textures/block/tavern_sign_closed.png", makeSignPlaque(false));

        writePng("textures/block/dining_table_top.png", makeTableTop());
        writePng("textures/block/dining_table_side.png", makeWoodPlank(0xFF8C5A32, 0xFF724623, 0xFFA26B3F, false));

        writePng("textures/block/cutting_board_top.png", makeCuttingBoardTop());
        writePng("textures/block/cutting_board_side.png", makeWoodPlank(0xFFC89B62, 0xFFAD804B, 0xFFD9AE76, false));

        writePng("textures/block/stove_top.png", makeStoveTop());
        writePng("textures/block/stove_side.png", makeStoveSide());
        writePng("textures/block/stove_front.png", makeStoveFront(false));
        writePng("textures/block/stove_front_lit.png", makeStoveFront(true));

        writePng("textures/block/keg_top.png", makeKegTop());
        writePng("textures/block/keg_side.png", makeKegSide(false));
        writePng("textures/block/keg_front.png", makeKegSide(true));

        writePng("textures/block/dish_washer_top.png", makeDishWasherTop());
        writePng("textures/block/dish_washer_side.png", makeWoodPlank(0xFF7C5638, 0xFF5D3E26, 0xFF966B4A, true));
        writePng("textures/block/dish_washer_front.png", makeDishWasherFront());
        writePng("textures/block/dish_washer_water.png", makeWaterBasin());
    }

    private static BufferedImage makeWoodPlank(int base, int dark, int light, boolean ironTrim) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = base;
                if (y % 4 == 0) {
                    c = dark;
                } else if ((x + y * 3) % 7 == 0) {
                    c = light;
                } else if ((x * 5 + y) % 11 == 0) {
                    c = dark;
                }
                if (ironTrim && (y == 0 || y == 15)) {
                    c = (x % 4 == 1) ? 0xFF8A929A : 0xFF494F56;
                }
                img.setRGB(x, y, c);
            }
        }
        return img;
    }

    private static BufferedImage makeSignPlaque(boolean open) {
        BufferedImage img = makeWoodPlank(0xFF704626, 0xFF54331A, 0xFF885832, false);
        int border = 0xFFD9A434;
        int borderDark = 0xFF9E701B;
        for (int i = 0; i < 16; i++) {
            img.setRGB(i, 0, border);
            img.setRGB(i, 15, borderDark);
            img.setRGB(0, i, border);
            img.setRGB(15, i, borderDark);
        }
        int badgeBg = open ? 0xFF1F5D33 : 0xFF6B1E1E;
        int glyph = open ? 0xFF68F07A : 0xFFFF6A6A;
        fillRect(img, 2, 3, 14, 13, badgeBg);
        if (open) {
            fillRect(img, 5, 5, 10, 11, 0xFFF2C84B);
            fillRect(img, 5, 4, 10, 5, 0xFFFFFFFF);
            fillRect(img, 10, 6, 12, 9, 0xFFD8D8D8);
            img.setRGB(10, 7, badgeBg);
            fillRect(img, 3, 11, 13, 12, glyph);
        } else {
            for (int i = 0; i < 6; i++) {
                img.setRGB(5 + i, 5 + i, glyph);
                img.setRGB(10 - i, 5 + i, glyph);
            }
        }
        return img;
    }

    private static BufferedImage makeTableTop() {
        BufferedImage img = makeWoodPlank(0xFF9E6A3B, 0xFF7F522B, 0xFFB67D49, false);
        for (int i = 0; i < 16; i++) {
            img.setRGB(i, 0, 0xFF6B4220);
            img.setRGB(i, 15, 0xFF6B4220);
            img.setRGB(0, i, 0xFF6B4220);
            img.setRGB(15, i, 0xFF6B4220);
        }
        fillRect(img, 5, 1, 11, 15, 0xFFEAD9BA);
        fillRect(img, 6, 1, 10, 15, 0xFFF5EAD4);
        return img;
    }

    private static BufferedImage makeCuttingBoardTop() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = ((x + y) % 5 == 0) ? 0xFFD6AC74 : 0xFFC5965C;
                if (x == 0 || x == 15 || y == 0 || y == 15) {
                    c = 0xFF966B3B;
                } else if (x == 1 || x == 14 || y == 1 || y == 14) {
                    c = 0xFFB5864D;
                }
                img.setRGB(x, y, c);
            }
        }
        for (int i = 4; i <= 11; i++) {
            img.setRGB(i, 6, 0xFF9D7242);
            img.setRGB(15 - i, 10, 0xFF9D7242);
        }
        return img;
    }

    private static BufferedImage makeStoveTop() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        fillRect(img, 0, 0, 16, 16, 0xFF3A3D42);
        for (int i = 0; i < 16; i++) {
            img.setRGB(i, 0, 0xFF595E66);
            img.setRGB(i, 15, 0xFF23262A);
            img.setRGB(0, i, 0xFF595E66);
            img.setRGB(15, i, 0xFF23262A);
        }
        int[][] centers = {{4, 4}, {11, 4}, {4, 11}, {11, 11}};
        for (int[] c : centers) {
            fillRect(img, c[0] - 2, c[1] - 2, c[0] + 3, c[1] + 3, 0xFF1D1F22);
            fillRect(img, c[0] - 1, c[1] - 1, c[0] + 2, c[1] + 2, 0xFF4F545B);
            img.setRGB(c[0], c[1], 0xFF1D1F22);
        }
        return img;
    }

    private static BufferedImage makeStoveSide() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                boolean mortar = (y % 4 == 0) || ((x + (y / 4) * 4) % 8 == 0);
                int c = mortar ? 0xFF47494E : ((x * 3 + y * 5) % 4 == 0 ? 0xFF6B6F77 : 0xFF5E6269);
                if (y < 2) {
                    c = 0xFF33363B;
                }
                img.setRGB(x, y, c);
            }
        }
        return img;
    }

    private static BufferedImage makeStoveFront(boolean lit) {
        BufferedImage img = makeStoveSide();
        fillRect(img, 3, 4, 13, 14, 0xFF222428);
        fillRect(img, 4, 5, 12, 13, lit ? 0xFF481709 : 0xFF151618);
        if (lit) {
            fillRect(img, 5, 9, 11, 13, 0xFFE85A17);
            fillRect(img, 6, 7, 10, 12, 0xFFFFAE2B);
            fillRect(img, 7, 8, 9, 11, 0xFFFFEC85);
        } else {
            fillRect(img, 5, 6, 11, 7, 0xFF363940);
            fillRect(img, 5, 9, 11, 10, 0xFF363940);
        }
        fillRect(img, 6, 3, 10, 4, 0xFFD2A13A);
        return img;
    }

    private static BufferedImage makeKegTop() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        fillRect(img, 0, 0, 16, 16, 0xFF4C4F54);
        fillRect(img, 1, 1, 15, 15, 0xFF7B4E2A);
        for (int y = 2; y < 14; y++) {
            for (int x = 2; x < 14; x++) {
                img.setRGB(x, y, (x % 3 == 0) ? 0xFF684122 : 0xFF8C5B33);
            }
        }
        fillRect(img, 7, 7, 9, 9, 0xFF3D2411);
        return img;
    }

    private static BufferedImage makeKegSide(boolean front) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = (x % 3 == 0) ? 0xFF6B4223 : 0xFF8B5831;
                if (y == 3 || y == 4 || y == 11 || y == 12) {
                    c = (x % 4 == 0) ? 0xFF7A828B : 0xFF464B52;
                }
                img.setRGB(x, y, c);
            }
        }
        if (front) {
            fillRect(img, 6, 6, 10, 10, 0xFFD19E36);
            fillRect(img, 7, 7, 9, 9, 0xFF7D5817);
        }
        return img;
    }

    private static BufferedImage makeDishWasherTop() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        fillRect(img, 0, 0, 16, 16, 0xFF855A38);
        fillRect(img, 1, 1, 15, 15, 0xFF707880);
        fillRect(img, 2, 2, 14, 14, 0xFFAEB6BE);
        return img;
    }

    private static BufferedImage makeDishWasherFront() {
        BufferedImage img = makeWoodPlank(0xFF7C5638, 0xFF5D3E26, 0xFF966B4A, true);
        fillRect(img, 3, 4, 13, 13, 0xFF67452B);
        fillRect(img, 4, 5, 12, 12, 0xFF895F3E);
        fillRect(img, 7, 6, 9, 7, 0xFFD2A441);
        return img;
    }

    private static BufferedImage makeWaterBasin() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = ((x + y) % 4 == 0) ? 0xFF48B5F0 : ((x * 2 + y) % 5 == 0 ? 0xFF2889C8 : 0xFF339CD9);
                img.setRGB(x, y, c);
            }
        }
        return img;
    }

    private static void generateItemTextures() throws IOException {
        writePng("textures/item/tavern_coin.png", drawGrid(new String[]{
                "................",
                ".....OOOOOO.....",
                "...OOYYYYYYOO...",
                "..OYYLLLLLLYYO..",
                "..OYLGGGGGGGYO..",
                ".OYLGGYYYYGGLYO.",
                ".OYLGYGGGGYGLYO.",
                ".OYLGYGLLGYGLYO.",
                ".OYLGYGLLGYGLYO.",
                ".OYLGYGGGGYGLYO.",
                ".OYLGGYYYYGGLYO.",
                "..OYGGGGGGGGYO..",
                "..OYYDDDDDDYYO..",
                "...OODDDDDDOO...",
                ".....OOOOOO.....",
                "................"
        }, Map.of('O', 0xFF6E470A, 'Y', 0xFFF2BA2E, 'L', 0xFFFFEA78, 'G', 0xFFD99518, 'D', 0xFFA86C0E)));

        writePng("textures/item/kitchen_knife.png", drawGrid(new String[]{
                ".............OO.",
                "............OSSO",
                "...........OSSSO",
                "..........OSSSO.",
                ".........OSSSO..",
                "........OSSSO...",
                ".......OSSSO....",
                "......OSSSO.....",
                ".....OSSSO......",
                "....OOBBO.......",
                "...OWWBO........",
                "..OWWWO.........",
                ".OWWWO..........",
                ".OWWO...........",
                "..OO............",
                "................"
        }, Map.of('O', 0xFF26292E, 'S', 0xFFD8E0E8, 'B', 0xFF9AA3AD, 'W', 0xFF7B4A26)));

        writePng("textures/item/clean_plate.png", drawGrid(new String[]{
                "................",
                "................",
                "....OOOOOOOO....",
                "..OOWWWWWWWWOO..",
                ".OWWWLLLLLLWWWO.",
                ".OWLLCCCCCCLLWO.",
                "OWLCGGGGGGGGCLWO",
                "OWLCGGGGGGGGCLWO",
                "OWLCGGGGGGGGCLWO",
                ".OWLLCCCCCCLLWO.",
                ".OWWWDDDDDDWWWO.",
                "..OOWWWWWWWWOO..",
                "....OOOOOOOO....",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF6B737E, 'W', 0xFFF5F7FA, 'L', 0xFFFFFFFF, 'C', 0xFFDDE3EB, 'G', 0xFFC8D0DC, 'D', 0xFFB0B9C6)));

        writePng("textures/item/dirty_plate.png", drawGrid(new String[]{
                "................",
                "................",
                "....OOOOOOOO....",
                "..OOWWMMMMWWOO..",
                ".OWWMCCCCCCMWWO.",
                ".OWMCCSGGSSCMWO.",
                "OWMCGSSSSSSGCMWO",
                "OWMCGSSMMSGGCMWO",
                "OWMCGGSMMSSGCMWO",
                ".OWMCCCCCCCCMWO.",
                ".OWWWDDDDDDWWWO.",
                "..OOWWWWWWWWOO..",
                "....OOOOOOOO....",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF565B63, 'W', 0xFFD6DADF, 'C', 0xFFB9C0C8, 'G', 0xFFA2AAB3, 'D', 0xFF8C949E, 'M', 0xFF7A532E, 'S', 0xFF5A7336)));

        writePng("textures/item/empty_mug.png", drawGrid(new String[]{
                "................",
                "....OOOOOOOO....",
                "...OHHHHHHHHO...",
                "...OWWWWWWWWO...",
                "...OWDDDDDDWOOO.",
                "...OWDDDDDDWOHO.",
                "...OWDDDDDDW.OO.",
                "...OWDDDDDDW.HO.",
                "...OWDDDDDDW.HO.",
                "...OWDDDDDDWOO..",
                "...OWDDDDDDWO...",
                "...OWWWWWWWWO...",
                "...OHHHHHHHHO...",
                "....OOOOOOOO....",
                "................",
                "................"
        }, Map.of('O', 0xFF3A2110, 'H', 0xFF9C6639, 'W', 0xFF7B4A26, 'D', 0xFF5A3419)));

        writePng("textures/item/burnt_slag.png", drawGrid(new String[]{
                "................",
                "......OOOO......",
                "....OOBBBBOO....",
                "...OBBCCCCBBO...",
                "..OBBCRRRRRCBO..",
                "..OBCRCCCCRCBO..",
                ".OBBCCCCCCCBBO..",
                ".OBCCCCBBBBBBO..",
                ".OBBCCBBBBCCBO..",
                "..OBBBBBCCCCBO..",
                "..OBBCCCCCCBBO..",
                "...OOBBBBBBOO...",
                ".....OOOOOO.....",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF131316, 'B', 0xFF282A2E, 'C', 0xFF3E4148, 'R', 0xFF91361A)));

        writePng("textures/item/serving_tray.png", drawGrid(new String[]{
                "................",
                "................",
                "......OOOO......",
                "....OOGGGGOO....",
                "...OGGLLLLGGO...",
                "..OGGLCCCCLGGO..",
                ".OOGGGGGGGGGGOO.",
                "OGGLLLLLLLLLLGGO",
                "OGDDDDDDDDDDDDGO",
                ".OOGGGGGGGGGGOO.",
                "..OOCCCCCCCCOO..",
                "....OOOOOOOO....",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF4D3410, 'G', 0xFFD49D2A, 'L', 0xFFF7D560, 'C', 0xFFA4751D, 'D', 0xFF8C6216)));

        writePng("textures/item/sliced_potato.png", drawGrid(new String[]{
                "................",
                "....OOOO........",
                "...OYYYYO.......",
                "..OYYLLYYO......",
                "..OYYYYYYO.OOOO.",
                "...OYYYYO.OYYYYO",
                "....OOOO..OYLLYO",
                "..OOOO....OYYYYO",
                ".OYYYYO....OOOO.",
                ".OYLLYO.........",
                ".OYYYYO.........",
                "..OOOO..........",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF6B4C1E, 'Y', 0xFFE5C469, 'L', 0xFFF6E3A1)));

        writePng("textures/item/sliced_beef.png", makeMeatSlices(0xFF661A1A, 0xFFB83333, 0xFFE37878, 0xFFF7DFD4));
        writePng("textures/item/sliced_porkchop.png", makeMeatSlices(0xFF7D3338, 0xFFD97278, 0xFFF2A5AA, 0xFFFAE6E7));
        writePng("textures/item/chopped_mushrooms.png", drawGrid(new String[]{
                "................",
                "...OOOO.........",
                "..OBBBBO...OOOO.",
                ".OBBBBBBO.OBBBBO",
                "..OOWWOO..OBBBBO",
                "...OWWO....OOWO.",
                "....OO......OWO.",
                "..OOOO......OO..",
                ".OBBBBO..OOOO...",
                ".OBBBBBOOBBBBO..",
                "..OOWWO.OBBBBO..",
                "...OWWO..OOWO...",
                "....OO....OWO...",
                "...........OO...",
                "................",
                "................"
        }, Map.of('O', 0xFF3E291A, 'B', 0xFF8D5D3B, 'W', 0xFFE8D8C3)));

        writePng("textures/item/sliced_salmon.png", makeMeatSlices(0xFF6B281E, 0xFFDC6850, 0xFFF29A85, 0xFFFBE1DA));
        writePng("textures/item/sliced_chicken.png", makeMeatSlices(0xFF7A4F38, 0xFFE8B496, 0xFFF7D4BE, 0xFFFFF1E6));
        writePng("textures/item/chopped_mutton.png", makeMeatSlices(0xFF5D1D24, 0xFFA63744, 0xFFD66A77, 0xFFF4D9DC));

        writePng("textures/item/nether_spice_mix.png", drawGrid(new String[]{
                "................",
                "......OOOO......",
                "....OORRRROO....",
                "...ORROYYORRO...",
                "..ORROYYYYORRO..",
                "..OROYLLLLYYRO..",
                "..ORYYYYYYYYRO..",
                "...ORRRRRRRRO...",
                "...OOWWWWWWO....",
                "....OWWWWWWO....",
                "....OWWWWWWO....",
                ".....OOOOOO.....",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF42140A, 'R', 0xFFD94A1E, 'Y', 0xFFF59D23, 'L', 0xFFFFE66D, 'W', 0xFF73452E)));

        writePng("textures/item/chopped_chorus.png", drawGrid(new String[]{
                "................",
                "....OOOO........",
                "...OPPPPO..OOOO.",
                "..OPLLLPO.OPPPPO",
                "..OPPPPPO.OPLLPO",
                "...OOOO...OPPPPO",
                "..OOOO.....OOOO.",
                ".OPPPPO..OOOO...",
                ".OPLLPO.OPPPPO..",
                ".OPPPPO.OPLLPO..",
                "..OOOO..OPPPPO..",
                ".........OOOO...",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF38194A, 'P', 0xFF9554B8, 'L', 0xFFD49BF0)));

        writePng("textures/item/golden_veggie_medley.png", drawGrid(new String[]{
                "................",
                "......OOOO......",
                "....OOGGGGOO....",
                "...OGLYYYYLGO...",
                "..OGYLLLLLLGYO..",
                "..OGRRGGGGRRYO..",
                "..OGGEEGGEEGYO..",
                "...OOWWWWWWO....",
                "....OWWWWWWO....",
                ".....OOOOOO.....",
                "................",
                "................",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF5E4108, 'G', 0xFFEBB628, 'Y', 0xFFFFDF59, 'L', 0xFFFFF5AA, 'R', 0xFFE56024, 'E', 0xFF4EBA45, 'W', 0xFFDCE2EA)));

        writePng("textures/item/roasted_potatoes.png", makePlatedDish(new String[]{
                "......YYYY......",
                "....YYLLLLYY....",
                "...YGGYYYYGGY...",
                "...YGYLLLLGYG...",
                "....YYGGGGYY....",
                "......GGGG......"
        }, Map.of('Y', 0xFFD69E3B, 'L', 0xFFF2C864, 'G', 0xFF569E3E)));

        writePng("textures/item/herbed_steak.png", makePlatedDish(new String[]{
                "....RRRRRRRR....",
                "...RLLLLLLRRR...",
                "..RRGGGGGRRRBR..",
                "..RRRRRRRRBBBR..",
                "...RBBBBBBBBR...",
                "....RRRRRRRR...."
        }, Map.of('R', 0xFF7D2A22, 'L', 0xFFA63E34, 'B', 0xFF521813, 'G', 0xFF5EB847)));

        writePng("textures/item/crispy_bacon_platter.png", makePlatedDish(new String[]{
                "...RRRWWWRRR....",
                "..RRWWWRRRWWWR..",
                "...RRRWWWRRR....",
                "..RRWWWRRRWWWR..",
                "...RRRWWWRRR....",
                "....GGGGGGGG...."
        }, Map.of('R', 0xFFB83A2E, 'W', 0xFFF7C9B6, 'G', 0xFF6BBF4E)));

        writePng("textures/item/golden_mushroom_soup.png", makeBowlDish(0xFF4A2C16, 0xFFE5B143, 0xFFF9DE7D, 0xFF8D5E3C));

        writePng("textures/item/seared_salmon_fillet.png", makePlatedDish(new String[]{
                "...OOOOOOOOOO...",
                "..OSSSSSSSSSSO..",
                "..OSWWSSWWSSSO..",
                "..OSSSSSSSSSSO..",
                "...OGGGGGGGGO...",
                "....YYYYYYYY...."
        }, Map.of('O', 0xFF75301F, 'S', 0xFFEA7A5E, 'W', 0xFFFCE4DB, 'G', 0xFF54A842, 'Y', 0xFFF5DC53)));

        writePng("textures/item/glazed_chicken_skewer.png", drawGrid(new String[]{
                ".............OO.",
                "............OBO.",
                ".........OOOBO..",
                "........OCCCCO..",
                ".......OCLLLLCO.",
                "......OOGGGGGGO.",
                ".....OCLLLLCO...",
                "....OCCCCCCO....",
                "...OORRRRRRO....",
                "..OCLLLLCO......",
                "..OCCCCCO.......",
                "..OBBBOO........",
                ".OBO............",
                ".OO.............",
                "................",
                "................"
        }, Map.of('O', 0xFF4A2510, 'B', 0xFFB88856, 'C', 0xFFD9873B, 'L', 0xFFF7BE6D, 'G', 0xFF58AD42, 'R', 0xFFD6452B)));

        writePng("textures/item/tavern_shepherds_pie.png", makeBowlDish(0xFF7E4E2B, 0xFFF0D27D, 0xFFFFEAAC, 0xFF63A844));
        writePng("textures/item/spicy_nether_stew.png", makeBowlDish(0xFF3E1919, 0xFFD63B1D, 0xFFFF962B, 0xFF8C1C13));
        writePng("textures/item/ender_pudding.png", makeBowlDish(0xFF2D193D, 0xFF8E44B8, 0xFFD89AF5, 0xFF3BD6B5));

        writePng("textures/item/royal_gilded_feast.png", drawGrid(new String[]{
                "................",
                ".....OOOOOO.....",
                "...OOGLLLLGOO...",
                "..OGGYYYYYYGGO..",
                ".OGRRYYLLYYRRGO.",
                ".OGYYRRYYRRYYGO.",
                "OOWWGGGGGGGGWWOO",
                "OWWLLLLLLLLLLWWO",
                "OWCCCCCCCCCCCCWO",
                ".OOWWWWWWWWWWOO.",
                "...OOOOOOOOOO...",
                "................",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF4F3409, 'G', 0xFFE6AC22, 'Y', 0xFFFFDB52, 'L', 0xFFFFF49C, 'R', 0xFFD63E2A, 'W', 0xFFF2F5FA, 'C', 0xFFD0D8E4)));

        writePng("textures/item/berry_mors.png", makeDrinkMug(0xFFB8254A, 0xFFE84D74, 0xFFFFD9E3));
        writePng("textures/item/golden_mead.png", makeDrinkMug(0xFFD99316, 0xFFF7C948, 0xFFFFF4C2));
        writePng("textures/item/amber_ale.png", makeDrinkMug(0xFF9C5214, 0xFFD47B2A, 0xFFFFF7E3));
        writePng("textures/item/crimson_mulled_wine.png", makeDrinkMug(0xFF6E1120, 0xFFA82036, 0xFFF7B560));
    }

    private static BufferedImage makeMeatSlices(int dark, int mid, int light, int fat) {
        return drawGrid(new String[]{
                "................",
                "...OOOO.........",
                "..OMMMMO........",
                ".OMLLFFMO.OOOO..",
                ".OMMMMMMOOMMMMO.",
                "..OOOOOOOMLLFFMO",
                "..OOOO...OMMMMMO",
                ".OMMMMO...OOOOO.",
                ".OMLLFMO........",
                ".OMMMMMO........",
                "..OOOOO.........",
                "................",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', dark, 'M', mid, 'L', light, 'F', fat));
    }

    private static BufferedImage makePlatedDish(String[] centerRows, Map<Character, Integer> centerPalette) {
        BufferedImage img = drawGrid(new String[]{
                "................",
                "................",
                "....OOOOOOOO....",
                "..OOWWWWWWWWOO..",
                ".OWWCCCCCCCCWWO.",
                ".OWCCCCCCCCCCWO.",
                "OWCCCCCCCCCCCCWO",
                "OWCCCCCCCCCCCCWO",
                "OWCCCCCCCCCCCCWO",
                ".OWCCCCCCCCCCWO.",
                ".OWWDDDDDDDDWWO.",
                "..OOWWWWWWWWOO..",
                "....OOOOOOOO....",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF5A616A, 'W', 0xFFF3F6FA, 'C', 0xFFD8E0EA, 'D', 0xFFB0B9C6));

        for (int r = 0; r < centerRows.length; r++) {
            String row = centerRows[r];
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                if (ch != '.' && centerPalette.containsKey(ch)) {
                    img.setRGB(c, 5 + r, centerPalette.get(ch));
                }
            }
        }
        return img;
    }

    private static BufferedImage makeBowlDish(int rim, int liquid, int highlight, int garnish) {
        return drawGrid(new String[]{
                "................",
                "................",
                "....OOOOOOOO....",
                "..OORRRRRRRROO..",
                ".ORLLLLHHLLLLRO.",
                ".ORLGGLLLLGGLRO.",
                "ORLLLLLLLLLLLLRO",
                "ORLLLLHHGGLLLLRO",
                ".ORRRRRRRRRRRRO.",
                ".OORRRRRRRRRROO.",
                "..OORRRRRRRROO..",
                "...OOOOOOOOOO...",
                "................",
                "................",
                "................",
                "................"
        }, Map.of('O', 0xFF28170C, 'R', rim, 'L', liquid, 'H', highlight, 'G', garnish));
    }

    private static BufferedImage makeDrinkMug(int darkLiquid, int brightLiquid, int foam) {
        return drawGrid(new String[]{
                "................",
                "....OOOOOOOO....",
                "...OFFFFFFFFO...",
                "...OFFLLLLFFO...",
                "...OBBBBBBBBOOO.",
                "...OBLLLLLLBOHO.",
                "...OBDDDDDDB.OO.",
                "...OBLLLLLLB.HO.",
                "...OBDDDDDDB.HO.",
                "...OBLLLLLLBOO..",
                "...OBBBBBBBBO...",
                "...OWWWWWWWWO...",
                "...OHHHHHHHHO...",
                "....OOOOOOOO....",
                "................",
                "................"
        }, Map.of(
                'O', 0xFF3A2110,
                'H', 0xFF9C6639,
                'W', 0xFF7B4A26,
                'F', foam,
                'B', darkLiquid,
                'D', darkLiquid,
                'L', brightLiquid
        ));
    }

    private static BufferedImage drawGrid(String[] rows, Map<Character, Integer> palette) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            String row = rows[y];
            for (int x = 0; x < 16; x++) {
                char ch = row.charAt(x);
                if (ch != '.' && palette.containsKey(ch)) {
                    img.setRGB(x, y, palette.get(ch));
                }
            }
        }
        return img;
    }

    private static void generatePatronSkins() throws IOException {
        writePng("textures/entity/patron/adventurer.png", makeSkin(
                0xFFF0C49E, 0xFF5A3820, 0xFF2B6CB0,
                0xFF7B4E2B, 0xFF2E6F40, 0xFF3B281B, 0xFFD4A036
        ));
        writePng("textures/entity/patron/miner.png", makeSkin(
                0xFFE4B48C, 0xFF3A2B24, 0xFF3C784A,
                0xFF385A7C, 0xFF6B4223, 0xFF26262B, 0xFFF5D042
        ));
        writePng("textures/entity/patron/mage.png", makeSkin(
                0xFFF2CFB0, 0xFFC7CED8, 0xFF52A8FF,
                0xFF3D2A7A, 0xFF5C3E9E, 0xFF271B4D, 0xFFEBC038
        ));
        writePng("textures/entity/patron/farmer.png", makeSkin(
                0xFFEEC096, 0xFFD6A844, 0xFF447A38,
                0xFFA84232, 0xFF365C8E, 0xFF54361C, 0xFFE8C858
        ));
        writePng("textures/entity/patron/vip_knight.png", makeSkin(
                0xFFF5CCA8, 0xFF2B2018, 0xFF1F66B5,
                0xFF9EA8B4, 0xFF9E1F2A, 0xFF565E68, 0xFFF4C531
        ));
    }

    private static BufferedImage makeSkin(
            int skin,
            int hair,
            int eye,
            int tunic,
            int accent,
            int boots,
            int trim
    ) {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);

        fillRect(img, 0, 0, 32, 16, skin);
        fillRect(img, 8, 0, 16, 8, hair);
        fillRect(img, 24, 8, 32, 16, hair);
        fillRect(img, 0, 8, 8, 12, hair);
        fillRect(img, 16, 8, 24, 12, hair);
        fillRect(img, 8, 8, 16, 10, hair);
        img.setRGB(9, 11, 0xFFFFFFFF);
        img.setRGB(10, 11, eye);
        img.setRGB(13, 11, eye);
        img.setRGB(14, 11, 0xFFFFFFFF);
        fillRect(img, 11, 13, 13, 14, darken(skin, 0.8F));
        fillRect(img, 10, 14, 14, 15, darken(skin, 0.72F));
        fillRect(img, 40, 8, 48, 10, trim);

        fillRect(img, 16, 16, 40, 32, tunic);
        fillRect(img, 22, 20, 26, 32, accent);
        fillRect(img, 20, 27, 28, 29, darken(boots, 1.1F));
        fillRect(img, 23, 27, 25, 29, trim);

        fillRect(img, 40, 16, 56, 28, tunic);
        fillRect(img, 40, 28, 56, 32, skin);
        fillRect(img, 40, 26, 56, 28, trim);
        fillRect(img, 32, 48, 48, 60, tunic);
        fillRect(img, 32, 60, 48, 64, skin);
        fillRect(img, 32, 58, 48, 60, trim);

        fillRect(img, 0, 16, 16, 28, darken(accent, 0.85F));
        fillRect(img, 0, 28, 16, 32, boots);
        fillRect(img, 16, 48, 32, 60, darken(accent, 0.85F));
        fillRect(img, 16, 60, 32, 64, boots);

        return img;
    }

    private static int darken(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, Math.max(0, Math.round(((argb >>> 16) & 0xFF) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(((argb >>> 8) & 0xFF) * factor)));
        int b = Math.min(255, Math.max(0, Math.round((argb & 0xFF) * factor)));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void fillRect(BufferedImage img, int x0, int y0, int x1, int y1, int argb) {
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                img.setRGB(x, y, argb);
            }
        }
    }

    private static void generateLangFiles() throws IOException {
        Map<String, String> en = new LinkedHashMap<>();
        en.put("itemGroup.gilded_tavern", "Gilded Tavern");

        en.put("block.gilded_tavern.tavern_sign", "Tavern Sign");
        en.put("block.gilded_tavern.dining_table", "Dining Table");
        en.put("block.gilded_tavern.cutting_board", "Cutting Board");
        en.put("block.gilded_tavern.stove", "Tavern Stove");
        en.put("block.gilded_tavern.keg", "Brewing Keg");
        en.put("block.gilded_tavern.dish_washer", "Dish Washer");

        en.put("item.gilded_tavern.tavern_coin", "Tavern Coin");
        en.put("item.gilded_tavern.tavern_coin.tooltip", "Earned from satisfied patrons. Spend on tavern upgrades.");
        en.put("item.gilded_tavern.kitchen_knife", "Kitchen Knife");
        en.put("item.gilded_tavern.clean_plate", "Clean Plate");
        en.put("item.gilded_tavern.dirty_plate", "Dirty Plate");
        en.put("item.gilded_tavern.empty_mug", "Empty Mug");
        en.put("item.gilded_tavern.burnt_slag", "Burnt Slag");
        en.put("item.gilded_tavern.serving_tray", "Serving Tray");
        en.put("item.gilded_tavern.serving_tray.empty", "Tray is empty");
        en.put("item.gilded_tavern.serving_tray.summary_prefix", "Tray (%s/%s): ");
        en.put("item.gilded_tavern.serving_tray.header", "Holding %s/%s dishes:");
        en.put("item.gilded_tavern.consumable.value", "Tavern Value: %s Coins");

        en.put("item.gilded_tavern.sliced_potato", "Sliced Potato");
        en.put("item.gilded_tavern.sliced_beef", "Sliced Beef");
        en.put("item.gilded_tavern.sliced_porkchop", "Sliced Porkchop");
        en.put("item.gilded_tavern.chopped_mushrooms", "Chopped Mushrooms");
        en.put("item.gilded_tavern.sliced_salmon", "Sliced Salmon");
        en.put("item.gilded_tavern.sliced_chicken", "Sliced Chicken");
        en.put("item.gilded_tavern.chopped_mutton", "Chopped Mutton");
        en.put("item.gilded_tavern.nether_spice_mix", "Nether Spice Mix");
        en.put("item.gilded_tavern.chopped_chorus", "Chopped Chorus");
        en.put("item.gilded_tavern.golden_veggie_medley", "Golden Veggie Medley");

        en.put("item.gilded_tavern.roasted_potatoes", "Roasted Potatoes");
        en.put("item.gilded_tavern.herbed_steak", "Herbed Steak");
        en.put("item.gilded_tavern.crispy_bacon_platter", "Crispy Bacon Platter");
        en.put("item.gilded_tavern.golden_mushroom_soup", "Golden Mushroom Soup");
        en.put("item.gilded_tavern.seared_salmon_fillet", "Seared Salmon Fillet");
        en.put("item.gilded_tavern.glazed_chicken_skewer", "Glazed Chicken Skewer");
        en.put("item.gilded_tavern.tavern_shepherds_pie", "Tavern Shepherd's Pie");
        en.put("item.gilded_tavern.spicy_nether_stew", "Spicy Nether Stew");
        en.put("item.gilded_tavern.ender_pudding", "Ender Pudding");
        en.put("item.gilded_tavern.royal_gilded_feast", "Royal Gilded Feast");

        en.put("item.gilded_tavern.berry_mors", "Berry Mors");
        en.put("item.gilded_tavern.golden_mead", "Golden Mead");
        en.put("item.gilded_tavern.amber_ale", "Amber Ale");
        en.put("item.gilded_tavern.crimson_mulled_wine", "Crimson Mulled Wine");
        en.put("item.gilded_tavern.tavern_patron_spawn_egg", "Tavern Patron Spawn Egg");

        en.put("entity.gilded_tavern.tavern_patron", "Tavern Patron");

        en.put("screen.gilded_tavern.tavern_sign.title", "Tavern Ledger");
        en.put("screen.gilded_tavern.tavern_sign.status.open", "OPEN");
        en.put("screen.gilded_tavern.tavern_sign.status.closed", "CLOSED");
        en.put("screen.gilded_tavern.tavern_sign.action.open", "Open");
        en.put("screen.gilded_tavern.tavern_sign.action.close", "Close");
        en.put("screen.gilded_tavern.tavern_sign.rating", "Rating: %s");
        en.put("screen.gilded_tavern.tavern_sign.served", "Served: %s");
        en.put("screen.gilded_tavern.tavern_sign.missed", "Missed: %s");
        en.put("screen.gilded_tavern.tavern_sign.treasury", "Treasury: %s");
        en.put("screen.gilded_tavern.tavern_sign.withdraw", "Withdraw All");
        en.put("screen.gilded_tavern.tab.upgrades", "Upgrades");
        en.put("screen.gilded_tavern.tab.recipes", "Recipes");
        en.put("screen.gilded_tavern.upgrade.auto_washer", "Auto-Washer");
        en.put("screen.gilded_tavern.upgrade.auto_washer.desc", "Automates redstone + water dishwashers");
        en.put("screen.gilded_tavern.upgrade.fast_stove", "Fast Stove");
        en.put("screen.gilded_tavern.upgrade.fast_stove.desc", "Cooks dishes 35% faster on stoves");
        en.put("screen.gilded_tavern.upgrade.cozy_decor", "Cozy Decor");
        en.put("screen.gilded_tavern.upgrade.cozy_decor.desc", "Boosts patron patience & rating gain");
        en.put("screen.gilded_tavern.upgrade.owned", "Owned");
        en.put("screen.gilded_tavern.upgrade.buy", "Buy (%s)");
        en.put("screen.gilded_tavern.recipe.cutting", "%s chops");
        en.put("screen.gilded_tavern.recipe.stove", "%ss cook");
        en.put("screen.gilded_tavern.recipe.keg", "%s pours");
        en.put("screen.gilded_tavern.recipe.page", "Page %s / %s");

        Map<String, String> ru = new LinkedHashMap<>();
        ru.put("itemGroup.gilded_tavern", "Золотая Таверна");

        ru.put("block.gilded_tavern.tavern_sign", "Вывеска таверны");
        ru.put("block.gilded_tavern.dining_table", "Обеденный стол");
        ru.put("block.gilded_tavern.cutting_board", "Разделочная доска");
        ru.put("block.gilded_tavern.stove", "Кухонная плита");
        ru.put("block.gilded_tavern.keg", "Бочка для варки");
        ru.put("block.gilded_tavern.dish_washer", "Мойка для посуды");

        ru.put("item.gilded_tavern.tavern_coin", "Монета таверны");
        ru.put("item.gilded_tavern.tavern_coin.tooltip", "Плата от довольных гостей. Тратится на улучшения таверны.");
        ru.put("item.gilded_tavern.kitchen_knife", "Кухонный нож");
        ru.put("item.gilded_tavern.clean_plate", "Чистая тарелка");
        ru.put("item.gilded_tavern.dirty_plate", "Грязная тарелка");
        ru.put("item.gilded_tavern.empty_mug", "Пустая кружка");
        ru.put("item.gilded_tavern.burnt_slag", "Сгоревший шлак");
        ru.put("item.gilded_tavern.serving_tray", "Поднос");
        ru.put("item.gilded_tavern.serving_tray.empty", "Поднос пуст");
        ru.put("item.gilded_tavern.serving_tray.summary_prefix", "Поднос (%s/%s): ");
        ru.put("item.gilded_tavern.serving_tray.header", "На подносе %s/%s блюд:");
        ru.put("item.gilded_tavern.consumable.value", "Цена в таверне: %s монет");

        ru.put("item.gilded_tavern.sliced_potato", "Нарезанный картофель");
        ru.put("item.gilded_tavern.sliced_beef", "Нарезанная говядина");
        ru.put("item.gilded_tavern.sliced_porkchop", "Нарезанная свинина");
        ru.put("item.gilded_tavern.chopped_mushrooms", "Рубленые грибы");
        ru.put("item.gilded_tavern.sliced_salmon", "Нарезанный лосось");
        ru.put("item.gilded_tavern.sliced_chicken", "Нарезанная курица");
        ru.put("item.gilded_tavern.chopped_mutton", "Рубленая баранина");
        ru.put("item.gilded_tavern.nether_spice_mix", "Пряная смесь Незера");
        ru.put("item.gilded_tavern.chopped_chorus", "Нарезанный плод хоруса");
        ru.put("item.gilded_tavern.golden_veggie_medley", "Золотое овощное ассорти");

        ru.put("item.gilded_tavern.roasted_potatoes", "Запечённый картофель");
        ru.put("item.gilded_tavern.herbed_steak", "Стейк с травами");
        ru.put("item.gilded_tavern.crispy_bacon_platter", "Хрустящий бекон");
        ru.put("item.gilded_tavern.golden_mushroom_soup", "Золотой грибной суп");
        ru.put("item.gilded_tavern.seared_salmon_fillet", "Жареное филе лосося");
        ru.put("item.gilded_tavern.glazed_chicken_skewer", "Глазированный шашлычок");
        ru.put("item.gilded_tavern.tavern_shepherds_pie", "Трактирный пастуший пирог");
        ru.put("item.gilded_tavern.spicy_nether_stew", "Острое рагу Незера");
        ru.put("item.gilded_tavern.ender_pudding", "Эндер-пудинг");
        ru.put("item.gilded_tavern.royal_gilded_feast", "Королевский золотой пир");

        ru.put("item.gilded_tavern.berry_mors", "Ягодный морс");
        ru.put("item.gilded_tavern.golden_mead", "Золотая медовуха");
        ru.put("item.gilded_tavern.amber_ale", "Янтарный эль");
        ru.put("item.gilded_tavern.crimson_mulled_wine", "Багровый глинтвейн");
        ru.put("item.gilded_tavern.tavern_patron_spawn_egg", "Яйцо призыва посетителя таверны");

        ru.put("entity.gilded_tavern.tavern_patron", "Посетитель таверны");

        ru.put("screen.gilded_tavern.tavern_sign.title", "Книга таверны");
        ru.put("screen.gilded_tavern.tavern_sign.status.open", "ОТКРЫТО");
        ru.put("screen.gilded_tavern.tavern_sign.status.closed", "ЗАКРЫТО");
        ru.put("screen.gilded_tavern.tavern_sign.action.open", "Открыть");
        ru.put("screen.gilded_tavern.tavern_sign.action.close", "Закрыть");
        ru.put("screen.gilded_tavern.tavern_sign.rating", "Рейтинг: %s");
        ru.put("screen.gilded_tavern.tavern_sign.served", "Обслужено: %s");
        ru.put("screen.gilded_tavern.tavern_sign.missed", "Упущено: %s");
        ru.put("screen.gilded_tavern.tavern_sign.treasury", "Казна: %s");
        ru.put("screen.gilded_tavern.tavern_sign.withdraw", "Забрать всё");
        ru.put("screen.gilded_tavern.tab.upgrades", "Улучшения");
        ru.put("screen.gilded_tavern.tab.recipes", "Рецепты");
        ru.put("screen.gilded_tavern.upgrade.auto_washer", "Автомойка");
        ru.put("screen.gilded_tavern.upgrade.auto_washer.desc", "Моет тарелки от редстоуна и воды");
        ru.put("screen.gilded_tavern.upgrade.fast_stove", "Быстрая плита");
        ru.put("screen.gilded_tavern.upgrade.fast_stove.desc", "Готовит блюда на 35% быстрее");
        ru.put("screen.gilded_tavern.upgrade.cozy_decor", "Уютный декор");
        ru.put("screen.gilded_tavern.upgrade.cozy_decor.desc", "Больше терпения гостей и рейтинга");
        ru.put("screen.gilded_tavern.upgrade.owned", "Куплено");
        ru.put("screen.gilded_tavern.upgrade.buy", "Купить (%s)");
        ru.put("screen.gilded_tavern.recipe.cutting", "%s взм.");
        ru.put("screen.gilded_tavern.recipe.stove", "%sс");
        ru.put("screen.gilded_tavern.recipe.keg", "%s порц.");
        ru.put("screen.gilded_tavern.recipe.page", "Стр. %s / %s");

        writeText("lang/en_us.json", toJson(en));
        writeText("lang/ru_ru.json", toJson(ru));
    }

    private static String toJson(Map<String, String> map) {
        StringBuilder sb = new StringBuilder("{\n");
        int idx = 0;
        int size = map.size();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            sb.append("  \"").append(escapeJson(entry.getKey())).append("\": \"")
                    .append(escapeJson(entry.getValue())).append("\"");
            if (++idx < size) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void writeText(String relativePath, String content) throws IOException {
        Path out = ASSETS_ROOT.resolve(relativePath);
        Files.createDirectories(out.getParent());
        Files.writeString(out, content, StandardCharsets.UTF_8);
    }

    private static void writePng(String relativePath, BufferedImage img) throws IOException {
        Path out = ASSETS_ROOT.resolve(relativePath);
        Files.createDirectories(out.getParent());
        ImageIO.write(img, "PNG", out.toFile());
    }
}
