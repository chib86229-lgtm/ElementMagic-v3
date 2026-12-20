package vn.mapha.fx;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Tạo block_display để vẽ vật thể ma pháp 3D (mảnh băng, cầu lửa, cột đá, mặt trời...)
 * mà không cần model/texture riêng.
 */
public final class Displays {
	private Displays() {}

	private static NbtList floats(float... v) {
		NbtList l = new NbtList();
		for (float f : v) l.add(NbtFloat.of(f));
		return l;
	}

	/** Quaternion xoay trục +Z về hướng dir. */
	public static Quaternionf alignZ(Vec3d dir) {
		Vector3f d = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
		if (d.lengthSquared() < 1e-6f) return new Quaternionf();
		d.normalize();
		return new Quaternionf().rotationTo(new Vector3f(0, 0, 1), d);
	}

	/**
	 * @param center vị trí tâm vật thể
	 * @param scale kích thước (x, y, z) theo block
	 * @param rot xoay (null = không xoay)
	 * @param bright true = luôn sáng đầy đủ
	 */
	public static Entity block(ServerWorld w, Block block, Vec3d center, Vector3f scale, Quaternionf rot, boolean bright) {
		if (rot == null) rot = new Quaternionf();
		NbtCompound n = new NbtCompound();
		NbtCompound bs = new NbtCompound();
		bs.putString("Name", Registries.BLOCK.getId(block).toString());
		n.put("block_state", bs);

		Vector3f t = new Vector3f(scale).mul(0.5f).rotate(rot).negate();
		NbtCompound tr = new NbtCompound();
		tr.put("translation", floats(t.x, t.y, t.z));
		tr.put("scale", floats(scale.x, scale.y, scale.z));
		tr.put("left_rotation", floats(rot.x, rot.y, rot.z, rot.w));
		tr.put("right_rotation", floats(0, 0, 0, 1));
		n.put("transformation", tr);

		n.putInt("teleport_duration", 2);
		n.putFloat("view_range", 4.0f);
		if (bright) {
			NbtCompound br = new NbtCompound();
			br.putInt("block", 15);
			br.putInt("sky", 15);
			n.put("brightness", br);
		}
		Entity e = EntityType.BLOCK_DISPLAY.create(w);
		if (e == null) return null;
		e.readNbt(n);
		e.setPosition(center);
		e.setNoGravity(true);
		e.setInvulnerable(true);
		w.spawnEntity(e);
		return e;
	}

	public static Entity block(ServerWorld w, Block block, Vec3d center, float size, boolean bright) {
		return block(w, block, center, new Vector3f(size, size, size), null, bright);
	}

	public static void remove(Entity e) {
		if (e != null && !e.isRemoved()) e.discard();
	}
}
