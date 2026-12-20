package vn.mapha.client;

import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import vn.mapha.magic.Element;
import vn.mapha.magic.MagicManager;
import vn.mapha.skill.Skill;
import vn.mapha.skill.SkillCaster;
import vn.mapha.skill.Skills;

/** Bảng Ma Pháp (phím K): thông tin nguyên tố, độ hiếm, cấp, khắc chế và danh sách chiêu thức. */
public class MagicScreen extends Screen {
	public MagicScreen() {
		super(Text.literal("Bảng Ma Pháp"));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (MaphaClient.OPEN_KEY.matchesKey(keyCode, scanCode)) {
			this.close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	private static int argb(int rgb) {
		return 0xFF000000 | (rgb & 0xFFFFFF);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		int pw = Math.min(width - 20, 400), ph = Math.min(height - 16, 250);
		int x = (width - pw) / 2, y = (height - ph) / 2;
		ctx.fill(x - 2, y - 2, x + pw + 2, y + ph + 2, 0xF0080810);
		Element el = ClientMagic.element();
		if (!ClientMagic.hasMagic || el == null) {
			ctx.fill(x, y, x + pw, y + ph, 0xFF14141E);
			ctx.drawBorder(x, y, pw, ph, 0xFF666677);
			ctx.drawCenteredTextWithShadow(textRenderer, "✦ BẢNG MA PHÁP ✦", width / 2, y + 12, 0xFFFFFFFF);
			ctx.drawCenteredTextWithShadow(textRenderer, "Bạn không có ma pháp.", width / 2, y + 40, 0xFFAAAAAA);
			ctx.drawCenteredTextWithShadow(textRenderer, "Hãy tìm Thuốc Hồi Mana và chờ vận may đến...", width / 2, y + 56, 0xFF777777);
			return;
		}
		int col = argb(el.color);
		ctx.fillGradient(x, y, x + pw, y + ph, 0xFF1A1A28, 0xFF0C0C14);
		ctx.fillGradient(x, y, x + pw, y + 34, argb(el.color & 0x7F7F7F), 0xFF14141E);
		ctx.drawBorder(x, y, pw, ph, col);
		ctx.drawBorder(x + 2, y + 2, pw - 4, ph - 4, 0x55FFFFFF);

		ctx.drawTextWithShadow(textRenderer, "✦ " + el.vi.toUpperCase() + "  •  " + ClientMagic.rarity.vi, x + 10, y + 7, argb(ClientMagic.rarity.color));
		int level = ClientMagic.level;
		ctx.drawTextWithShadow(textRenderer, "Cấp " + level + "   (mỗi 5 cấp kinh nghiệm = +1 cấp ma pháp)", x + 10, y + 20, 0xFFFFFFFF);
		String hp = "+" + (2 * (level - 1)) + " máu   •   Mana " + Math.round(ClientMagic.maxMana) + "   •   Sức mạnh x" + String.format("%.2f", MagicManager.levelScale(level));
		ctx.drawTextWithShadow(textRenderer, hp, x + pw - 10 - textRenderer.getWidth(hp), y + 7, 0xFFCFE8FF);

		// khắc chế
		StringBuilder beats = new StringBuilder();
		for (Element o : el.beatsSet()) beats.append(o.vi).append(' ');
		StringBuilder weak = new StringBuilder();
		for (Element o : Element.values()) if (o.beats(el)) weak.append(o.vi).append(' ');
		ctx.drawTextWithShadow(textRenderer, "Khắc chế (x1.5): " + beats, x + 10, y + 40, 0xFF8CFF8C);
		ctx.drawTextWithShadow(textRenderer, "Bị khắc chế (x0.5): " + weak, x + pw / 2 + 4, y + 40, 0xFFFF8C8C);

		// danh sách chiêu
		int ly = y + 56;
		List<Skill> list = Skills.list(el);
		int rowH = (ph - 68) / Math.max(1, list.size());
		for (Skill s : list) {
			ctx.fill(x + 8, ly, x + pw - 8, ly + rowH - 3, 0x66000000);
			ctx.fill(x + 8, ly, x + 10, ly + rowH - 3, col);
			double cost = SkillCaster.costOf(s, level, false);
			String head = "[" + s.keyHint() + "] " + s.name() + "   —   " + Math.round(cost) + " mana  •  hồi " + String.format("%.0f", s.cooldown() / 20.0) + "s" + (s.scalable() ? "  •  Shift = Cường hoá" : "");
			ctx.drawTextWithShadow(textRenderer, head, x + 14, ly + 2, col);
			List<OrderedText> lines = textRenderer.wrapLines(Text.literal(s.desc() + (s.requirement().isEmpty() ? "" : "  ⚠ Điều kiện: " + s.requirement())), pw - 30);
			int yy = ly + 13;
			for (OrderedText line : lines) {
				if (yy + 8 > ly + rowH - 3) break;
				ctx.drawTextWithShadow(textRenderer, line, x + 14, yy, 0xFFCCCCCC);
				yy += 9;
			}
			ly += rowH;
		}
		ctx.drawCenteredTextWithShadow(textRenderer, "G: đổi nguyên tố  •  K: đóng", width / 2, y + ph - 11, 0xFF888899);
	}
}
