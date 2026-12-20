package vn.mapha.skill;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import vn.mapha.fx.Control;
import vn.mapha.fx.Displays;
import vn.mapha.fx.Fx;
import vn.mapha.fx.Tasks;
import vn.mapha.magic.Element;

/** ====== CÂY (Phổ Thông) ====== */
public final class TreeSkills {
	private static final Element E = Element.CAY;
	private static final int GREEN = 0x4CD14C;

	private TreeSkills() {}

	public static void register() {
		Skills.add(new Skill(E, 0, "Mộc Khoan", "Bắn một mũi khoan bằng cây xoáy tít về phía trước, xuyên qua kẻ địch. Giữ Shift để cường hoá.", 16, 18, true, "", TreeSkills::drill));
		Skills.add(new Skill(E, 1, "Mộc Hoa Giáp", "Tạo lá chắn gỗ và hoa quanh người, hồi máu liên tục cho người đứng trong. Vỡ khi hết giờ hoặc bị đánh đủ nhiều.", 42, 420, false, "", TreeSkills::shield));
		Skill cage = new Skill(E, 2, "Địa Mộc Lao", "Trồi cây giam giữ đối thủ tại điểm chỉ định, trói chặt và gây ngạt liên tục.", 48, 400, false, "", TreeSkills::cage);
		Skills.add(cage);
		Skills.add(new Skill(E, 3, "Hoa Diệp Vực", "Vùng hoa nở lá rơi: hồi máu liên tục cho bản thân, đối thủ trong vùng bị nhiễm độc.", 50, 440, false, "", TreeSkills::garden));
		Skills.add(new Skill(E, 4, "Cổ Thụ Hấp Sinh", "Chiêu đặc biệt: triệu hồi cổ thụ khổng lồ (càng nhiều mana càng to), liên tục hút máu mọi kẻ địch quanh nó cho bản thân.", 40, 1100, false, "Tiêu hao mana đang có (tối đa 250): mana càng nhiều cây càng to", TreeSkills::ancient));
	}

	// ---------------------------------------------------------------- 1. Mũi khoan
	private static boolean drill(SkillContext c) {
		ServerWorld w = c.world;
		float pw = c.power();
		float thick = 0.45f + 0.08f * pw;
		Vec3d start = c.eye().add(c.aim.multiply(1.4)).add(0, -0.3, 0);
		Projectile pr = new Projectile(w, c.caster, start, c.aim.multiply(1.6));
		pr.maxAge = 30;
		pr.pierce = true;
		pr.hitRadius = 0.5 + thick * 0.6;
		pr.display = Displays.block(w, Blocks.STRIPPED_OAK_LOG, start, new Vector3f(thick, thick, 2.0f), Displays.alignZ(c.aim), false);
		pr.extras.add(Displays.block(w, Blocks.OAK_LEAVES, start, new Vector3f(thick * 1.7f, thick * 1.7f, 0.5f), Displays.alignZ(c.aim), false));
		float dmg = c.dmg(10f);
		Vec3d[] bs = Fx.basis(c.aim);
		pr.trail = p -> {
			for (int i = 0; i < 6; i++) {
				double a = p.age * 0.9 + i * Math.PI / 3;
				Vec3d at = p.pos.add(bs[0].multiply(Math.cos(a) * 0.8)).add(bs[1].multiply(Math.sin(a) * 0.8));
				w.spawnParticles(Fx.dust(GREEN, 1.2f), at.x, at.y, at.z, 1, 0, 0, 0, 0);
			}
			w.spawnParticles(ParticleTypes.COMPOSTER, p.pos.x, p.pos.y, p.pos.z, 2, 0.3, 0.3, 0.3, 0.02);
			w.spawnParticles(Fx.blockP(Blocks.OAK_LOG), p.pos.x, p.pos.y, p.pos.z, 2, 0.2, 0.2, 0.2, 0.05);
		};
		pr.onEntity = (p, e) -> {
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			Control.slow(e, 60, 1);
			Control.addVelocity(e, c.aim.multiply(0.3));
			w.spawnParticles(Fx.blockP(Blocks.OAK_LOG), e.getX(), e.getBodyY(0.5), e.getZ(), 20, 0.3, 0.4, 0.3, 0.1);
		};
		pr.onImpact = p -> {
			w.spawnParticles(Fx.blockP(Blocks.OAK_LOG), p.pos.x, p.pos.y, p.pos.z, 30, 0.4, 0.4, 0.4, 0.2);
			w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.pos.x, p.pos.y, p.pos.z, 12, 0.5, 0.5, 0.5, 0.05);
			Fx.sound(w, p.pos, SoundEvents.BLOCK_WOOD_BREAK, 1.2f, 0.8f);
		};
		pr.launch();
		Fx.sound(w, c.eye(), SoundEvents.BLOCK_GRASS_BREAK, 1.2f, 0.6f);
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, 0.9f, 1.4f);
		return true;
	}

	// ---------------------------------------------------------------- 2. Lá chắn
	private static boolean shield(SkillContext c) {
		ServerWorld w = c.world;
		double r = 3.6;
		Zone z = new Zone(w, c.caster.getUuid(), E, "tree_shield", c.feet(), r, 240);
		z.followOwner = true;
		z.shieldHp = 90 * c.power();
		z.showCircle = true;
		z.logic = zone -> {
			Vec3d mid = zone.center.add(0, 1.0, 0);
			// vỏ gỗ + hoa
			Fx.sphere(w, Fx.blockP(Blocks.OAK_PLANKS), mid, r, 16);
			Fx.sphere(w, Fx.dust2(0x3E8E3E, 0x7FE87F, 1.1f), mid, r * 0.98, 22);
			if (zone.age % 4 == 0) {
				Fx.sphere(w, ParticleTypes.CHERRY_LEAVES, mid, r, 4);
				Fx.sphere(w, ParticleTypes.SPORE_BLOSSOM_AIR, mid, r * 0.9, 3);
			}
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (e instanceof PlayerEntity || zone.isOwner(e)) {
						e.heal(1.5f + c.level * 0.1f);
						w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getBodyY(0.5), e.getZ(), 3, 0.3, 0.4, 0.3, 0.02);
					}
				}
			}
			if (zone.shieldHp <= 0) {
				Fx.sphere(w, Fx.blockP(Blocks.OAK_PLANKS), mid, r, 80);
				Fx.sound(w, mid, SoundEvents.BLOCK_WOOD_BREAK, 2f, 0.6f);
				w.spawnParticles(ParticleTypes.CHERRY_LEAVES, mid.x, mid.y, mid.z, 60, r * 0.5, r * 0.5, r * 0.5, 0.2);
				zone.removed = true;
			}
		};
		Zones.spawn(z);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_GRASS_PLACE, 1.5f, 0.6f);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_AZALEA_LEAVES_PLACE, 1.5f, 0.8f);
		return true;
	}

	/** Gọi khi một sinh vật nằm trong lá chắn gỗ của người khác nhận sát thương: lá chắn hấp thụ. Trả true nếu chặn. */
	public static boolean absorb(LivingEntity victim, LivingEntity attacker, float amount) {
		for (Zone z : Zones.all()) {
			if (z.removed || !z.kind.equals("tree_shield") || z.world != victim.getWorld()) continue;
			if (!z.contains(victim)) continue;
			if (attacker != null && z.contains(attacker)) continue;
			z.shieldHp -= amount;
			z.world.spawnParticles(Fx.blockP(Blocks.OAK_PLANKS), victim.getX(), victim.getBodyY(0.6), victim.getZ(), 10, 0.5, 0.5, 0.5, 0.1);
			Fx.sound(z.world, victim.getPos(), SoundEvents.BLOCK_WOOD_HIT, 1.0f, 0.8f);
			return true;
		}
		return false;
	}

	// ---------------------------------------------------------------- 3. Lao cây
	private static boolean cage(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		Vec3d target = c.groundPoint(26);
		double radius = 3.4;
		float dmg = c.dmg(2.2f);
		Fx.sound(w, target, SoundEvents.BLOCK_ROOTED_DIRT_BREAK, 1.8f, 0.5f);
		Fx.sound(w, target, SoundEvents.ENTITY_RAVAGER_ROAR, 0.7f, 1.6f);
		List<Entity> parts = new ArrayList<>();
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (age == 1) {
					int n = 10;
					for (int i = 0; i < n; i++) {
						double a = Math.PI * 2 * i / n;
						Vec3d p = target.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
						double h = 4.6 + (i % 3);
						parts.add(Displays.block(w, Blocks.DARK_OAK_LOG, p.add(0, h / 2, 0), new Vector3f(0.7f, (float) h, 0.7f), null, false));
						parts.add(Displays.block(w, Blocks.AZALEA_LEAVES, p.add(0, h, 0), new Vector3f(1.6f, 1.2f, 1.6f), null, false));
						// cành nối vào tâm
						Vec3d in = target.subtract(p).normalize();
						parts.add(Displays.block(w, Blocks.OAK_LOG, p.add(0, h - 0.5, 0).add(in.multiply(1.4)), new Vector3f(0.28f, 0.28f, 2.8f), Displays.alignZ(new Vec3d(in.x, -0.3, in.z)), false));
					}
				}
				if (age % 10 == 0) {
					Fx.ring(w, Fx.blockP(Blocks.DARK_OAK_LOG), target.add(0, 0.2, 0), radius, 30);
					for (LivingEntity e : MagicDamage.near(w, target.add(0, 1.5, 0), radius + 0.3, caster)) {
						if (Math.abs(e.getY() - target.y) > 6) continue;
						Control.lock(e, 14);
						MagicDamage.suffocate(w, caster, e, dmg);
						w.spawnParticles(ParticleTypes.BUBBLE, e.getX(), e.getEyeY(), e.getZ(), 5, 0.2, 0.1, 0.2, 0.02);
						w.spawnParticles(Fx.dust(0x2E5B2E, 1.4f), e.getX(), e.getBodyY(0.5), e.getZ(), 8, 0.4, 0.6, 0.4, 0);
					}
				}
				if (age % 4 == 0) {
					w.spawnParticles(ParticleTypes.COMPOSTER, target.x, target.y + 1, target.z, 8, radius * 0.6, 1.2, radius * 0.6, 0.02);
					w.spawnParticles(Fx.dust(GREEN, 1.3f), target.x, target.y + 0.5, target.z, 6, radius * 0.7, 0.8, radius * 0.7, 0);
				}
				if (age >= 110) finish();
			}

			@Override protected void end() {
				for (Entity e : parts) Displays.remove(e);
				w.spawnParticles(Fx.blockP(Blocks.OAK_LOG), target.x, target.y + 1, target.z, 60, radius, 1.5, radius, 0.1);
				Fx.sound(w, target, SoundEvents.BLOCK_WOOD_BREAK, 1.5f, 0.6f);
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 4. Vùng hoa
	private static boolean garden(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		float dmg = c.dmg(1.2f);
		Zone z = new Zone(w, caster.getUuid(), E, "flower_zone", c.feet(), 7, 260);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, ParticleTypes.CHERRY_LEAVES, cc.add(0, 4, 0), r, 6, 1.5, 0.02);
			Fx.disc(w, ParticleTypes.FALLING_SPORE_BLOSSOM, cc.add(0, 4.5, 0), r, 3, 1, 0);
			Fx.disc(w, ParticleTypes.SPORE_BLOSSOM_AIR, cc, r, 4, 2.5, 0);
			Fx.disc(w, Fx.dust2(0xFF8FC8, 0x7FE87F, 1.3f), cc, r, 6, 1.5, 0);
			if (zone.age % 5 == 0) Fx.disc(w, ParticleTypes.HAPPY_VILLAGER, cc, r, 2, 1.2, 0);
			if (zone.age % 60 == 0) Fx.sound(w, cc, SoundEvents.BLOCK_AZALEA_LEAVES_STEP, 1.2f, 0.8f);
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) {
						e.heal(2.0f + c.level * 0.15f);
						w.spawnParticles(ParticleTypes.HEART, e.getX(), e.getBodyY(0.9), e.getZ(), 1, 0.3, 0.2, 0.3, 0);
					} else {
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 50, 1, false, true, true));
						MagicDamage.hurt(w, caster, e, E, dmg);
					}
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_FLOWERING_AZALEA_PLACE, 1.5f, 0.7f);
		Fx.sound(w, c.feet(), SoundEvents.BLOCK_CHERRY_LEAVES_PLACE, 1.5f, 0.8f);
		return true;
	}

	// ---------------------------------------------------------------- 5. Cổ thụ
	private static boolean ancient(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		double spend = c.data != null ? Math.min(250.0, c.data.mana) : 100.0;
		c.costOverride = spend;
		double s = 0.6 + spend / 110.0;
		double trunkH = 5 + s * 7;
		double trunkW = 1.0 + s * 1.2;
		double canopyR = 3.5 + s * 3.5;
		double drainR = 6 + s * 7;
		float drain = (float) (c.dmg(3f) * (0.6 + s * 0.7));
		Vec3d base = c.groundPoint(2).add(c.flatAim().multiply(1.0 + trunkW));
		Fx.sound(w, base, SoundEvents.ENTITY_WARDEN_EMERGE, 1.5f, 0.7f);
		Fx.sound(w, base, SoundEvents.BLOCK_ROOTED_DIRT_BREAK, 2f, 0.5f);
		List<Entity> parts = new ArrayList<>();
		parts.add(Displays.block(w, Blocks.OAK_LOG, base.add(0, trunkH / 2, 0), new Vector3f((float) trunkW, (float) trunkH, (float) trunkW), null, false));
		parts.add(Displays.block(w, Blocks.OAK_LEAVES, base.add(0, trunkH + canopyR * 0.15, 0), new Vector3f((float) (canopyR * 2), (float) (canopyR * 1.2), (float) (canopyR * 2)), null, false));
		parts.add(Displays.block(w, Blocks.MOSS_BLOCK, base.add(0, trunkH + canopyR * 0.5, 0), new Vector3f((float) (canopyR * 1.2), (float) (canopyR * 0.8), (float) (canopyR * 1.2)), null, false));
		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3 + 0.3;
			Vec3d rp = base.add(Math.cos(a) * trunkW * 1.1, 0.5, Math.sin(a) * trunkW * 1.1);
			parts.add(Displays.block(w, Blocks.DARK_OAK_LOG, rp, new Vector3f(0.5f, 0.5f, (float) (trunkW * 2.2)), Displays.alignZ(new Vec3d(Math.cos(a), -0.4, Math.sin(a))), false));
		}
		for (int i = 0; i < 7; i++) {
			double a = w.random.nextDouble() * Math.PI * 2, d = canopyR * (0.5 + w.random.nextDouble() * 0.6);
			parts.add(Displays.block(w, Blocks.FLOWERING_AZALEA_LEAVES, base.add(Math.cos(a) * d, trunkH + w.random.nextDouble() * canopyR * 0.5, Math.sin(a) * d), (float) (1.2 + w.random.nextDouble()), false));
		}
		Zone z = new Zone(w, caster.getUuid(), E, "ancient_tree", base, drainR, 260);
		z.logic = zone -> {
			if (zone.age % 3 == 0) {
				w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, base.x, base.y + trunkH + canopyR * 0.4, base.z, 6, canopyR * 0.8, canopyR * 0.4, canopyR * 0.8, 0.02);
				w.spawnParticles(ParticleTypes.CHERRY_LEAVES, base.x, base.y + trunkH, base.z, 3, canopyR * 0.8, 0.5, canopyR * 0.8, 0.02);
			}
			if (zone.age % 10 == 0) {
				float healed = 0;
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e) || e instanceof PlayerEntity pe && pe.isCreative()) continue;
					if (!MagicDamage.hurt(w, caster, e, E, drain)) continue;
					healed += drain * 0.6f;
					Fx.line(w, Fx.dust(0x9BFF4D, 1.3f), e.getPos().add(0, e.getHeight() * 0.5, 0), base.add(0, trunkH * 0.6, 0), 0.5);
					w.spawnParticles(ParticleTypes.DAMAGE_INDICATOR, e.getX(), e.getBodyY(0.6), e.getZ(), 3, 0.3, 0.3, 0.3, 0.1);
				}
				if (healed > 0 && caster.isAlive()) {
					caster.heal(healed);
					Fx.line(w, Fx.dust(0x9BFF4D, 1.2f), base.add(0, trunkH * 0.6, 0), caster.getPos().add(0, 1, 0), 0.5);
					w.spawnParticles(ParticleTypes.HEART, caster.getX(), caster.getBodyY(0.9), caster.getZ(), 3, 0.4, 0.4, 0.4, 0);
				}
			}
		};
		z.logic = new Zone.Logic() {
			final Zone.Logic inner = z.logic;
			@Override public void tick(Zone zone) { inner.tick(zone); }
			@Override public void end(Zone zone) {
				for (Entity e : parts) Displays.remove(e);
				w.spawnParticles(Fx.blockP(Blocks.OAK_LEAVES), base.x, base.y + trunkH, base.z, 160, canopyR, canopyR * 0.5, canopyR, 0.1);
				Fx.sound(w, base, SoundEvents.BLOCK_WOOD_BREAK, 2f, 0.5f);
			}
		};
		Zones.spawn(z);
		return true;
	}
}
