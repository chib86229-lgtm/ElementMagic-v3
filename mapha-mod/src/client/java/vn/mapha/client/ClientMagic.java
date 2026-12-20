package vn.mapha.client;

import vn.mapha.magic.Element;
import vn.mapha.magic.MagicRarity;
import vn.mapha.net.SyncPayload;

/** Trạng thái ma pháp phía client (nhận từ server). */
public final class ClientMagic {
	public static boolean hasMagic;
	public static MagicRarity rarity = MagicRarity.PHO_THONG;
	public static int mask;
	public static int active;
	public static int level = 1;
	public static float mana;
	public static float maxMana = 100;
	public static float shownMana;
	public static int orbs;
	public static int bubble;
	public static final int[] cd = new int[6];

	private ClientMagic() {}

	public static void apply(SyncPayload p) {
		hasMagic = p.hasMagic();
		rarity = MagicRarity.values()[Math.floorMod(p.rarity(), MagicRarity.values().length)];
		mask = p.mask();
		active = p.active();
		level = p.level();
		mana = p.mana();
		maxMana = Math.max(1, p.maxMana());
		orbs = p.orbs();
		bubble = p.bubble();
		for (int i = 0; i < cd.length && i < p.cooldowns().length; i++) cd[i] = p.cooldowns()[i];
	}

	public static void reset() {
		hasMagic = false;
		mask = 0;
		orbs = 0;
		bubble = 0;
		mana = 0;
		shownMana = 0;
		java.util.Arrays.fill(cd, 0);
	}

	public static Element element() {
		if (!hasMagic || mask == 0) return null;
		Element[] all = Element.values();
		Element e = all[Math.floorMod(active, all.length)];
		if ((mask & (1 << e.ordinal())) != 0) return e;
		for (Element x : all) if ((mask & (1 << x.ordinal())) != 0) return x;
		return null;
	}

	public static void tick() {
		for (int i = 0; i < cd.length; i++) if (cd[i] > 0) cd[i]--;
		shownMana += (mana - shownMana) * 0.25f;
		if (Math.abs(mana - shownMana) < 0.05f) shownMana = mana;
	}
}
