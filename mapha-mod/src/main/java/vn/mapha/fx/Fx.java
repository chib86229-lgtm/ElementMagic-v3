package vn.mapha.fx;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import vn.mapha.magic.Element;

/** Bộ công cụ hạt & âm thanh dùng chung cho mọi chiêu. */
public final class Fx {
	private static final Random R = new Random();

	private Fx() {}

	public static DustParticleEffect dust(int rgb, float size) {
		return new DustParticleEffect(new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f), size);
	}

	public static DustParticleEffect dust(Element e, float size) {
		return dust(e.color, size);
	}

	public static DustColorTransitionParticleEffect dust2(int from, int to, float size) {
		return new DustColorTransitionParticleEffect(
			new Vector3f(((from >> 16) & 255) / 255f, ((from >> 8) & 255) / 255f, (from & 255) / 255f),
			new Vector3f(((to >> 16) & 255) / 255f, ((to >> 8) & 255) / 255f, (to & 255) / 255f), size);
	}

	public static BlockStateParticleEffect blockP(Block b) {
		return new BlockStateParticleEffect(ParticleTypes.BLOCK, b.getDefaultState());
	}

	public static BlockStateParticleEffect blockP(BlockState s) {
		return new BlockStateParticleEffect(ParticleTypes.BLOCK, s);
	}

	public static void line(ServerWorld w, ParticleEffect p, Vec3d a, Vec3d b, double spacing) {
		Vec3d d = b.subtract(a);
		double len = d.length();
		if (len < 1e-4) return;
		Vec3d step = d.multiply(1.0 / len);
		for (double t = 0; t <= len; t += spacing) {
			Vec3d v = a.add(step.multiply(t));
			w.spawnParticles(p, v.x, v.y, v.z, 1, 0, 0, 0, 0);
		}
	}

	/** Tia sét zíc-zắc giữa hai điểm. */
	public static void zigzag(ServerWorld w, ParticleEffect p, Vec3d a, Vec3d b, double jitter, double spacing) {
		Vec3d d = b.subtract(a);
		double len = d.length();
		if (len < 1e-4) return;
		Vec3d dir = d.multiply(1.0 / len);
		Vec3d prev = a;
		for (double t = spacing; t < len; t += spacing) {
			Vec3d v = a.add(dir.multiply(t)).add((R.nextDouble() - 0.5) * jitter, (R.nextDouble() - 0.5) * jitter, (R.nextDouble() - 0.5) * jitter);
			line(w, p, prev, v, 0.3);
			prev = v;
		}
		line(w, p, prev, b, 0.3);
	}

	public static void ring(ServerWorld w, ParticleEffect p, Vec3d c, double r, int count) {
		ring(w, p, c, r, count, 0);
	}

	public static void ring(ServerWorld w, ParticleEffect p, Vec3d c, double r, int count, double phase) {
		for (int i = 0; i < count; i++) {
			double a = phase + Math.PI * 2 * i / count;
			w.spawnParticles(p, c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
		}
	}

	/** Rải ngẫu nhiên trong hình tròn nằm ngang. */
	public static void disc(ServerWorld w, ParticleEffect p, Vec3d c, double r, int count, double dy, double speed) {
		for (int i = 0; i < count; i++) {
			double a = R.nextDouble() * Math.PI * 2;
			double d = Math.sqrt(R.nextDouble()) * r;
			w.spawnParticles(p, c.x + Math.cos(a) * d, c.y + R.nextDouble() * dy, c.z + Math.sin(a) * d, 1, 0, 0, 0, speed);
		}
	}

	public static void sphere(ServerWorld w, ParticleEffect p, Vec3d c, double r, int count) {
		double golden = Math.PI * (3 - Math.sqrt(5));
		for (int i = 0; i < count; i++) {
			double y = 1 - (i / (double) Math.max(1, count - 1)) * 2;
			double rad = Math.sqrt(Math.max(0, 1 - y * y));
			double th = golden * i;
			w.spawnParticles(p, c.x + Math.cos(th) * rad * r, c.y + y * r, c.z + Math.sin(th) * rad * r, 1, 0, 0, 0, 0);
		}
	}

	/** Chuyển Object (SoundEvent hoặc RegistryEntry<SoundEvent>) thành SoundEvent: tương thích mọi bản yarn 1.21.x. */
	private static SoundEvent se(Object o) {
		if (o instanceof SoundEvent s) return s;
		if (o instanceof RegistryEntry<?> r && r.value() instanceof SoundEvent s2) return s2;
		throw new IllegalArgumentException("Không phải âm thanh: " + o);
	}

	public static void sound(ServerWorld w, Vec3d pos, Object sound, float vol, float pitch) {
		w.playSound(null, pos.x, pos.y, pos.z, se(sound), SoundCategory.PLAYERS, vol, pitch);
	}

	/** Hai vector vuông góc với dir. */
	public static Vec3d[] basis(Vec3d dir) {
		Vec3d up = Math.abs(dir.y) > 0.95 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
		Vec3d right = dir.crossProduct(up).normalize();
		Vec3d realUp = right.crossProduct(dir).normalize();
		return new Vec3d[] { right, realUp };
	}
}
