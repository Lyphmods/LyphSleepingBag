package io.github.lyphmods.sleepingbag.neoforge;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import io.github.lyphmods.sleepingbag.block.SleepingBagBlocks;
import io.github.lyphmods.sleepingbag.item.SleepingBagItem;
import io.github.lyphmods.sleepingbag.item.SleepingBagItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge entry point: registers the common content in NeoForge's events, then hands over to the common code. */
@Mod(LyphSleepingBag.MOD_ID)
public final class LyphSleepingBagNeoForge {
	public LyphSleepingBagNeoForge(IEventBus modBus) {
		modBus.addListener(LyphSleepingBagNeoForge::register);
		modBus.addListener(LyphSleepingBagNeoForge::addToCreativeTabs);
		LyphSleepingBag.init();
	}

	private static void register(RegisterEvent event) {
		event.register(Registries.BLOCK, helper -> SleepingBagBlocks.registerBlocks(helper::register));
		event.register(Registries.BLOCK_ENTITY_TYPE, helper -> SleepingBagBlocks.registerBlockEntityTypes(helper::register));
		event.register(Registries.ITEM, helper -> SleepingBagItems.register(helper::register));
	}

	private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (!SleepingBagItems.CREATIVE_TABS.contains(event.getTabKey())) {
			return;
		}
		ItemStack previous = new ItemStack(SleepingBagItems.creativeTabAnchor());
		for (SleepingBagItem bag : SleepingBagItems.all()) {
			ItemStack stack = new ItemStack(bag);
			event.insertAfter(previous, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			previous = stack;
		}
	}
}
