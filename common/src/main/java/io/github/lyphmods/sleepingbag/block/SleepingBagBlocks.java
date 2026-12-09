package io.github.lyphmods.sleepingbag.block;

import io.github.lyphmods.sleepingbag.LyphSleepingBag;
import io.github.lyphmods.sleepingbag.platform.Registrar;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

/**
 * The unrolled sleeping bag block (one block for all colours, colour in its state: it has no item)
 * and its block entity type. Blocks register before block entity types on both loaders.
 */
public final class SleepingBagBlocks {
	private static SleepingBagBlock block;
	private static BlockEntityType<SleepingBagBlockEntity> blockEntityType;

	private SleepingBagBlocks() {
	}

	public static void registerBlocks(Registrar<Block> registrar) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, LyphSleepingBag.id("sleeping_bag"));
		block = new SleepingBagBlock(BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(state -> state.getValue(SleepingBagBlock.COLOR).getMapColor())
				.sound(SoundType.WOOL)
				.strength(0.2F)
				.noOcclusion()
				.noLootTable()
				.pushReaction(PushReaction.POPPED));
		registrar.register(key, block);
	}

	public static void registerBlockEntityTypes(Registrar<BlockEntityType<?>> registrar) {
		blockEntityType = new BlockEntityType<>(SleepingBagBlockEntity::new, Set.of(block));
		registrar.register(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, LyphSleepingBag.id("sleeping_bag")), blockEntityType);
	}

	public static SleepingBagBlock block() {
		return block;
	}

	public static BlockEntityType<SleepingBagBlockEntity> blockEntityType() {
		return blockEntityType;
	}
}
