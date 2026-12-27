package jingy.jineric.block;

import com.mojang.serialization.MapCodec;
import jingy.jineric.block.entity.KilnBlockEntity;
import jingy.jineric.registry.JinericBlockEntityType;
import jingy.jineric.stat.JinericStats;
import jingy.jineric.tag.JinericItemTags;
import jingy.jineric.world.level.block.state.properties.Deterioration;
import jingy.jineric.world.level.block.state.properties.JmBlockStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class KilnBlock extends AbstractFurnaceBlock {
	public static final MapCodec<KilnBlock> CODEC = simpleCodec(KilnBlock::new);
	public static final EnumProperty<Deterioration> DETERIORATION = JmBlockStateProperties.DETERIORATION;

	public KilnBlock(Properties settings) {
		super(settings);
	}
	
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new KilnBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
		return createFurnaceTicker(level, type, JinericBlockEntityType.KILN);
	}

	@Override
	protected void openContainer(Level world, BlockPos pos, Player player) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof KilnBlockEntity kilnBlockEntity) {
			player.openMenu(kilnBlockEntity);
			player.awardStat(JinericStats.INTERACT_WITH_KILN);
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(DETERIORATION);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		BlockState kilnState = level.getBlockState(pos);
		if (kilnState.is(JinericBlocks.KILN) && player.getItemInHand(InteractionHand.MAIN_HAND).is(JinericItemTags.REPAIRS_KILN)) {
			if (!kilnState.getValue(DETERIORATION).equals(Deterioration.NONE)) {
				this.updateState(state, pos, level, false);
				itemStack.consume(1, player);
				return InteractionResult.SUCCESS;
			} else {
				return InteractionResult.TRY_WITH_EMPTY_HAND;
			}
		} else {
			return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
		}
	}

	public void updateState(BlockState state, BlockPos pos, Level level, boolean damage) {
		BlockState newState = this.progressState(state, damage);
		if (newState != null) {
			level.setBlock(pos, newState, 2);
			if (damage) {
				level.levelEvent(1030, pos, 0);
			}
		} else { // If null, break kiln
			level.levelEvent(1029, pos, 0);
			level.removeBlock(pos, false);
		}
	}

	// If state is chipped, cracked, or shattered, evaluate state. if null, break. if none, do nothing

	public @Nullable BlockState progressState(final BlockState state, boolean damage) {
		if (damage) {
			return switch (state.getValue(DETERIORATION)) {
				case NONE -> state.setValue(DETERIORATION, Deterioration.CHIPPED);
				case CHIPPED -> state.setValue(DETERIORATION, Deterioration.CRACKED);
				case CRACKED -> state.setValue(DETERIORATION, Deterioration.SHATTERED);
				case SHATTERED -> null;
			};
		} else {
			return switch (state.getValue(DETERIORATION)) {
				case NONE -> state;
				case CHIPPED -> state.setValue(DETERIORATION, Deterioration.NONE);
				case CRACKED -> state.setValue(DETERIORATION, Deterioration.CHIPPED);
				case SHATTERED -> state.setValue(DETERIORATION, Deterioration.CRACKED);
			};
		}
	}

	@Override
	public MapCodec<KilnBlock> codec() {
		return CODEC;
	}
}
