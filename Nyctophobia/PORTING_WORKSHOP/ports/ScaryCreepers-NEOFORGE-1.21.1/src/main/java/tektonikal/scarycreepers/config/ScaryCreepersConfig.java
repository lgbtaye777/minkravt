package tektonikal.scarycreepers.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class ScaryCreepersConfig {

    public static final Common COMMON;
    public static final ModConfigSpec COMMON_SPEC;

    static {
        Pair<Common, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON = pair.getLeft();
        COMMON_SPEC = pair.getRight();
    }

    private ScaryCreepersConfig() {
    }

    public static final class Common {
        public final ModConfigSpec.BooleanValue enabled;
        public final ModConfigSpec.DoubleValue runSpeed;
        public final ModConfigSpec.IntValue fleeDistance;
        public final ModConfigSpec.BooleanValue undeadAndSpidersIgnoreCreepers;

        Common(ModConfigSpec.Builder builder) {
            builder.push("general");
            enabled = builder
                    .comment("Enable mobs fleeing from primed creepers.")
                    .define("enabled", true);
            runSpeed = builder
                    .comment("Navigation speed used while fleeing.")
                    .defineInRange("runSpeed", 1.2D, 0.5D, 3.0D);
            fleeDistance = builder
                    .comment("Horizontal distance in blocks to search for creepers.")
                    .defineInRange("fleeDistance", 6, 2, 16);
            undeadAndSpidersIgnoreCreepers = builder
                    .comment("When true, undead mobs and spiders do not flee from creepers.")
                    .define("undeadAndSpidersIgnoreCreepers", true);
            builder.pop();
        }
    }
}
