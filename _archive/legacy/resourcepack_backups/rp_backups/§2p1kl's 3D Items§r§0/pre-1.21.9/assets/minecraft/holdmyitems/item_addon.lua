global.axolotl_anim = 0.001;
global.pufferfish_anim = 0.001;
global.salmon_anim = 0.001;
global.cod_anim = 0.001;
global.tadpole_anim = 0.001;
global.liquid_anim = 0.001;
global.tropical_fish_anim = 0.001;

local hand = bl and 1 or -1

if (
        I:isOf(item, Items:get("minecraft:bucket")) or
                I:isOf(item, Items:get("minecraft:water_bucket")) or
                I:isOf(item, Items:get("minecraft:cod_bucket")) or
                I:isOf(item, Items:get("minecraft:axolotl_bucket")) or
                I:isOf(item, Items:get("minecraft:salmon_bucket")) or
                I:isOf(item, Items:get("minecraft:tropical_fish_bucket")) or
                I:isOf(item, Items:get("minecraft:pufferfish_bucket")) or
                I:isOf(item, Items:get("minecraft:tadpole_bucket")) or
                I:isOf(item, Items:get("minecraft:lava_bucket")) or
                I:isOf(item, Items:get("minecraft:powder_snow_bucket")) or
                I:isOf(item, Items:get("minecraft:milk_bucket")) or
                I:isOf(item, Items:get("minecraft:milk_bucket_eating"))
) then
    M:moveX(matrices, 0.134 * hand)
    M:moveY(matrices, 0.02)
    M:moveZ(matrices, -0.146)
    M:rotateX(matrices, 14)
    M:scale(matrices, 0.9, 0.9, 0.9)
end

if (
        I:isOf(item, Items:get("minecraft:creeper_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:guster_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:mojang_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:flow_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:field_masoned_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:bordure_indented_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:flower_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:globe_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:piglin_banner_pattern")) or
                I:isOf(item, Items:get("minecraft:skull_banner_pattern"))
) then
    M:moveX(matrices, 0 * hand)
    M:moveY(matrices, -0.326)
    M:moveZ(matrices, 0.024)
    M:rotateX(matrices, -87.8)
    M:rotateY(matrices, 0 * hand)
    M:rotateZ(matrices, 0 * hand)
end

if (
                I:isOf(item, Items:get("minecraft:stick")) or
                I:isOf(item, Items:get("minecraft:debug_stick")) or
                I:isOf(item, Items:get("minecraft:brush")) or
                I:isOf(item, Items:get("minecraft:brush_brushing_0")) or
                I:isOf(item, Items:get("minecraft:brush_brushing_1")) or
                I:isOf(item, Items:get("minecraft:brush_brushing_2")) or
                I:isOf(item, Items:get("minecraft:mace"))
) then
    M:scale(matrices, 0.85, 0.85, 0.85)

end

if (
        I:isOf(item, Items:get("minecraft:totem_of_undying"))
) then
    M:moveX(matrices, -0.044 * hand)
    M:moveY(matrices, 0.028)
    M:moveZ(matrices, 0)
    M:rotateX(matrices, -108)
    M:rotateY(matrices, 32 * hand)
    M:rotateZ(matrices, 116 * hand)
end

if (
        I:isOf(item, Items:get("minecraft:netherite_helmet")) or
        I:isOf(item, Items:get("minecraft:diamond_helmet")) or
        I:isOf(item, Items:get("minecraft:golden_helmet")) or
        I:isOf(item, Items:get("minecraft:iron_helmet")) or
        I:isOf(item, Items:get("minecraft:copper_helmet")) or
        I:isOf(item, Items:get("minecraft:chainmail_helmet")) or
        I:isOf(item, Items:get("minecraft:leather_helmet"))
    ) then
    M:moveX(matrices, 0.084 * hand)
    M:moveY(matrices, 0.07)
    M:moveZ(matrices, -0.14)
    M:rotateX(matrices, -121.8)
    M:rotateY(matrices, 8 * hand)
    M:rotateZ(matrices, 148 * hand)
end

if (
        I:isOf(item, Items:get("minecraft:netherite_chestplate")) or
        I:isOf(item, Items:get("minecraft:diamond_chestplate")) or
        I:isOf(item, Items:get("minecraft:golden_chestplate")) or
        I:isOf(item, Items:get("minecraft:iron_chestplate")) or
        I:isOf(item, Items:get("minecraft:copper_chestplate")) or
        I:isOf(item, Items:get("minecraft:chainmail_chestplate")) or
        I:isOf(item, Items:get("minecraft:leather_chestplate")) or
        I:isOf(item, Items:get("minecraft:elytra"))
    ) then
    M:moveX(matrices, 0 * hand)
    M:moveY(matrices, -0.326)
    M:moveZ(matrices, 0.024)
    M:rotateX(matrices, -87.8)
    M:rotateY(matrices, 0 * hand)
    M:rotateZ(matrices, 0 * hand)
end

if (
        I:isOf(item, Items:get("minecraft:netherite_leggings")) or
        I:isOf(item, Items:get("minecraft:diamond_leggings")) or
        I:isOf(item, Items:get("minecraft:golden_leggings")) or
        I:isOf(item, Items:get("minecraft:iron_leggings")) or
        I:isOf(item, Items:get("minecraft:copper_leggings")) or
        I:isOf(item, Items:get("minecraft:chainmail_leggings")) or
        I:isOf(item, Items:get("minecraft:leather_leggings"))
    ) then
    M:moveX(matrices, 0 * hand)
    M:moveY(matrices, -0.326)
    M:moveZ(matrices, 0.044)
    M:rotateX(matrices, -87.8)
    M:rotateY(matrices, 0 * hand)
    M:rotateZ(matrices, 0 * hand)
end

if (
        I:isOf(item, Items:get("minecraft:netherite_boots")) or
        I:isOf(item, Items:get("minecraft:diamond_boots")) or
        I:isOf(item, Items:get("minecraft:golden_boots")) or
        I:isOf(item, Items:get("minecraft:iron_boots")) or
        I:isOf(item, Items:get("minecraft:copper_boots")) or
        I:isOf(item, Items:get("minecraft:chainmail_boots")) or
        I:isOf(item, Items:get("minecraft:leather_boots"))
    ) then
    M:moveX(matrices, 0 * hand)
    M:moveY(matrices, 0.2)
    M:moveZ(matrices, 0.2)
    M:rotateX(matrices, -60)
    M:rotateY(matrices, 0 * hand)
    M:rotateZ(matrices, 0 * hand)
end

if  (
        I:isOf(item, Items:get("minecraft:shears"))
) then
    if bl then
    M:moveX(matrices, 0)
    M:moveY(matrices, 0)
    M:moveZ(matrices, 0)
    M:rotateX(matrices, 0)
    M:rotateY(matrices, 0)
    M:rotateZ(matrices, -50)
    else
    M:moveX(matrices, 0)
    M:moveY(matrices, 0)
    M:moveZ(matrices, 0)
    M:rotateX(matrices, 10)
    M:rotateY(matrices, -10)
    M:rotateZ(matrices, -50)
    end
end

if (
I:isOf(item, Items:get("minecraft:turtle_helmet"))
    ) then
    M:moveX(matrices, 0.084 * hand)
    M:moveY(matrices, -0.02)
    M:moveZ(matrices, -0.14)
    M:rotateX(matrices, -121.8)
    M:rotateY(matrices, 8 * hand)
    M:rotateZ(matrices, 148 * hand)
end