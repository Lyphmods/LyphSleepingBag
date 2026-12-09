package io.github.lyphmods.sleepingbag.neoforge;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** NeoForge entry point: hands over to the common code. */
@Mod(LyphSleepingBag.MOD_ID)
public final class LyphSleepingBagNeoForge {
	public LyphSleepingBagNeoForge(IEventBus modBus) {
		LyphSleepingBag.init();
	}
}
