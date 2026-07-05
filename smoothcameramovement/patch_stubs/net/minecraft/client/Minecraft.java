package net.minecraft.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

public class Minecraft {
    public LocalPlayer player;
    public Options options;
    public Screen screen;
    public MouseHandler mouseHandler;

    public boolean isPaused() {
        return false;
    }
}
