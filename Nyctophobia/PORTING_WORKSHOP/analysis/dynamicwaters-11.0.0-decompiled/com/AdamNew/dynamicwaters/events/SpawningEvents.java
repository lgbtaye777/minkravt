package com.AdamNew.dynamicwaters.events;

import com.AdamNew.dynamicwaters.HydrologyManager;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.LevelEvent.PotentialSpawns;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "dynamicwaters",
   bus = Bus.FORGE
)
public class SpawningEvents {
   @SubscribeEvent
   public static void onPotentialSpawns(PotentialSpawns event) {
      LevelAccessor level = event.getLevel();
      if (level != null) {
         Vec3 flow = HydrologyManager.getRiverFlow((double)event.getPos().m_123341_(), event.getPos().m_123342_(), (double)event.getPos().m_123343_(), null);
         if (!flow.equals(Vec3.f_82478_)) {
            try {
               Holder<Biome> riverBiome = level.m_9598_().m_175515_(Registries.f_256952_).m_246971_(Biomes.f_48208_);
               WeightedRandomList<SpawnerData> riverSpawns = ((Biome)riverBiome.m_203334_()).m_47518_().m_151798_(event.getMobCategory());
               List<SpawnerData> list = event.getSpawnerDataList();
               list.clear();

               for (SpawnerData spawnData : riverSpawns.m_146338_()) {
                  list.add(spawnData);
               }
            } catch (Exception var8) {
            }
         }
      }
   }
}
