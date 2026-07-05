package com.AdamNew.dynamicwaters;

import com.AdamNew.dynamicwaters.command.LocateRiverCommand;
import com.AdamNew.dynamicwaters.command.LocateRiverTerrainCommand;
import com.AdamNew.dynamicwaters.network.ModNetwork;
import com.AdamNew.dynamicwaters.network.SyncMountainRiversPacket;
import com.AdamNew.dynamicwaters.network.SyncSeedPacket;
import com.AdamNew.dynamicwaters.registry.ModBlocks;
import com.AdamNew.dynamicwaters.registry.ModFluids;
import com.AdamNew.dynamicwaters.registry.ModParticles;
import com.AdamNew.dynamicwaters.registry.ModSounds;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.level.ChunkWatchEvent.Watch;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod("dynamicwaters")
public class DynamicWaters {
   public static final String MODID = "dynamicwaters";
   public static final DeferredRegister<Codec<? extends DensityFunction>> DENSITY_FUNCTIONS = DeferredRegister.create(Registries.f_256746_, "dynamicwaters");
   public static final RegistryObject<Codec<FractalRiverFunction>> FRACTAL_RIVER = DENSITY_FUNCTIONS.register("fractal_river", () -> FractalRiverFunction.CODEC);

   public DynamicWaters() {
      IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
      ModLoadingContext.get().registerConfig(Type.COMMON, Config.SPEC);
      ModBlocks.BLOCKS.register(modEventBus);
      ModFluids.FLUIDS.register(modEventBus);
      ModParticles.PARTICLE_TYPES.register(modEventBus);
      ModSounds.SOUND_EVENTS.register(modEventBus);
      DENSITY_FUNCTIONS.register(modEventBus);
      MinecraftForge.EVENT_BUS.register(this);
      ModNetwork.register();
      if ((Boolean)Config.DISABLE_TECTONIC_UNDERGROUND_RIVERS.get()) {
         this.disableTectonicUndergroundRivers();
      }
   }

   private void disableTectonicUndergroundRivers() {
      try {
         Path configPath = FMLPaths.CONFIGDIR.get().resolve("tectonic.json");
         if (Files.exists(configPath)) {
            String jsonContent = new String(Files.readAllBytes(configPath), StandardCharsets.UTF_8);
            JsonObject jsonObject = JsonParser.parseString(jsonContent).getAsJsonObject();
            if (jsonObject.has("continents")) {
               JsonObject continents = jsonObject.getAsJsonObject("continents");
               if (continents.has("underground_rivers") && continents.get("underground_rivers").getAsBoolean()) {
                  continents.addProperty("underground_rivers", false);
                  Gson gson = new GsonBuilder().setPrettyPrinting().create();
                  Files.write(configPath, gson.toJson(jsonObject).getBytes(StandardCharsets.UTF_8));
                  System.out.println("[Dynamic Waters] Successfully disabled Tectonic underground rivers for performance.");
               }
            }
         }
      } catch (Exception var6) {
         System.err.println("[Dynamic Waters] Failed to modify tectonic config: " + var6.getMessage());
      }
   }

   @SubscribeEvent
   public void onRegisterCommands(RegisterCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)Commands.m_82127_("dynamicwaters")
               .then(
                  Commands.m_82127_("disableWelcome")
                     .executes(
                        context -> {
                           Config.SHOW_WELCOME_MESSAGE.set(false);
                           Config.SHOW_WELCOME_MESSAGE.save();
                           ((CommandSourceStack)context.getSource())
                              .m_288197_(() -> Component.m_237113_("§aDynamic Waters welcome message has been disabled for future worlds."), false);
                           return 1;
                        }
                     )
               )
         );
   }

   @SubscribeEvent
   public void onPlayerJoin(PlayerLoggedInEvent event) {
      if ((Boolean)Config.SHOW_WELCOME_MESSAGE.get() && event.getEntity() instanceof ServerPlayer player) {
         player.m_213846_(Component.m_237113_("§3===================================="));
         player.m_213846_(Component.m_237113_("§b§lWelcome to Dynamic Waters!"));
         player.m_213846_(Component.m_237119_());
         player.m_213846_(
            Component.m_237113_(
               "§7Thank you for installing the mod. I hope you enjoy the new, sprawling river networks as they carve their way through your world!"
            )
         );
         player.m_213846_(Component.m_237119_());
         player.m_213846_(Component.m_237113_("§7Don't forget to check out the mod's config file to customize river flow and visuals to your liking."));
         player.m_213846_(Component.m_237119_());
         player.m_213846_(Component.m_237113_("§fIf you encounter any bugs, crashes, or have suggestions, please join our Discord server:"));
         player.m_213846_(
            Component.m_237113_("§9§nhttps://discord.gg/s6XMKJtEN5")
               .m_130938_(
                  style -> style.m_131142_(new ClickEvent(Action.OPEN_URL, "https://discord.gg/s6XMKJtEN5"))
                        .m_131144_(new HoverEvent(net.minecraft.network.chat.HoverEvent.Action.f_130831_, Component.m_237113_("§9Click to join Discord")))
               )
         );
         player.m_213846_(Component.m_237119_());
         player.m_213846_(Component.m_237113_("§e§oNote: Dynamic Waters is under active development. Some bugs may still occur."));
         player.m_213846_(Component.m_237113_("§6After updating to a new version, creating a new world is highly recommended."));
         player.m_213846_(Component.m_237119_());
         player.m_213846_(Component.m_237113_("§aEnjoy your adventure!"));
         player.m_213846_(Component.m_237113_("§3===================================="));
         player.m_213846_(Component.m_237119_());
         player.m_213846_(
            Component.m_237113_("§c[Click here to disable this message]")
               .m_130938_(
                  style -> style.m_131142_(new ClickEvent(Action.RUN_COMMAND, "/dynamicwaters disableWelcome"))
                        .m_131144_(new HoverEvent(net.minecraft.network.chat.HoverEvent.Action.f_130831_, Component.m_237113_("§cDisable welcome message")))
               )
         );
      }
   }

   @EventBusSubscriber(
      modid = "dynamicwaters",
      bus = Bus.MOD
   )
   public static class ModEventBusEvents {
      @SubscribeEvent
      public static void addPackFinders(AddPackFindersEvent event) {
         if (event.getPackType() == PackType.SERVER_DATA) {
            Path pathRivers = ModList.get().getModFileById("dynamicwaters").getFile().findResource(new String[]{"resourcepacks", "dynamicwaters_rivers"});
            Pack packRivers = Pack.m_245429_(
               "dynamicwaters_rivers",
               Component.m_237113_("Dynamic Waters Rivers Override"),
               true,
               name -> new PathPackResources(name, pathRivers, true),
               PackType.SERVER_DATA,
               Position.TOP,
               PackSource.f_10528_
            );
            if (packRivers != null) {
               event.addRepositorySource(infoConsumer -> infoConsumer.accept(packRivers));
            }

            if (ModList.get().isLoaded("tectonic")) {
               Path pathTectonic = ModList.get()
                  .getModFileById("dynamicwaters")
                  .getFile()
                  .findResource(new String[]{"resourcepacks", "dynamicwaters_tectonic"});
               Pack packTectonic = Pack.m_245429_(
                  "dynamicwaters_tectonic",
                  Component.m_237113_("Dynamic Waters Tectonic Compat"),
                  true,
                  name -> new PathPackResources(name, pathTectonic, true),
                  PackType.SERVER_DATA,
                  Position.TOP,
                  PackSource.f_10528_
               );
               if (packTectonic != null) {
                  event.addRepositorySource(infoConsumer -> infoConsumer.accept(packTectonic));
               }
            }

            if (ModList.get().isLoaded("mr_lithosphere")) {
               Path pathLithosphere = ModList.get()
                  .getModFileById("dynamicwaters")
                  .getFile()
                  .findResource(new String[]{"resourcepacks", "dynamicwaters_lithosphere"});
               Pack packLithosphere = Pack.m_245429_(
                  "dynamicwaters_lithosphere",
                  Component.m_237113_("Dynamic Waters Lithosphere Compat"),
                  true,
                  name -> new PathPackResources(name, pathLithosphere, true),
                  PackType.SERVER_DATA,
                  Position.TOP,
                  PackSource.f_10528_
               );
               if (packLithosphere != null) {
                  event.addRepositorySource(infoConsumer -> infoConsumer.accept(packLithosphere));
               }
            }

            if (ModList.get().isLoaded("larion")) {
               Path pathLarion = ModList.get().getModFileById("dynamicwaters").getFile().findResource(new String[]{"resourcepacks", "dynamicwaters_larion"});
               Pack packLarion = Pack.m_245429_(
                  "dynamicwaters_larion",
                  Component.m_237113_("Dynamic Waters Larion Compat"),
                  true,
                  name -> new PathPackResources(name, pathLarion, true),
                  PackType.SERVER_DATA,
                  Position.TOP,
                  PackSource.f_10528_
               );
               if (packLarion != null) {
                  event.addRepositorySource(infoConsumer -> infoConsumer.accept(packLarion));
               }
            }
         }
      }
   }

   @EventBusSubscriber(
      modid = "dynamicwaters",
      bus = Bus.FORGE
   )
   public static class ModEvents {
      private static final Map<UUID, Set<Long>> SENT_REGIONS = new ConcurrentHashMap<>();

      @SubscribeEvent
      public static void onCommandsRegister(RegisterCommandsEvent event) {
         LocateRiverCommand.register(event.getDispatcher());
         LocateRiverTerrainCommand.register(event.getDispatcher());
      }

      @SubscribeEvent
      public static void onPlayerLogin(PlayerLoggedInEvent event) {
         SENT_REGIONS.put(event.getEntity().m_20148_(), ConcurrentHashMap.newKeySet());
         if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            long seed = serverPlayer.m_284548_().m_7328_();
            int seaLevel = serverPlayer.m_284548_().m_5736_();
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new SyncSeedPacket(seed, seaLevel));
         }

         if (ModList.get().isLoaded("tectonic")) {
            event.getEntity().m_213846_(Component.m_237113_("§e[Dynamic Waters] Compatibility with mod Tectonic is still beta."));
            event.getEntity()
               .m_213846_(Component.m_237113_("§a[Dynamic Waters] Tectonic underground rivers were automatically disabled for better performance."));
         }

         if (ModList.get().isLoaded("mr_lithosphere")) {
            event.getEntity().m_213846_(Component.m_237113_("§e[Dynamic Waters] Compatibility with mod Lithosphere is still beta."));
         }

         if (ModList.get().isLoaded("larion")) {
            event.getEntity().m_213846_(Component.m_237113_("§e[Dynamic Waters] Compatibility with mod Larion is still beta."));
         }
      }

      @SubscribeEvent
      public static void onPlayerLogout(PlayerLoggedOutEvent event) {
         SENT_REGIONS.remove(event.getEntity().m_20148_());
      }

      @SubscribeEvent
      public static void onChunkWatch(Watch event) {
         ServerPlayer player = event.getPlayer();
         ServerLevel level = event.getLevel();
         int chunkX = event.getPos().f_45578_;
         int chunkZ = event.getPos().f_45579_;
         int rx = (int)Math.floor((double)chunkX * 16.0 / 256.0);
         int rz = (int)Math.floor((double)chunkZ * 16.0 / 256.0);

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               int nrx = rx + dx;
               int nrz = rz + dz;
               long key = (long)nrx << 32 | (long)nrz & 4294967295L;
               Set<Long> sent = SENT_REGIONS.computeIfAbsent(player.m_20148_(), k -> ConcurrentHashMap.newKeySet());
               if (sent.add(key)) {
                  List<MountainRiverPath> paths = HydrologyManager.getMountainRegionPaths(
                     nrx, nrz, level.m_7726_().m_8481_(), level, level.m_7726_().m_214994_()
                  );
                  ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncMountainRiversPacket(nrx, nrz, paths));
               }
            }
         }
      }
   }
}
