package io.github.lyphmods.sleepingbag.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The unrolled sleeping bag: a temporary two-cell bed that only exists while its owner sleeps in it
 * (SPEC.md §1, §7). It reuses vanilla's straw bed rule, so it never sets the respawn point and never
 * explodes (DECISIONS.md). It holds no item and drops nothing, whatever removes it.
 */
public class SleepingBagBlock extends AbstractBedBlock implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
	public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
	public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
	private static final VoxelShape SHAPE = box(0, 0, 0, 16, 2, 16);

	public SleepingBagBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(PART, BedPart.FOOT)
				.setValue(OCCUPIED, false)
				.setValue(COLOR, DyeColor.WHITE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PART, OCCUPIED, COLOR);
	}

	/** The state of one half of a bag lying towards {@code facing} (from foot to head). */
	public BlockState stateFor(DyeColor color, Direction facing, BedPart part) {
		return defaultBlockState().setValue(COLOR, color).setValue(FACING, facing).setValue(PART, part);
	}

	/** Position of the other half of the bag. */
	public static BlockPos otherHalf(BlockPos pos, BlockState state) {
		Direction towardsOther = state.getValue(PART) == BedPart.FOOT ? state.getValue(FACING) : state.getValue(FACING).getOpposite();
		return pos.relative(towardsOther);
	}

	/** Removes both halves, without drops (SPEC.md §7: the item never left its owner). */
	public static void rollUp(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof SleepingBagBlock)) {
			return;
		}
		BlockPos other = otherHalf(pos, state);
		level.removeBlock(pos, false);
		if (level.getBlockState(other).getBlock() instanceof SleepingBagBlock) {
			level.removeBlock(other, false);
		}
	}

	@Override
	protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
		return EnvironmentAttributes.STRAW_BED_RULE;
	}

	/** Where the rule forbids sleeping (Nether, End): no explosion, nothing happens (SPEC.md §5). */
	@Override
	protected InteractionResult destroyOnUse(BlockState state, Level level, BlockPos pos, Player player) {
		return InteractionResult.CONSUME;
	}

	/** The owner got up: roll the bag up at once (SPEC.md §7). */
	@Override
	protected void destroyOnLeave(Level level, BlockPos pos) {
		rollUp(level, pos);
	}

	/** Nobody else can lie in someone's bag (SPEC.md §8). */
	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			player.sendOverlayMessage(Component.translatable("block.minecraft.bed.occupied"));
		}
		return InteractionResult.CONSUME;
	}

	/** Other players cannot break it in survival or adventure; creative can (SPEC.md §9). */
	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return player.isCreative() ? super.getDestroyProgress(state, player, level, pos) : 0.0F;
	}

	/** Losing one half (explosion, piston, creative) removes the other one too. */
	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		if (neighborPos.equals(otherHalf(pos, state))
				&& !(neighborState.getBlock() instanceof SleepingBagBlock && neighborState.getValue(PART) != state.getValue(PART))) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return ItemStack.EMPTY;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(PART) == BedPart.HEAD ? new SleepingBagBlockEntity(pos, state) : null;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide() || type != SleepingBagBlocks.blockEntityType()) {
			return null;
		}
		return (BlockEntityTicker<T>) (BlockEntityTicker<SleepingBagBlockEntity>) SleepingBagBlockEntity::serverTick;
	}
}
