package io.github.lyphmods.sleepingbag.core;

import java.util.Optional;

/**
 * Why a sleeping bag cannot be unrolled at a spot, before the vanilla bed rules are even asked
 * (SPEC.md §6). Checked in declaration order: the first one that applies is the one the player sees.
 */
public enum UnrollRefusal {
	/** In the air, swimming, gliding or riding. */
	NOT_ON_GROUND("not_on_ground"),
	/** Water, lava or a waterlogged block in one of the two cells. */
	IN_FLUID("in_fluid"),
	/** One of the two cells holds a block that cannot be replaced. */
	NO_ROOM("no_room"),
	/** One of the two cells does not stand on the sturdy top of a block. */
	NO_FLOOR("no_floor");

	private final String key;

	UnrollRefusal(String key) {
		this.key = key;
	}

	/** Translation key suffix of the message shown to the player. */
	public String key() {
		return key;
	}

	/** The facts about the player and the two cells (foot, head) that decide whether the bag can unroll. */
	public record Facts(boolean playerOnGround, boolean fluidInCells, boolean cellsReplaceable, boolean cellsOnFloor) {
	}

	/** The first refusal that applies, or empty if the bag can unroll. */
	public static Optional<UnrollRefusal> first(Facts facts) {
		if (!facts.playerOnGround()) {
			return Optional.of(NOT_ON_GROUND);
		}
		if (facts.fluidInCells()) {
			return Optional.of(IN_FLUID);
		}
		if (!facts.cellsReplaceable()) {
			return Optional.of(NO_ROOM);
		}
		if (!facts.cellsOnFloor()) {
			return Optional.of(NO_FLOOR);
		}
		return Optional.empty();
	}
}
