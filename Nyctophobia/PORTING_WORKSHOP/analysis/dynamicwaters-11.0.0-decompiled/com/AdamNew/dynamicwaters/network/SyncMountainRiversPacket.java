package com.AdamNew.dynamicwaters.network;

import com.AdamNew.dynamicwaters.HydrologyManager;
import com.AdamNew.dynamicwaters.MountainRiverPath;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class SyncMountainRiversPacket {
   private final int regionX;
   private final int regionZ;
   private final List<MountainRiverPath> paths;

   public SyncMountainRiversPacket(int regionX, int regionZ, List<MountainRiverPath> paths) {
      this.regionX = regionX;
      this.regionZ = regionZ;
      this.paths = paths;
   }

   public SyncMountainRiversPacket(FriendlyByteBuf buffer) {
      this.regionX = buffer.readInt();
      this.regionZ = buffer.readInt();
      int pathCount = buffer.readInt();
      this.paths = new ArrayList<>(pathCount);

      for (int i = 0; i < pathCount; i++) {
         int nodeCount = buffer.readInt();
         int validNodeCount = buffer.readInt();
         boolean hitMainRiver = buffer.readBoolean();
         double[] segmentsX = new double[nodeCount];
         double[] segmentsZ = new double[nodeCount];
         int[] segmentsY = new int[nodeCount];
         int[] segmentsTerrainY = new int[nodeCount];
         double[] segmentWidths = new double[nodeCount];

         for (int j = 0; j < nodeCount; j++) {
            segmentsX[j] = buffer.readDouble();
            segmentsZ[j] = buffer.readDouble();
            segmentsY[j] = buffer.readInt();
            segmentsTerrainY[j] = buffer.readInt();
            segmentWidths[j] = buffer.readDouble();
         }

         MountainRiverPath path = new MountainRiverPath(
            nodeCount, validNodeCount, hitMainRiver, segmentsX, segmentsZ, segmentsY, segmentsTerrainY, segmentWidths
         );
         this.paths.add(path);
      }
   }

   public void encode(FriendlyByteBuf buffer) {
      buffer.writeInt(this.regionX);
      buffer.writeInt(this.regionZ);
      buffer.writeInt(this.paths.size());

      for (MountainRiverPath path : this.paths) {
         buffer.writeInt(path.nodeCount);
         buffer.writeInt(path.validNodeCount);
         buffer.writeBoolean(path.hitMainRiver);

         for (int j = 0; j < path.nodeCount; j++) {
            buffer.writeDouble(path.segmentsX[j]);
            buffer.writeDouble(path.segmentsZ[j]);
            buffer.writeInt(path.segmentsY[j]);
            buffer.writeInt(path.segmentsTerrainY[j]);
            buffer.writeDouble(path.segmentWidths[j]);
         }
      }
   }

   public void handle(Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> {
         long key = (long)this.regionX << 32 | (long)this.regionZ & 4294967295L;
         HydrologyManager.MOUNTAIN_REGION_CACHE.put(key, this.paths);
      });
      context.setPacketHandled(true);
   }
}
