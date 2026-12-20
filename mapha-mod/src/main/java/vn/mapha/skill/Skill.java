package vn.mapha.skill;

import vn.mapha.magic.Element;

/**
 * Định nghĩa 1 chiêu.
 * @param scalable true = có thể Cường Hoá (giữ Shift khi dùng): tốn x2 mana, mạnh/to hơn x1.6
 */
public record Skill(Element element, int slot, String name, String desc, double mana, int cooldown,
					boolean scalable, String requirement, Executor exec) {
	@FunctionalInterface
	public interface Executor {
		boolean cast(SkillContext c);
	}

	public static final String[] KEYS = { "Z", "X", "C", "V", "B", "N" };

	public String keyHint() {
		return slot >= 0 && slot < KEYS.length ? KEYS[slot] : "?";
	}
}
