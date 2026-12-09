package io.github.lyphmods.sleepingbag.item;

import io.github.lyphmods.sleepingbag.sleep.SleepService;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * A rolled-up sleeping bag of one colour. One instance per {@link DyeColor}, like vanilla beds,
 * so the colour is part of the item id and needs no data component.
 */
public class SleepingBagItem extends Item {
	private final DyeColor color;

	public SleepingBagItem(DyeColor color, Item.Properties properties) {
		super(properties);
		this.color = color;
	}

	public DyeColor color() {
		return color;
	}

	/**
	 * Right-click on top of a block: unroll here and sleep (SPEC.md §2). The item stays in the hand,
	 * whatever happens next.
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getClickedFace() != Direction.UP) {
			return InteractionResult.PASS;
		}
		if (context.getPlayer() instanceof ServerPlayer player) {
			SleepService.trySleep(player, color, context.getClickedPos().above(), player.getDirection());
		}
		return InteractionResult.SUCCESS;
	}
}
