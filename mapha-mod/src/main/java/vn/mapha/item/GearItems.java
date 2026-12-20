package vn.mapha.item;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.CropBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import vn.mapha.fx.Control;

/** Trang bị v3: giáp dân làng (phẩm thường) và các loại kiếm theo phẩm. */
public final class GearItems {
	public static final String[] PIECES = { "helmet", "chestplate", "leggings", "boots" };
	public static final Item[] VILLAGER_ARMOR = new Item[4];
	public static Item SLIME_SWORD, FANG_SWORD, VENOM_BLADE, THUNDER_SWORD, SOVEREIGN_BLADE;

	private static RegistryEntry<ArmorMaterial> VILLAGER_MATERIAL;

	private GearItems() {}

	private static Identifier id(String n) {
		return Identifier.of("mapha", n);
	}

	/** Giáp dân làng: dùng để nhận biết khi mặc. */
	public static class VillagerArmorItem extends ArmorItem {
		public VillagerArmorItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings) {
			super(material, type, settings);
		}
	}

	/** Chất liệu kiếm tuỳ chỉnh. */
	private record Mat(int durability, float attack, int enchant, TagKey<Block> inverse, Item repair) implements ToolMaterial {
		@Override public int getDurability() { return durability; }
		@Override public float getMiningSpeedMultiplier() { return 4.0f; }
		@Override public float getAttackDamage() { return attack; }
		@Override public TagKey<Block> getInverseTag() { return inverse; }
		@Override public int getEnchantability() { return enchant; }
		@Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(repair); }
	}

	/** Kiếm có hiệu ứng khi đánh trúng. */
	public static class EffectSword extends SwordItem {
		private final int kind;

		public EffectSword(ToolMaterial m, Settings s, int kind) {
			super(m, s);
			this.kind = kind;
		}

		@Override
		public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.getWorld().isClient && attacker.getWorld() instanceof ServerWorld w) {
				switch (kind) {
					case 0 -> { // slime: dính chậm
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 1));
						w.spawnParticles(ParticleTypes.ITEM_SLIME, target.getX(), target.getBodyY(0.5), target.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
					}
					case 1 -> { // nanh sói: tia điện
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 1));
						w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.5), target.getZ(), 14, 0.3, 0.5, 0.3, 0.2);
					}
					case 2 -> { // nọc rắn: độc
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1));
						w.spawnParticles(ParticleTypes.SNEEZE, target.getX(), target.getBodyY(0.5), target.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
					}
					case 3 -> { // lôi đình: thi thoảng tê liệt
						w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.5), target.getZ(), 30, 0.4, 0.6, 0.4, 0.3);
						if (w.random.nextFloat() < 0.3f) {
							Control.lock(target, 25);
							w.spawnParticles(ParticleTypes.FLASH, target.getX(), target.getBodyY(0.5), target.getZ(), 1, 0, 0, 0, 0);
						}
					}
					default -> { // vương kiếm: héo mòn + hút máu
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 1));
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
						attacker.heal(2f);
						w.spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.5), target.getZ(), 20, 0.4, 0.6, 0.4, 0.15);
					}
				}
			}
			return super.postHit(stack, target, attacker);
		}
	}

	private static Item.Settings lore(Item.Settings s, Rarity r, String line1, String line2) {
		return s.rarity(r).component(DataComponentTypes.LORE, new LoreComponent(List.of(
			Text.literal(line1).formatted(Formatting.YELLOW), Text.literal(line2).formatted(Formatting.GRAY))));
	}

	private static Item sword(String name, Mat m, int dmg, float speed, Item.Settings s, int kind) {
		return Registry.register(Registries.ITEM, id(name),
			new EffectSword(m, s.attributeModifiers(SwordItem.createAttributeModifiers(m, dmg, speed)), kind));
	}

	public static void register() {
		// ---- giáp dân làng ----
		Map<ArmorItem.Type, Integer> def = new EnumMap<>(ArmorItem.Type.class);
		def.put(ArmorItem.Type.HELMET, 1);
		def.put(ArmorItem.Type.CHESTPLATE, 2);
		def.put(ArmorItem.Type.LEGGINGS, 1);
		def.put(ArmorItem.Type.BOOTS, 1);
		def.put(ArmorItem.Type.BODY, 2);
		VILLAGER_MATERIAL = Registry.registerReference(Registries.ARMOR_MATERIAL, id("villager"),
			new ArmorMaterial(def, 6, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, () -> Ingredient.ofItems(Items.LEATHER),
				List.of(new ArmorMaterial.Layer(id("villager"))), 0.0f, 0.0f));
		ArmorItem.Type[] types = { ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS };
		String[] vi = { "Mũ", "Áo", "Quần", "Giày" };
		for (int i = 0; i < 4; i++) {
			Item.Settings s = lore(new Item.Settings().maxDamage(types[i].getMaxDamage(8)), Rarity.COMMON,
				"Tốt: +4 máu tối đa, tăng nông sản thu hoạch.", "Xấu: dân làng đòi giá cao hơn khi trao đổi.");
			VILLAGER_ARMOR[i] = Registry.register(Registries.ITEM, id("villager_" + PIECES[i]), new VillagerArmorItem(VILLAGER_MATERIAL, types[i], s));
		}

		// ---- kiếm theo phẩm ----
		SLIME_SWORD = sword("slime_sword", new Mat(60, 0, 8, BlockTags.INCORRECT_FOR_WOODEN_TOOL, Items.SLIME_BALL), 3, -3.0f,
			lore(new Item.Settings(), Rarity.COMMON, "Phổ Thông • Sát thương 4, đánh chậm, độ bền thấp.", "Đánh trúng làm kẻ địch dính chậm."), 0);
		FANG_SWORD = sword("fang_sword", new Mat(420, 0, 12, BlockTags.INCORRECT_FOR_IRON_TOOL, Items.IRON_INGOT), 5, -2.4f,
			lore(new Item.Settings(), Rarity.UNCOMMON, "Hiếm • Sát thương 6.", "Tia điện từ nanh Sói Vương làm kẻ địch chậm lại."), 1);
		VENOM_BLADE = sword("venom_blade", new Mat(700, 0, 14, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, Items.DIAMOND), 6, -2.4f,
			lore(new Item.Settings(), Rarity.RARE, "Sử Thi • Sát thương 7.", "Nọc độc ngấm vào kẻ địch sau mỗi nhát chém."), 2);
		THUNDER_SWORD = sword("thunder_sword", new Mat(1300, 0, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, Items.DIAMOND), 8, -2.2f,
			lore(new Item.Settings(), Rarity.EPIC, "Huyền Thoại • Sát thương 9.", "Giáng sấm sét, có 30% làm kẻ địch tê liệt."), 3);
		SOVEREIGN_BLADE = sword("sovereign_blade", new Mat(2800, 0, 22, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, Items.NETHERITE_INGOT), 11, -2.0f,
			lore(new Item.Settings().component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true), Rarity.EPIC, "Vô Địch • Sát thương 12.", "Làm héo mòn, hút máu, khiến kẻ địch phát sáng."), 4);

		registerEvents();
	}

	public static void addToGroup(net.minecraft.item.ItemGroup.Entries entries) {
		for (Item i : VILLAGER_ARMOR) entries.add(i);
		entries.add(SLIME_SWORD);
		entries.add(FANG_SWORD);
		entries.add(VENOM_BLADE);
		entries.add(THUNDER_SWORD);
		entries.add(SOVEREIGN_BLADE);
	}

	/** Số món giáp dân làng đang mặc. */
	public static int villagerPieces(LivingEntity e) {
		int n = 0;
		for (EquipmentSlot s : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
			if (e.getEquippedStack(s).getItem() instanceof VillagerArmorItem) n++;
		return n;
	}

	private static void registerEvents() {
		// giết dân làng -> mỗi món giáp rơi riêng với tỉ lệ 15%
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity instanceof VillagerEntity) || entity.getWorld().isClient) return;
			if (!(source.getAttacker() instanceof PlayerEntity)) return;
			for (Item piece : VILLAGER_ARMOR) {
				if (entity.getWorld().random.nextFloat() < 0.15f) entity.dropStack(new ItemStack(piece));
			}
		});
		// mặc giáp dân làng: tăng nông sản khi thu hoạch (mỗi món +20% cơ hội nhận thêm một phần)
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
			if (world.isClient || !(world instanceof ServerWorld sw)) return;
			if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMature(state)) return;
			int n = villagerPieces(player);
			if (n <= 0 || sw.random.nextFloat() >= 0.2f * n) return;
			for (ItemStack drop : Block.getDroppedStacks(state, sw, pos, be, player, player.getMainHandStack()))
				Block.dropStack(sw, pos, drop);
		});
	}
}
