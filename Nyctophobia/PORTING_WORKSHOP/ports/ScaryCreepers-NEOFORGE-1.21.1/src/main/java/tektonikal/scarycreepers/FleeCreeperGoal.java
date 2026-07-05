package tektonikal.scarycreepers;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import tektonikal.scarycreepers.config.ScaryCreepersConfig;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class FleeCreeperGoal extends Goal {

    private static final double DEFAULT_WALK_SPEED = 1.0D;

    private final PathfinderMob mob;
    private final PathNavigation navigation;
    @Nullable
    private Creeper targetCreeper;
    @Nullable
    private Path fleePath;

    public FleeCreeperGoal(PathfinderMob mob) {
        this.mob = mob;
        this.navigation = mob.getNavigation();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!ScaryCreepersConfig.COMMON.enabled.get()) {
            return false;
        }

        targetCreeper = getClosestCreeper();
        if (targetCreeper == null) {
            return false;
        }

        Vec3 fleeTarget = DefaultRandomPos.getPosAway(this.mob, 16, 7, targetCreeper.position());
        if (fleeTarget == null || targetCreeper.distanceToSqr(fleeTarget) < targetCreeper.distanceToSqr(this.mob)) {
            return false;
        }

        fleePath = this.navigation.createPath(fleeTarget.x, fleeTarget.y, fleeTarget.z, 0);
        return fleePath != null;
    }

    @Nullable
    private Creeper getClosestCreeper() {
        int fleeDistance = ScaryCreepersConfig.COMMON.fleeDistance.get();
        double horizontalRange = fleeDistance;

        List<Creeper> creepers = this.mob.level().getEntitiesOfClass(
                Creeper.class,
                this.mob.getBoundingBox().inflate(horizontalRange, 3.0D, horizontalRange),
                Creeper::isAlive
        );

        return creepers.stream()
                .min(Comparator.comparingDouble(creeper -> creeper.distanceToSqr(this.mob)))
                .orElse(null);
    }

    @Override
    public boolean canContinueToUse() {
        return this.targetCreeper != null && this.targetCreeper.isAlive() && !this.navigation.isDone();
    }

    @Override
    public void start() {
        this.navigation.moveTo(this.fleePath, DEFAULT_WALK_SPEED);
    }

    @Override
    public void stop() {
        this.targetCreeper = null;
        this.fleePath = null;
    }

    @Override
    public void tick() {
        if (this.targetCreeper == null) {
            return;
        }

        int fleeDistance = ScaryCreepersConfig.COMMON.fleeDistance.get();
        double fleeDistanceSqr = (double) fleeDistance * fleeDistance;
        double speed = this.mob.distanceToSqr(this.targetCreeper) < fleeDistanceSqr
                ? ScaryCreepersConfig.COMMON.runSpeed.get()
                : DEFAULT_WALK_SPEED;
        this.navigation.setSpeedModifier(speed);
    }
}
