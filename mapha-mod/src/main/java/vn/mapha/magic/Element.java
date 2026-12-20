package vn.mapha.magic;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/** 6 nguyên tố và bảng khắc chế gộp từ các file thiết kế. */
public enum Element {
	LUA("lua", "Lửa", 0xFF5A1F, MagicRarity.HIEM, 5),
	BANG("bang", "Băng", 0x7FDFFF, MagicRarity.SU_THI, 5),
	NUOC("nuoc", "Nước", 0x2F7BFF, MagicRarity.SU_THI, 5),
	CAY("cay", "Cây", 0x4CD14C, MagicRarity.PHO_THONG, 5),
	DAT("dat", "Đất", 0xA9743F, MagicRarity.PHO_THONG, 5),
	LOI("loi", "Lôi", 0xFFE94A, MagicRarity.HUYEN_THOAI, 6),
	// ---- Hệ của quái/boss (v3): người chơi không random ra, chỉ admin dùng /mapha set ----
	DOC("doc", "Độc", 0x7CDB3A, MagicRarity.SU_THI, 5, true),
	TINH("tinh", "Tình Yêu", 0xFF5FA8, MagicRarity.HUYEN_THOAI, 5, true),
	TOI("toi", "Bóng Tối", 0x7A3BD1, MagicRarity.HUYEN_THOAI, 5, true);

	public final String id;
	public final String vi;
	public final int color;
	public final MagicRarity rarity;
	public final int skillCount;
	/** true = chỉ quái/boss có hệ này (người chơi không random ra) */
	public final boolean mobOnly;
	private Set<Element> beats = Set.of();

	static {
		LUA.beats = EnumSet.of(CAY, BANG);
		BANG.beats = EnumSet.of(NUOC, CAY);
		NUOC.beats = EnumSet.of(LUA, DAT);
		CAY.beats = EnumSet.of(NUOC, DAT);
		DAT.beats = EnumSet.of(LUA, LOI);
		LOI.beats = EnumSet.of(NUOC, CAY);
		DOC.beats = EnumSet.of(CAY, NUOC);
		TINH.beats = EnumSet.of(DOC, LOI);
		TOI.beats = EnumSet.of(TINH, BANG);
	}

	Element(String id, String vi, int color, MagicRarity rarity, int skillCount) {
		this(id, vi, color, rarity, skillCount, false);
	}

	Element(String id, String vi, int color, MagicRarity rarity, int skillCount, boolean mobOnly) {
		this.mobOnly = mobOnly;
		this.id = id;
		this.vi = vi;
		this.color = color;
		this.rarity = rarity;
		this.skillCount = skillCount;
	}

	public boolean beats(Element other) {
		return other != null && beats.contains(other);
	}

	public Set<Element> beatsSet() {
		return beats;
	}

	/** x1.5 khi khắc chế, x0.5 khi bị khắc chế, còn lại x1. */
	public static float multiplier(Element attacker, Element defender) {
		if (attacker == null || defender == null) return 1.0f;
		if (attacker.beats(defender)) return 1.5f;
		if (defender.beats(attacker)) return 0.5f;
		return 1.0f;
	}

	public static Element byId(String id) {
		for (Element e : values()) if (e.id.equals(id)) return e;
		return null;
	}

	public static Element[] ofRarity(MagicRarity r) {
		return Arrays.stream(values()).filter(e -> !e.mobOnly && e.rarity == r).toArray(Element[]::new);
	}

	/** Các nguyên tố người chơi có thể sở hữu. */
	public static Element[] playerElements() {
		return Arrays.stream(values()).filter(e -> !e.mobOnly).toArray(Element[]::new);
	}

	public static int playerMask() {
		int m = 0;
		for (Element e : playerElements()) m |= 1 << e.ordinal();
		return m;
	}
}
