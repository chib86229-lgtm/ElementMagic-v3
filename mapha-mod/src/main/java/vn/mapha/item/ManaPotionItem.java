package vn.mapha.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import vn.mapha.magic.MagicData;
import vn.mapha.magic.MagicManager;
import vn.mapha.magic.MagicRarity;

/** Thuốc hồi mana: Phổ Thông 5% • Hiếm 20% • Sử Thi 40% • Huyền Thoại 70% • Vô Địch 90%. */
public class ManaPotionItem extends Item {
	public final MagicRarity tier;

	public ManaPotionItem(Settings settings, MagicRarity tier) {
		super(settings);
		this.tier = tier;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.DRINK;
	}

	@Override
	public int getMaxUseTime(ItemStack stack, LivingEntity user) {
		return 32;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		return ItemUsage.consumeHeldItem(world, user, hand);
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		if (!world.isClient && user instanceof ServerPlayerEntity sp) {
			MagicData d = MagicManager.get(sp);
			if (!d.hasMagic) {
				sp.sendMessage(Text.literal("Bạn không có ma pháp nên thuốc không có tác dụng...").formatted(Formatting.GRAY), true);
			} else {
				double max = MagicManager.maxMana(sp);
				double gain = max * tier.manaRestore;
				MagicManager.restoreMana(sp, gain);
				sp.sendMessage(Text.literal(String.format("✦ Hồi %.0f mana (%d%%)", gain, Math.round(tier.manaRestore * 100))).withColor(tier.color), true);
				world.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6f, 1.6f);
			}
		}
		if (user instanceof PlayerEntity pe) {
			if (!pe.isCreative()) stack.decrement(1);
			if (stack.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
			if (!pe.isCreative()) pe.getInventory().insertStack(new ItemStack(Items.GLASS_BOTTLE));
		}
		return stack;
	}
}
