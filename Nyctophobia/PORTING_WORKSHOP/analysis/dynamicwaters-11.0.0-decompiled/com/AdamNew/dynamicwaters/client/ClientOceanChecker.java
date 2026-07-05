package com.AdamNew.dynamicwaters.client;

import com.AdamNew.dynamicwaters.HydrologyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class ClientOceanChecker {
   public static boolean isOceanAtClient(BlockPos pos) {
      if (Minecraft.m_91087_().f_91073_ != null) {
         for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
               if (HydrologyManager.isOceanAt(Minecraft.m_91087_().f_91073_, pos.m_7918_(dx, 0, dz))) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
