package io.github.lyphmods.sleepingbag.item;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import io.github.lyphmods.sleepingbag.platform.Registrar;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

/**
 * The sixteen sleeping bag items, in dye order, and the creative tabs they appear in. Filled by
 * {@link #register} at startup; read-only afterwards.
 */
public final class SleepingBagItems {
	/** Vanilla tabs the bags join, next to the beds (SPEC.md §1). */
	public static final List<ResourceKey<CreativeModeTab>> CREATIVE_TABS = List.of(
			vanillaTab("colored_blocks"),
			vanillaTab("functional_blocks"));

	private static final Map<DyeColor, SleepingBagItem> BY_COLOR = new EnumMap<>(DyeColor.class);

	private SleepingBagItems() {
	}

	public static void register(Registrar<Item> registrar) {
		for (DyeColor color : DyeColor.values()) {
			ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
					LyphSleepingBag.id(color.getSerializedName() + "_sleeping_bag"));
			SleepingBagItem item = new SleepingBagItem(color, new Item.Properties().setId(key).stacksTo(1));
			registrar.register(key, item);
			BY_COLOR.put(color, item);
		}
	}

	/**
	 * The item the bags follow in the creative tabs: the last bed. Looked up by id, which is
	 * stabler across versions than the {@code Items} field name.
	 */
	public static Item creativeTabAnchor() {
		return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("pink_bed"));
	}

	public static SleepingBagItem byColor(DyeColor color) {
		return BY_COLOR.get(color);
	}

	/** All bags in dye order, as shown in the creative tabs. */
	public static List<SleepingBagItem> all() {
		return List.copyOf(BY_COLOR.values());
	}

	private static ResourceKey<CreativeModeTab> vanillaTab(String path) {
		return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(path));
	}
}
