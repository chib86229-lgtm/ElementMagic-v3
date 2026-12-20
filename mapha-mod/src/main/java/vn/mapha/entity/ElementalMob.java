package vn.mapha.entity;

import vn.mapha.magic.Element;

/** Quái có cấp độ và nguyên tố (để tính khắc chế). */
public interface ElementalMob {
	Element mobElement();

	int mobLevel();
}
