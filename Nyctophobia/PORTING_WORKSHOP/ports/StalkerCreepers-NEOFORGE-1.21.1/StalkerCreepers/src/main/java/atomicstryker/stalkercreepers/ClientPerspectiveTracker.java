package atomicstryker.stalkercreepers;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = StalkerCreepers.MOD_ID, value = Dist.CLIENT)
public final class ClientPerspectiveTracker {

    private static Boolean lastThirdPerson;

    private ClientPerspectiveTracker() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            lastThirdPerson = null;
            return;
        }

        boolean thirdPerson = !minecraft.options.getCameraType().isFirstPerson();
        if (lastThirdPerson == null || lastThirdPerson != thirdPerson) {
            lastThirdPerson = thirdPerson;
            PacketDistributor.sendToServer(new PerspectivePacket(thirdPerson));
        }
    }
}
