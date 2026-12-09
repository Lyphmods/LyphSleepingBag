package io.github.lyphmods.sleepingbag.api;

import io.github.lyphmods.sleepingbag.block.SleepingBagBlock;
import io.github.lyphmods.sleepingbag.item.SleepingBagItem;
import io.github.lyphmods.sleepingbag.sleep.SleepService;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * Public, stable API of LyphSleepingBag (SPEC.md §11), for LyphBackpack and any other mod.
 *
 * <p>Using it without depending on LyphSleepingBag at runtime: compile against the {@code api} jar,
 * check {@code isModLoaded(SleepingBags.MOD_ID)} first, and only call this class from a class that
 * is loaded after that check (docs/API.md).
 *
 * <p>Stability: a public signature here never changes without a major version (DECISIONS.md).
 */
public final class SleepingBags {
	/** Mod id, for the loader's "is this mod loaded" check. */
	public static final String MOD_ID = "lyph_sleepingbag";
	/** Raised when something is added to the API; callers can require a minimum. */
	public static final int API_VERSION = 1;

	private SleepingBags() {
	}

	/** Whether the stack is one of the sixteen sleeping bags. Safe on both sides. */
	public static boolean isSleepingBag(ItemStack stack) {
		return stack.getItem() instanceof SleepingBagItem;
	}

	/** Colour of a sleeping bag, or empty if the stack is not one. Safe on both sides. */
	public static Optional<DyeColor> color(ItemStack stack) {
		return stack.getItem() instanceof SleepingBagItem bag ? Optional.of(bag.color()) : Optional.empty();
	}

	/**
	 * Unrolls the bag at the player's feet, towards where they look, and puts them to sleep in it,
	 * with every rule of an unaided bag (SPEC.md §3 to §6). Server side only.
	 *
	 * <p>The stack is only read: it stays wherever the caller keeps it (hand, backpack slot) during
	 * the whole sleep, and nothing has to be given back on wake-up.
	 */
	public static SleepResult trySleep(ServerPlayer player, ItemStack sleepingBag) {
		Optional<DyeColor> color = color(sleepingBag);
		if (color.isEmpty()) {
			return SleepResult.NOT_A_SLEEPING_BAG;
		}
		if (player.isSleeping()) {
			return SleepResult.ALREADY_SLEEPING;
		}
		return SleepService.trySleep(player, color.get(), player.blockPosition(), player.getDirection())
				? SleepResult.ASLEEP
				: SleepResult.REFUSED;
	}

	/**
	 * Whether the player is asleep in a sleeping bag (not in a bed). Works on the client too, from
	 * the sleeping position the game already syncs: no extra networking.
	 */
	public static boolean isInSleepingBag(Player player) {
		return player.getSleepingPos()
				.map(pos -> player.level().getBlockState(pos).getBlock() instanceof SleepingBagBlock)
				.orElse(false);
	}

	/**
	 * Wakes the player up if they sleep in a sleeping bag; the bag rolls up at once. Does nothing
	 * otherwise (a player in a real bed is left alone). Server side only.
	 */
	public static void rollUp(ServerPlayer player) {
		if (isInSleepingBag(player)) {
			player.stopSleepInBed(true, true);
		}
	}
}
