package io.github.lyphmods.sleepingbag;

import io.github.lyphmods.sleepingbag.api.SleepingBags;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point: each loader module calls {@link #init()} once at startup,
 * so registration and wiring live in common code and are written only once.
 */
public final class LyphSleepingBag {
	public static final String MOD_ID = SleepingBags.MOD_ID;
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private LyphSleepingBag() {
	}

	/** An identifier in this mod's namespace. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static void init() {
		LOG.info("LyphSleepingBag loaded");
	}
}
