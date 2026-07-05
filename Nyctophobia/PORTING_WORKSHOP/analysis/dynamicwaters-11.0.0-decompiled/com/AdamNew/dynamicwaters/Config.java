package com.AdamNew.dynamicwaters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.registries.ForgeRegistries;

public class Config {
   public static final Builder BUILDER = new Builder();
   public static final ForgeConfigSpec SPEC = BUILDER.build();
   public static final DoubleValue PLAYER_SPEED = BUILDER.comment("Flow speed multiplier for players in the river.")
      .defineInRange("playerSpeed", 0.2, 0.0, 10.0);
   public static final DoubleValue ANIMAL_SPEED = BUILDER.comment(
         "Flow speed multiplier for animals. Note: Animals have strong swimming AI, you may want to decrease this."
      )
      .defineInRange("animalSpeed", 0.1, 0.0, 10.0);
   public static final DoubleValue WATER_MOB_SPEED = BUILDER.comment(
         "Flow speed multiplier for water animals (squids, fishes, dolphins). Set to 0 to prevent them from being swept away when their AI pauses."
      )
      .defineInRange("waterMobSpeed", 0.0, 0.0, 10.0);
   public static final DoubleValue ITEM_SPEED = BUILDER.comment("Flow speed multiplier for dropped items.").defineInRange("itemSpeed", 0.2, 0.0, 10.0);
   public static final DoubleValue DEFAULT_SPEED = BUILDER.comment("Flow speed multiplier for generic unidentified entities.")
      .defineInRange("defaultSpeed", 0.1, 0.0, 10.0);
   public static final ConfigValue<List<? extends String>> CUSTOM_SPEEDS = BUILDER.comment(
         "Custom flow speeds for specific entities. Format: modid:name=speed (Example: minecraft:pig=0.8 or alexmobs:bird=0.0)"
      )
      .defineListAllowEmpty(
         Collections.singletonList("customEntitySpeeds"), () -> List.of("minecraft:warden=1.0"), o -> o instanceof String && ((String)o).contains("=")
      );
   public static final BooleanValue ENABLE_RIVER_PARTICLES = BUILDER.comment("Enable custom bubble particles in rivers.").define("enableRiverParticles", true);
   public static final IntValue RIVER_PARTICLE_DENSITY = BUILDER.comment("Spawn rate of river particles. Higher = fewer particles (1 in X blocks per tick).")
      .defineInRange("riverParticleDensity", 7, 1, 100);
   public static final BooleanValue ENABLE_RIVER_VISUAL_FLOW = BUILDER.comment(
         "Enable visual flowing texture for rivers. If false, water looks stationary but still pushes entities. This idea is to be compatible with Physics Mod. After changing this setting, please click F3+T to reload."
      )
      .define("enableRiverVisualFlow", true);
   public static final IntValue NORMAL_RIVER_TUNNEL_HEIGHT = BUILDER.comment(
         "The height of underground tunnels carved by normal meandering rivers. Increase for larger caves. (Default: 14)"
      )
      .defineInRange("normalRiverTunnelHeight", 16, 5, 50);
   public static final IntValue MOUNTAIN_RIVER_TUNNEL_HEIGHT = BUILDER.comment(
         "The height of underground tunnels carved by mountain rivers. Increase for larger caves. (Default: 9)"
      )
      .defineInRange("mountainRiverTunnelHeight", 9, 5, 50);
   public static final ConfigValue<List<? extends String>> BIOME_BLACKLIST = BUILDER.comment(
         "List of biome IDs that will be treated like oceans by Dynamic Waters: no river flow and no river carving.\nUse the full biome resource location, e.g. minecraft:warm_ocean or mymod:dead_sea.\nSupports wildcard suffixes when the entry ends with '*', e.g. mymod:*"
      )
      .defineListAllowEmpty(Collections.singletonList("biomeBlacklist"), () -> List.of(), o -> o instanceof String);
   public static final BooleanValue ENABLE_RIVER_SOUND = BUILDER.comment("Enable the ambient flowing sound for rivers.").define("enableRiverSound", true);
   public static final BooleanValue SHOW_WELCOME_MESSAGE = BUILDER.comment("Show the welcome message when joining the world.")
      .define("showWelcomeMessage", true);
   public static final BooleanValue DISABLE_TECTONIC_UNDERGROUND_RIVERS = BUILDER.comment(
         "Automatically disable underground rivers from the Tectonic mod to improve performance and compatibility with Dynamic Waters."
      )
      .define("disableTectonicUndergroundRivers", true);
   public static final DoubleValue MOUNTAIN_RIVER_BASE_WIDTH = BUILDER.comment(
         "The base channel width of main mountain rivers. (Default: 4.0)\nWARNING: Each degree of branches must have a progressively smaller width by at least 1.0 block\n(e.g., Main Mountain River = 3.5, 1st Degree = 2.5, 2nd/3rd Degree = 1.5).\nOtherwise, the pathfinder will misclassify and shorten the river network.\nA Minecraft restart is REQUIRED after changing these values."
      )
      .defineInRange("mountainRiverBaseWidth", 4.0, 0.1, 20.0);
   public static final DoubleValue MOUNTAIN_RIVER_RANDOM_WIDTH = BUILDER.comment("The random additional channel width of main mountain rivers. (Default: 1.5)")
      .defineInRange("mountainRiverRandomWidth", 1.5, 0.0, 10.0);
   public static final DoubleValue BRANCH_1ST_DEGREE_BASE_WIDTH = BUILDER.comment(
         "The base channel width of 1st degree mountain river branches. (Default: 2.5)\nMust be smaller than mountainRiverBaseWidth by at least 1.0 block.\nA Minecraft restart is REQUIRED after changing these values."
      )
      .defineInRange("branch1stDegreeBaseWidth", 2.5, 0.1, 20.0);
   public static final DoubleValue BRANCH_1ST_DEGREE_RANDOM_WIDTH = BUILDER.comment(
         "The random additional channel width of 1st degree mountain river branches. (Default: 1.0)"
      )
      .defineInRange("branch1stDegreeRandomWidth", 1.0, 0.0, 10.0);
   public static final DoubleValue BRANCH_2ND_DEGREE_BASE_WIDTH = BUILDER.comment(
         "The base channel width of 2nd/3rd degree mountain river branches. (Default: 1.5)\nMust be smaller than branch1stDegreeBaseWidth by at least 1.0 block.\nA Minecraft restart is REQUIRED after changing these values."
      )
      .defineInRange("branch2ndDegreeBaseWidth", 1.5, 0.1, 20.0);
   public static final DoubleValue BRANCH_2ND_DEGREE_RANDOM_WIDTH = BUILDER.comment(
         "The random additional channel width of 2nd/3rd degree mountain river branches. (Default: 0.5)"
      )
      .defineInRange("branch2ndDegreeRandomWidth", 0.5, 0.0, 10.0);
   private static List<? extends String> lastCustomSpeedsStr = null;
   private static final Map<String, Double> parsedCustomSpeeds = new ConcurrentHashMap<>();
   private static final Map<TagKey<EntityType<?>>, Double> parsedTagSpeeds = new ConcurrentHashMap<>();
   private static volatile List<? extends String> lastBiomeBlacklistRaw = null;
   private static volatile Set<String> parsedBiomeExact = Collections.emptySet();
   private static volatile List<String> parsedBiomeWildcardPrefixes = Collections.emptyList();

   private static void updateBiomeBlacklist() {
      List<? extends String> current = (List<? extends String>)BIOME_BLACKLIST.get();
      if (current != lastBiomeBlacklistRaw) {
         lastBiomeBlacklistRaw = current;
         Set<String> exact = new HashSet<>();
         List<String> prefixes = new ArrayList<>();
         if (current != null) {
            for (String entry : current) {
               String trimmed = entry.trim();
               if (trimmed.endsWith("*")) {
                  prefixes.add(trimmed.substring(0, trimmed.length() - 1));
               } else if (!trimmed.isEmpty()) {
                  exact.add(trimmed);
               }
            }
         }

         parsedBiomeExact = Collections.unmodifiableSet(exact);
         parsedBiomeWildcardPrefixes = Collections.unmodifiableList(prefixes);
      }
   }

   public static boolean isBiomeBlacklisted(ResourceLocation biomeId) {
      if (biomeId == null) {
         return false;
      } else {
         updateBiomeBlacklist();
         String idStr = biomeId.toString();
         if (parsedBiomeExact.contains(idStr)) {
            return true;
         } else {
            for (String prefix : parsedBiomeWildcardPrefixes) {
               if (idStr.startsWith(prefix)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static boolean isBiomeBlacklisted(Holder<Biome> biomeHolder) {
      if (biomeHolder == null) {
         return false;
      } else {
         ResourceLocation id = biomeHolder.m_203543_().<ResourceLocation>map(ResourceKey::m_135782_).orElse(null);
         return isBiomeBlacklisted(id);
      }
   }

   private static void updateCustomSpeeds() {
      List<? extends String> currentList = (List<? extends String>)CUSTOM_SPEEDS.get();
      if (currentList != lastCustomSpeedsStr) {
         parsedCustomSpeeds.clear();
         parsedTagSpeeds.clear();
         if (currentList != null) {
            for (String entry : currentList) {
               String[] split = entry.split("=");
               if (split.length == 2) {
                  try {
                     String key = split[0].trim();
                     double val = Double.parseDouble(split[1].trim());
                     if (key.startsWith("#")) {
                        String tagName = key.substring(1);
                        ResourceLocation resLoc = new ResourceLocation(tagName);
                        TagKey<EntityType<?>> tag = TagKey.m_203882_(Registries.f_256939_, resLoc);
                        parsedTagSpeeds.put(tag, val);
                     } else {
                        parsedCustomSpeeds.put(key, val);
                     }
                  } catch (Exception var10) {
                  }
               }
            }
         }

         lastCustomSpeedsStr = currentList;
      }
   }

   public static double getFlowMultiplierForEntity(Entity entity) {
      if (entity == null) {
         return (Double)DEFAULT_SPEED.get();
      } else {
         updateCustomSpeeds();
         ResourceLocation rl = ForgeRegistries.ENTITY_TYPES.getKey(entity.m_6095_());
         if (rl != null) {
            String entityId = rl.toString();
            if (parsedCustomSpeeds.containsKey(entityId)) {
               return parsedCustomSpeeds.get(entityId);
            }
         }

         for (Entry<TagKey<EntityType<?>>, Double> entry : parsedTagSpeeds.entrySet()) {
            if (entity.m_6095_().m_204039_(entry.getKey())) {
               return entry.getValue();
            }
         }

         if (entity instanceof Player) {
            return (Double)PLAYER_SPEED.get();
         } else if (entity instanceof ItemEntity) {
            return (Double)ITEM_SPEED.get();
         } else if (entity instanceof WaterAnimal || entity instanceof Axolotl) {
            return (Double)WATER_MOB_SPEED.get();
         } else {
            return entity instanceof Animal ? (Double)ANIMAL_SPEED.get() : (Double)DEFAULT_SPEED.get();
         }
      }
   }

   static {
      BUILDER.push("River Flow Speeds");
      BUILDER.pop();
      BUILDER.push("Visuals");
      BUILDER.pop();
      BUILDER.push("Generation");
      BUILDER.push("Mountain River Widths (EXPERIMENTAL)");
      BUILDER.pop();
      BUILDER.pop();
      BUILDER.push("Sounds");
      BUILDER.pop();
      BUILDER.push("General");
      BUILDER.pop();
   }
}
