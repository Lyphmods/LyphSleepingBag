package io.github.lyphmods.sleepingbag.api;

/**
 * Outcome of {@link SleepingBags#trySleep}. When the player is refused, they have already been
 * told why (message in the action bar), so callers usually only need {@link #isAsleep()}.
 *
 * <p>Stable API: constants may be added in a minor version, never removed or renamed.
 */
public enum SleepResult {
	/** The bag unrolled and the player is now asleep in it. */
	ASLEEP,
	/** The player was already sleeping (in a bed or a bag); nothing happened. */
	ALREADY_SLEEPING,
	/** The given stack is not a sleeping bag; nothing happened. */
	NOT_A_SLEEPING_BAG,
	/** A rule refused: daytime, monsters, no room, water, dimension… The player saw the reason. */
	REFUSED;

	public boolean isAsleep() {
		return this == ASLEEP;
	}
}
