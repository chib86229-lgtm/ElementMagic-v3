package vn.mapha.skill;

import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import vn.mapha.fx.Control;
import vn.mapha.fx.Displays;
import vn.mapha.fx.Fx;
import vn.mapha.fx.Tasks;
import vn.mapha.magic.Element;

/** ====== v3: hệ ĐỘC, TÌNH YÊU, BÓNG TỐI (dành cho quái/boss; admin có thể thử bằng /mapha set) ====== */
public final class ExtraSkills {
	private static final Element POI = Element.DOC;
	private static final Element LOV = Element.TINH;
	private static final Element DRK = Element.TOI;

	private ExtraSkills() {}

	public static void register() {
		// ---------------- ĐỘC ----------------
		Skills.add(new Skill(POI, 0, "Độc Tiễn", "Bắn cầu độc, trúng mục tiêu bị trúng độc.", 14, 12, true, "", ExtraSkills::poisonBolt));
		Skills.add(new Skill(POI, 1, "Phun Nọc", "Phun nọc độc thành hình quạt phía trước, gây độc và làm chậm.", 26, 100, true, "", ExtraSkills::venomSpray));
		Skills.add(new Skill(POI, 2, "Mây Độc", "Tạo đám mây độc: kẻ địch trong đó bị độc và choáng váng.", 40, 300, false, "", ExtraSkills::toxicCloud));
		Skills.add(new Skill(POI, 3, "Rắn Cắn", "Lao tới mục tiêu và cắn: sát thương lớn kèm độc nặng.", 30, 160, false, "", ExtraSkills::serpentBite));
		Skills.add(new Skill(POI, 4, "Đại Dịch", "Đặc biệt: bùng phát dịch bệnh trong Mây Độc của bản thân.", 80, 800, false, "Phải đang mở Mây Độc của bản thân", ExtraSkills::plague));
		// ---------------- TÌNH YÊU ----------------
		Skills.add(new Skill(LOV, 0, "Mũi Tên Trái Tim", "Bắn mũi tên trái tim làm kẻ địch yếu đi.", 14, 12, true, "", ExtraSkills::heartArrow));
		Skills.add(new Skill(LOV, 1, "Nụ Hôn Mê Hoặc", "Nụ hôn xuyên qua mọi kẻ địch, khiến chúng si mê đứng yên.", 30, 160, false, "", ExtraSkills::charmKiss));
		Skills.add(new Skill(LOV, 2, "Vòng Tay Siết", "Kéo mục tiêu vào lòng rồi siết chặt, hút máu.", 34, 200, false, "", ExtraSkills::embrace));
		Skills.add(new Skill(LOV, 3, "Vườn Tình Ái", "Tạo vùng tình yêu: hút máu kẻ địch hồi cho bản thân.", 46, 360, false, "", ExtraSkills::loveGarden));
		Skills.add(new Skill(LOV, 4, "Tình Yêu Tuyệt Đối", "Đặc biệt: trói mọi kẻ địch trong Vườn Tình Ái và hút máu mạnh.", 90, 900, false, "Phải đang mở Vườn Tình Ái của bản thân", ExtraSkills::absoluteLove));
		// ---------------- BÓNG TỐI ----------------
		Skills.add(new Skill(DRK, 0, "Cầu Bóng Tối", "Bắn cầu bóng tối làm mù mục tiêu.", 15, 12, true, "", ExtraSkills::shadowOrb));
		Skills.add(new Skill(DRK, 1, "Lưỡi Hái Bóng Đêm", "Vung lưỡi hái bóng tối chém một vòng cung phía trước.", 24, 90, true, "", ExtraSkills::scythe));
		Skills.add(new Skill(DRK, 2, "Dịch Chuyển Bóng", "Hoá thành bóng tối lao tới trước và nổ ra khi đến nơi.", 30, 200, false, "", ExtraSkills::shadowStep));
		Skills.add(new Skill(DRK, 3, "Hố Đen", "Chiêu cuối: tạo hố đen hút mọi thứ rồi phát nổ.", 70, 700, false, "", ExtraSkills::blackHole));
		Skills.add(new Skill(DRK, 4, "Vực Hư Vô", "Đặc biệt: vùng hư vô làm mù, héo mòn mọi kẻ địch bên trong.", 85, 800, false, "", ExtraSkills::voidRealm));
	}

	// ------------------------------------------------------------ tiện ích
	private static Projectile bolt(SkillContext c, Element el, Block blk, int rgb, ParticleEffect sig, float size,
								   double speed, float dmg, BiConsumer<Projectile, LivingEntity> extra) {
		ServerWorld w = c.world;
		Vec3d start = c.eye().add(c.aim.multiply(1.2)).add(0, -0.2, 0);
		Projectile pr = new Projectile(w, c.caster, start, c.aim.multiply(speed));
		pr.maxAge = 50;
		pr.hitRadius = 0.5 + size * 0.3;
		pr.display = Displays.block(w, blk, start, size, true);
		pr.trail = p -> {
			w.spawnParticles(Fx.dust(rgb, 1.5f), p.pos.x, p.pos.y, p.pos.z, 4, size * 0.25, size * 0.25, size * 0.25, 0);
			w.spawnParticles(sig, p.pos.x, p.pos.y, p.pos.z, 1, 0.1, 0.1, 0.1, 0.01);
		};
		pr.onEntity = (p, e) -> {
			MagicDamage.hurt(w, c.caster, e, el, dmg);
			if (extra != null) extra.accept(p, e);
		};
		pr.onImpact = p -> {
			w.spawnParticles(Fx.dust(rgb, 2.0f), p.pos.x, p.pos.y, p.pos.z, 25, 0.5, 0.5, 0.5, 0.05);
			w.spawnParticles(sig, p.pos.x, p.pos.y, p.pos.z, 12, 0.5, 0.5, 0.5, 0.08);
			Fx.sound(w, p.pos, SoundEvents.ENTITY_GENERIC_SPLASH, 0.8f, 1.2f);
		};
		return pr;
	}

	private static void effect(LivingEntity e, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> eff, int ticks, int amp) {
		e.addStatusEffect(new StatusEffectInstance(eff, ticks, amp));
	}

	// ------------------------------------------------------------ ĐỘC
	private static boolean poisonBolt(SkillContext c) {
		float size = 0.5f + 0.12f * c.power();
		bolt(c, POI, Blocks.GREEN_CONCRETE, 0x7CDB3A, ParticleTypes.SNEEZE, size, 1.5, c.dmg(6f),
			(p, e) -> effect(e, StatusEffects.POISON, 120, 1)).launch();
		Fx.sound(c.world, c.eye(), SoundEvents.ENTITY_SPIDER_AMBIENT, 1.0f, 0.6f);
		return true;
	}

	private static boolean venomSpray(SkillContext c) {
		ServerWorld w = c.world;
		float dmg = c.dmg(1.6f);
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_LLAMA_SPIT, 1.2f, 0.6f);
		Tasks.every(2, 24, n -> {
			if (!c.caster.isAlive()) return;
			Vec3d aim = c.caster.getRotationVec(1f);
			Vec3d o = c.caster.getEyePos().add(aim.multiply(0.8));
			for (int i = 0; i < 14; i++) {
				Vec3d d = aim.add((w.random.nextDouble() - 0.5) * 0.5, (w.random.nextDouble() - 0.5) * 0.4, (w.random.nextDouble() - 0.5) * 0.5).normalize();
				w.spawnParticles(Fx.dust(0x7CDB3A, 1.6f), o.x, o.y, o.z, 0, d.x, d.y, d.z, 0.5);
				if (i % 4 == 0) w.spawnParticles(ParticleTypes.SNEEZE, o.x, o.y, o.z, 0, d.x, d.y, d.z, 0.4);
			}
			for (LivingEntity e : MagicDamage.near(w, o.add(aim.multiply(3.5)), 5, c.caster)) {
				Vec3d to = e.getPos().add(0, e.getHeight() * 0.5, 0).subtract(c.caster.getEyePos());
				if (to.length() < 8 && to.normalize().dotProduct(aim) > 0.7) {
					MagicDamage.hurt(w, c.caster, e, POI, dmg);
					effect(e, StatusEffects.POISON, 100, 1);
					Control.slow(e, 40, 1);
				}
			}
		});
		return true;
	}

	private static boolean toxicCloud(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d center = c.groundPoint(20);
		float dmg = c.dmg(1.0f);
		Zone z = new Zone(w, c.caster.getUuid(), POI, "toxic_cloud", center, 6, 220);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, Fx.dust2(0x7CDB3A, 0x2E6B12, 2.2f), cc, r, 14, 2.5, 0);
			Fx.disc(w, ParticleTypes.SNEEZE, cc, r, 4, 2, 0.01);
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					MagicDamage.hurt(w, c.caster, e, POI, dmg);
					effect(e, StatusEffects.POISON, 60, 1);
					effect(e, StatusEffects.NAUSEA, 80, 0);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.ENTITY_WITCH_THROW, 1.2f, 0.5f);
		return true;
	}

	private static boolean serpentBite(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity t = c.targetEntity(16, 0.7);
		if (t == null) return c.fail("Cần ngắm vào một mục tiêu!");
		Vec3d dir = t.getPos().subtract(c.caster.getPos()).normalize();
		Control.push(c.caster, dir.multiply(1.5).add(0, 0.25, 0));
		float dmg = c.dmg(10f);
		Fx.sound(w, c.feet(), SoundEvents.ENTITY_SPIDER_HURT, 1.2f, 0.5f);
		Tasks.after(6, () -> {
			if (!t.isAlive() || c.caster.squaredDistanceTo(t) > 36) return;
			MagicDamage.hurt(w, c.caster, t, POI, dmg);
			effect(t, StatusEffects.POISON, 200, 2);
			effect(t, StatusEffects.WITHER, 60, 0);
			w.spawnParticles(Fx.dust(0x7CDB3A, 2.2f), t.getX(), t.getBodyY(0.6), t.getZ(), 40, 0.4, 0.5, 0.4, 0.1);
			Fx.sound(w, t.getPos(), SoundEvents.ENTITY_SPIDER_STEP, 1.2f, 0.4f);
		});
		return true;
	}

	private static boolean plague(SkillContext c) {
		ServerWorld w = c.world;
		Zone zone = Zones.ownZone(c.caster, POI, "toxic_cloud");
		if (zone == null) return c.fail("Cần đang mở Mây Độc của bản thân!");
		float dmg = c.dmg(14f);
		Vec3d cc = zone.center;
		double r = zone.effRadius();
		for (LivingEntity e : zone.inside()) {
			if (zone.isOwner(e)) continue;
			MagicDamage.hurt(w, c.caster, e, POI, dmg);
			effect(e, StatusEffects.POISON, 300, 2);
			effect(e, StatusEffects.WITHER, 100, 1);
			Control.slow(e, 100, 2);
		}
		Tasks.every(1, 20, n -> Fx.ring(w, Fx.dust(0x7CDB3A, 2.2f), cc.add(0, 0.2 + n * 0.1, 0), r * (n + 1) / 20.0, 40 + n * 4));
		w.spawnParticles(ParticleTypes.SNEEZE, cc.x, cc.y + 1, cc.z, 120, r * 0.4, 1.0, r * 0.4, 0.1);
		Fx.sound(w, cc, SoundEvents.ENTITY_WITHER_AMBIENT, 1.5f, 0.6f);
		return true;
	}

	// ------------------------------------------------------------ TÌNH YÊU
	private static boolean heartArrow(SkillContext c) {
		float size = 0.45f + 0.1f * c.power();
		bolt(c, LOV, Blocks.PINK_CONCRETE, 0xFF5FA8, ParticleTypes.HEART, size, 1.6, c.dmg(6f), (p, e) -> {
			effect(e, StatusEffects.WEAKNESS, 100, 1);
			Control.slow(e, 60, 1);
		}).launch();
		Fx.sound(c.world, c.eye(), SoundEvents.ENTITY_ALLAY_AMBIENT_WITH_ITEM, 1.2f, 1.4f);
		return true;
	}

	private static boolean charmKiss(SkillContext c) {
		ServerWorld w = c.world;
		float dmg = c.dmg(3f);
		Projectile pr = bolt(c, LOV, Blocks.RED_CONCRETE, 0xFF3A8C, ParticleTypes.HEART, 0.6f, 1.3, dmg, (p, e) -> {
			Control.lock(e, 50);
			w.spawnParticles(ParticleTypes.HEART, e.getX(), e.getEyeY() + 0.4, e.getZ(), 8, 0.4, 0.3, 0.4, 0.05);
			c.caster.heal(2f);
		});
		pr.pierce = true;
		pr.maxAge = 40;
		pr.launch();
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_ALLAY_ITEM_GIVEN, 1.2f, 1.2f);
		return true;
	}

	private static boolean embrace(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity t = c.targetEntity(18, 0.8);
		if (t == null) return c.fail("Cần ngắm vào một mục tiêu!");
		Vec3d pull = c.caster.getPos().subtract(t.getPos());
		Control.push(t, pull.normalize().multiply(Math.min(1.8, 0.4 + pull.length() * 0.15)).add(0, 0.3, 0));
		float dmg = c.dmg(9f);
		Fx.line(w, ParticleTypes.HEART, c.eye(), t.getPos().add(0, t.getHeight() * 0.5, 0), 0.6);
		Tasks.after(8, () -> {
			if (!t.isAlive() || c.caster.squaredDistanceTo(t) > 49) return;
			MagicDamage.hurt(w, c.caster, t, LOV, dmg);
			Control.lock(t, 30);
			c.caster.heal(dmg * 0.5f);
			w.spawnParticles(ParticleTypes.HEART, t.getX(), t.getBodyY(0.7), t.getZ(), 25, 0.5, 0.6, 0.5, 0.1);
			Fx.sound(w, t.getPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.8f);
		});
		return true;
	}

	private static boolean loveGarden(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d center = c.groundPoint(12);
		float dmg = c.dmg(0.9f);
		Zone z = new Zone(w, c.caster.getUuid(), LOV, "love_garden", center, 6, 240);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, ParticleTypes.HEART, cc, r, 3, 3, 0.02);
			Fx.disc(w, Fx.dust2(0xFF5FA8, 0xFFFFFF, 1.6f), cc, r, 8, 2.5, 0);
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					if (MagicDamage.hurt(w, c.caster, e, LOV, dmg)) c.caster.heal(dmg * 0.8f);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.5f, 1.4f);
		return true;
	}

	private static boolean absoluteLove(SkillContext c) {
		ServerWorld w = c.world;
		Zone zone = Zones.ownZone(c.caster, LOV, "love_garden");
		if (zone == null) return c.fail("Cần đang mở Vườn Tình Ái của bản thân!");
		float dmg = c.dmg(12f);
		Vec3d cc = zone.center;
		for (LivingEntity e : zone.inside()) {
			if (zone.isOwner(e)) continue;
			if (MagicDamage.hurt(w, c.caster, e, LOV, dmg)) c.caster.heal(dmg * 0.5f);
			Control.lock(e, 60);
			w.spawnParticles(ParticleTypes.HEART, e.getX(), e.getBodyY(0.8), e.getZ(), 20, 0.5, 0.6, 0.5, 0.1);
		}
		Tasks.every(1, 24, n -> Fx.ring(w, Fx.dust(0xFF3A8C, 2.4f), cc.add(0, 0.2 + n * 0.12, 0), zone.effRadius() * (1 - n / 30.0), 50));
		w.spawnParticles(ParticleTypes.HEART, cc.x, cc.y + 2, cc.z, 100, zone.effRadius() * 0.4, 1.5, zone.effRadius() * 0.4, 0.15);
		Fx.sound(w, cc, SoundEvents.ENTITY_PLAYER_LEVELUP, 1.5f, 0.6f);
		return true;
	}

	// ------------------------------------------------------------ BÓNG TỐI
	private static boolean shadowOrb(SkillContext c) {
		float size = 0.55f + 0.12f * c.power();
		bolt(c, DRK, Blocks.CRYING_OBSIDIAN, 0x4B1A8A, ParticleTypes.SQUID_INK, size, 1.5, c.dmg(7f),
			(p, e) -> effect(e, StatusEffects.BLINDNESS, 80, 0)).launch();
		Fx.sound(c.world, c.eye(), SoundEvents.ENTITY_ENDERMAN_SCREAM, 0.8f, 0.6f);
		return true;
	}

	private static boolean scythe(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d aim = c.flatAim();
		Vec3d base = c.caster.getPos().add(0, c.caster.getHeight() * 0.6, 0);
		float dmg = c.dmg(7f);
		double reach = 5.0 + 0.3 * c.power();
		Vec3d[] b = Fx.basis(aim);
		for (int i = -12; i <= 12; i++) {
			double a = i * 0.075;
			Vec3d d = aim.multiply(Math.cos(a)).add(b[0].multiply(Math.sin(a)));
			for (double rr = 1.5; rr <= reach; rr += 0.7) {
				Vec3d p = base.add(d.multiply(rr));
				w.spawnParticles(Fx.dust(0x4B1A8A, 1.8f), p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
			}
			Vec3d tip = base.add(d.multiply(reach));
			w.spawnParticles(ParticleTypes.SQUID_INK, tip.x, tip.y, tip.z, 1, 0, 0, 0, 0.02);
		}
		for (LivingEntity e : MagicDamage.near(w, base.add(aim.multiply(reach * 0.5)), reach, c.caster)) {
			Vec3d to = e.getPos().subtract(base);
			if (to.length() < reach + 0.5 && to.normalize().dotProduct(aim) > 0.35) {
				MagicDamage.hurt(w, c.caster, e, DRK, dmg);
				effect(e, StatusEffects.WEAKNESS, 80, 0);
				Control.addVelocity(e, aim.multiply(0.5).add(0, 0.25, 0));
			}
		}
		Fx.sound(w, base, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.4f, 0.5f);
		return true;
	}

	private static boolean shadowStep(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d from = c.caster.getPos();
		Vec3d to = c.targetPoint(10).subtract(c.flatAim().multiply(0.6));
		Fx.line(w, Fx.dust(0x4B1A8A, 2.0f), from.add(0, 1, 0), to.add(0, 1, 0), 0.35);
		w.spawnParticles(ParticleTypes.SQUID_INK, from.x, from.y + 1, from.z, 30, 0.4, 0.8, 0.4, 0.05);
		c.caster.requestTeleport(to.x, to.y, to.z);
		float dmg = c.dmg(8f);
		for (LivingEntity e : MagicDamage.near(w, to.add(0, 1, 0), 3.5, c.caster)) {
			MagicDamage.hurt(w, c.caster, e, DRK, dmg);
			effect(e, StatusEffects.BLINDNESS, 60, 0);
		}
		w.spawnParticles(Fx.dust(0x4B1A8A, 2.4f), to.x, to.y + 1, to.z, 60, 1.2, 1.0, 1.2, 0.05);
		Fx.sound(w, to, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.2f, 0.6f);
		return true;
	}

	private static boolean blackHole(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d center = c.targetPoint(18).add(0, 1.2, 0);
		float tick = c.dmg(2.5f), boom = c.dmg(14f);
		double r = 9 * Zone.sizeMul(c.caster);
		var core = Displays.block(w, Blocks.BLACK_CONCRETE, center, 1.6f, false);
		Fx.sound(w, center, SoundEvents.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
		Tasks.every(1, 62, n -> {
			if (n >= 60) return;
			w.spawnParticles(ParticleTypes.SQUID_INK, center.x, center.y, center.z, 6, 0.4, 0.4, 0.4, 0.02);
			Fx.sphere(w, Fx.dust(0x2B0A55, 1.6f), center, 1.0 + 0.3 * Math.sin(n * 0.4), 12);
			Fx.ring(w, Fx.dust(0x4B1A8A, 1.4f), center, r * (1 - (n % 20) / 20.0), 36);
			for (LivingEntity e : MagicDamage.near(w, center, r, c.caster)) {
				Vec3d d = center.subtract(e.getPos().add(0, e.getHeight() * 0.5, 0));
				Control.push(e, d.normalize().multiply(Math.min(0.9, 0.2 + 3.0 / Math.max(1, d.length()))));
				if (n % 10 == 0) {
					MagicDamage.hurt(w, c.caster, e, DRK, tick);
					effect(e, StatusEffects.DARKNESS, 60, 0);
				}
			}
		});
		Tasks.after(62, () -> {
			Displays.remove(core);
			w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0);
			w.spawnParticles(Fx.dust(0x4B1A8A, 3f), center.x, center.y, center.z, 150, 3, 3, 3, 0.2);
			for (LivingEntity e : MagicDamage.near(w, center, 6, c.caster)) {
				MagicDamage.hurt(w, c.caster, e, DRK, boom);
				Control.addVelocity(e, e.getPos().subtract(center).normalize().multiply(1.2).add(0, 0.5, 0));
			}
			Fx.sound(w, center, SoundEvents.ENTITY_GENERIC_EXPLODE, 2f, 0.5f);
		});
		return true;
	}

	private static boolean voidRealm(SkillContext c) {
		ServerWorld w = c.world;
		float dmg = c.dmg(1.4f);
		Zone z = new Zone(w, c.caster.getUuid(), DRK, "void_realm", c.feet(), 8, 260);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, Fx.dust2(0x2B0A55, 0x000000, 2.4f), cc, r, 16, 3, 0);
			Fx.disc(w, ParticleTypes.SQUID_INK, cc, r, 3, 2.5, 0.01);
			double a = zone.age * 0.25;
			for (int i = 0; i < 3; i++) {
				double aa = a + i * Math.PI * 2 / 3;
				w.spawnParticles(ParticleTypes.PORTAL, cc.x + Math.cos(aa) * r * 0.9, cc.y + 0.3 + (zone.age % 30) * 0.1, cc.z + Math.sin(aa) * r * 0.9, 2, 0, 0, 0, 0.1);
			}
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) { effect(e, StatusEffects.SPEED, 30, 1); continue; }
					MagicDamage.hurt(w, c.caster, e, DRK, dmg);
					effect(e, StatusEffects.BLINDNESS, 40, 0);
					effect(e, StatusEffects.WITHER, 40, 0);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, c.feet(), SoundEvents.ENTITY_ENDERMAN_STARE, 1.5f, 0.5f);
		return true;
	}
}
