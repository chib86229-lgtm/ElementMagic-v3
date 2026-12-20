package vn.mapha.magic;

import net.minecraft.nbt.NbtCompound;

/** Dữ liệu ma pháp của 1 người chơi (lưu vĩnh viễn, không mất khi chết). */
public class MagicData {
	public boolean rolled;
	public boolean hasMagic;
	public MagicRarity rarity = MagicRarity.PHO_THONG;
	/** bitmask các nguyên tố sở hữu (Vô Địch = tất cả) */
	public int mask;
	/** nguyên tố đang dùng (ordinal) */
	public int active;
	public double mana;

	// ---- không lưu ----
	public final long[] cooldownUntil = new long[8];
	public int orbs;
	public long bubbleUntil;
	public int bubbleCharges;
	public boolean dirty = true;

	public boolean has(Element e) {
		return (mask & (1 << e.ordinal())) != 0;
	}

	public Element activeElement() {
		if (!hasMagic || mask == 0) return null;
		Element[] all = Element.values();
		Element e = all[Math.floorMod(active, all.length)];
		if (has(e)) return e;
		for (Element x : all) if (has(x)) return x;
		return null;
	}

	public void cycle() {
		Element[] all = Element.values();
		for (int i = 1; i <= all.length; i++) {
			int idx = (active + i) % all.length;
			if (has(all[idx])) {
				active = idx;
				dirty = true;
				return;
			}
		}
	}

	public NbtCompound write() {
		NbtCompound n = new NbtCompound();
		n.putBoolean("rolled", rolled);
		n.putBoolean("hasMagic", hasMagic);
		n.putString("rarity", rarity.id);
		n.putInt("mask", mask);
		n.putInt("active", active);
		n.putDouble("mana", mana);
		return n;
	}

	public static MagicData read(NbtCompound n) {
		MagicData d = new MagicData();
		d.rolled = n.getBoolean("rolled");
		d.hasMagic = n.getBoolean("hasMagic");
		d.rarity = MagicRarity.byId(n.getString("rarity"));
		d.mask = n.getInt("mask");
		d.active = n.getInt("active");
		d.mana = n.getDouble("mana");
		return d;
	}
}
