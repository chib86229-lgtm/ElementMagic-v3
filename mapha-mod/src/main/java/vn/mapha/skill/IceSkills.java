package vn.mapha.skill;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import vn.mapha.fx.Control;
import vn.mapha.fx.Displays;
import vn.mapha.fx.Fx;
import vn.mapha.fx.Tasks;
import vn.mapha.magic.Element;

/** ====== BĂNG (Sử Thi) — kháng đẩy lùi ====== */
public final class IceSkills {
	private static final Element E = Element.BANG;
	private static final int ICE = 0x9FE8FF;

	private IceSkills() {}

	public static void register() {
		Skills.add(new Skill(E, 0, "Băng Tiễn", "Bắn ra một mảnh băng khổng lồ, làm chậm mục tiêu. Cấp càng cao càng to và tốn nhiều mana. Giữ Shift để cường hoá.", 16, 14, true, "", IceSkills::shard));
		Skills.add(new Skill(E, 1, "Băng Đạn Liên Hoàn", "Bắn liên tục nhiều mảnh băng nhỏ. Sát thương và mana tăng theo cấp. Giữ Shift để cường hoá.", 34, 120, true, "", IceSkills::barrage));
		Skills.add(new Skill(E, 2, "Hơi Lạnh Bao Quanh", "Toả hơi lạnh quanh người, làm chậm và gây lạnh mọi kẻ địch lại gần trong 10 giây.", 40, 300, false, "", IceSkills::aura));
		Skills.add(new Skill(E, 3, "Bão Tuyết", "Tạo vùng tuyết rơi làm chậm, gây lạnh và sát thương liên tục; hít thở trong vùng sẽ đau rát.", 50, 420, false, "", IceSkills::snowfall));
		Skills.add(new Skill(E, 4, "Băng Sơn Trồi Lên", "Chiêu đặc biệt: chỉ định một điểm trong vùng của bạn, băng nhọn trồi lên đóng băng và hất kẻ địch lên trời.", 90, 900, false, "Phải đứng trong vùng băng của bản thân, điểm ngắm cũng nằm trong vùng", IceSkills::spikes));
	}

	static void freeze(LivingEntity e, int add) {
		e.setFrozenTicks(Math.min(e.getMinFreezeDamageTicks() + 60, e.getFrozenTicks() + add));
	}

	private static Entity shardDisplay(ServerWorld w, Vec3d at, Vec3d dir, float len, float thick, boolean packed) {
		return Displays.block(w, packed ? Blocks.PACKED_ICE : Blocks.BLUE_ICE, at, new Vector3f(thick, thick, len), Displays.alignZ(dir), true);
	}

	private static Projectile makeShard(SkillContext c, Vec3d start, Vec3d dir, float size, float dmg, double speed, boolean big) {
		ServerWorld w = c.world;
		Projectile pr = new Projectile(w, c.caster, start, dir.multiply(speed));
		pr.maxAge = 45;
		pr.hitRadius = 0.4 + size * 0.3;
		pr.display = shardDisplay(w, start, dir, size * 2.2f, size * 0.55f, false);
		if (big) pr.extras.add(shardDisplay(w, start, dir, size * 1.4f, size * 0.95f, true));
		pr.trail = p -> {
			w.spawnParticles(ParticleTypes.SNOWFLAKE, p.pos.x, p.pos.y, p.pos.z, 3, size * 0.2, size * 0.2, size * 0.2, 0.01);
			w.spawnParticles(Fx.dust2(0xFFFFFF, ICE, 1.2f), p.pos.x, p.pos.y, p.pos.z, 3, size * 0.25, size * 0.25, size * 0.25, 0);
			if (p.age % 2 == 0) w.spawnParticles(ParticleTypes.CLOUD, p.pos.x, p.pos.y, p.pos.z, 1, 0.1, 0.1, 0.1, 0.005);
		};
		pr.onEntity = (p, e) -> {
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			Control.slow(e, 80, 1);
			freeze(e, 60);
		};
		pr.onImpact = p -> {
			w.spawnParticles(Fx.blockP(Blocks.BLUE_ICE), p.pos.x, p.pos.y, p.pos.z, (int) (14 + size * 14), size * 0.4, size * 0.4, size * 0.4, 0.15);
			w.spawnParticles(ParticleTypes.SNOWFLAKE, p.pos.x, p.pos.y, p.pos.z, (int) (18 + size * 10), size * 0.5, size * 0.5, size * 0.5, 0.12);
			Fx.sound(w, p.pos, SoundEvents.BLOCK_GLASS_BREAK, 0.9f, 1.4f);
		};
		return pr;
	}

	private static boolean shard(SkillContext c) {
		float size = 0.55f + 0.2f * c.power();
		Vec3d start = c.eye().add(c.aim.multiply(1.3)).add(0, -0.2, 0);
		makeShard(c, start, c.aim, size, c.dmg(8f), 1.7, true).launch();
		Fx.sound(c.world, c.eye(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.2f, 0.7f);
		Fx.sound(c.world, c.eye(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.9f, 1.6f);
		return true;
	}

	private static boolean barrage(SkillContext c) {
		int shots = c.overcharge ? 18 : 12;
		float size = 0.22f + 0.05f * c.power();
		float dmg = c.dmg(2.8f);
		Fx.sound(c.world, c.eye(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.2f, 1.6f);
		Tasks.every(2, shots * 2, n -> {
			if (!c.caster.isAlive()) return;
			Vec3d aim = c.caster.getRotationVec(1f);
			Vec3d[] b = Fx.basis(aim);
			Vec3d spread = aim.add(b[0].multiply((c.world.random.nextDouble() - 0.5) * 0.14)).add(b[1].multiply((c.world.random.nextDouble() - 0.5) * 0.14)).normalize();
			Vec3d side = b[0].multiply(((n % 2) * 2 - 1) * 0.6);
			Vec3d start = c.caster.getEyePos().add(aim.multiply(1.0)).add(side).add(0, -0.3, 0);
			makeShard(c, start, spread, size, dmg, 2.0, false).launch();
			Fx.sound(c.world, start, SoundEvents.BLOCK_POWDER_SNOW_BREAK, 0.8f, 1.8f);
		});
		return true;
	}

	private static boolean aura(SkillContext c) {
		ServerWorld w = c.world;
		float dmg = c.dmg(1.0f);
		Zone z = new Zone(w, c.caster.getUuid(), E, "frost_aura", c.feet(), 5, 200);
		z.followOwner = true;
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, ParticleTypes.SNOWFLAKE, cc, r, 10, 2.5, 0.02);
			Fx.disc(w, ParticleTypes.CLOUD, cc, r, 2, 0.6, 0.01);
			Fx.disc(w, Fx.dust2(0xFFFFFF, ICE, 1.3f), cc, r, 6, 2, 0);
			double a = zone.age * 0.3;
			for (int i = 0; i < 4; i++) {
				double aa = a + i * Math.PI / 2;
				w.spawnParticles(ParticleTypes.SNOWFLAKE, cc.x + Math.cos(aa) * r * 0.9, cc.y + 0.3 + (zone.age % 20) * 0.1, cc.z + Math.sin(aa) * r * 0.9, 1, 0, 0, 0, 0);
			}
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					Control.slow(e, 30, 2);
					freeze(e, 30);
					MagicDamage.hurt(w, c.caster, e, E, dmg);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_POWDER_SNOW_BREAK, 1.5f, 0.5f);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 1.2f, 0.6f);
		return true;
	}

	private static boolean snowfall(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d center = c.groundPoint(22);
		float dmg = c.dmg(1.6f);
		Zone z = new Zone(w, c.caster.getUuid(), E, "snowfall", center, 7, 240);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			for (int i = 0; i < 14; i++) {
				double a = w.random.nextDouble() * Math.PI * 2, d = Math.sqrt(w.random.nextDouble()) * r;
				w.spawnParticles(ParticleTypes.SNOWFLAKE, cc.x + Math.cos(a) * d, cc.y + 6 + w.random.nextDouble() * 2, cc.z + Math.sin(a) * d, 0, 0, -1, 0, 0.12);
			}
			Fx.disc(w, ParticleTypes.CLOUD, cc.add(0, 6.5, 0), r, 3, 0.5, 0.01);
			Fx.disc(w, Fx.dust2(0xFFFFFF, ICE, 1.6f), cc, r, 5, 4, 0);
			if (zone.age % 40 == 0) Fx.sound(w, cc, SoundEvents.ENTITY_PLAYER_BREATH, 0.8f, 0.5f);
			if (zone.age % 20 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					Control.slow(e, 40, 2);
					freeze(e, 50);
					MagicDamage.hurt(w, c.caster, e, E, dmg);
					// hít thở đau rát
					MagicDamage.hurt(w, c.caster, e, E, dmg * 0.5f);
					w.spawnParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getEyeY() - 0.2, e.getZ(), 6, 0.2, 0.1, 0.2, 0.05);
					e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0));
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.ENTITY_WITHER_SHOOT, 1.0f, 0.5f);
		Fx.sound(w, center, SoundEvents.WEATHER_RAIN, 1.5f, 0.5f);
		return true;
	}

	private static boolean spikes(SkillContext c) {
		ServerWorld w = c.world;
		Zone zone = Zones.ownZoneContaining(c.caster, E, c.feet(), "frost_aura", "snowfall");
		if (zone == null) return c.fail("Bạn phải đang đứng trong vùng băng của mình!");
		Vec3d target = c.groundPoint(30);
		if (!zone.contains(target.add(0, 0.5, 0))) return c.fail("Điểm ngắm phải nằm trong vùng băng của bạn!");
		double radius = 5.5 * Zone.sizeMul(c.caster);
		float dmg = c.dmg(25f);
		Fx.sound(w, target, SoundEvents.BLOCK_GLASS_BREAK, 2f, 0.5f);
		Fx.sound(w, target, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1.2f, 1.4f);
		for (LivingEntity e : MagicDamage.near(w, target, radius, c.caster)) {
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			e.setFrozenTicks(e.getMinFreezeDamageTicks() + 160);
			Control.lock(e, 50);
			Control.push(e, new Vec3d(0, 1.5, 0));
		}
		Tasks.add(new Tasks.Task() {
			final List<BlockPos> placed = new ArrayList<>();
			final List<int[]> cols = new ArrayList<>();

			{
				for (int i = 0; i < 26; i++) {
					double a = w.random.nextDouble() * Math.PI * 2;
					double d = Math.sqrt(w.random.nextDouble()) * radius;
					int h = d < 1.6 ? 6 + w.random.nextInt(3) : 2 + w.random.nextInt(4);
					cols.add(new int[] { (int) Math.floor(target.x + Math.cos(a) * d), (int) Math.floor(target.y), (int) Math.floor(target.z + Math.sin(a) * d), h });
				}
				cols.add(new int[] { (int) Math.floor(target.x), (int) Math.floor(target.y), (int) Math.floor(target.z), 9 });
			}

			@Override protected void tick() {
				if (age <= 10) {
					for (int[] col : cols) {
						int level = Math.min(col[3], (int) Math.ceil(col[3] * (age / 10.0)));
						for (int y = 0; y < level; y++) {
							BlockPos p = new BlockPos(col[0], col[1] + y, col[2]);
							if (w.getBlockState(p).isAir()) {
								Block b = y > col[3] - 3 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE;
								w.setBlockState(p, b.getDefaultState(), 2);
								placed.add(p);
								w.spawnParticles(ParticleTypes.SNOWFLAKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.03);
							}
						}
					}
					Fx.ring(w, ParticleTypes.CLOUD, target.add(0, 0.2, 0), age * 0.6, 16 + age * 3);
				}
				if (age % 6 == 0) w.spawnParticles(ParticleTypes.SNOWFLAKE, target.x, target.y + 3, target.z, 20, radius * 0.5, 2.5, radius * 0.5, 0.05);
				if (age >= 110) finish();
			}

			@Override protected void end() {
				for (BlockPos p : placed) {
					Block b = w.getBlockState(p).getBlock();
					if (b == Blocks.BLUE_ICE || b == Blocks.PACKED_ICE) {
						w.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
						w.spawnParticles(Fx.blockP(Blocks.ICE), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.05);
					}
				}
				placed.clear();
			}
		});
		return true;
	}
}
