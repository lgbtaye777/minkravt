# Item Modifiers

With these files you'll be ableto modify some visual property of an Item. These include:

- Item Rarity
- Tooltips
- Durability Bar Color
- Item Tint
- Custom Item Moedels
- Worn (armor) models
- Other NeoForge client item extensions (armor tint/texture, arm pose, scope overlay, dropped item behaviour)

## Getting Started

To start you'll do exactly what you did with _Block Properties Modifiers_.

Here too you'll need a `.json` and or a `.png` file in the `/item_modifiers` subfolder.
(If only a png is added this will be assigned to the Item Tint property)

First you'll need to create a `.json` file in your resource pack folder in `assets/[item namespace]/polytone/item_modifiers/[item name].json`.

Say for example the block you want to edit is `supplementaries:quiver`, then the file will be `assets/supplementaries/polytone/item_modifiers/quiver.json`

### Explicit targeting

Alternatively, if you want to manually specify your targets items or need to target more than one, you can place this json in `assets/[your pack namespace]/polytone/item_modifiers/[some name].json` (Any path will work but this is recommended to avoid overwriting Implicit defined targets).
Useful if you want yo modify more than 1 target for the same json.

Then you can add the `targets` field containing a list of valid item ids to the json as follows:

```json
{
   "targets": ["minecraft:emerald", "minecraft:iron_ingot"]
}
```

### Json Format

Once you have your _Item Modifier_ json file you can add many attributes to it.

|parameter | explanation |
|--|--|
|`colormap`| A `Colormap` to be used for item model tint. Needs a model with `tint_index`|
|`bar_color`| A `Colormap` to be used for item durability bar color |
|`rarity`| Rairty of the item. Can be `common`, `uncommon`, `rare`, `epic` |
|`tooltips`| A list of `Components` or components with positions to be added to tooltips|
|`removed_tooltips`| A list of Regex Strings that will be used to figure out which components to remove|
|`custom_models`| A list of Custom Item Models. Check out the related wiki page for more info |
|`worn_model`| A model to render when the item is worn as armor. Inline, or a reference to a `custom_models` entry. See [Worn Models](#worn-models) |
|`armor_tint`| A `Colormap` used to tint the worn armor layers (NeoForge only) |
|`armor_texture`| A texture id (`namespace:path`) used for the worn armor layers (NeoForge only) |
|`arm_pose`| Forces the player arm pose while holding the item, e.g. `item`, `block`, `bow_and_arrow`, `crossbow_hold`, `spyglass`, `toot_horn`, `spear` (NeoForge only) |
|`scope_overlay`| Override for the spyglass-style fullscreen scope overlay texture (NeoForge only) |
|`bob_as_entity`| Whether the dropped item bobs up and down. Boolean (NeoForge only) |
|`spread_as_entity`| Whether stacked dropped items spread apart on the ground. Boolean (NeoForge only) |

As usual all parameters are optional.

> Only `worn_model` works on both loaders. The remaining hooks rely on NeoForge's `IClientItemExtensions` and are ignored on Fabric.

Here's an example:

```json
{
  "colormap": "foliage_color",
  "bar_color": "damage",
  "rarity": "epic",
  "tooltips": [
    {
      "italic": true,
      "color": "green",
      "text": "Some Text"
    },
    {
      "position": 3,
      "component": {
         "bold": true,
         "color": "red",
         "text": "Some Other Text"
       },
    }
  ],
  "remove_tooltips": [
    "minecraft\\:"
  ]
}
```

In this example we are giving that item tint the existing `foliage_color` colormap.
As for the `bar_color` we are creating a new `Colormap` with the builit-in type of `damage` (see [Colormaps section](https://github.com/MehVahdJukaar/polytone/wiki/Colormaps)) which will sample a colormap texture exactly in the same way that normal durability color does, so from 0 at no damage to 1 at max damage.
For tooltips we are adding a simple tooltip line and removing all the ones that contain the keyword "minecraft:"

## Colormaps
When adding Tint or Bar Colormaps you can, as usual, reference existing previously defined Colormaps like in the example above.

If you want, as in other places, you can also inline a colormap definition (read about them in their own as well as the Block Modifiers pages).

When inlining, similarly to what was done in block modifiers, you'll have to place a texture file in the same path as the .json file.

Its name will have to be `[json_name].png` and or `[json_name]_bar.png`, depending on the colormaps that you added. When just adding one of the two, adding a single texture called `[json_name].png` will aslo work.

Also note that if you DONT add a json at all and just add a .png texture, like in Block and Fluid Modifiers, a modifier will be implicitly created using the default colormap type. Caveat is that in this case instead of `biome_sample` like it was used for blocks, the `damage` type will be used for the `bar_colormap` field (same behavior as vanilla durability bar, read about it on the Colormaps section)

## Worn Models

The `worn_model` field lets an item render an arbitrary entity model when it is worn as armor (helmet, chestplate, leggings, boots). The model is baked as a vanilla `HumanoidModel`, so it is automatically posed with the wearer (walking, crouching, baby scaling, etc.).

> Because it is a `HumanoidModel`, the model **must** declare all six humanoid bones — `head` (with a `hat` child), `body`, `right_arm`, `left_arm`, `right_leg`, `left_leg` — even empty ones, or the bake will fail.

### Referencing a registered model

Models can be registered as their own files inside `assets/[namespace]/polytone/custom_models/[name].json`. These are baked through the game's entity model pipeline, so model replacing mods like **EMF (Entity Model Features)** can hook them.

`assets/mypack/polytone/custom_models/wizard_robe.json`

```json
{
  "texture_size": [64, 32],
  "bones": {
    "head": {
      "cubes": [
        { "origin": [-4, -8, -4], "size": [8, 8, 8], "uv": [0, 0], "inflate": 1.0 }
      ],
      "children": {
        "hat": {
          "cubes": [
            { "origin": [-4, -8, -4], "size": [8, 8, 8], "uv": [32, 0], "inflate": 1.5 }
          ]
        }
      }
    },
    "body": {
      "cubes": [
        { "origin": [-4, 0, -2], "size": [8, 12, 4], "uv": [16, 16], "inflate": 1.0 }
      ]
    },
    "right_arm": {
      "pose": { "offset": [-5, 2, 0] },
      "cubes": [ { "origin": [-3, -2, -2], "size": [4, 12, 4], "uv": [40, 16], "inflate": 1.0 } ]
    },
    "left_arm": {
      "pose": { "offset": [5, 2, 0] },
      "cubes": [ { "origin": [-1, -2, -2], "size": [4, 12, 4], "uv": [40, 16], "inflate": 1.0, "mirror": true } ]
    },
    "right_leg": { "pose": { "offset": [-1.9, 12, 0] } },
    "left_leg":  { "pose": { "offset": [1.9, 12, 0] } }
  }
}
```

Then reference it from the item modifier:

`assets/mypack/polytone/item_modifiers/wizard_robe.json`

```json
{
  "targets": "minecraft:leather_chestplate",
  "worn_model": {
    "model": "mypack:wizard_robe",
    "layer_type": "humanoid"
  }
}
```

### Inlining a model

Instead of a string reference you can place the model definition directly in `model`. Inline models are baked directly and are **not** visible to EMF, so use a reference if you need EMF compatibility.

```json
{
  "targets": ["minecraft:iron_helmet", "minecraft:golden_helmet"],
  "worn_model": {
    "model": {
      "texture_size": [64, 32],
      "bones": {
        "head": {
          "children": {
            "hat": {
              "cubes": [ { "origin": [-4.5, -9.5, -4.5], "size": [9, 3, 9], "uv": [0, 0] } ]
            }
          }
        },
        "body": {}, "right_arm": {}, "left_arm": {}, "right_leg": {}, "left_leg": {}
      }
    }
  }
}
```

### Fields

- `model`: either a string id pointing at a `custom_models` entry, or an inline model definition.
- `layer_type`: which armor layer this applies to. Optional, defaults to `humanoid`. Use `humanoid_leggings` for the leggings piece.

The model definition itself uses these fields:

| field | explanation |
|--|--|
|`texture_size`| `[width, height]` of the model texture. Defaults to `[64, 32]` |
|`bones`| Map of bone name to bone. Top level bones must be the six humanoid bones |

Each bone:

| field | explanation |
|--|--|
|`pose`| `{ "offset": [x,y,z], "rotation": [x,y,z] }` — rotation is in **degrees**. Optional |
|`cubes`| List of boxes (see below). Optional |
|`children`| Nested bones, same format (recursive). Optional |

Each cube:

| field | explanation |
|--|--|
|`origin`| `[x,y,z]` corner of the box (vanilla `addBox` origin) |
|`size`| `[x,y,z]` size of the box |
|`uv`| `[u,v]` texture offset. Defaults to `[0,0]` |
|`inflate`| Outward inflation of the box. Defaults to `0` |
|`mirror`| Whether to mirror the texture. Defaults to `false` |

## Other Client Extensions (NeoForge only, if needed on fabric request them to me)

On NeoForge these extra fields drive the matching `IClientItemExtensions` hooks. They are ignored on Fabric.

```json
{
  "targets": "minecraft:netherite_chestplate",
  "armor_tint": "foliage_color",
  "armor_texture": "mypack:textures/models/armor/custom.png",
  "arm_pose": "spyglass",
  "scope_overlay": "mypack:textures/misc/custom_scope.png",
  "bob_as_entity": false,
  "spread_as_entity": false
}
```

- `armor_tint` is a `Colormap` (same as `bar_color`), sampled per armor layer.
- `armor_texture` replaces the texture used for every worn armor layer of the item.
- `arm_pose` forces the holding pose; values match the vanilla `ArmPose` names lowercased.
- `scope_overlay` replaces the fullscreen overlay drawn while aiming (spyglass-style items).
- `bob_as_entity` / `spread_as_entity` control how the item behaves as a dropped entity.
