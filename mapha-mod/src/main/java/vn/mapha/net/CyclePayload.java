package vn.mapha.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> server: đổi nguyên tố đang dùng (cho người sở hữu nhiều nguyên tố). */
public record CyclePayload() implements CustomPayload {
	public static final Id<CyclePayload> ID = new Id<>(Identifier.of("mapha", "cycle"));
	public static final PacketCodec<RegistryByteBuf, CyclePayload> CODEC = PacketCodec.unit(new CyclePayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
