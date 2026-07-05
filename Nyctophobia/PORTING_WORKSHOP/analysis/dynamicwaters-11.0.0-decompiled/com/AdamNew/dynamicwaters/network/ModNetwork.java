package com.AdamNew.dynamicwaters.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
   private static final String PROTOCOL_VERSION = "1";
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
      new ResourceLocation("dynamicwaters", "main"), () -> "1", "1"::equals, "1"::equals
   );

   public static void register() {
      int id = 0;
      CHANNEL.registerMessage(id++, SyncSeedPacket.class, SyncSeedPacket::encode, SyncSeedPacket::new, SyncSeedPacket::handle);
      CHANNEL.registerMessage(
         id++, SyncMountainRiversPacket.class, SyncMountainRiversPacket::encode, SyncMountainRiversPacket::new, SyncMountainRiversPacket::handle
      );
   }
}
