package vn.mapha.magic;

import java.util.Random;

/** Độ hiếm ma pháp (tỉ lệ random theo file nguyên tắc mod) và lượng mana thuốc hồi. */
public enum MagicRarity {
	PHO_THONG("pho_thong", "Phổ Thông", 60.0, 0xB8B8B8, 0.05, 1.00),
	HIEM("hiem", "Hiếm", 40.0, 0x4DA6FF, 0.20, 1.10),
	SU_THI("su_thi", "Sử Thi", 10.0, 0xB266FF, 0.40, 1.25),
	HUYEN_THOAI("huyen_thoai", "Huyền Thoại", 2.0, 0xFFB22E, 0.70, 1.50),
	VO_DICH("vo_dich", "Vô Địch", 0.1, 0xFF4D6D, 0.90, 2.00);

	public final String id;
	public final String vi;
	public final double weight;
	public final int color;
	/** tỉ lệ mana tối đa mà thuốc cùng cấp hồi */
	public final double manaRestore;
	/** hệ số nhân mana tối đa theo độ hiếm */
	public final double manaMult;

	MagicRarity(String id, String vi, double weight, int color, double manaRestore, double manaMult) {
		this.id = id;
		this.vi = vi;
		this.weight = weight;
		this.color = color;
		this.manaRestore = manaRestore;
		this.manaMult = manaMult;
	}

	public static MagicRarity byId(String id) {
		for (MagicRarity r : values()) if (r.id.equals(id)) return r;
		return PHO_THONG;
	}

	public static MagicRarity roll(Random rnd) {
		double total = 0;
		for (MagicRarity r : values()) total += r.weight;
		double x = rnd.nextDouble() * total;
		for (MagicRarity r : values()) {
			x -= r.weight;
			if (x <= 0) return r;
		}
		return PHO_THONG;
	}
}
