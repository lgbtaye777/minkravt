package com.AdamNew.dynamicwaters.network;

import com.AdamNew.dynamicwaters.HydrologyManager;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class SyncSeedPacket {
   private final long seed;
   private final int seaLevel;

   public SyncSeedPacket(long seed, int seaLevel) {
      this.seed = seed;
      this.seaLevel = seaLevel;
   }

   public SyncSeedPacket(FriendlyByteBuf buffer) {
      this.seed = buffer.readLong();
      this.seaLevel = buffer.readInt();
   }

   public void encode(FriendlyByteBuf buffer) {
      buffer.writeLong(this.seed);
      buffer.writeInt(this.seaLevel);
   }

   public void handle(Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> {
         HydrologyManager.setSeed(this.seed);
         HydrologyManager.setSeaLevel(this.seaLevel);
      });
      context.setPacketHandled(true);
   }
}
