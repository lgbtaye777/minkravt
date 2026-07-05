package com.AdamNew.dynamicwaters.command;

import com.AdamNew.dynamicwaters.HydrologyManager;
import com.AdamNew.dynamicwaters.MountainRiverPath;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.world.phys.Vec3;

public class LocateRiverTerrainCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("locate_river_terrain").requires(source -> source.m_6761_(2)))
            .executes(
               context -> {
                  CommandSourceStack source = (CommandSourceStack)context.getSource();
                  Vec3 pos = source.m_81371_();
                  source.m_243053_(Component.m_237113_("Locating nearest mountain river..."));
                  HydrologyManager.MountainRiverContext mountainCtx = HydrologyManager.evaluateMountainRiverContext(
                     pos.f_82479_, pos.f_82481_, null, null, null, true
                  );
                  if (mountainCtx.bestPath == null) {
                     source.m_81352_(Component.m_237113_("Could not find a mountain river nearby. Try exploring more terrain first."));
                     return 0;
                  } else {
                     MountainRiverPath path = mountainCtx.bestPath;
                     int nx = (int)path.segmentsX[0];
                     int ny = path.segmentsY[0];
                     int nz = (int)path.segmentsZ[0];
                     int distance = (int)Math.sqrt(pos.m_82531_((double)nx, pos.f_82480_, (double)nz));
                     Component message = Component.m_237113_(
                           "The nearest mountain river drain is at [X: " + nx + ", Y: " + ny + ", Z: " + nz + "] (" + distance + " blocks away)"
                        )
                        .m_130938_(
                           style -> style.m_131142_(new ClickEvent(Action.SUGGEST_COMMAND, "/tp " + nx + " " + (ny + 5) + " " + nz))
                                 .m_131144_(new HoverEvent(net.minecraft.network.chat.HoverEvent.Action.f_130831_, Component.m_237113_("Click to teleport!")))
                                 .m_131140_(ChatFormatting.GREEN)
                        );
                     source.m_288197_(() -> message, true);
                     return 1;
                  }
               }
            )
      );
   }
}
