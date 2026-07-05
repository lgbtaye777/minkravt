# Extra Features & Tweaks

This section contains some extra misc customization features which expand on existing vanilla concepts.

As of now these include

- Custom HUD Heart Textures
- Custom Leash Texture
- Conditional Pack Overlays

## Custom HUD Heart Textures

This is a feature that allows you to customize the health bar by adding empty heart textures that change depending on your current heart style.

To do so you can add a texture at the following paths

`assets/minecraft/textures/gui/sprites/polytone/heart/container_" + name + "_full.png`
and
`assets/minecraft/textures/gui/sprites/polytone/heart/container_" + name + "_half.png`

name can be one of the following: `poisoned`, `withered`, `absorbing`, `frozen`

You can also add ones for blinking hearts or hardcoded ones such as `container_withered_full_blinking` or `container_withered_hardcode_half_blinking`


## Custom Leash Texture

You can now change the texture used by the leash. Simply put any texture in `assets/minecraft/textures/entity/lead.png`. The texture can be any size but the default one is 1x24 pixels.


## Conditional Pack Overlays

**1.21.11+**

Polytone adds a new field `polytone_condition` to your pack overlays. This is similar to the NeoForge `neoforge:conditions` field which you can already use to make your overlays not load under certain conditions.

The polytone field is special as it is shared across loaders and also supports intricate logic through the use of expressions.
It supports 2 possible syntaxes, as a Json Object or as a Scripting Expression string entry.
Note that the `required_configs` and `require_mods` fields are exactly the same you can use in the json files conditions described on the main page. As a reminder that's also a way to selectively disable polytone files, the catch here is that these overlay conditions let you disable much more than that.

Here are examples for both formats; all fields are optional:


```json
{
  "polytone_condition": {
    "override": true,
    "require_config": "my_namespace:my_config",
    "require_mods": [
      "quark",
      "supplementaries",
      {
        "mod": "amendments",
        "version": "1.21-1.0.0"
      },
      {
        "mod": "jei",
        "version": "[1.19-1.0.0, 1.20-2.0.0)"
      }
    ]
  }
}
```

The `override` field determines if the result of the minecraft version ranges should be overwritten or not.

The `require_config` field references a [Polytone Config](https://github.com/MehVahdJukaar/polytone/wiki/Polytone-Configs) by ID. These are special configs that can be defined and used in the mod config screen.

Or with an expression (shown directly inside a pack overlay).

```json
{
  "overlays": {
    "entries": [
      {
        "directory": "my_overlay_folder",
        "polytone_condition": "dateYear() == 2026 && condition('my_pack:my_condition') && !modLoaded('randomium')"
      }
    ]
  }
}
```
