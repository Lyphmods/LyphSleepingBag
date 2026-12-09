package io.github.lyphmods.sleepingbag.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.lyphmods.sleepingbag.core.UnrollRefusal.Facts;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UnrollRefusalTest {
	@Test
	void unrollsWhenEverythingIsFine() {
		assertEquals(Optional.empty(), UnrollRefusal.first(new Facts(true, false, true, true)));
	}

	@Test
	void eachProblemIsReported() {
		assertEquals(Optional.of(UnrollRefusal.NOT_ON_GROUND), UnrollRefusal.first(new Facts(false, false, true, true)));
		assertEquals(Optional.of(UnrollRefusal.IN_FLUID), UnrollRefusal.first(new Facts(true, true, true, true)));
		assertEquals(Optional.of(UnrollRefusal.NO_ROOM), UnrollRefusal.first(new Facts(true, false, false, true)));
		assertEquals(Optional.of(UnrollRefusal.NO_FLOOR), UnrollRefusal.first(new Facts(true, false, true, false)));
	}

	@Test
	void fluidWinsOverRoom() {
		// Water is replaceable-looking but must give the water message, not "no room" (SPEC.md §6).
		assertEquals(Optional.of(UnrollRefusal.IN_FLUID), UnrollRefusal.first(new Facts(true, true, false, false)));
	}

	@Test
	void groundWinsOverEverything() {
		assertEquals(Optional.of(UnrollRefusal.NOT_ON_GROUND), UnrollRefusal.first(new Facts(false, true, false, false)));
	}
}
