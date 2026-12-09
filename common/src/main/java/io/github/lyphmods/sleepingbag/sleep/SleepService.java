package io.github.lyphmods.sleepingbag.sleep;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import io.github.lyphmods.sleepingbag.block.SleepingBagBlock;
import io.github.lyphmods.sleepingbag.block.SleepingBagBlockEntity;
import io.github.lyphmods.sleepingbag.block.SleepingBagBlocks;
import io.github.lyphmods.sleepingbag.core.UnrollRefusal;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/**
 * Unrolls a sleeping bag and puts the player to sleep in it, or explains why not (SPEC.md §2 to §6).
 * Our own checks run first (ground, fluid, room, floor); every bed rule after that is vanilla's,
 * through {@code startSleepInBed} with the straw bed rule (DECISIONS.md).
 */
public final class SleepService {
	private SleepService() {
	}

	/**
	 * @param foot the cell the bag's foot goes in; the head goes one cell further towards {@code facing}
	 * @return whether the player is now asleep in the bag
	 */
	public static boolean trySleep(ServerPlayer player, DyeColor color, BlockPos foot, Direction facing) {
		if (player.isSleeping()) {
			return false;
		}
		ServerLevel level = player.level();
		BlockPos head = foot.relative(facing);

		Optional<UnrollRefusal> refusal = UnrollRefusal.first(new UnrollRefusal.Facts(
				player.onGround() && !player.isPassenger() && !player.isFallFlying() && !player.isSwimming(),
				hasFluid(level, foot) || hasFluid(level, head),
				level.getBlockState(foot).canBeReplaced() && level.getBlockState(head).canBeReplaced(),
				onFloor(level, foot) && onFloor(level, head)));
		if (refusal.isPresent()) {
			tell(player, Component.translatable("message." + LyphSleepingBag.MOD_ID + "." + refusal.get().key()));
			return false;
		}

		SleepingBagBlock block = SleepingBagBlocks.block();
		BedRule rule = level.environmentAttributes().getValue(EnvironmentAttributes.STRAW_BED_RULE, head);
		if (!rule.canSleep().test(level)) {
			// Daytime has the rule's own message; dimensions where beds never work have none (SPEC.md §5).
			tell(player, rule.errorMessage().orElse(Component.translatable("message." + LyphSleepingBag.MOD_ID + ".cannot_sleep_here")));
			return false;
		}

		BlockState headState = block.stateFor(color, facing, BedPart.HEAD);
		level.setBlock(foot, block.stateFor(color, facing, BedPart.FOOT), Block.UPDATE_ALL);
		level.setBlock(head, headState, Block.UPDATE_ALL);
		if (level.getBlockEntity(head) instanceof SleepingBagBlockEntity bag) {
			bag.setOwner(player.getUUID());
		}

		boolean asleep = player.startSleepInBed(block, headState, rule, head)
				.ifLeft(problem -> {
					if (problem.message() != null) {
						tell(player, problem.message());
					}
				})
				.right().isPresent();
		if (!asleep) {
			SleepingBagBlock.rollUp(level, head);
		}
		return asleep;
	}

	private static boolean hasFluid(ServerLevel level, BlockPos pos) {
		return !level.getFluidState(pos).isEmpty();
	}

	private static boolean onFloor(ServerLevel level, BlockPos pos) {
		BlockPos below = pos.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	private static void tell(ServerPlayer player, Component message) {
		player.sendOverlayMessage(message);
	}
}
