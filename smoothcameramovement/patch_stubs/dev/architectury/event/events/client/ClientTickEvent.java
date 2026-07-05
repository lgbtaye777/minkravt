package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import net.minecraft.client.Minecraft;

public final class ClientTickEvent {
    public static Event<Client> CLIENT_POST;

    public interface Client {
        void tick(Minecraft minecraft);
    }
}
