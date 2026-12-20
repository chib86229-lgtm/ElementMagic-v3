package vn.mapha.magic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

/** Lưu dữ liệu ma pháp của mọi người chơi theo thế giới. */
public class MagicState extends PersistentState {
	public static final Type<MagicState> TYPE = new Type<>(MagicState::new, MagicState::fromNbt, null);

	public final Map<UUID, MagicData> players = new HashMap<>();

	public static MagicState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		MagicState s = new MagicState();
		NbtCompound all = nbt.getCompound("players");
		for (String key : all.getKeys()) {
			try {
				s.players.put(UUID.fromString(key), MagicData.read(all.getCompound(key)));
			} catch (IllegalArgumentException ignored) {
			}
		}
		return s;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		NbtCompound all = new NbtCompound();
		for (Map.Entry<UUID, MagicData> e : players.entrySet()) {
			all.put(e.getKey().toString(), e.getValue().write());
		}
		nbt.put("players", all);
		return nbt;
	}

	public static MagicState get(MinecraftServer server) {
		PersistentStateManager mgr = server.getOverworld().getPersistentStateManager();
		MagicState s = mgr.getOrCreate(TYPE, "mapha_players");
		s.markDirty();
		return s;
	}
}
