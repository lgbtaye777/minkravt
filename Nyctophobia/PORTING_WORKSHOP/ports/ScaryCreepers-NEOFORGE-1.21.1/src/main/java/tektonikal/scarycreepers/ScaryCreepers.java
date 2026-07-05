package tektonikal.scarycreepers;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Spider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tektonikal.scarycreepers.config.ScaryCreepersConfig;

@Mod(ScaryCreepers.MOD_ID)
public final class ScaryCreepers {

    public static final String MOD_ID = "scarycreepers";
    public static final Logger LOGGER = LoggerFactory.getLogger("Scary Creepers");

    public ScaryCreepers(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, ScaryCreepersConfig.COMMON_SPEC);
        NeoForge.EVENT_BUS.register(this);
        LOGGER.info("Scary Creepers NeoForge port loaded");
    }

    @SubscribeEvent
    public void onEntityJoinedLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob mob) || !shouldAddFleeGoal(mob)) {
            return;
        }

        for (WrappedGoal availableGoal : mob.goalSelector.getAvailableGoals()) {
            if (availableGoal.getGoal() instanceof FleeCreeperGoal) {
                return;
            }
        }

        mob.goalSelector.addGoal(1, new FleeCreeperGoal(mob));
    }

    private static boolean shouldAddFleeGoal(PathfinderMob mob) {
        if (mob instanceof Creeper) {
            return false;
        }

        if (ScaryCreepersConfig.COMMON.undeadAndSpidersIgnoreCreepers.get()
                && (mob.getType().is(EntityTypeTags.UNDEAD) || mob instanceof Spider)) {
            return false;
        }

        return true;
    }
}
