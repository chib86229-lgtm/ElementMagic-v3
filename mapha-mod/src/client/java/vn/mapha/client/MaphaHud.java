package vn.mapha.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import vn.mapha.magic.Element;
import vn.mapha.skill.Skill;
import vn.mapha.skill.SkillCaster;
import vn.mapha.skill.Skills;

/** HUD ma pháp: nguyên tố, cấp, thanh mana và các ô kỹ năng có hồi chiêu. */
public final class MaphaHud {
	private MaphaHud() {}

	private static int argb(int rgb, int a) {
		return (a << 24) | (rgb & 0xFFFFFF);
	}

	private static int mul(int rgb, float f) {
		int r = Math.min(255, (int) (((rgb >> 16) & 255) * f));
		int g = Math.min(255, (int) (((rgb >> 8) & 255) * f));
		int b = Math.min(255, (int) ((rgb & 255) * f));
		return (r << 16) | (g << 8) | b;
	}

	private static String initials(String name) {
		StringBuilder sb = new StringBuilder();
		for (String part : name.split(" ")) if (!part.isEmpty()) sb.append(Character.toUpperCase(part.charAt(0)));
		return sb.length() > 2 ? sb.substring(0, 2) : sb.toString();
	}

	/** Thanh máu có số thay cho hàng tim (chỉ khi có thanh trạng thái: sinh tồn / phiêu lưu). */
	public static boolean hpBarActive() {
		MinecraftClient mc = MinecraftClient.getInstance();
		return mc.player != null && mc.interactionManager != null && mc.interactionManager.hasStatusBars();
	}

	private static String compact(float v) {
		long n = Math.round(v);
		if (n >= 1_000_000) return String.format("%.2fM", n / 1_000_000.0);
		return String.valueOf(n);
	}

	private static void renderHpBar(DrawContext ctx, MinecraftClient mc) {
		TextRenderer tr = mc.textRenderer;
		float hp = mc.player.getHealth(), max = Math.max(1f, mc.player.getMaxHealth());
		float abs = mc.player.getAbsorptionAmount();
		float frac = Math.max(0f, Math.min(1f, hp / max));
		int x = ctx.getScaledWindowWidth() / 2 - 91;
		int y = ctx.getScaledWindowHeight() - 39;
		int bw = 81, bh = 9;
		// màu chuyển từ xanh lá -> vàng -> đỏ theo lượng máu
		int c1 = frac > 0.5f ? 0xE8453C : frac > 0.25f ? 0xE8453C : 0xFF2020;
		int c2 = 0x8E1B1B;
		ctx.fill(x - 1, y - 1, x + bw + 1, y + bh + 1, 0xCC000000);
		ctx.fillGradient(x, y, x + bw, y + bh, 0xFF2A0A0A, 0xFF140404);
		int fw = (int) (bw * frac);
		if (fw > 0) {
			ctx.fillGradient(x, y, x + fw, y + bh, 0xFF000000 | c1, 0xFF000000 | c2);
			ctx.fill(x, y, x + fw, y + 1, 0x66FFFFFF);
		}
		if (abs > 0) {
			int aw = (int) (bw * Math.min(1f, abs / max));
			ctx.fill(x, y + bh - 2, x + aw, y + bh, 0xFFFFD84D);
		}
		ctx.drawBorder(x - 1, y - 1, bw + 2, bh + 2, 0xFFB03030);
		String t = compact(hp) + " / " + compact(max) + (abs > 0 ? " +" + compact(abs) : "");
		ctx.drawCenteredTextWithShadow(tr, t, x + bw / 2, y + 1, 0xFFFFFFFF);
	}

	public static void render(DrawContext ctx, RenderTickCounter tick) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden) return;
		if (hpBarActive()) renderHpBar(ctx, mc);
		if (!ClientMagic.hasMagic) return;
		Element el = ClientMagic.element();
		if (el == null) return;
		TextRenderer tr = mc.textRenderer;
		int sh = ctx.getScaledWindowHeight();
		int slots = el.skillCount;
		int slot = 24, gap = 3;
		int w = slots * (slot + gap) - gap;
		int x = 8, y = sh - 74;
		int col = el.color;

		// tiêu đề
		String title = "✦ " + el.vi + "  •  " + ClientMagic.rarity.vi + "  •  Lv." + ClientMagic.level;
		ctx.fill(x - 3, y - 14, x + Math.max(w, tr.getWidth(title)) + 4, y - 1, 0x99000000);
		ctx.fill(x - 3, y - 14, x - 1, y - 1, argb(col, 255));
		ctx.drawTextWithShadow(tr, title, x + 2, y - 12, 0xFF000000 | ClientMagic.rarity.color);

		// thanh mana
		int bw = w, bh = 9;
		int by = y;
		float frac = Math.max(0, Math.min(1, ClientMagic.shownMana / ClientMagic.maxMana));
		ctx.fill(x - 1, by - 1, x + bw + 1, by + bh + 1, 0xCC000000);
		ctx.fillGradient(x, by, x + bw, by + bh, 0xFF1A1030, 0xFF0B0620);
		int fillW = (int) (bw * frac);
		if (fillW > 0) {
			ctx.fillGradient(x, by, x + fillW, by + bh, argb(mul(col, 1.15f), 255), argb(mul(col, 0.55f), 255));
			ctx.fill(x, by, x + fillW, by + 1, 0x66FFFFFF);
		}
		ctx.drawBorder(x - 1, by - 1, bw + 2, bh + 2, argb(col, 200));
		String mtxt = Math.round(ClientMagic.shownMana) + " / " + Math.round(ClientMagic.maxMana);
		ctx.drawCenteredTextWithShadow(tr, mtxt, x + bw / 2, by + 1, 0xFFFFFFFF);

		// ô kỹ năng
		int sy = by + bh + 5;
		for (int i = 0; i < slots; i++) {
			Skill s = Skills.get(el, i);
			if (s == null) continue;
			int sx = x + i * (slot + gap);
			int cd = ClientMagic.cd[i];
			boolean ready = cd <= 0;
			double cost = SkillCaster.costOf(s, ClientMagic.level, false);
			boolean afford = ClientMagic.mana + 0.01 >= cost;
			ctx.fill(sx, sy, sx + slot, sy + slot, 0xCC101018);
			ctx.fillGradient(sx + 1, sy + 1, sx + slot - 1, sy + slot - 1, argb(mul(col, 0.42f), 255), argb(mul(col, 0.16f), 255));
			ctx.drawCenteredTextWithShadow(tr, initials(s.name()), sx + slot / 2, sy + 9, ready ? 0xFFFFFFFF : 0xFF888888);
			ctx.drawTextWithShadow(tr, s.keyHint(), sx + 2, sy + 2, 0xFFFFE680);
			if (!ready) {
				float f = Math.min(1f, cd / (float) Math.max(1, s.cooldown()));
				int h = (int) ((slot - 2) * f);
				ctx.fill(sx + 1, sy + slot - 1 - h, sx + slot - 1, sy + slot - 1, 0xAA000000);
				String t = cd >= 200 ? String.valueOf(cd / 20) : String.format("%.1f", cd / 20.0);
				ctx.drawCenteredTextWithShadow(tr, t, sx + slot / 2, sy + 8, 0xFFFFFFFF);
			}
			int border = !afford ? 0xFFCC3333 : ready ? argb(col, 255) : 0xFF555555;
			ctx.drawBorder(sx, sy, slot, slot, border);
		}

		// trạng thái đặc biệt
		int ty = sy + slot + 3;
		if (ClientMagic.orbs > 0) {
			ctx.drawTextWithShadow(tr, "⚡ Lôi cầu x" + ClientMagic.orbs + "  (Click chuột để bắn)", x, ty, 0xFFFFE94A);
			ty += 10;
		}
		if (ClientMagic.bubble > 0) {
			ctx.drawTextWithShadow(tr, "◯ Bong bóng hộ thể x" + ClientMagic.bubble, x, ty, 0xFF6FB5FF);
		}
	}
}
