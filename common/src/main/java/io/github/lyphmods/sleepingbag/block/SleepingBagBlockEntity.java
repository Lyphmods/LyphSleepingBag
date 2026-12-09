package io.github.lyphmods.sleepingbag.block;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Remembers who sleeps in a bag (on its head half), and rolls the bag up as soon as that player
 * is not asleep in it any more: crash, chunk unloaded during sleep, teleport, any missed wake-up
 * (SPEC.md §7). This is the safety net behind {@link SleepingBagBlock#destroyOnLeave}.
 */
public class SleepingBagBlockEntity extends BlockEntity {
	private @Nullable UUID owner;

	public SleepingBagBlockEntity(BlockPos pos, BlockState state) {
		super(SleepingBagBlocks.blockEntityType(), pos, state);
	}

	public void setOwner(UUID owner) {
		this.owner = owner;
		setChanged();
	}

	public @Nullable UUID owner() {
		return owner;
	}

	static void serverTick(Level level, BlockPos pos, BlockState state, SleepingBagBlockEntity bag) {
		if (!bag.ownerSleepsHere(level, pos)) {
			SleepingBagBlock.rollUp(level, pos);
		}
	}

	private boolean ownerSleepsHere(Level level, BlockPos pos) {
		if (owner == null || level.getServer() == null) {
			return false;
		}
		ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
		return player != null
				&& player.level() == level
				&& player.isSleeping()
				&& player.getSleepingPos().map(pos::equals).orElse(false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (owner != null) {
			output.store("owner", UUIDUtil.CODEC, owner);
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
	}
}
