package vn.mapha.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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

/** ====== LÔI (Huyền Thoại) — 6 chiêu ====== */
public final class ThunderSkills {
	private static final Element E = Element.LOI;
	private static final int YEL = 0xFFE94A;
	private static final int PALE = 0xBFEFFF;

	private ThunderSkills() {}

	public static void register() {
		Skills.add(new Skill(E, 0, "Lôi Thương", "Cầm cây giáo lôi ném về kẻ địch, nổ sét khi trúng. Giữ Shift để cường hoá.", 18, 20, true, "", ThunderSkills::spear));
		Skills.add(new Skill(E, 1, "Chuỗi Sét", "Bắn tia sét giật liên tục vào kẻ địch, lan sang mục tiêu gần và gây tê liệt.", 38, 180, true, "", ThunderSkills::chain));
		Skills.add(new Skill(E, 2, "Lôi Cầu Hộ Thể", "Bay lên không trung, tạo 5 quả cầu lôi quay quanh người; mỗi lần click chuột bắn một quả về kẻ địch.", 55, 360, false, "", ThunderSkills::orbs));
		Skills.add(new Skill(E, 3, "Từ Trường Điện", "Bắn ra vùng từ trường điện gây tê liệt kẻ địch bên trong.", 50, 420, false, "", ThunderSkills::field));
		Skills.add(new Skill(E, 4, "Lôi Trận Thiên Phạt", "Chiêu đặc biệt: tạo vùng sấm sét, liên tục đánh sét kẻ địch trong vùng.", 100, 1000, false, "Chỉ dùng khi máu dưới 50%", ThunderSkills::storm));
		Skills.add(new Skill(E, 5, "Lôi Ảnh Dịch Chuyển", "Dịch chuyển tức thời, để lại tàn ảnh điện gây sát thương cho kẻ địch trên đường đi.", 28, 160, false, "", ThunderSkills::blink));
	}

	// ---------------------------------------------------------------- hiệu ứng sét
	/** Tia sét từ trên trời xuống điểm đất, chỉ là hiệu ứng (không đốt lửa, không phá block). */
	static void bolt(ServerWorld w, Vec3d ground, double height) {
		Vec3d top = ground.add((w.random.nextDouble() - 0.5) * 3, height, (w.random.nextDouble() - 0.5) * 3);
		Fx.zigzag(w, Fx.dust(YEL, 1.8f), top, ground, 1.8, 1.4);
		Fx.zigzag(w, ParticleTypes.ELECTRIC_SPARK, top, ground, 1.8, 1.0);
		Fx.line(w, Fx.dust(0xFFFFFF, 1.4f), top.multiply(0.15).add(ground.multiply(0.85)), ground, 0.4);
		w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, ground.x, ground.y + 0.3, ground.z, 30, 0.7, 0.5, 0.7, 0.4);
		w.spawnParticles(ParticleTypes.FLASH, ground.x, ground.y + 1, ground.z, 1, 0, 0, 0, 0);
		Fx.ring(w, Fx.dust(YEL, 1.5f), ground.add(0, 0.15, 0), 1.8, 22);
		Fx.sound(w, ground, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.6f, 1.1f);
		Fx.sound(w, ground, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 1.4f, 1.2f);
	}

	private static void arc(ServerWorld w, Vec3d a, Vec3d b) {
		Fx.zigzag(w, Fx.dust(YEL, 1.2f), a, b, 0.7, 0.8);
		Fx.zigzag(w, ParticleTypes.ELECTRIC_SPARK, a, b, 0.7, 0.6);
	}

	// ---------------------------------------------------------------- 1. Lôi thương
	private static boolean spear(SkillContext c) {
		ServerWorld w = c.world;
		float pw = c.power();
		float len = 2.6f + 0.3f * pw;
		Vec3d start = c.eye().add(c.aim.multiply(1.4)).add(0, -0.2, 0);
		Projectile pr = new Projectile(w, c.caster, start, c.aim.multiply(2.2));
		pr.maxAge = 40;
		pr.hitRadius = 0.7;
		pr.display = Displays.block(w, Blocks.LIGHTNING_ROD, start, new Vector3f(0.55f, 0.55f, len), Displays.alignZ(c.aim), true);
		pr.extras.add(Displays.block(w, Blocks.YELLOW_STAINED_GLASS, start, new Vector3f(0.7f, 0.7f, len * 0.7f), Displays.alignZ(c.aim), true));
		float dmg = c.dmg(14f);
		LivingEntity[] direct = new LivingEntity[1];
		pr.trail = p -> {
			Vec3d back = p.pos.subtract(p.vel.normalize().multiply(len * 0.6));
			Fx.zigzag(w, Fx.dust(YEL, 1.1f), back, p.pos.add(p.vel.normalize().multiply(len * 0.5)), 0.5, 0.7);
			w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.pos.x, p.pos.y, p.pos.z, 4, 0.3, 0.3, 0.3, 0.3);
		};
		pr.onEntity = (p, e) -> {
			direct[0] = e;
			MagicDamage.hurt(w, c.caster, e, E, dmg);
			Control.lock(e, 20);
		};
		pr.onImpact = p -> {
			bolt(w, p.pos, 12);
			for (LivingEntity e : MagicDamage.near(w, p.pos, 3.5, c.caster)) {
				if (e == direct[0]) continue;
				MagicDamage.hurt(w, c.caster, e, E, dmg * 0.55f);
				Control.lock(e, 14);
				Control.addVelocity(e, e.getPos().subtract(p.pos).normalize().multiply(0.4).add(0, 0.3, 0));
			}
		};
		pr.launch();
		Fx.sound(w, c.eye(), SoundEvents.ITEM_TRIDENT_THROW, 1.2f, 0.8f);
		Fx.sound(w, c.eye(), SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.0f, 2.0f);
		return true;
	}

	// ---------------------------------------------------------------- 2. Chuỗi sét
	private static boolean chain(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		LivingEntity first = c.targetEntity(28, 0.8);
		if (first == null) {
			return c.fail("Không có mục tiêu trong tầm ngắm!");
		}
		float dmg = c.dmg(4.5f);
		int duration = c.overcharge ? 70 : 50;
		Fx.sound(w, c.eye(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.5f);
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (!caster.isAlive() || age > duration) { finish(); return; }
				if (age % 4 != 0) return;
				Vec3d origin = caster.getEyePos().add(0, -0.3, 0).add(caster.getRotationVec(1f).multiply(0.7));
				List<LivingEntity> hit = new ArrayList<>();
				LivingEntity cur = first;
				Set<UUID> seen = new HashSet<>();
				Vec3d from = origin;
				for (int hop = 0; hop < 4 && cur != null && cur.isAlive(); hop++) {
					Vec3d to = cur.getPos().add(0, cur.getHeight() * 0.6, 0);
					arc(w, from, to);
					hit.add(cur);
					seen.add(cur.getUuid());
					from = to;
					LivingEntity next = null;
					double best = 49;
					for (LivingEntity e : MagicDamage.near(w, to, 7, caster)) {
						if (seen.contains(e.getUuid()) || !MagicDamage.canHurt(caster, e)) continue;
						double d = e.getPos().squaredDistanceTo(to);
						if (d < best) { best = d; next = e; }
					}
					cur = next;
				}
				for (int i = 0; i < hit.size(); i++) {
					LivingEntity e = hit.get(i);
					MagicDamage.hurt(w, caster, e, E, dmg * (1.0f - i * 0.2f));
					Control.lock(e, 12);
					w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getBodyY(0.5), e.getZ(), 12, 0.4, 0.5, 0.4, 0.3);
				}
				Fx.sound(w, from, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 0.6f, 1.8f);
			}
		});
		return true;
	}

	// ---------------------------------------------------------------- 3. Lôi cầu
	private static final class OrbState {
		final LivingEntity owner;
		final List<Entity> orbs = new ArrayList<>();
		int count;
		boolean auto;
		int cooldown;

		OrbState(LivingEntity owner, int count) {
			this.owner = owner;
			this.count = count;
		}
	}

	private static final Map<UUID, OrbState> ORBS = new HashMap<>();

	public static void clearAll() {
		for (OrbState st : ORBS.values()) for (Entity o : st.orbs) Displays.remove(o);
		ORBS.clear();
	}

	private static boolean orbs(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		OrbState old = ORBS.get(caster.getUuid());
		if (old != null && old.count > 0) return c.fail("Lôi cầu đang hoạt động!");
		OrbState st = new OrbState(caster, 5);
		st.auto = c.player == null;
		ORBS.put(caster.getUuid(), st);
		if (c.data != null) {
			c.data.orbs = 5;
			c.data.dirty = true;
		}
		float dmg = c.dmg(11f);
		for (int i = 0; i < 5; i++) {
			st.orbs.add(Displays.block(w, Blocks.YELLOW_CONCRETE, caster.getPos(), 0.55f, true));
		}
		Control.push(caster, new Vec3d(0, 0.9, 0));
		caster.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 320, 0, false, false, true));
		Fx.sound(w, caster.getPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, 1.5f, 1.6f);
		Fx.sound(w, caster.getPos(), SoundEvents.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.5f, 1.2f);
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				if (!caster.isAlive() || st.count <= 0 || age > 300) { finish(); return; }
				Vec3d mid = caster.getPos().add(0, caster.getHeight() * 0.6, 0);
				for (int i = 0; i < st.orbs.size(); i++) {
					Entity o = st.orbs.get(i);
					if (o == null || o.isRemoved()) continue;
					double a = age * 0.16 + i * Math.PI * 2 / Math.max(1, st.orbs.size());
					Vec3d p = mid.add(Math.cos(a) * 1.6, Math.sin(age * 0.1 + i) * 0.35, Math.sin(a) * 1.6);
					o.setPosition(p);
					w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.15, 0.15, 0.15, 0.05);
					w.spawnParticles(Fx.dust(YEL, 1.0f), p.x, p.y, p.z, 2, 0.12, 0.12, 0.12, 0);
					if (age % 8 == i % 8) arc(w, p, mid);
				}
				if (age % 20 == 0) Fx.sound(w, mid, SoundEvents.BLOCK_BEACON_AMBIENT, 1.0f, 1.8f);
				if (st.auto) {
					if (st.cooldown > 0) st.cooldown--;
					else {
						LivingEntity t = nearestEnemy(w, caster, 28, null);
						if (t != null && launch(st, t, dmg)) st.cooldown = 14;
					}
				}
			}

			@Override protected void end() {
				for (Entity o : st.orbs) Displays.remove(o);
				st.orbs.clear();
				ORBS.remove(caster.getUuid());
				if (caster instanceof ServerPlayerEntity sp) {
					MagicManager.get(sp).orbs = 0;
					MagicManager.get(sp).dirty = true;
				}
			}
		});
		return true;
	}

	static LivingEntity nearestEnemy(ServerWorld w, LivingEntity caster, double range, Vec3d aim) {
		LivingEntity best = null;
		double bestScore = Double.MAX_VALUE;
		for (LivingEntity e : MagicDamage.near(w, caster.getPos(), range, caster)) {
			if (!MagicDamage.canHurt(caster, e)) continue;
			if (e instanceof net.minecraft.entity.decoration.ArmorStandEntity) continue;
			double score = e.squaredDistanceTo(caster);
			if (aim != null) {
				Vec3d to = e.getPos().add(0, e.getHeight() * 0.5, 0).subtract(caster.getEyePos()).normalize();
				double dot = to.dotProduct(aim);
				if (dot < 0.5) continue;
				score *= (2.0 - dot);
			}
			if (score < bestScore) { bestScore = score; best = e; }
		}
		return best;
	}

	private static boolean launch(OrbState st, LivingEntity target, float dmg) {
		if (st.count <= 0 || st.orbs.isEmpty()) return false;
		ServerWorld w = (ServerWorld) st.owner.getWorld();
		Entity orb = st.orbs.remove(st.orbs.size() - 1);
		st.count--;
		Vec3d from = orb != null && !orb.isRemoved() ? orb.getPos() : st.owner.getEyePos();
		Displays.remove(orb);
		Projectile pr = new Projectile(w, st.owner, from, target.getPos().add(0, target.getHeight() * 0.5, 0).subtract(from).normalize().multiply(1.6));
		pr.maxAge = 40;
		pr.hitRadius = 0.8;
		pr.display = Displays.block(w, Blocks.YELLOW_CONCRETE, from, 0.6f, true);
		pr.extras.add(Displays.block(w, Blocks.YELLOW_STAINED_GLASS, from, 1.0f, true));
		pr.trail = p -> {
			// ngắm đuổi theo mục tiêu
			if (target.isAlive()) {
				Vec3d want = target.getPos().add(0, target.getHeight() * 0.5, 0).subtract(p.pos).normalize().multiply(1.6);
				p.vel = p.vel.multiply(0.6).add(want.multiply(0.4));
			}
			w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.pos.x, p.pos.y, p.pos.z, 5, 0.25, 0.25, 0.25, 0.1);
			w.spawnParticles(Fx.dust(YEL, 1.3f), p.pos.x, p.pos.y, p.pos.z, 3, 0.2, 0.2, 0.2, 0);
		};
		pr.onEntity = (p, e) -> {
			MagicDamage.hurt(w, st.owner, e, E, dmg);
			Control.lock(e, 18);
		};
		pr.onImpact = p -> {
			w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.pos.x, p.pos.y, p.pos.z, 40, 0.6, 0.6, 0.6, 0.4);
			w.spawnParticles(ParticleTypes.FLASH, p.pos.x, p.pos.y, p.pos.z, 1, 0, 0, 0, 0);
			Fx.sound(w, p.pos, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 1.0f, 1.5f);
		};
		pr.launch();
		Fx.sound(w, from, SoundEvents.ENTITY_BLAZE_SHOOT, 1.0f, 1.8f);
		if (st.owner instanceof ServerPlayerEntity sp) {
			MagicData d = MagicManager.get(sp);
			d.orbs = st.count;
			d.dirty = true;
		}
		return true;
	}

	/** Người chơi click chuột: bắn một quả cầu về kẻ địch (ưu tiên đang ngắm). */
	public static void fireOrb(ServerPlayerEntity p) {
		OrbState st = ORBS.get(p.getUuid());
		if (st == null || st.count <= 0) return;
		ServerWorld w = p.getServerWorld();
		Vec3d aim = p.getRotationVec(1f);
		LivingEntity target = nearestEnemy(w, p, 32, aim);
		if (target == null) {
			p.sendMessage(net.minecraft.text.Text.literal("✖ Không có kẻ địch phía trước!").formatted(net.minecraft.util.Formatting.RED), true);
			return;
		}
		launch(st, target, 11f * MagicManager.levelScale(MagicManager.level(p)));
	}

	// ---------------------------------------------------------------- 4. Từ trường
	private static boolean field(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		Vec3d center = c.groundPoint(22);
		float dmg = c.dmg(1.5f);
		Zone z = new Zone(w, caster.getUuid(), E, "magnetic", center, 7.5, 240);
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, ParticleTypes.ELECTRIC_SPARK, cc, r, 10, 3, 0.1);
			Fx.disc(w, Fx.dust2(YEL, 0xFFFFFF, 1.2f), cc, r, 5, 3, 0);
			if (zone.age % 6 == 0) {
				double a = w.random.nextDouble() * Math.PI * 2, d = w.random.nextDouble() * r;
				double b = w.random.nextDouble() * Math.PI * 2, d2 = w.random.nextDouble() * r;
				arc(w, cc.add(Math.cos(a) * d, 0.4, Math.sin(a) * d), cc.add(Math.cos(b) * d2, 3.0, Math.sin(b) * d2));
			}
			// vòng từ trường xoay
			Fx.ring(w, Fx.dust(YEL, 1.0f), cc.add(0, 1.2, 0), r * 0.6, 26, zone.age * 0.12);
			if (zone.age % 40 == 0) Fx.sound(w, cc, SoundEvents.BLOCK_BEACON_AMBIENT, 1.4f, 2.0f);
			if (zone.age % 10 == 0) {
				for (LivingEntity e : zone.inside()) {
					if (zone.isOwner(e)) continue;
					Control.lock(e, 24);
					MagicDamage.hurt(w, caster, e, E, dmg);
					arc(w, cc.add(0, 3, 0), e.getPos().add(0, e.getHeight() * 0.6, 0));
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.2f, 1.6f);
		Fx.sound(w, center, SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.5f, 1.8f);
		return true;
	}

	// ---------------------------------------------------------------- 5. Lôi trận (đặc biệt)
	private static boolean storm(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		if (caster.getHealth() >= caster.getMaxHealth() * 0.5f) return c.fail("Chỉ dùng được khi máu dưới 50%!");
		Vec3d center = caster.getPos();
		float dmg = c.dmg(16f);
		Zone z = new Zone(w, caster.getUuid(), E, "thunderstorm", center, 12, 200);
		z.heightRange = 20;
		z.logic = zone -> {
			Vec3d cc = zone.center;
			double r = zone.effRadius();
			Fx.disc(w, Fx.dust2(0x333344, 0x666677, 2.4f), cc.add(0, 14, 0), r, 10, 1, 0);
			Fx.disc(w, ParticleTypes.CLOUD, cc.add(0, 14.5, 0), r, 5, 0.6, 0.01);
			Fx.disc(w, ParticleTypes.ELECTRIC_SPARK, cc, r, 8, 6, 0.1);
			if (zone.age % 20 == 0) Fx.sound(w, cc, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f, 0.7f);
			if (zone.age % 8 == 0) {
				List<LivingEntity> targets = new ArrayList<>();
				for (LivingEntity e : zone.inside()) if (!zone.isOwner(e) && MagicDamage.canHurt(caster, e)) targets.add(e);
				Vec3d strike;
				LivingEntity victim = null;
				if (!targets.isEmpty()) {
					victim = targets.get(w.random.nextInt(targets.size()));
					strike = victim.getPos();
				} else {
					double a = w.random.nextDouble() * Math.PI * 2, d = Math.sqrt(w.random.nextDouble()) * r;
					strike = cc.add(Math.cos(a) * d, 0, Math.sin(a) * d);
				}
				bolt(w, strike, 16);
				if (victim != null) {
					MagicDamage.hurt(w, caster, victim, E, dmg);
					Control.lock(victim, 20);
				}
				for (LivingEntity e : MagicDamage.near(w, strike, 2.5, caster)) {
					if (e == victim || zone.isOwner(e)) continue;
					MagicDamage.hurt(w, caster, e, E, dmg * 0.4f);
				}
			}
		};
		Zones.spawn(z);
		Fx.sound(w, center, SoundEvents.ENTITY_WITHER_SPAWN, 1.5f, 1.4f);
		Fx.sound(w, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 2f, 0.5f);
		return true;
	}

	// ---------------------------------------------------------------- 6. Dịch chuyển tàn ảnh
	private static boolean blink(SkillContext c) {
		ServerWorld w = c.world;
		LivingEntity caster = c.caster;
		Vec3d from = caster.getPos();
		Vec3d dest = c.targetPoint(13);
		Vec3d dir = dest.subtract(c.eye());
		if (dir.length() > 1) dest = c.eye().add(dir.normalize().multiply(Math.max(0, dir.length() - 0.7)));
		// đặt chân xuống thấp một chút để không kẹt block
		Vec3d to = new Vec3d(dest.x, dest.y - caster.getEyeHeight(caster.getPose()) + 0.1, dest.z);
		if (to.y < from.y - 0.5 && Math.abs(to.y - from.y) < 3) to = new Vec3d(to.x, Math.max(to.y, from.y - 0.5), to.z);
		float dmg = c.dmg(7f);
		// tàn ảnh: các điểm sáng + bóng người bằng hạt
		for (double t = 0; t <= 1.0; t += 0.1) {
			Vec3d p = from.lerp(to, t);
			for (double h = 0; h <= 1.8; h += 0.3) {
				w.spawnParticles(Fx.dust(YEL, 1.4f), p.x, p.y + h, p.z, 1, 0.15, 0.05, 0.15, 0);
			}
			w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.9, p.z, 3, 0.3, 0.5, 0.3, 0.2);
		}
		arc(w, from.add(0, 1, 0), to.add(0, 1, 0));
		Fx.sound(w, from, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 1.2f, 1.8f);
		Fx.sound(w, from, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.6f);
		// sát thương dọc đường đi
		Set<UUID> hit = new HashSet<>();
		for (double t = 0; t <= 1.0; t += 0.1) {
			Vec3d p = from.lerp(to, t).add(0, 1, 0);
			for (LivingEntity e : MagicDamage.near(w, p, 1.8, caster)) {
				if (hit.add(e.getUuid())) {
					MagicDamage.hurt(w, caster, e, E, dmg);
					Control.lock(e, 16);
				}
			}
		}
		caster.requestTeleport(to.x, to.y, to.z);
		caster.fallDistance = 0;
		w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y + 1, to.z, 30, 0.4, 0.8, 0.4, 0.4);
		// tàn ảnh còn lưu lại một lúc ở vị trí cũ
		Tasks.add(new Tasks.Task() {
			@Override protected void tick() {
				for (double h = 0; h <= 1.8; h += 0.25) {
					w.spawnParticles(Fx.dust(PALE, 1.2f), from.x, from.y + h, from.z, 1, 0.2, 0.03, 0.2, 0);
				}
				if (age % 3 == 0) w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, from.x, from.y + 1, from.z, 3, 0.3, 0.7, 0.3, 0.1);
				if (age >= 24) finish();
			}
		});
		return true;
	}
}
