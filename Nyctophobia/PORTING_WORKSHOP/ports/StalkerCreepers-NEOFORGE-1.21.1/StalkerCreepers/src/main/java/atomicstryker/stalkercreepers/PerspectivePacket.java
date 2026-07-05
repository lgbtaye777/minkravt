package atomicstryker.stalkercreepers;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PerspectivePacket(boolean thirdPerson) implements CustomPacketPayload {

    public static final Type<PerspectivePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(StalkerCreepers.MOD_ID, "perspective"));

    public static final StreamCodec<ByteBuf, PerspectivePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            PerspectivePacket::thirdPerson,
            PerspectivePacket::new
    );

    @Override
    public Type<PerspectivePacket> type() {
        return TYPE;
    }
}
