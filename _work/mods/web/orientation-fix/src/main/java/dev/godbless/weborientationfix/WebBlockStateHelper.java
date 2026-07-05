package dev.godbless.weborientationfix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class WebBlockStateHelper {
    private static final ResourceLocation SPIDER_WEB_BLOCK_ID = ResourceLocation.fromNamespaceAndPath("web", "spider_web_block");
    private static final String WEB_TYPE = "web_type";
    private static final String GROUND = "ground";
    private static final String HANGING_1 = "hanging_1";
    private static final String HANGING_TOP = "hanging_top";
    private static final String HANGING_MIDDLE = "hanging_middle";
    private static final String HANGING_TIP = "hanging_tip";

    private WebBlockStateHelper() {
    }

    public static Block webBlock() {
        return BuiltInRegistries.BLOCK.get(SPIDER_WEB_BLOCK_ID);
    }

    public static boolean isWebBlock(BlockState state) {
        return state.is(webBlock());
    }

    public static boolean isGroundWeb(BlockState state) {
        return isWebBlock(state) && GROUND.equals(getPropertySerializedValue(state, WEB_TYPE));
    }

    public static boolean isVanillaCobweb(BlockState state) {
        return state.is(Blocks.COBWEB);
    }

    public static BlockState stateForVanillaCobwebReplacement(BlockGetter level, BlockPos pos) {
        return orientGeneratedWeb(withWebType(webBlock().defaultBlockState(), GROUND), level, pos);
    }

    public static BlockState orientGeneratedWeb(BlockState state, BlockGetter level, BlockPos pos) {
        if (!isGroundWeb(state)) {
            return state;
        }

        if (hasUsableSupport(level, pos.below())) {
            return withWebType(withFacing(state, Direction.UP), GROUND);
        }

        Direction supportDirection = findHorizontalSupport(level, pos);
        if (hasUsableSupport(level, pos.above())) {
            return withWebType(withFacing(state, Direction.DOWN), GROUND);
        }

        if (supportDirection.getAxis().isHorizontal()) {
            return withWebType(withFacing(state, supportDirection), GROUND);
        }

        return state;
    }

    public static BlockState stateForProjectileHit(LevelAccessor level, BlockPos pos, Direction hitSide, Entity projectile) {
        BlockState state = webBlock().defaultBlockState();

        return withWebType(withFacing(state, hitSide), GROUND);
    }

    public static BlockState stateForPlacement(BlockPlaceContext context) {
        BlockState state = webBlock().defaultBlockState();
        Direction clickedFace = context.getClickedFace();
        return withWebType(withFacing(state, clickedFace), GROUND);
    }

    private static Direction horizontalFacingFromProjectile(Entity projectile) {
        if (projectile != null) {
            Vec3 movement = projectile.getDeltaMovement();
            if (movement.horizontalDistanceSqr() > 1.0E-4) {
                return Direction.getNearest(movement.x, 0.0, movement.z).getOpposite();
            }
        }
        return Direction.NORTH;
    }

    private static Direction findHorizontalSupport(BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (hasUsableSupport(level, pos.relative(direction))) {
                return direction;
            }
        }
        return Direction.NORTH;
    }

    public static boolean hasUsableSupport(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        if (isWebBlock(state)) {
            return !GROUND.equals(getPropertySerializedValue(state, WEB_TYPE));
        }
        return !state.canBeReplaced();
    }

    private static String hangingTypeFor(LevelAccessor level, BlockPos pos) {
        boolean above = isHangingWeb(level.getBlockState(pos.above()));
        boolean below = isHangingWeb(level.getBlockState(pos.below()));

        if (!above && !below) {
            return HANGING_1;
        }
        if (!above) {
            return HANGING_TOP;
        }
        if (!below) {
            return HANGING_TIP;
        }
        return HANGING_MIDDLE;
    }

    private static boolean isHangingWeb(BlockState state) {
        return isWebBlock(state) && !GROUND.equals(getPropertySerializedValue(state, WEB_TYPE));
    }

    private static BlockState withFacing(BlockState state, Direction facing) {
        if (!state.hasProperty(BlockStateProperties.FACING)) {
            return state;
        }
        return state.setValue(BlockStateProperties.FACING, facing);
    }

    private static BlockState withWebType(BlockState state, String webType) {
        Optional<Property<?>> property = state.getProperties().stream()
                .filter(candidate -> WEB_TYPE.equals(candidate.getName()))
                .findFirst();

        return property.map(value -> withSerializedPropertyValue(state, value, webType)).orElse(state);
    }

    private static String getPropertySerializedValue(BlockState state, String propertyName) {
        for (Property<?> property : state.getProperties()) {
            if (!propertyName.equals(property.getName())) {
                continue;
            }
            Comparable<?> value = state.getValue(property);
            if (value instanceof StringRepresentable named) {
                return named.getSerializedName();
            }
            return value.toString();
        }
        return "";
    }

    private static BlockState withSerializedPropertyValue(BlockState state, Property<?> property, String serializedValue) {
        for (Comparable<?> value : property.getPossibleValues()) {
            String candidate = value instanceof StringRepresentable named ? named.getSerializedName() : value.toString();
            if (serializedValue.equals(candidate)) {
                return setUnchecked(state, property, value);
            }
        }
        return state;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState setUnchecked(BlockState state, Property property, Comparable value) {
        return state.setValue(property, value);
    }
}
