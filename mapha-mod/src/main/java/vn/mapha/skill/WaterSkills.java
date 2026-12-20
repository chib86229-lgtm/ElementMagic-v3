package vn.mapha.skill;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import vn.mapha.fx.Control;
import vn.mapha.fx.Displays;
import vn.mapha.fx.Fx;
import vn.mapha.fx.Tasks;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;

/** ====== NƯỚC (Sử Thi) ====== */
public final class WaterSkills {
	private static final Element E = Element.NUOC;
	private static final int WATER = 0x3A8DFF;

	private WaterSkills() {}

	public static void register() {
		Skills.add(new Skill(E, 0, "Thủy Tiễn", "Bắn một tia nước tốc độ cực cao xuyên qua nhiều kẻ địch. Giữ Shift để cường hoá.", 14, 10, true, "", WaterSkills::jet));
		Skills.add(new Skill(E, 1, "Bong Bóng Hộ Thể", "Tạo bong bóng bảo vệ 10 giây. Kẻ nào gây sát thương cho bạn sẽ bị nhốt trong bong bóng và đưa lên cao (chặn 3 lần).", 45, 400, false, "", WaterSkills::bubble));
		Skills.add(new Skill(E, 2, "Thủy Đao", "Chém ra một lưỡi đao nước khổng lồ lao về phía trước. Giữ Shift để cường hoá.", 30, 60, true, "", WaterSkills::blade));
		Skills.add(new Skill(E, 3, "Mưa Ma Pháp", "Tạo vùng mưa: thu hẹp phạm vi hiệu ứng (vùng) của đối thủ, thỉnh thoảng làm chậm và liên tục rút mana đối phương.", 55, 480, false, "", WaterSkills::rain));
		Skills.add(new Skill(E, 4, "Hải Tiêu Sóng Thần", "Chiêu đặc biệt: gọi sóng thần càn quét về hướng chỉ định, gây sát thương và cuốn trôi mọi thứ.", 110, 1000, false, "Chỉ dùng được khi đứng trong vùng Mưa Ma Pháp của bản thân", WaterSkills::tsunami));
	}

	// ---------------------------------------------------------------- 1. Thủy tiễn
	private static boolean jet(SkillContext c) {
		ServerWorld w = c.world;
		float pw = c.power();
		float thick = 0.16f + 0.05f * pw;
		Vec3d start = c.eye().add(c.aim.multiply(1.2)).add(0, -0.2, 0);
		Projectile pr = new Projectile(w, c.caster, start, c.aim.multiply(3.4));
		pr.maxAge = 20;
		pr.pierce = true;
		pr.hitRadius = 0.5 + thick;
		pr.display = Displays.block(w, Blocks.LIGHT_BLUE_STAINED_GLASS, start, new Vector3f(thick * 1.8f, thick * 1.8f, 2.2f), Displays.alignZ(c.aim), true);
		pr.extras.add(Displays.block(w, Blocks.WHITE_STAINED_GLASS, start, new Vector3f(thick, thick, 2.8f), Displays.alignZ(c.aim), true));
		float dmg = c.dmg(7f);
		pr.trail = p -> {
			Vec3d back = p.pos.subtract(p.vel.normalize().multiply(1.2));
			w.spawnParticles(ParticleTypes.SPLASH, p.pos.x, p.pos.y, p.pos.z, 8, 0.15, 0.15, 0.15, 0.1);
			w.spawnParticles(Fx.dust2(0xFFFFFF, WATER, 1.3f), back.x, back.y, back.z, 4, 0.12, 0.12, 0.12, 0);
			w.spawnParticles(ParticleTypes.BUBBLE, p.pos.x, p.pos.y, p.pos.z, 2, 0.15, 0.15, 0.15, 0.02);
		};
		pr.onEntity = (p, e) -> {
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			Control.addVelocity(e, p.vel.normalize().multiply(0.6).add(0, 0.2, 0));
			w.spawnParticles(ParticleTypes.SPLASH, e.getX(), e.getBodyY(0.5), e.getZ(), 25, 0.3, 0.4, 0.3, 0.2);
		};
		pr.onImpact = p -> {
			w.spawnParticles(ParticleTypes.SPLASH, p.pos.x, p.pos.y, p.pos.z, 40, 0.4, 0.4, 0.4, 0.25);
			Fx.sound(w, p.pos, SoundEvents.ENTITY_GENERIC_SPLASH, 1.0f, 1.2f);
		};
		pr.launch();
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_DOLPHIN_SPLASH, 1.2f, 1.4f);
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.8f, 1.8f);
		return true;
	}

	// ---------------------------------------------------------------- 2. Bong bóng
	private static boolean bubble(SkillContext c) {
		if (c.player == null) return c.fail("Chỉ người chơi dùng được.");
		ServerPlayerEntity p = c.player;
		MagicData d = c.data;
		long now = c.world.getServer().getTicks();
		d.bubbleUntil = now + 200;
		d.bubbleCharges = 3;
		d.dirty = true;
		Fx.sound(c.world, p.getPos(), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1.2f, 1.2f);
		Fx.sound(c.world, p.getPos(), SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, 1.5f, 1.2f);
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				long t = c.world.getServer().getTicks();
				if (!p.isAlive() || t >= d.bubbleUntil || d.bubbleCharges <= 0) {
					finish();
					return;
				}
				Vec3d mid = p.getPos().add(0, p.getHeight() * 0.5, 0);
				double r = 1.5 + Math.sin(age * 0.2) * 0.04;
				Fx.sphere(c.world, Fx.dust2(0xFFFFFF, WATER, 1.0f), mid, r, 22);
				if (age % 4 == 0) c.world.spawnParticles(ParticleTypes.BUBBLE_POP, mid.x, mid.y, mid.z, 2, 1.0, 0.8, 1.0, 0.01);
			}

			@Override protected void end() {
				d.bubbleUntil = 0;
				d.bubbleCharges = 0;
				Vec3d mid = p.getPos().add(0, p.getHeight() * 0.5, 0);
				c.world.spawnParticles(ParticleTypes.SPLASH, mid.x, mid.y, mid.z, 40, 0.8, 0.8, 0.8, 0.2);
				Fx.sound(c.world, mid, SoundEvents.BLOCK_GLASS_BREAK, 1.0f, 1.6f);
			}
		});
		return true;
	}

	/** Gọi từ sự kiện nhận sát thương: nhốt kẻ tấn công trong bong bóng và đưa lên cao. Trả true nếu chặn sát thương. */
	public static boolean onBubbleHit(ServerPlayerEntity victim, LivingEntity attacker) {
		MagicData d = MagicManager.get(victim);
		long now = victim.getServerWorld().getServer().getTicks();
		if (d.bubbleCharges <= 0 || now >= d.bubbleUntil) return false;
		d.bubbleCharges--;
		d.dirty = true;
		if (d.bubbleCharges <= 0) d.bubbleUntil = 0;
		if (attacker == null || attacker == victim) return true;
		ServerWorld w = victim.getServerWorld();
		Fx.sound(w, attacker.getPos(), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1.5f, 0.8f);
		Control.lock(attacker, 70);
		attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 60, 3, false, false, true));
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (!attacker.isAlive() || age > 70) {
					finish();
					return;
				}
				Vec3d mid = attacker.getPos().add(0, attacker.getHeight() * 0.5, 0);
				double r = Math.max(attacker.getWidth(), attacker.getHeight()) * 0.8 + 0.4;
				Fx.sphere(w, Fx.dust2(0xFFFFFF, WATER, 1.2f), mid, r, 26);
				if (age % 5 == 0) w.spawnParticles(ParticleTypes.BUBBLE, mid.x, mid.y, mid.z, 4, r * 0.4, r * 0.4, r * 0.4, 0.02);
			}

			@Override protected void end() {
				Vec3d mid = attacker.getPos().add(0, attacker.getHeight() * 0.5, 0);
				w.spawnParticles(ParticleTypes.SPLASH, mid.x, mid.y, mid.z, 50, 0.8, 0.8, 0.8, 0.25);
				Fx.sound(w, mid, SoundEvents.BLOCK_GLASS_BREAK, 1.2f, 1.4f);
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 3. Thủy đao
	private static boolean blade(SkillContext c) {
		ServerWorld w = c.world;
		float pw = c.power();
		float width = 2.2f + 0.5f * pw;
		Vec3d start = c.eye().add(c.aim.multiply(1.5)).add(0, -0.3, 0);
		Vec3d dir = c.aim;
		Projectile pr = new Projectile(w, c.caster, start, dir.multiply(1.5));
		pr.maxAge = 32;
		pr.pierce = true;
		pr.hitBlocks = true;
		pr.hitRadius = width * 0.5;
		pr.display = Displays.block(w, Blocks.LIGHT_BLUE_STAINED_GLASS, start, new Vector3f(0.12f, width, 0.7f), Displays.alignZ(dir), true);
		pr.extras.add(Displays.block(w, Blocks.WHITE_STAINED_GLASS, start, new Vector3f(0.06f, width * 1.15f, 0.25f), Displays.alignZ(dir), true));
		float dmg = c.dmg(13f);
		Vec3d[] bs = Fx.basis(dir);
		pr.trail = p -> {
			// cung trăng khuyết
			for (int i = -8; i <= 8; i++) {
				double t = i / 8.0;
				double ang = t * 1.0;
				double up = Math.sin(ang) * width * 0.55;
				double fwd = -(1 - Math.cos(ang)) * width * 0.4;
				Vec3d at = p.pos.add(bs[1].multiply(up)).add(dir.multiply(fwd));
				w.spawnParticles(Fx.dust2(0xFFFFFF, WATER, 1.5f), at.x, at.y, at.z, 1, 0, 0, 0, 0);
				if (i % 2 == 0) w.spawnParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.05);
			}
		};
		pr.onEntity = (p, e) -> {
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			Control.addVelocity(e, dir.multiply(0.7).add(0, 0.25, 0));
			w.spawnParticles(ParticleTypes.SPLASH, e.getX(), e.getBodyY(0.5), e.getZ(), 30, 0.3, 0.4, 0.3, 0.2);
		};
		pr.onImpact = p -> {
			w.spawnParticles(ParticleTypes.SPLASH, p.pos.x, p.pos.y, p.pos.z, 60, width * 0.3, width * 0.3, width * 0.3, 0.3);
			Fx.sound(w, p.pos, SoundEvents.ENTITY_GENERIC_SPLASH, 1.2f, 0.9f);
		};
		pr.launch();
		Fx.sound(w, c.eye(), SoundEvents.ITEM_TRIDENT_RIPTIDE_2, 1.0f, 1.2f);
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.7f);
		return true;
	}

	// ---------------------------------------------------------------- 4. Mưa ma pháp
	private static boolean rain(SkillContext c) {
		ServerWorld w = c.world;
		Vec3d center = c.groundPoint(20);
		Zone z = new Zone(w, c.caster.getUuid(), E, "rain", center, 9, 300);
		z.heightRange = 12;
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			for (int i = 0; i < 26; i++) {
				double a = w.random.nextDouble() * Math.PI * 2, d = Math.sqrt(w.random.nextDouble()) * r;
				w.spawnParticles(ParticleTypes.RAIN, cc.x + Math.cos(a) * d, cc.y + 7 + w.random.nextDouble() * 2, cc.z + Math.sin(a) * d, 0, 0, -1, 0, 0.3);
			}
			Fx.disc(w, ParticleTypes.CLOUD, cc.add(0, 8, 0), r, 3, 0.8, 0.01);
			Fx.disc(w, Fx.dust2(0x2A4A66, 0x6F8FAF, 2.0f), cc.add(0, 8.3, 0), r, 6, 0.4, 0);
			Fx.disc(w, ParticleTypes.SPLASH, cc, r, 6, 0.2, 0.05);
			if (zone.age % 50 == 0) Fx.sound(w, cc, SoundEvents.WEATHER_RAIN, 1.5f, 0.9f);
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					if (w.random.nextFloat() < 0.35f) Control.slow(e, 40, 1);
					if (e instanceof ServerPlayerEntity sp) MagicManager.drainMana(sp, 3.0);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.7f, 1.5f);
		Fx.sound(w, center, SoundEvents.WEATHER_RAIN, 2f, 0.8f);
		return true;
	}

	// ---------------------------------------------------------------- 5. Sóng thần
	private static boolean tsunami(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		if (Zones.ownZoneContaining(caster, E, caster.getPos(), "rain") == null) return c.fail("Phải đứng trong vùng Mưa Ma Pháp của bạn!");
		Vec3d dir = c.flatAim();
		Vec3d side = new Vec3d(-dir.z, 0, dir.x);
		Vec3d origin = caster.getPos().add(dir.multiply(2.5));
		double width = 15;
		float dmg = c.dmg(32f);
		Fx.sound(w, origin, SoundEvents.ENTITY_GENERIC_SPLASH, 3f, 0.4f);
		Fx.sound(w, origin, SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, 1.5f, 0.6f);
		Fx.sound(w, origin, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f, 0.5f);
		Entity wall = Displays.block(w, Blocks.LIGHT_BLUE_STAINED_GLASS, origin.add(0, 2, 0), new Vector3f((float) width, 4.2f, 1.6f), Displays.alignZ(dir), true);
		Entity foam = Displays.block(w, Blocks.WHITE_STAINED_GLASS, origin.add(0, 4.2, 0), new Vector3f((float) width, 0.9f, 2.4f), Displays.alignZ(dir), true);
		Set<UUID> hit = new HashSet<>();
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (age > 45) { finish(); return; }
				Vec3d front = origin.add(dir.multiply(age * 0.95));
				if (wall != null && !wall.isRemoved()) wall.setPosition(front.add(0, 2, 0));
				if (foam != null && !foam.isRemoved()) foam.setPosition(front.add(0, 4.2, 0));
				for (double s = -width / 2; s <= width / 2; s += 0.8) {
					Vec3d base = front.add(side.multiply(s));
					for (double h = 0.2; h <= 4.4; h += 0.8) {
						w.spawnParticles(ParticleTypes.SPLASH, base.x, base.y + h, base.z, 1, 0.2, 0.15, 0.2, 0.05);
					}
					w.spawnParticles(Fx.dust2(0xFFFFFF, WATER, 1.8f), base.x, base.y + 4.3, base.z, 1, 0.3, 0.2, 0.3, 0);
					w.spawnParticles(ParticleTypes.BUBBLE_POP, base.x, base.y + 1.5, base.z, 1, 0.3, 1.2, 0.3, 0.02);
					w.spawnParticles(ParticleTypes.FALLING_WATER, base.x, base.y + 4.0, base.z, 1, 0.3, 0.3, 0.3, 0);
				}
				if (age % 6 == 0) Fx.sound(w, front, SoundEvents.ENTITY_GENERIC_SPLASH, 2f, 0.6f);
				for (LivingEntity e : MagicDamage.near(w, front.add(0, 2, 0), width * 0.6, caster)) {
					Vec3d rel = e.getPos().subtract(front);
					if (Math.abs(rel.dotProduct(dir)) > 2.2 || Math.abs(rel.dotProduct(side)) > width / 2 + 0.5 || rel.y < -1 || rel.y > 6) continue;
					if (hit.add(e.getUuid())) MagicDamage.hurt(w, caster, e, E, dmg);
					Control.push(e, dir.multiply(1.1).add(0, 0.38, 0));
				}
			}

			@Override protected void end() {
				Displays.remove(wall);
				Displays.remove(foam);
			}
		});
		return true;
	}
}
