package io.github.lyphmods.sleepingbag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point: each loader module calls {@link #init()} once at startup,
 * so registration and wiring live in common code and are written only once.
 */
public final class LyphSleepingBag {
	public static final String MOD_ID = "lyph_sleepingbag";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private LyphSleepingBag() {
	}

	public static void init() {
		LOG.info("LyphSleepingBag loaded");
	}
}
