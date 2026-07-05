package atomicstryker.stalkercreepers;

import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod(StalkerCreepers.MOD_ID)
public final class StalkerCreepers {

    public static final String MOD_ID = "stalkercreepers";

    public static final Logger LOGGER = LogManager.getLogger("Stalker Creepers");
    private static final Set<UUID> THIRD_PERSON_PLAYERS = ConcurrentHashMap.newKeySet();

    public StalkerCreepers(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::registerNetworking);
        LOGGER.info("Stalker Creepers loaded");
    }

    private void registerNetworking(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MOD_ID).optional();

        registrar.playToServer(PerspectivePacket.TYPE, PerspectivePacket.STREAM_CODEC, this::onPerspectivePacket);
    }

    private void onPerspectivePacket(final PerspectivePacket packet, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                if (packet.thirdPerson()) {
                    THIRD_PERSON_PLAYERS.add(player.getUUID());
                } else {
                    THIRD_PERSON_PLAYERS.remove(player.getUUID());
                }
            }
        });
    }

    public static boolean isThirdPersonPlayer(LivingEntity entity) {
        return entity instanceof ServerPlayer player && THIRD_PERSON_PLAYERS.contains(player.getUUID());
    }

    @SubscribeEvent
    public void onEntityJoinedWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Creeper creeper && !creeper.level().isClientSide()) {
            SwellGoal vanillaSwell = null;
            int vanillaPriority = 0;
            for (WrappedGoal availableGoal : creeper.goalSelector.getAvailableGoals()) {
                if (availableGoal.getGoal() instanceof StalkerCreeperSwellGoal) {
                    return;
                }
                if (availableGoal.getGoal() instanceof SwellGoal swellGoal) {
                    vanillaPriority = availableGoal.getPriority();
                    vanillaSwell = swellGoal;
                    break;
                }
            }

            if (vanillaSwell == null) {
                // what? no vanilla swell? other mod must have removed it or something, exit here
                return;
            }

            creeper.goalSelector.removeGoal(vanillaSwell);
            creeper.goalSelector.addGoal(vanillaPriority, new StalkerCreeperSwellGoal(creeper));
            // LOGGER.debug("modified Creeper " + creeper);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        THIRD_PERSON_PLAYERS.remove(event.getEntity().getUUID());
    }
}
