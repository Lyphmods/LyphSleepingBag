package io.github.lyphmods.sleepingbag.item;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

/**
 * A rolled-up sleeping bag of one colour. One instance per {@link DyeColor}, like vanilla beds,
 * so the colour is part of the item id and needs no data component.
 */
public class SleepingBagItem extends Item {
	private final DyeColor color;

	public SleepingBagItem(DyeColor color, Item.Properties properties) {
		super(properties);
		this.color = color;
	}

	public DyeColor color() {
		return color;
	}
}
