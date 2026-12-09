package io.github.lyphmods.sleepingbag.fabric;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import io.github.lyphmods.sleepingbag.block.SleepingBagBlocks;
import io.github.lyphmods.sleepingbag.item.SleepingBagItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ItemLike;

/** Fabric entry point: registers the common content directly, then hands over to the common code. */
public final class LyphSleepingBagFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		SleepingBagBlocks.registerBlocks((key, block) -> Registry.register(BuiltInRegistries.BLOCK, key, block));
		SleepingBagBlocks.registerBlockEntityTypes((key, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, type));
		SleepingBagItems.register((key, item) -> Registry.register(BuiltInRegistries.ITEM, key, item));
		ItemLike[] bags = SleepingBagItems.all().toArray(ItemLike[]::new);
		for (var tab : SleepingBagItems.CREATIVE_TABS) {
			CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.insertAfter(SleepingBagItems.creativeTabAnchor(), bags));
		}
		LyphSleepingBag.init();
	}
}
