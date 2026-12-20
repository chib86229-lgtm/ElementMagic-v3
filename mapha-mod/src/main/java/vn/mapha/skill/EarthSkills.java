package vn.mapha.skill;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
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

/** ====== ĐẤT (Phổ Thông) ====== */
public final class EarthSkills {
	private static final Element E = Element.DAT;
	private static final int BROWN = 0x8B5A2B;

	private EarthSkills() {}

	public static void register() {
		Skills.add(new Skill(E, 0, "Ném Đất", "Bốc một tảng đất từ dưới chân ném vào hướng chỉ định. Giữ Shift để cường hoá.", 14, 16, true, "", EarthSkills::hurl));
		Skills.add(new Skill(E, 1, "Địa Chấn", "Nhảy vọt lên rồi dẫm xuống tạo động đất lan rộng xung quanh, hất tung đối thủ. Giữ Shift để cường hoá.", 38, 220, true, "", EarthSkills::quake));
		Skills.add(new Skill(E, 2, "Ép Đất", "Ép đất từ bốn phía vào khu vực chỉ định, trói chặt và gây ngạt.", 45, 380, false, "", EarthSkills::crush));
		Skills.add(new Skill(E, 3, "Địa Vực", "Tạo vùng đá dưới chân, từng tảng đất bay tứ tung: trúng địch gây sát thương và tăng giáp cho bản thân.", 50, 440, false, "", EarthSkills::field));
		Skills.add(new Skill(E, 4, "Thiên Thạch Trụ", "Chiêu đặc biệt: cột đá khổng lồ từ trên trời giáng xuống điểm chỉ định, gây sát thương cực lớn.", 100, 900, false, "", EarthSkills::pillar));
	}

	private static void debris(ServerWorld w, Vec3d at, Block b, int n, double spread, double speed) {
		w.spawnParticles(Fx.blockP(b), at.x, at.y, at.z, n, spread, spread * 0.6, spread, speed);
	}

	// ---------------------------------------------------------------- 1. Ném đất
	private static boolean hurl(SkillContext c) {
		ServerWorld w = c.world;
		float size = 0.9f + 0.22f * c.power();
		Vec3d start = c.eye().add(c.aim.multiply(1.2));
		Projectile pr = new Projectile(w, c.caster, start, c.aim.multiply(1.4));
		pr.gravity = 0.03;
		pr.maxAge = 70;
		pr.hitRadius = 0.5 + size * 0.4;
		pr.display = Displays.block(w, Blocks.COARSE_DIRT, start, size, false);
		pr.extras.add(Displays.block(w, Blocks.GRAVEL, start, size * 0.6f, false));
		float dmg = c.dmg(10f);
		LivingEntity[] direct = new LivingEntity[1];
		pr.trail = p -> {
			debris(w, p.pos, Blocks.DIRT, 3, size * 0.3, 0.03);
			w.spawnParticles(ParticleTypes.POOF, p.pos.x, p.pos.y, p.pos.z, 1, 0.1, 0.1, 0.1, 0.01);
		};
		pr.onEntity = (p, e) -> {
			direct[0] = e;
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			Control.addVelocity(e, p.vel.normalize().multiply(0.7).add(0, 0.3, 0));
		};
		pr.onImpact = p -> {
			double r = 2.0 + size * 0.8;
			debris(w, p.pos, Blocks.DIRT, 50, r * 0.4, 0.2);
			debris(w, p.pos, Blocks.STONE, 20, r * 0.3, 0.25);
			w.spawnParticles(ParticleTypes.POOF, p.pos.x, p.pos.y, p.pos.z, 12, r * 0.3, 0.2, r * 0.3, 0.05);
			Fx.ring(w, Fx.blockP(Blocks.DIRT), p.pos.add(0, 0.2, 0), r * 0.7, 26);
			Fx.sound(w, p.pos, SoundEvents.BLOCK_GRAVEL_BREAK, 1.5f, 0.6f);
			Fx.sound(w, p.pos, SoundEvents.ENTITY_GENERIC_EXPLODE, 0.7f, 1.4f);
			for (LivingEntity e : MagicDamage.near(w, p.pos, r, c.caster)) {
				if (e == direct[0]) continue;
				MagicDamage.hurt(w, c.caster, e, E, dmg * 0.6f);
				Control.addVelocity(e, e.getPos().subtract(p.pos).normalize().multiply(0.5).add(0, 0.3, 0));
			}
		};
		pr.launch();
		debris(w, c.feet(), Blocks.DIRT, 25, 0.5, 0.15);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_ROOTED_DIRT_BREAK, 1.2f, 0.7f);
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1.0f, 0.6f);
		return true;
	}

	// ---------------------------------------------------------------- 2. Địa chấn
	private static boolean quake(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		float pw = c.power();
		double radius = 7 + 1.5 * Math.sqrt(pw);
		float dmg = c.dmg(14f);
		Vec3d h = c.flatAim().multiply(0.35);
		Control.push(caster, new Vec3d(h.x, 1.25, h.z));
		caster.fallDistance = 0;
		Fx.sound(w, caster.getPos(), SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.2f, 0.6f);
		Tasks.add(new Tasks.Task() {
			boolean slammed;
			Vec3d at;

			@Override protected void tick() {
				if (!caster.isAlive()) { finish(); return; }
				if (!slammed) {
					caster.fallDistance = 0;
					Vec3d p = caster.getPos();
					debris(w, p, Blocks.DIRT, 6, 0.4, 0.05);
					if (age > 4 && age % 2 == 0) caster.setVelocity(caster.getVelocity().add(0, -0.14, 0));
					if ((age > 6 && caster.isOnGround()) || age > 50) {
						slammed = true;
						at = caster.getPos();
						slam(at);
						age = 0;
					}
				} else {
					double r = age * 1.1;
					if (r > radius) { finish(); return; }
					Fx.ring(w, Fx.blockP(Blocks.DIRT), at.add(0, 0.2, 0), r, (int) (r * 8) + 10);
					Fx.ring(w, Fx.blockP(Blocks.STONE), at.add(0, 0.5, 0), r * 0.8, (int) (r * 5) + 8);
					Fx.ring(w, ParticleTypes.POOF, at.add(0, 0.3, 0), r, (int) (r * 3) + 6);
					for (LivingEntity e : MagicDamage.near(w, at.add(0, 1, 0), r + 1.0, caster)) {
						if (!hit.add(e.getUuid())) continue;
						double d = e.getPos().distanceTo(at);
						float f = (float) Math.max(0.4, 1.0 - d / radius * 0.6);
						MagicDamage.hurt(w, caster, e, E, dmg * f);
						Control.push(e, e.getPos().subtract(at).normalize().multiply(0.4).add(0, 1.1, 0));
					}
				}
			}

			final Set<UUID> hit = new HashSet<>();

			void slam(Vec3d p) {
				Fx.sound(w, p, SoundEvents.ENTITY_GENERIC_EXPLODE, 2.5f, 0.5f);
				Fx.sound(w, p, SoundEvents.BLOCK_ANVIL_LAND, 2f, 0.5f);
				w.spawnParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.3, p.z, 6, 1, 0.2, 1, 0);
				debris(w, p, Blocks.DIRT, 120, 1.5, 0.35);
				debris(w, p, Blocks.STONE, 60, 1.2, 0.4);
				// vết nứt toả ra
				for (int i = 0; i < 12; i++) {
					double a = Math.PI * 2 * i / 12 + w.random.nextDouble() * 0.3;
					Vec3d end = p.add(Math.cos(a) * radius, 0.1, Math.sin(a) * radius);
					Fx.zigzag(w, Fx.blockP(Blocks.COARSE_DIRT), p.add(0, 0.1, 0), end, 1.0, 0.6);
				}
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 3. Ép đất
	private static boolean crush(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		Vec3d target = c.groundPoint(26);
		double r0 = 4.6;
		float dmg = c.dmg(2.4f);
		float burst = c.dmg(18f);
		Fx.sound(w, target, SoundEvents.BLOCK_ROOTED_DIRT_BREAK, 2f, 0.5f);
		Fx.sound(w, target, SoundEvents.ENTITY_RAVAGER_STEP, 1.5f, 0.5f);
		List<Entity> walls = new ArrayList<>();
		int n = 8;
		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			Vec3d p = target.add(Math.cos(a) * r0, 1.5, Math.sin(a) * r0);
			Vec3d in = target.subtract(p).multiply(1, 0, 1).normalize();
			walls.add(Displays.block(w, i % 2 == 0 ? Blocks.DIRT : Blocks.STONE, p, new Vector3f(3.9f, 3.4f, 1.0f), Displays.alignZ(in), false));
		}
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				double t = Math.min(1.0, age / 34.0);
				double r = r0 - (r0 - 1.1) * t;
				for (int i = 0; i < n; i++) {
					Entity e = walls.get(i);
					if (e == null || e.isRemoved()) continue;
					double a = Math.PI * 2 * i / n;
					e.setPosition(target.add(Math.cos(a) * r, 1.5, Math.sin(a) * r));
				}
				if (age % 3 == 0) debris(w, target.add(0, 0.5, 0), Blocks.DIRT, 10, r * 0.7, 0.05);
				if (age % 8 == 0) Fx.sound(w, target, SoundEvents.BLOCK_GRAVEL_STEP, 1.5f, 0.5f);
				if (age % 10 == 0 && age <= 70) {
					for (LivingEntity e : MagicDamage.near(w, target.add(0, 1.2, 0), r0 + 0.3, caster)) {
						Control.lock(e, 14);
						MagicDamage.suffocate(w, caster, e, dmg);
						w.spawnParticles(Fx.blockP(Blocks.DIRT), e.getX(), e.getEyeY(), e.getZ(), 8, 0.3, 0.2, 0.3, 0.02);
					}
				}
				if (age == 40) {
					w.spawnParticles(ParticleTypes.EXPLOSION, target.x, target.y + 1, target.z, 3, 0.6, 0.6, 0.6, 0);
					debris(w, target.add(0, 1, 0), Blocks.STONE, 80, 1.2, 0.3);
					Fx.sound(w, target, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.8f, 0.7f);
					for (LivingEntity e : MagicDamage.near(w, target.add(0, 1.2, 0), r0, caster)) MagicDamage.hurt(w, caster, e, E, burst);
				}
				if (age >= 48) finish();
			}

			@Override protected void end() {
				for (Entity e : walls) Displays.remove(e);
				debris(w, target.add(0, 1.5, 0), Blocks.DIRT, 90, 2.5, 0.2);
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 4. Địa vực
	private static boolean field(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		float dmg = c.dmg(5f);
		Zone z = new Zone(w, caster.getUuid(), E, "earth_zone", c.feet(), 8, 280);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, Fx.blockP(Blocks.STONE), cc, r, 10, 0.3, 0.01);
			Fx.disc(w, Fx.blockP(Blocks.COBBLESTONE), cc, r, 5, 0.6, 0.02);
			Fx.disc(w, ParticleTypes.POOF, cc, r, 1, 0.5, 0.01);
			if (zone.age % 40 == 0) Fx.sound(w, cc, SoundEvents.BLOCK_STONE_STEP, 1.5f, 0.5f);
			if (zone.age % 8 == 0 && zone.age < zone.life - 10) {
				for (int k = 0; k < 2; k++) {
					double a = w.random.nextDouble() * Math.PI * 2, d = Math.sqrt(w.random.nextDouble()) * r * 0.9;
					Vec3d from = cc.add(Math.cos(a) * d, 0.5, Math.sin(a) * d);
					Vec3d vel = new Vec3d((w.random.nextDouble() - 0.5) * 0.5, 0.55 + w.random.nextDouble() * 0.4, (w.random.nextDouble() - 0.5) * 0.5);
					Block[] pool = { Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.STONE };
					Block b = pool[w.random.nextInt(pool.length)];
					float sz = 0.7f + w.random.nextFloat() * 0.5f;
					Projectile pr = new Projectile(w, caster, from, vel);
					pr.gravity = 0.045;
					pr.maxAge = 50;
					pr.hitRadius = 0.5 + sz * 0.4;
					pr.display = Displays.block(w, b, from, sz, false);
					pr.trail = p -> w.spawnParticles(Fx.blockP(b), p.pos.x, p.pos.y, p.pos.z, 1, 0.1, 0.1, 0.1, 0.02);
					pr.onEntity = (p, e) -> {
						if (zone.isOwner(e)) return;
						MagicDamage.hurt(w, caster, e, E, dmg);
						Control.addVelocity(e, new Vec3d(0, 0.35, 0));
						caster.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 100, 1, false, true, true));
						caster.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160, 0, false, false, true));
						w.spawnParticles(Fx.blockP(Blocks.STONE), caster.getX(), caster.getBodyY(0.6), caster.getZ(), 10, 0.4, 0.5, 0.4, 0.05);
					};
					pr.onImpact = p -> {
						debris(w, p.pos, b, 12, 0.3, 0.1);
						Fx.sound(w, p.pos, SoundEvents.BLOCK_GRAVEL_BREAK, 0.7f, 0.9f);
					};
					pr.launch();
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, c.feet(), SoundEvents.ENTITY_GENERIC_EXPLODE, 1.0f, 0.6f);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_STONE_BREAK, 1.5f, 0.5f);
		return true;
	}

	// ---------------------------------------------------------------- 5. Thiên thạch trụ
	private static boolean pillar(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		Vec3d target = c.groundPoint(40);
		double radius = 9 * Zone.sizeMul(caster);
		float damage = c.dmg(80f);
		double fromY = target.y + 48;
		float len = 18f;
		Fx.sound(w, target, SoundEvents.ENTITY_WITHER_SPAWN, 1.5f, 0.6f);
		Entity body = Displays.block(w, Blocks.DEEPSLATE_BRICKS, new Vec3d(target.x, fromY + len / 2, target.z), new Vector3f(3.4f, len, 3.4f), null, false);
		Entity cap = Displays.block(w, Blocks.POLISHED_BLACKSTONE, new Vec3d(target.x, fromY + len + 0.5, target.z), new Vector3f(4.4f, 1.4f, 4.4f), null, false);
		Tasks.add(new Tasks.Task() {
			boolean landed;

			@Override protected void tick() {
				if (!landed) {
					double t = Math.min(1.0, age / 24.0);
					double drop = (fromY - target.y) * t * t;
					double y = fromY - drop;
					if (body != null && !body.isRemoved()) body.setPosition(target.x, y + len / 2, target.z);
					if (cap != null && !cap.isRemoved()) cap.setPosition(target.x, y + len + 0.5, target.z);
					// vòng cảnh báo
					if (age % 2 == 0) {
						Fx.ring(w, Fx.dust(0xFF6A00, 2f), target.add(0, 0.2, 0), radius * t, (int) (radius * t * 6) + 8);
						Fx.ring(w, ParticleTypes.SMOKE, target.add(0, 0.2, 0), radius * 0.4, 16);
					}
					w.spawnParticles(ParticleTypes.POOF, target.x, y, target.z, 10, 1.4, len * 0.3, 1.4, 0.05);
					w.spawnParticles(Fx.blockP(Blocks.DEEPSLATE), target.x, y + len * 0.5, target.z, 6, 1.5, len * 0.4, 1.5, 0.02);
					if (t >= 1.0) {
						landed = true;
						age = 0;
						impact();
					}
				} else if (age >= 60) {
					finish();
				} else {
					if (age % 4 == 0) debris(w, target.add(0, 1, 0), Blocks.STONE, 8, 3, 0.02);
				}
			}

			void impact() {
				Fx.sound(w, target, SoundEvents.ENTITY_GENERIC_EXPLODE, 4f, 0.5f);
				Fx.sound(w, target, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, 3f, 0.6f);
				Fx.sound(w, target, SoundEvents.BLOCK_ANVIL_LAND, 3f, 0.4f);
				w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, target.x, target.y + 1, target.z, 5, 3, 1, 3, 0);
				debris(w, target.add(0, 1, 0), Blocks.DEEPSLATE, 200, 4.5, 0.5);
				debris(w, target.add(0, 1, 0), Blocks.DIRT, 160, 5, 0.45);
				w.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.x, target.y + 1, target.z, 40, 4, 1, 4, 0.08);
				Tasks.add(new Tasks.Task() {
					@Override protected void tick() {
						double r = age * (radius / 8.0);
						Fx.ring(w, Fx.blockP(Blocks.DIRT), target.add(0, 0.3, 0), r, (int) (r * 8) + 14);
						Fx.ring(w, ParticleTypes.POOF, target.add(0, 0.5, 0), r, (int) (r * 4) + 8);
						if (age >= 9) finish();
					}
				});
				for (LivingEntity e : MagicDamage.near(w, target.add(0, 1.5, 0), radius, caster)) {
					double d = e.getPos().distanceTo(target);
					float f = (float) Math.max(0.35, 1.0 - d / radius * 0.65);
					MagicDamage.hurt(w, caster, e, E, damage * f);
					Control.push(e, e.getPos().subtract(target).normalize().multiply(1.1 * f).add(0, 0.8, 0));
				}
			}

			@Override protected void end() {
				Displays.remove(body);
				Displays.remove(cap);
				debris(w, target.add(0, 6, 0), Blocks.DEEPSLATE, 160, 2.5, 0.2);
				Fx.sound(w, target, SoundEvents.BLOCK_DEEPSLATE_BREAK, 2f, 0.6f);
			}
		});
		return true;
	}
}
