package vn.mapha.skill;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import vn.mapha.magic.Element;

/** Danh sách chiêu theo nguyên tố (dùng chung server + client để hiển thị). */
public final class Skills {
	private static final Map<Element, List<Skill>> MAP = new EnumMap<>(Element.class);
	private static boolean registered = false;

	private Skills() {}

	public static void add(Skill s) {
		MAP.computeIfAbsent(s.element(), k -> new ArrayList<>()).add(s);
	}

	public static List<Skill> list(Element e) {
		return MAP.getOrDefault(e, List.of());
	}

	public static Skill get(Element e, int slot) {
		List<Skill> l = list(e);
		return slot >= 0 && slot < l.size() ? l.get(slot) : null;
	}

	public static synchronized void bootstrap() {
		if (registered) return;
		registered = true;
		FireSkills.register();
		IceSkills.register();
		WaterSkills.register();
		TreeSkills.register();
		EarthSkills.register();
		ThunderSkills.register();
		ExtraSkills.register();
	}
}
