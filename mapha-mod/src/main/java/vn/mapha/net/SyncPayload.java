package vn.mapha.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server -> client: trạng thái ma pháp để hiển thị HUD. */
public record SyncPayload(boolean hasMagic, int rarity, int mask, int active, int level,
						  float mana, float maxMana, int orbs, int bubble, int[] cooldowns) implements CustomPayload {
	public static final Id<SyncPayload> ID = new Id<>(Identifier.of("mapha", "sync"));
	public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodec.of(SyncPayload::write, SyncPayload::read);

	private static void write(SyncPayload p, RegistryByteBuf buf) {
		buf.writeBoolean(p.hasMagic);
		buf.writeVarInt(p.rarity);
		buf.writeVarInt(p.mask);
		buf.writeVarInt(p.active);
		buf.writeVarInt(p.level);
		buf.writeFloat(p.mana);
		buf.writeFloat(p.maxMana);
		buf.writeVarInt(p.orbs);
		buf.writeVarInt(p.bubble);
		buf.writeVarInt(p.cooldowns.length);
		for (int c : p.cooldowns) buf.writeVarInt(c);
	}

	private static SyncPayload read(RegistryByteBuf buf) {
		boolean has = buf.readBoolean();
		int rarity = buf.readVarInt();
		int mask = buf.readVarInt();
		int active = buf.readVarInt();
		int level = buf.readVarInt();
		float mana = buf.readFloat();
		float max = buf.readFloat();
		int orbs = buf.readVarInt();
		int bubble = buf.readVarInt();
		int n = buf.readVarInt();
		int[] cd = new int[n];
		for (int i = 0; i < n; i++) cd[i] = buf.readVarInt();
		return new SyncPayload(has, rarity, mask, active, level, mana, max, orbs, bubble, cd);
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
