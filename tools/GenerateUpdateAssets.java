import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class GenerateUpdateAssets {
    private static final Path ASSETS = Path.of("src/main/resources/assets/gilded_tavern");

    public static void main(String[] args) throws IOException {
        writeGeoAndAnimations();
        writeBlockstatesAndModels();
        writeTextures();
        System.out.println("Generated all update assets cleanly.");
    }

    private static void writeGeoAndAnimations() throws IOException {
        writeText(ASSETS.resolve("geo/copper_busboy.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.copper_busboy",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2,
        "visible_bounds_offset": [0, 0.75, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
          { "origin": [-4, 5, -3], "size": [8, 8, 6], "uv": [0, 16] }
        ]},
        { "name": "head", "parent": "body", "pivot": [0, 13, 0], "cubes": [
          { "origin": [-3, 13, -3], "size": [6, 6, 6], "uv": [0, 0] }
        ]},
        { "name": "left_arm", "parent": "body", "pivot": [5, 12, 0], "cubes": [
          { "origin": [4, 6, -1.5], "size": [3, 6, 3], "uv": [28, 16] }
        ]},
        { "name": "right_arm", "parent": "body", "pivot": [-5, 12, 0], "cubes": [
          { "origin": [-7, 6, -1.5], "size": [3, 6, 3], "uv": [28, 26] }
        ]},
        { "name": "left_leg", "parent": "root", "pivot": [2, 5, 0], "cubes": [
          { "origin": [0.5, 0, -1.5], "size": [3, 5, 3], "uv": [0, 32] }
        ]},
        { "name": "right_leg", "parent": "root", "pivot": [-2, 5, 0], "cubes": [
          { "origin": [-3.5, 0, -1.5], "size": [3, 5, 3], "uv": [14, 32] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/copper_busboy.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.copper_busboy.idle": {
      "loop": true,
      "animation_length": 2.0,
      "bones": {
        "body": { "position": { "0.0": { "vector": [0, 0, 0] }, "1.0": { "vector": [0, 0.5, 0] }, "2.0": { "vector": [0, 0, 0] } } },
        "head": { "rotation": { "0.0": { "vector": [0, -4, 0] }, "1.0": { "vector": [0, 4, 0] }, "2.0": { "vector": [0, -4, 0] } } }
      }
    },
    "animation.copper_busboy.run": {
      "loop": true,
      "animation_length": 0.6,
      "bones": {
        "left_leg": { "rotation": { "0.0": { "vector": [30, 0, 0] }, "0.3": { "vector": [-30, 0, 0] }, "0.6": { "vector": [30, 0, 0] } } },
        "right_leg": { "rotation": { "0.0": { "vector": [-30, 0, 0] }, "0.3": { "vector": [30, 0, 0] }, "0.6": { "vector": [-30, 0, 0] } } },
        "left_arm": { "rotation": { "0.0": { "vector": [-25, 0, 0] }, "0.3": { "vector": [25, 0, 0] }, "0.6": { "vector": [-25, 0, 0] } } },
        "right_arm": { "rotation": { "0.0": { "vector": [25, 0, 0] }, "0.3": { "vector": [-25, 0, 0] }, "0.6": { "vector": [25, 0, 0] } } }
      }
    },
    "animation.copper_busboy.pickup": {
      "loop": false,
      "animation_length": 0.6,
      "bones": {
        "body": { "rotation": { "0.0": { "vector": [0, 0, 0] }, "0.25": { "vector": [20, 0, 0] }, "0.6": { "vector": [0, 0, 0] } } },
        "left_arm": { "rotation": { "0.0": { "vector": [0, 0, 0] }, "0.25": { "vector": [-65, 0, 0] }, "0.6": { "vector": [0, 0, 0] } } },
        "right_arm": { "rotation": { "0.0": { "vector": [0, 0, 0] }, "0.25": { "vector": [-65, 0, 0] }, "0.6": { "vector": [0, 0, 0] } } }
      }
    },
    "animation.copper_busboy.boosted": {
      "loop": true,
      "animation_length": 0.4,
      "bones": {
        "left_leg": { "rotation": { "0.0": { "vector": [42, 0, 0] }, "0.2": { "vector": [-42, 0, 0] }, "0.4": { "vector": [42, 0, 0] } } },
        "right_leg": { "rotation": { "0.0": { "vector": [-42, 0, 0] }, "0.2": { "vector": [42, 0, 0] }, "0.4": { "vector": [-42, 0, 0] } } },
        "body": { "position": { "0.0": { "vector": [0, 0, 0] }, "0.2": { "vector": [0, 1.0, 0] }, "0.4": { "vector": [0, 0, 0] } } }
      }
    }
  }
}
""");

        writeText(ASSETS.resolve("geo/tavern_patron.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.tavern_patron",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2.5,
        "visible_bounds_offset": [0, 1.0, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "body", "parent": "root", "pivot": [0, 12, 0], "cubes": [
          { "origin": [-4, 12, -2], "size": [8, 12, 4], "uv": [16, 16] }
        ]},
        { "name": "head", "parent": "body", "pivot": [0, 24, 0], "cubes": [
          { "origin": [-4, 24, -4], "size": [8, 8, 8], "uv": [0, 0] }
        ]},
        { "name": "right_arm", "parent": "body", "pivot": [-5, 22, 0], "cubes": [
          { "origin": [-8, 12, -2], "size": [4, 12, 4], "uv": [40, 16] }
        ]},
        { "name": "left_arm", "parent": "body", "pivot": [5, 22, 0], "cubes": [
          { "origin": [4, 12, -2], "size": [4, 12, 4], "uv": [32, 48] }
        ]},
        { "name": "right_leg", "parent": "root", "pivot": [-1.9, 12, 0], "cubes": [
          { "origin": [-3.9, 0, -2], "size": [4, 12, 4], "uv": [0, 16] }
        ]},
        { "name": "left_leg", "parent": "root", "pivot": [1.9, 12, 0], "cubes": [
          { "origin": [-0.1, 0, -2], "size": [4, 12, 4], "uv": [16, 48] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/tavern_patron.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.tavern_patron.idle": {
      "loop": true,
      "animation_length": 2.4,
      "bones": {
        "head": { "rotation": { "0.0": { "vector": [0, -3, 0] }, "1.2": { "vector": [0, 3, 0] }, "2.4": { "vector": [0, -3, 0] } } }
      }
    },
    "animation.tavern_patron.walk": {
      "loop": true,
      "animation_length": 0.8,
      "bones": {
        "left_leg": { "rotation": { "0.0": { "vector": [28, 0, 0] }, "0.4": { "vector": [-28, 0, 0] }, "0.8": { "vector": [28, 0, 0] } } },
        "right_leg": { "rotation": { "0.0": { "vector": [-28, 0, 0] }, "0.4": { "vector": [28, 0, 0] }, "0.8": { "vector": [-28, 0, 0] } } },
        "left_arm": { "rotation": { "0.0": { "vector": [-22, 0, 0] }, "0.4": { "vector": [22, 0, 0] }, "0.8": { "vector": [-22, 0, 0] } } },
        "right_arm": { "rotation": { "0.0": { "vector": [22, 0, 0] }, "0.4": { "vector": [-22, 0, 0] }, "0.8": { "vector": [22, 0, 0] } } }
      }
    },
    "animation.tavern_patron.sit_wait": {
      "loop": true,
      "animation_length": 2.0,
      "bones": {
        "head": { "rotation": { "0.0": { "vector": [2, -6, 0] }, "1.0": { "vector": [-2, 6, 0] }, "2.0": { "vector": [2, -6, 0] } } },
        "right_arm": { "rotation": { "0.0": { "vector": [-25, 0, 0] }, "1.0": { "vector": [-18, 0, 0] }, "2.0": { "vector": [-25, 0, 0] } } }
      }
    },
    "animation.tavern_patron.eat": {
      "loop": true,
      "animation_length": 0.5,
      "bones": {
        "right_arm": { "rotation": { "0.0": { "vector": [-75, -15, 0] }, "0.25": { "vector": [-55, -10, 0] }, "0.5": { "vector": [-75, -15, 0] } } },
        "head": { "rotation": { "0.0": { "vector": [8, 0, 0] }, "0.25": { "vector": [-2, 0, 0] }, "0.5": { "vector": [8, 0, 0] } } }
      }
    },
    "animation.tavern_patron.cheer": {
      "loop": true,
      "animation_length": 0.6,
      "bones": {
        "left_arm": { "rotation": { "0.0": { "vector": [-140, 0, -10] }, "0.3": { "vector": [-120, 0, -10] }, "0.6": { "vector": [-140, 0, -10] } } },
        "right_arm": { "rotation": { "0.0": { "vector": [-140, 0, 10] }, "0.3": { "vector": [-120, 0, 10] }, "0.6": { "vector": [-140, 0, 10] } } }
      }
    },
    "animation.tavern_patron.angry": {
      "loop": true,
      "animation_length": 0.5,
      "bones": {
        "head": { "rotation": { "0.0": { "vector": [0, -14, 0] }, "0.25": { "vector": [0, 14, 0] }, "0.5": { "vector": [0, -14, 0] } } },
        "left_arm": { "rotation": { "0.0": { "vector": [-30, 0, -12] } } },
        "right_arm": { "rotation": { "0.0": { "vector": [-30, 0, 12] } } }
      }
    }
  }
}
""");

        writeText(ASSETS.resolve("geo/dish_washer.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.dish_washer",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2,
        "visible_bounds_offset": [0, 0.5, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "basin", "parent": "root", "pivot": [0, 0, 0], "cubes": [
          { "origin": [-8, 0, -8], "size": [16, 12, 16], "uv": [0, 0] }
        ]},
        { "name": "brush_left", "parent": "root", "pivot": [-4, 12, 0], "cubes": [
          { "origin": [-6, 12, -2], "size": [4, 2, 4], "uv": [0, 28] }
        ]},
        { "name": "brush_right", "parent": "root", "pivot": [4, 12, 0], "cubes": [
          { "origin": [2, 12, -2], "size": [4, 2, 4], "uv": [16, 28] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/dish_washer.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.dish_washer.idle": {
      "loop": true,
      "animation_length": 2.0,
      "bones": {}
    },
    "animation.dish_washer.wash": {
      "loop": true,
      "animation_length": 0.5,
      "bones": {
        "brush_left": { "rotation": { "0.0": { "vector": [0, 0, 0] }, "0.5": { "vector": [0, 360, 0] } } },
        "brush_right": { "rotation": { "0.0": { "vector": [0, 0, 0] }, "0.5": { "vector": [0, -360, 0] } } }
      }
    }
  }
}
""");

        writeText(ASSETS.resolve("geo/menu_board.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.menu_board",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2,
        "visible_bounds_offset": [0, 0.5, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "board", "parent": "root", "pivot": [0, 14, -6], "cubes": [
          { "origin": [-7, 2, -8], "size": [14, 12, 2], "uv": [0, 0] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/menu_board.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.menu_board.sway": {
      "loop": true,
      "animation_length": 4.0,
      "bones": {
        "board": {
          "rotation": {
            "0.0": { "vector": [0, 0, -1.5] },
            "2.0": { "vector": [0, 0, 1.5] },
            "4.0": { "vector": [0, 0, -1.5] }
          }
        }
      }
    },
    "animation.menu_board.place": {
      "animation_length": 0.4,
      "bones": {
        "board": {
          "rotation": {
            "0.0": { "vector": [0, 0, 0] },
            "0.15": { "vector": [-8, 0, 0] },
            "0.4": { "vector": [0, 0, 0] }
          }
        }
      }
    }
  }
}
""");

        writeText(ASSETS.resolve("geo/stove.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.stove",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2,
        "visible_bounds_offset": [0, 0.5, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "base", "parent": "root", "pivot": [0, 0, 0], "cubes": [
          { "origin": [-8, 0, -8], "size": [16, 13, 16], "uv": [0, 0] }
        ]},
        { "name": "embers", "parent": "base", "pivot": [0, 13.5, 0], "cubes": [
          { "origin": [-6, 13, -6], "size": [12, 1, 12], "uv": [0, 30] }
        ]},
        { "name": "grate", "parent": "base", "pivot": [0, 15, 0], "cubes": [
          { "origin": [-7, 14, -7], "size": [14, 2, 14], "uv": [0, 44] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/stove.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.stove.idle": {
      "loop": true,
      "animation_length": 1.0,
      "bones": {
        "grate": { "position": { "0.0": { "vector": [0, 0, 0] } } }
      }
    },
    "animation.stove.lit": {
      "loop": true,
      "animation_length": 1.6,
      "bones": {
        "embers": {
          "scale": {
            "0.0": { "vector": [1.0, 1.0, 1.0] },
            "0.8": { "vector": [1.02, 1.15, 1.02] },
            "1.6": { "vector": [1.0, 1.0, 1.0] }
          }
        }
      }
    },
    "animation.stove.sizzle": {
      "loop": true,
      "animation_length": 0.6,
      "bones": {
        "grate": {
          "position": {
            "0.0": { "vector": [0, 0, 0] },
            "0.3": { "vector": [0, 0.25, 0] },
            "0.6": { "vector": [0, 0, 0] }
          }
        },
        "embers": {
          "scale": {
            "0.0": { "vector": [1.0, 1.0, 1.0] },
            "0.3": { "vector": [1.03, 1.25, 1.03] },
            "0.6": { "vector": [1.0, 1.0, 1.0] }
          }
        }
      }
    }
  }
}
""");

        writeText(ASSETS.resolve("geo/keg.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.keg",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2,
        "visible_bounds_offset": [0, 0.5, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "barrel", "parent": "root", "pivot": [0, 8, 0], "cubes": [
          { "origin": [-7, 0, -7], "size": [14, 16, 14], "uv": [0, 0] }
        ]},
        { "name": "hoops", "parent": "barrel", "pivot": [0, 8, 0], "cubes": [
          { "origin": [-7.5, 2, -7.5], "size": [15, 2, 15], "uv": [0, 30] },
          { "origin": [-7.5, 12, -7.5], "size": [15, 2, 15], "uv": [0, 30] }
        ]},
        { "name": "tap", "parent": "barrel", "pivot": [0, 5, -7], "cubes": [
          { "origin": [-1.5, 4, -9], "size": [3, 3, 2], "uv": [0, 48] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/keg.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.keg.idle": {
      "loop": true,
      "animation_length": 1.0,
      "bones": {
        "barrel": { "scale": { "0.0": { "vector": [1, 1, 1] } } }
      }
    },
    "animation.keg.brew": {
      "loop": true,
      "animation_length": 1.2,
      "bones": {
        "barrel": {
          "scale": {
            "0.0": { "vector": [1.0, 1.0, 1.0] },
            "0.6": { "vector": [1.03, 0.98, 1.03] },
            "1.2": { "vector": [1.0, 1.0, 1.0] }
          }
        }
      }
    },
    "animation.keg.pour": {
      "animation_length": 0.45,
      "bones": {
        "tap": {
          "rotation": {
            "0.0": { "vector": [0, 0, 0] },
            "0.2": { "vector": [-25, 0, 0] },
            "0.45": { "vector": [0, 0, 0] }
          }
        }
      }
    }
  }
}
""");

        writeText(ASSETS.resolve("geo/tavern_sign.geo.json"), """
{
  "format_version": "1.12.0",
  "minecraft:geometry": [
    {
      "description": {
        "identifier": "geometry.tavern_sign",
        "texture_width": 64,
        "texture_height": 64,
        "visible_bounds_width": 2,
        "visible_bounds_height": 2,
        "visible_bounds_offset": [0, 0.5, 0]
      },
      "bones": [
        { "name": "root", "pivot": [0, 0, 0] },
        { "name": "post", "parent": "root", "pivot": [0, 15, 0], "cubes": [
          { "origin": [-7, 14, -1], "size": [14, 2, 2], "uv": [0, 0] }
        ]},
        { "name": "plaque", "parent": "post", "pivot": [0, 14, 0], "cubes": [
          { "origin": [-7, 2, -1], "size": [14, 12, 2], "uv": [0, 8] }
        ]}
      ]
    }
  ]
}
""");

        writeText(ASSETS.resolve("animations/tavern_sign.animation.json"), """
{
  "format_version": "1.8.0",
  "animations": {
    "animation.tavern_sign.sway": {
      "loop": true,
      "animation_length": 3.0,
      "bones": {
        "plaque": {
          "rotation": {
            "0.0": { "vector": [-2.5, 0, 0] },
            "1.5": { "vector": [2.5, 0, 0] },
            "3.0": { "vector": [-2.5, 0, 0] }
          }
        }
      }
    },
    "animation.tavern_sign.closed": {
      "loop": true,
      "animation_length": 2.0,
      "bones": {}
    }
  }
}
""");
    }

    private static void writeBlockstatesAndModels() throws IOException {
        writeText(ASSETS.resolve("blockstates/tavern_threshold.json"), """
{
  "variants": {
    "facing=north": { "model": "gilded_tavern:block/tavern_threshold" },
    "facing=east":  { "model": "gilded_tavern:block/tavern_threshold", "y": 90 },
    "facing=south": { "model": "gilded_tavern:block/tavern_threshold", "y": 180 },
    "facing=west":  { "model": "gilded_tavern:block/tavern_threshold", "y": 270 }
  }
}
""");
        writeText(ASSETS.resolve("blockstates/menu_board.json"), """
{
  "variants": {
    "facing=north": { "model": "gilded_tavern:block/menu_board" },
    "facing=east":  { "model": "gilded_tavern:block/menu_board", "y": 90 },
    "facing=south": { "model": "gilded_tavern:block/menu_board", "y": 180 },
    "facing=west":  { "model": "gilded_tavern:block/menu_board", "y": 270 }
  }
}
""");

        writeText(ASSETS.resolve("models/block/tavern_threshold.json"), """
{
  "parent": "minecraft:block/block",
  "textures": {
    "mat": "gilded_tavern:block/tavern_threshold",
    "particle": "gilded_tavern:block/tavern_threshold"
  },
  "elements": [
    {
      "from": [0, 0, 0],
      "to": [16, 2, 16],
      "faces": {
        "north": { "texture": "#mat" },
        "south": { "texture": "#mat" },
        "east": { "texture": "#mat" },
        "west": { "texture": "#mat" },
        "up": { "texture": "#mat" },
        "down": { "texture": "#mat" }
      }
    }
  ]
}
""");
        writeText(ASSETS.resolve("models/block/menu_board.json"), """
{
  "parent": "minecraft:block/block",
  "textures": {
    "board": "gilded_tavern:block/menu_board",
    "particle": "gilded_tavern:block/menu_board"
  },
  "elements": [
    {
      "from": [1, 2, 13],
      "to": [15, 14, 16],
      "faces": {
        "north": { "texture": "#board" },
        "south": { "texture": "#board" },
        "east": { "texture": "#board" },
        "west": { "texture": "#board" },
        "up": { "texture": "#board" },
        "down": { "texture": "#board" }
      }
    }
  ]
}
""");

        writeText(ASSETS.resolve("models/item/tavern_threshold.json"), """
{ "parent": "gilded_tavern:block/tavern_threshold" }
""");
        writeText(ASSETS.resolve("models/item/menu_board.json"), """
{ "parent": "gilded_tavern:block/menu_board" }
""");
        writeText(ASSETS.resolve("models/item/copper_busboy_spawn_egg.json"), """
{ "parent": "minecraft:item/template_spawn_egg" }
""");

        String[] simpleItems = {
                "golden_serving_tray", "copper_busboy_key",
                "blaze_steak_cut", "miners_root_mix", "sliced_golden_apple",
                "blaze_seared_steak", "miners_roast", "golden_apple_pie",
                "dragon_breath_ale", "berry_honey_cider", "dwarven_stout"
        };
        for (String item : simpleItems) {
            writeText(ASSETS.resolve("models/item/" + item + ".json"),
                    "{\n  \"parent\": \"minecraft:item/generated\",\n  \"textures\": {\n    \"layer0\": \"gilded_tavern:item/" + item + "\"\n  }\n}\n");
        }
    }

    private static void writeTextures() throws IOException {
        save16("textures/block/tavern_threshold.png", 0xFF7A4B2A, 0xFFD9A441);
        save16("textures/block/menu_board.png", 0xFF3E2414, 0xFFE6C27A);

        save64("textures/block/dish_washer_geo.png", 0xFF5A3921, 0xFF7BAED9, false);
        save64("textures/block/dish_washer_geo_emissive.png", 0x00000000, 0xFF38BDF8, true);
        save64("textures/block/menu_board_geo.png", 0xFF3E2414, 0xFFD8AF63, false);
        save64("textures/block/menu_board_geo_emissive.png", 0x00000000, 0xFFFFD166, true);
        save64("textures/block/tavern_sign_geo_open.png", 0xFF6B3E22, 0xFF3B8C4F, false);
        save64("textures/block/tavern_sign_geo_closed.png", 0xFF6B3E22, 0xFF8C2D2D, false);
        save64("textures/block/tavern_sign_geo_emissive.png", 0x00000000, 0xFFFFC857, true);
        save64("textures/block/stove_geo.png", 0xFF3A3634, 0xFF5E5752, false);
        save64("textures/block/stove_geo_emissive.png", 0x00000000, 0xFFFF7A1A, true);
        save64("textures/block/keg_geo.png", 0xFF6B4226, 0xFF4F4B47, false);
        save64("textures/block/keg_geo_emissive.png", 0x00000000, 0xFFF59E0B, true);

        save64("textures/entity/copper_busboy.png", 0xFFC86D44, 0xFF52B788, false);
        save64("textures/entity/copper_busboy_emissive.png", 0x00000000, 0xFFFFD84D, true);
        save64("textures/entity/patron/mystery_critic.png", 0xFF2B213A, 0xFFE0B43E, false);
        save64("textures/entity/patron/mystery_critic_emissive.png", 0x00000000, 0xFFFFD23F, true);

        save16("textures/item/golden_serving_tray.png", 0xFFD99B26, 0xFFFFEA8A);
        save16("textures/item/copper_busboy_key.png", 0xFFC86D44, 0xFF52B788);
        save16("textures/item/blaze_steak_cut.png", 0xFFCC441A, 0xFFFFC13B);
        save16("textures/item/miners_root_mix.png", 0xFF8C233F, 0xFFD47B46);
        save16("textures/item/sliced_golden_apple.png", 0xFFE6B422, 0xFFFFF2A6);
        save16("textures/item/blaze_seared_steak.png", 0xFF7D2518, 0xFFFF9E2C);
        save16("textures/item/miners_roast.png", 0xFF7A4128, 0xFFD9984A);
        save16("textures/item/golden_apple_pie.png", 0xFFC28238, 0xFFFFE169);
        save16("textures/item/dragon_breath_ale.png", 0xFF7B2CBF, 0xFFE0AAFF);
        save16("textures/item/berry_honey_cider.png", 0xFFD94A56, 0xFFFFCA3A);
        save16("textures/item/dwarven_stout.png", 0xFF3E2723, 0xFFD7CCC8);
    }

    private static void save16(String relPath, int primaryArgb, int accentArgb) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Color primary = new Color(primaryArgb, true);
        Color accent = new Color(accentArgb, true);
        Color dark = primary.darker();
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                boolean border = x <= 1 || x >= 14 || y <= 1 || y >= 14;
                boolean inner = x >= 4 && x <= 11 && y >= 4 && y <= 11;
                if (border) {
                    img.setRGB(x, y, dark.getRGB());
                } else if (inner && ((x + y) % 2 == 0)) {
                    img.setRGB(x, y, accent.getRGB());
                } else {
                    img.setRGB(x, y, primary.getRGB());
                }
            }
        }
        Path out = ASSETS.resolve(relPath);
        Files.createDirectories(out.getParent());
        ImageIO.write(img, "PNG", out.toFile());
    }

    private static void save64(String relPath, int baseArgb, int accentArgb, boolean sparseEmissive) throws IOException {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        if (!sparseEmissive) {
            g.setColor(new Color(baseArgb, true));
            g.fillRect(0, 0, 64, 64);
            g.setColor(new Color(accentArgb, true));
            g.fillRect(8, 8, 16, 8);
            g.fillRect(20, 20, 12, 10);
            g.fillRect(42, 20, 8, 8);
        } else {
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(0, 0, 64, 64);
            g.setColor(new Color(accentArgb, true));
            g.fillRect(9, 11, 2, 2);
            g.fillRect(13, 11, 2, 2);
            g.fillRect(21, 22, 6, 4);
        }
        g.dispose();
        Path out = ASSETS.resolve(relPath);
        Files.createDirectories(out.getParent());
        ImageIO.write(img, "PNG", out.toFile());
    }

    private static void writeText(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }
}
