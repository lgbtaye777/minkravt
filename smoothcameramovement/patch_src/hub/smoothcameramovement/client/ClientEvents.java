package hub.smoothcameramovement.client;

import dev.architectury.event.events.client.ClientTickEvent;
import hub.smoothcameramovement.SmoothCameraConfig;

public class ClientEvents {
    public static void init() {
        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            boolean inMenu = minecraft.isPaused() || minecraft.screen != null;
            if (inMenu) {
                SmoothCameraConfig.markGuiOpen();
            }

            if (minecraft.player != null && minecraft.screen == null) {
                KeyBindings.checkKeybindings();
            }
        });
    }
}
