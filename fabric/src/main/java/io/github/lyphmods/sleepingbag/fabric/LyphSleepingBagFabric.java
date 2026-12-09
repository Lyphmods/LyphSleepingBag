package io.github.lyphmods.sleepingbag.fabric;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import net.fabricmc.api.ModInitializer;

/** Fabric entry point: hands over to the common code. */
public final class LyphSleepingBagFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		LyphSleepingBag.init();
	}
}
