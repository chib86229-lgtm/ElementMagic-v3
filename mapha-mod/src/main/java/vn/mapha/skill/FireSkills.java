package vn.mapha.skill;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import vn.mapha.fx.Control;
import vn.mapha.fx.Displays;
import vn.mapha.fx.Fx;
import vn.mapha.fx.Tasks;
import vn.mapha.magic.Element;

/** ====== LỬA (Hiếm) — kháng hiệu ứng lửa ====== */
public final class FireSkills {
	private static final Element E = Element.LUA;
	private static final int ORANGE = 0xFF7A1A;
	private static final int YELLOW = 0xFFD23F;

	private FireSkills() {}

	public static void register() {
		Skills.add(new Skill(E, 0, "Hỏa Cầu",
			"Bắn một quả cầu lửa nổ khi trúng. Cấp càng cao càng to. Giữ Shift để cường hoá: tốn x2 mana, to và mạnh hơn.",
			18, 14, true, "", FireSkills::fireball));
		Skills.add(new Skill(E, 1, "Lốc Xoáy Lửa",
			"Hoá thân thành lốc xoáy lửa trong 5 giây: hút, thiêu và hất tung kẻ địch. Cấp càng cao lốc càng to. Giữ Shift để cường hoá.",
			40, 260, true, "", FireSkills::tornado));
		Skill bombSkill = new Skill(E, 2, "Hỏa Bom",
			"Biến thành quả bom lửa bay vút lên trời rồi nổ tung. Máu càng thấp sát thương càng khủng (còn nửa tim có thể gây gần 5000).",
			60, 500, true, "", FireSkills::bomb);
		Skills.add(bombSkill);
		Skills.add(new Skill(E, 3, "Hỏa Vực",
			"Mở vùng lửa bán kính 8 (~200 block) thiêu đốt mọi kẻ địch bên trong liên tục trong 12 giây.",
			50, 420, false, "", FireSkills::zone));
		Skills.add(new Skill(E, 4, "Thái Dương Giáng Thế",
			"Chiêu đặc biệt: gọi một mặt trời rơi xuống chỗ bạn đứng, gây vụ nổ khủng khiếp.",
			120, 1200, false, "Máu dưới 50% và đang mở Hỏa Vực của bản thân", FireSkills::sun));
	}

	// ---------------------------------------------------------------- 1. Hỏa cầu
	private static boolean fireball(SkillContext c) {
		float pw = c.power();
		float size = 0.55f + 0.22f * pw;
		ServerWorld w = c.world;
		Vec3d start = c.eye().add(c.aim.multiply(1.3)).add(0, -0.25, 0);
		Projectile pr = new Projectile(w, c.caster, start, c.aim.multiply(1.5));
		pr.maxAge = 55;
		pr.hitRadius = 0.45 + size * 0.4;
		pr.display = Displays.block(w, Blocks.SHROOMLIGHT, start, size, true);
		pr.extras.add(Displays.block(w, Blocks.MAGMA_BLOCK, start, size * 1.55f, true));
		float dmg = c.dmg(7f);
		LivingEntity[] direct = new LivingEntity[1];
		pr.trail = p -> {
			Vec3d at = p.pos;
			w.spawnParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 5, size * 0.3, size * 0.3, size * 0.3, 0.02);
			w.spawnParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 4, size * 0.5, size * 0.5, size * 0.5, 0.01);
			w.spawnParticles(Fx.dust2(YELLOW, 0xFF3B00, 1.6f), at.x, at.y, at.z, 6, size * 0.4, size * 0.4, size * 0.4, 0);
			if (p.age % 2 == 0) w.spawnParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 1, 0.1, 0.1, 0.1, 0.01);
			if (p.age % 4 == 0) w.spawnParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 1, 0.2, 0.2, 0.2, 0);
		};
		pr.onEntity = (p, e) -> {
			direct[0] = e;
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			e.setOnFireFor(4 + pw);
		};
		pr.onImpact = p -> blast(w, c.caster, p.pos, 2.2 + size * 1.6, dmg * 0.7f, direct[0], 3, 0.7);
		pr.launch();
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_BLAZE_SHOOT, 1.0f, 0.8f);
		Fx.sound(w, c.eye(), SoundEvents.ITEM_FIRECHARGE_USE, 0.8f, 1.1f);
		return true;
	}

	/** Vụ nổ lửa không phá block: sát thương giảm dần theo khoảng cách, hất tung. */
	static void blast(ServerWorld w, LivingEntity owner, Vec3d at, double radius, float dmg, Entity skip, int igniteSec, double knock) {
		w.spawnParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, (int) Math.max(1, radius), radius * 0.3, radius * 0.3, radius * 0.3, 0);
		w.spawnParticles(ParticleTypes.FLAME, at.x, at.y, at.z, (int) (radius * 18), radius * 0.4, radius * 0.4, radius * 0.4, 0.18);
		w.spawnParticles(Fx.dust2(YELLOW, 0xCC2200, 2.2f), at.x, at.y, at.z, (int) (radius * 14), radius * 0.45, radius * 0.45, radius * 0.45, 0);
		w.spawnParticles(ParticleTypes.LAVA, at.x, at.y, at.z, (int) (radius * 4), radius * 0.3, radius * 0.3, radius * 0.3, 0);
		w.spawnParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.5, at.z, (int) (radius * 4), radius * 0.3, radius * 0.3, radius * 0.3, 0.05);
		Fx.ring(w, ParticleTypes.FLAME, at.add(0, 0.2, 0), radius * 0.8, (int) (radius * 14));
		Fx.sound(w, at, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.0f, 1.2f);
		for (LivingEntity e : MagicDamage.near(w, at, radius, owner)) {
			if (e == skip) continue;
			double d = e.getPos().add(0, e.getHeight() * 0.5, 0).distanceTo(at);
			float f = (float) Math.max(0.35, 1.0 - d / radius);
			MagicDamage.hurt(w, owner, e, E, dmg * f);
			e.setOnFireFor(igniteSec);
			Vec3d dir = e.getPos().add(0, 0.5, 0).subtract(at).normalize();
			Control.addVelocity(e, dir.multiply(knock * f).add(0, 0.25 * f, 0));
		}
	}

	// ---------------------------------------------------------------- 2. Lốc xoáy
	private static boolean tornado(SkillContext c) {
		float pw = c.power();
		double radius = 1.8 + 0.9 * Math.sqrt(pw);
		double height = 6 + radius;
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		float dmg = c.dmg(3f);
		Fx.sound(w, caster.getPos(), SoundEvents.ENTITY_BLAZE_BURN, 1.2f, 0.6f);
		Fx.sound(w, caster.getPos(), SoundEvents.ITEM_FIRECHARGE_USE, 1.2f, 0.6f);
		caster.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 110, 2, false, false, true));
		caster.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 120, 0, false, false, false));
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (!caster.isAlive() || age > 100) { finish(); return; }
				Vec3d base = caster.getPos();
				double ph = age * 0.55;
				for (int layer = 0; layer < 14; layer++) {
					double t = layer / 13.0;
					double h = t * height;
					double r = 0.4 + t * radius;
					for (int arm = 0; arm < 3; arm++) {
						double a = ph + layer * 0.5 + arm * Math.PI * 2 / 3;
						double x = base.x + Math.cos(a) * r, z = base.z + Math.sin(a) * r;
						w.spawnParticles(ParticleTypes.FLAME, x, base.y + h, z, 1, 0.05, 0.05, 0.05, 0.01);
						w.spawnParticles(Fx.dust2(YELLOW, 0xFF3300, 1.4f), x, base.y + h, z, 1, 0.1, 0.1, 0.1, 0);
					}
					if (layer % 3 == 0) w.spawnParticles(ParticleTypes.LARGE_SMOKE, base.x, base.y + h, base.z, 1, r * 0.4, 0.1, r * 0.4, 0.02);
				}
				Fx.ring(w, ParticleTypes.LAVA, base.add(0, 0.2, 0), radius * 0.9, 3, ph);
				if (age % 20 == 0) Fx.sound(w, base, SoundEvents.BLOCK_FIRE_AMBIENT, 1.2f, 0.6f);
				if (age % 4 == 0) {
					for (LivingEntity e : MagicDamage.near(w, base.add(0, height * 0.4, 0), radius * 1.3 + 1.2, caster)) {
						if (Math.abs(e.getY() - base.y) > height) continue;
						MagicDamage.hurt(w, caster, e, E, dmg);
						e.setOnFireFor(4);
						Vec3d toC = new Vec3d(base.x - e.getX(), 0, base.z - e.getZ());
						Vec3d tang = new Vec3d(-toC.z, 0, toC.x).normalize();
						Control.push(e, e.getVelocity().multiply(0.4).add(tang.multiply(0.45)).add(toC.normalize().multiply(0.12)).add(0, 0.42, 0));
					}
				}
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 3. Hỏa bom
	private static boolean bomb(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		float pw = c.power();
		double radius = 8 + 2.0 * Math.sqrt(pw);
		Vec3d h = c.flatAim().multiply(0.25);
		Control.push(caster, new Vec3d(h.x, 1.55, h.z));
		caster.fallDistance = 0;
		Fx.sound(w, caster.getPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.4f, 0.6f);
		Fx.sound(w, caster.getPos(), SoundEvents.ENTITY_BLAZE_SHOOT, 1.4f, 0.5f);
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (!caster.isAlive()) { finish(); return; }
				Vec3d at = caster.getPos().add(0, caster.getHeight() * 0.5, 0);
				double ph = age * 0.9;
				for (int i = 0; i < 3; i++) {
					double a = ph + i * Math.PI * 2 / 3;
					double r = 0.7 + age * 0.03;
					w.spawnParticles(ParticleTypes.FLAME, at.x + Math.cos(a) * r, at.y, at.z + Math.sin(a) * r, 3, 0.1, 0.1, 0.1, 0.03);
					w.spawnParticles(Fx.dust2(YELLOW, 0xFF2200, 1.8f), at.x + Math.cos(a) * r, at.y, at.z + Math.sin(a) * r, 2, 0.1, 0.1, 0.1, 0);
				}
				w.spawnParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y - 0.3, at.z, 2, 0.2, 0.2, 0.2, 0.02);
				w.spawnParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 6, 0.5, 0.5, 0.5, 0.05);
				Fx.sphere(w, ParticleTypes.FLAME, at, 0.8 + age * 0.045, 10);
				if (age == 6 || age == 14) Fx.sound(w, at, SoundEvents.BLOCK_FIRE_AMBIENT, 1.0f, 1.8f);
				caster.fallDistance = 0;
				if (age >= 22) {
					explode(at);
					finish();
				}
			}

			void explode(Vec3d at) {
				float maxHp = caster.getMaxHealth();
				double missing = Math.max(0, 1.0 - caster.getHealth() / maxHp);
				double total = 18 * pw + 5000.0 * Math.pow(missing, 3);
				Fx.sound(w, at, SoundEvents.ENTITY_GENERIC_EXPLODE, 2.5f, 0.6f);
				Fx.sound(w, at, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, 2.0f, 0.7f);
				w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 4, 1.5, 1.5, 1.5, 0);
				w.spawnParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 400, radius * 0.25, radius * 0.25, radius * 0.25, 0.35);
				w.spawnParticles(Fx.dust2(YELLOW, 0xAA1100, 3.0f), at.x, at.y, at.z, 250, radius * 0.3, radius * 0.3, radius * 0.3, 0);
				w.spawnParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 60, radius * 0.3, radius * 0.3, radius * 0.3, 0);
				w.spawnParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 80, radius * 0.3, radius * 0.3, radius * 0.3, 0.1);
				Tasks.add(new Tasks.Task() {
					@Override protected void tick() {
						double r = age * (radius / 10.0);
						Fx.ring(w, ParticleTypes.FLAME, at, r, (int) (r * 10) + 12);
						Fx.ring(w, Fx.dust(ORANGE, 2f), at.add(0, 0.5, 0), r * 0.8, (int) (r * 8) + 8);
						if (age >= 10) finish();
					}
				});
				for (LivingEntity e : MagicDamage.near(w, at, radius, caster)) {
					double d = e.getPos().distanceTo(at);
					float f = (float) Math.max(0.3, 1.0 - d / radius);
					MagicDamage.hurt(w, caster, e, E, (float) (total * f));
					e.setOnFireFor(6);
					Control.push(e, e.getPos().add(0, 0.5, 0).subtract(at).normalize().multiply(1.2 * f).add(0, 0.6, 0));
				}
				caster.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 200, 0, false, false, true));
				caster.fallDistance = 0;
				if (caster instanceof ServerPlayerEntity sp)
					sp.sendMessage(Text.literal(String.format("💥 Hỏa Bom: %.0f sát thương gốc (máu càng thấp càng đau!)", total)).withColor(ORANGE), true);
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 4. Hỏa vực
	private static boolean zone(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d center = c.feet();
		float dmg = c.dmg(2.2f);
		Zone z = new Zone(w, c.caster.getUuid(), E, "fire_zone", center, 8, 240);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, ParticleTypes.FLAME, cc, r, 10, 0.4, 0.03);
			Fx.disc(w, ParticleTypes.SMALL_FLAME, cc, r, 8, 1.2, 0.02);
			Fx.disc(w, Fx.dust2(YELLOW, 0xFF2200, 1.5f), cc, r, 6, 2.2, 0);
			if (zone.age % 3 == 0) Fx.disc(w, ParticleTypes.LAVA, cc, r, 1, 0.2, 0);
			if (zone.age % 6 == 0) Fx.disc(w, ParticleTypes.LARGE_SMOKE, cc, r, 1, 3, 0.02);
			if (zone.age % 40 == 0) Fx.sound(w, cc, SoundEvents.BLOCK_FIRE_AMBIENT, 1.6f, 0.8f);
			if (zone.age % 15 == 0) {
				double a = w.random.nextDouble() * Math.PI * 2, d = Math.sqrt(w.random.nextDouble()) * r;
				Vec3d p = cc.add(Math.cos(a) * d, 0, Math.sin(a) * d);
				for (int i = 0; i < 8; i++) w.spawnParticles(ParticleTypes.FLAME, p.x, p.y + i * 0.5, p.z, 4, 0.12, 0.1, 0.12, 0.02);
			}
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					MagicDamage.hurt(w, c.caster, e, E, dmg);
					e.setOnFireFor(3);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.ENTITY_BLAZE_SHOOT, 1.4f, 0.5f);
		Fx.sound(w, center, SoundEvents.ENTITY_GENERIC_EXPLODE, 0.8f, 1.6f);
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				Fx.ring(w, ParticleTypes.FLAME, center.add(0, 0.3, 0), age * 0.8, 20 + age * 6);
				if (age >= 10) finish();
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 5. Mặt trời
	private static boolean sun(SkillContext c) {
		LivingEntity caster = c.caster;
		ServerWorld w = c.world;
		if (caster.getHealth() >= caster.getMaxHealth() * 0.5f) return c.fail("Chỉ dùng được khi máu dưới 50%!");
		if (Zones.ownZone(caster, E, "fire_zone") == null) return c.fail("Cần đang mở Hỏa Vực của bản thân!");
		Vec3d ground = caster.getPos();
		Vec3d start = ground.add(0, 34, 0);
		float damage = c.dmg(70f);
		double radius = 18 * Zone.sizeMul(caster);
		Fx.sound(w, ground, SoundEvents.ENTITY_WITHER_SPAWN, 1.8f, 0.5f);
		Fx.sound(w, ground, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1.8f, 0.5f);
		Entity core = Displays.block(w, Blocks.GLOWSTONE, start, 5f, true);
		Entity mid = Displays.block(w, Blocks.SHROOMLIGHT, start, 7f, true);
		Entity shell = Displays.block(w, Blocks.ORANGE_STAINED_GLASS, start, 9.5f, true);
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				double t = Math.min(1.0, age / 50.0);
				double y = start.y - (start.y - ground.y - 3.5) * t * t;
				Vec3d p = new Vec3d(ground.x, y, ground.z);
				for (Entity e : new Entity[] { core, mid, shell }) {
					if (e != null && !e.isRemoved()) e.setPosition(p);
				}
				Fx.sphere(w, ParticleTypes.FLAME, p, 5.2, 30);
				Fx.sphere(w, Fx.dust2(YELLOW, 0xFF4400, 3.5f), p, 5.6, 24);
				for (int i = 0; i < 6; i++) {
					double a = age * 0.3 + i * Math.PI / 3;
					Vec3d ray = p.add(Math.cos(a) * 8, Math.sin(a * 2) * 2, Math.sin(a) * 8);
					Fx.line(w, ParticleTypes.SMALL_FLAME, p, ray, 0.9);
				}
				w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 5, p.z, 4, 2, 1, 2, 0.02);
				if (age % 2 == 0) {
					Fx.ring(w, Fx.dust(0xFF2200, 2f), ground.add(0, 0.2, 0), radius * t, (int) (radius * t * 6) + 6);
					Fx.ring(w, ParticleTypes.FLAME, ground.add(0, 0.2, 0), radius * 0.35, 20);
				}
				if (age % 10 == 0) Fx.sound(w, ground, SoundEvents.BLOCK_FIRE_AMBIENT, 2f, 0.5f);
				if (age >= 52) {
					impact(new Vec3d(ground.x, ground.y + 0.5, ground.z));
					finish();
				}
			}

			void impact(Vec3d at) {
				Fx.sound(w, at, SoundEvents.ENTITY_GENERIC_EXPLODE, 4f, 0.5f);
				Fx.sound(w, at, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, 4f, 0.5f);
				Fx.sound(w, at, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 4f, 0.6f);
				w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 1, at.z, 12, 5, 2, 5, 0);
				w.spawnParticles(ParticleTypes.FLAME, at.x, at.y + 1, at.z, 900, 6, 3, 6, 0.5);
				w.spawnParticles(Fx.dust2(0xFFEE88, 0xAA1100, 4f), at.x, at.y + 1, at.z, 500, 7, 4, 7, 0);
				w.spawnParticles(ParticleTypes.LAVA, at.x, at.y + 1, at.z, 150, 6, 2, 6, 0);
				w.spawnParticles(ParticleTypes.FLASH, at.x, at.y + 3, at.z, 3, 0.5, 0.5, 0.5, 0);
				Tasks.add(new Tasks.Task() {
					@Override protected void tick() {
						double r = age * (radius / 12.0);
						Fx.ring(w, ParticleTypes.FLAME, at.add(0, 0.3, 0), r, (int) (r * 9) + 14);
						Fx.ring(w, Fx.dust(YELLOW, 2.5f), at.add(0, 1.2 + age * 0.1, 0), r * 0.9, (int) (r * 7) + 10);
						Fx.ring(w, ParticleTypes.LARGE_SMOKE, at.add(0, 0.5, 0), r, (int) (r * 3) + 6);
						if (age >= 14) finish();
					}
				});
				for (LivingEntity e : MagicDamage.near(w, at, radius, caster)) {
					double d = e.getPos().distanceTo(at);
					float f = (float) Math.max(0.4, 1.0 - d / radius * 0.6);
					MagicDamage.hurt(w, caster, e, E, damage * f);
					e.setOnFireFor(10);
					Control.push(e, e.getPos().add(0, 0.4, 0).subtract(at).normalize().multiply(1.8 * f).add(0, 0.9, 0));
				}
				Tasks.every(5, 60, n -> Fx.disc(w, ParticleTypes.FLAME, at, radius * 0.7, 40, 0.6, 0.03));
				caster.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 200, 0));
				Zone zz = Zones.ownZone(caster, E, "fire_zone");
				if (zz != null) zz.life += 120;
			}

			@Override protected void end() {
				Displays.remove(core);
				Displays.remove(mid);
				Displays.remove(shell);
			}
		});
		return true;
	}
}
