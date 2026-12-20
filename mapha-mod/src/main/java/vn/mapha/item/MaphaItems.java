package vn.mapha.item;

import java.util.List;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import vn.mapha.entity.MaphaEntities;
import vn.mapha.magic.MagicRarity;

/** Vật phẩm của mod. */
public final class MaphaItems {
	public static final Item[] MANA_POTIONS = new Item[MagicRarity.values().length];
	public static Item WOLF_FANG;
	public static Item GOBLIN_EGG, SLIME_EGG, WOLF_EGG, ORC_EGG, WOLF_KING_EGG;
	public static Item SNAKE_EGG, SUCCUBUS_EGG, MYSTERIOUS_EGG, SUCCUBUS_KING_EGG, PYTHON_EGG, END_EYE_EGG;
	public static ItemGroup GROUP;

	private MaphaItems() {}

	private static Identifier id(String n) {
		return Identifier.of("mapha", n);
	}

	private static <T extends Item> T reg(String name, T item) {
		return Registry.register(Registries.ITEM, id(name), item);
	}

	private static Rarity vanillaRarity(MagicRarity r) {
		return switch (r) {
			case PHO_THONG -> Rarity.COMMON;
			case HIEM -> Rarity.UNCOMMON;
			case SU_THI -> Rarity.RARE;
			case HUYEN_THOAI, VO_DICH -> Rarity.EPIC;
		};
	}

	public static void register() {
		for (MagicRarity r : MagicRarity.values()) {
			Item.Settings s = new Item.Settings().maxCount(16).rarity(vanillaRarity(r))
				.component(DataComponentTypes.LORE, new LoreComponent(List.of(
					Text.literal("Hồi " + Math.round(r.manaRestore * 100) + "% mana tối đa").withColor(r.color),
					Text.literal("Cấp: " + r.vi).formatted(Formatting.GRAY))));
			if (r == MagicRarity.VO_DICH) s = s.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
			MANA_POTIONS[r.ordinal()] = reg("mana_potion_" + r.id, new ManaPotionItem(s, r));
		}
		WOLF_FANG = reg("wolf_king_fang", new Item(new Item.Settings().rarity(Rarity.EPIC)
			.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
			.component(DataComponentTypes.LORE, new LoreComponent(List.of(
				Text.literal("Chiếc nanh còn vương tia sét của Sói Vương.").formatted(Formatting.YELLOW),
				Text.literal("Chiến lợi phẩm quý hiếm.").formatted(Formatting.GRAY))))));
		GOBLIN_EGG = reg("goblin_spawn_egg", new SpawnEggItem(MaphaEntities.GOBLIN, 0x4B7B2B, 0x2B2B2B, new Item.Settings()));
		SLIME_EGG = reg("slime_spawn_egg", new SpawnEggItem(MaphaEntities.SLIME, 0x5CD65C, 0xA6FFA6, new Item.Settings()));
		WOLF_EGG = reg("wolf_spawn_egg", new SpawnEggItem(MaphaEntities.WOLF, 0x9A9A8A, 0xFFE94A, new Item.Settings()));
		ORC_EGG = reg("orc_spawn_egg", new SpawnEggItem(MaphaEntities.ORC, 0x3E5A2E, 0x8B1A1A, new Item.Settings()));
		WOLF_KING_EGG = reg("wolf_king_spawn_egg", new SpawnEggItem(MaphaEntities.WOLF_KING, 0x2B2B3A, 0xFFE94A, new Item.Settings()));
		SNAKE_EGG = reg("poison_snake_spawn_egg", new SpawnEggItem(MaphaEntities.POISON_SNAKE, 0x3E8E2B, 0xC8F04A, new Item.Settings()));
		SUCCUBUS_EGG = reg("succubus_spawn_egg", new SpawnEggItem(MaphaEntities.SUCCUBUS, 0x7A1F4A, 0xFF5FA8, new Item.Settings()));
		MYSTERIOUS_EGG = reg("mysterious_man_spawn_egg", new SpawnEggItem(MaphaEntities.MYSTERIOUS_MAN, 0x1A1030, 0x7A3BD1, new Item.Settings()));
		SUCCUBUS_KING_EGG = reg("succubus_king_spawn_egg", new SpawnEggItem(MaphaEntities.SUCCUBUS_KING, 0x4A0F2E, 0xFFD84D, new Item.Settings()));
		PYTHON_EGG = reg("fire_python_spawn_egg", new SpawnEggItem(MaphaEntities.FIRE_PYTHON, 0x8B2A0A, 0xFFB22E, new Item.Settings()));
		END_EYE_EGG = reg("end_eye_spawn_egg", new SpawnEggItem(MaphaEntities.END_EYE, 0xD8D6A8, 0x7A3BD1, new Item.Settings()));
		GearItems.register();

		GROUP = Registry.register(Registries.ITEM_GROUP, id("main"), FabricItemGroup.builder()
			.icon(() -> new ItemStack(MANA_POTIONS[MagicRarity.HUYEN_THOAI.ordinal()]))
			.displayName(Text.translatable("itemGroup.mapha.main"))
			.entries((ctx, entries) -> {
				for (Item p : MANA_POTIONS) entries.add(p);
				entries.add(WOLF_FANG);
				entries.add(GOBLIN_EGG);
				entries.add(SLIME_EGG);
				entries.add(WOLF_EGG);
				entries.add(ORC_EGG);
				entries.add(WOLF_KING_EGG);
				entries.add(SNAKE_EGG);
				entries.add(SUCCUBUS_EGG);
				entries.add(MYSTERIOUS_EGG);
				entries.add(SUCCUBUS_KING_EGG);
				entries.add(PYTHON_EGG);
				entries.add(END_EYE_EGG);
				GearItems.addToGroup(entries);
			})
			.build());
	}
}
