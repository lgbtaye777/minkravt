package com.AdamNew.dynamicwaters.command;

import com.AdamNew.dynamicwaters.HydrologyManager;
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

public class LocateRiverCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("locate_river").requires(source -> source.m_6761_(2)))
            .executes(
               context -> {
                  CommandSourceStack source = (CommandSourceStack)context.getSource();
                  Vec3 pos = source.m_81371_();
                  source.m_243053_(Component.m_237113_("Locating nearest river..."));
                  Vec3 nearest = HydrologyManager.findNearestRiverNode(pos.f_82479_, pos.f_82481_);
                  int distance = (int)Math.sqrt(pos.m_82531_(nearest.f_82479_, pos.f_82480_, nearest.f_82481_));
                  int nx = (int)nearest.f_82479_;
                  int nz = (int)nearest.f_82481_;
                  Component message = Component.m_237113_("The nearest river is at [X: " + nx + ", Z: " + nz + "] (" + distance + " blocks away)")
                     .m_130938_(
                        style -> style.m_131142_(new ClickEvent(Action.SUGGEST_COMMAND, "/tp " + nx + " ~ " + nz))
                              .m_131144_(new HoverEvent(net.minecraft.network.chat.HoverEvent.Action.f_130831_, Component.m_237113_("Click to teleport!")))
                              .m_131140_(ChatFormatting.GREEN)
                     );
                  source.m_288197_(() -> message, true);
                  return 1;
               }
            )
      );
   }
}
