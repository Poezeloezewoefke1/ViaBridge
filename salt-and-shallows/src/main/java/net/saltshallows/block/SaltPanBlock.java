package net.saltshallows.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import net.saltshallows.registry.ModItems;
import net.saltshallows.registry.ModSounds;

/**
 * Salt Pan: pour in a Water Bucket and let the sun do the work.
 * <p>Stages: 0 empty, 1 brine, 2 drying, 3 salt ready.
 * Evaporates only in daylight under open sky; much faster in hot biomes (Salt Flats, deserts).
 * Rain washes a finished pan back to brine. Comparator: 0 / 5 / 10 / 15.
 */
public class SaltPanBlock extends Block {
	public static final MapCodec<SaltPanBlock> CODEC = createCodec(SaltPanBlock::new);
	public static final IntProperty STAGE = IntProperty.of("stage", 0, 3);
	public static final int EMPTY = 0, BRINE = 1, DRYING = 2, SALT = 3;
	private static final VoxelShape SHAPE = VoxelShapes.union(
		Block.createCuboidShape(0, 0, 0, 16, 2, 16),
		Block.createCuboidShape(0, 2, 0, 16, 5, 1),
		Block.createCuboidShape(0, 2, 15, 16, 5, 16),
		Block.createCuboidShape(0, 2, 1, 1, 5, 15),
		Block.createCuboidShape(15, 2, 1, 16, 5, 15));

	public SaltPanBlock(AbstractBlock.Settings settings) {
		super(settings);
		this.setDefaultState(this.getDefaultState().with(STAGE, EMPTY));
	}

	@Override
	public MapCodec<SaltPanBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (stack.isOf(Items.WATER_BUCKET) && state.get(STAGE) == EMPTY) {
			if (!world.isClient()) {
				player.setStackInHand(hand, ItemUsage.exchangeStack(stack, player, new ItemStack(Items.BUCKET)));
				world.setBlockState(pos, state.with(STAGE, BRINE));
				world.playSound(null, pos, ModSounds.SALT_PAN_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
				world.emitGameEvent(player, GameEvent.FLUID_PLACE, pos);
			}
			return ActionResult.SUCCESS;
		}
		return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (state.get(STAGE) != SALT) {
			return ActionResult.PASS;
		}
		if (world instanceof ServerWorld serverWorld) {
			int count = 2 + world.random.nextInt(2);
			Block.dropStack(serverWorld, pos.up(), new ItemStack(ModItems.SALT, count));
			world.setBlockState(pos, state.with(STAGE, EMPTY));
			world.playSound(null, pos, ModSounds.SALT_PAN_HARVEST, SoundCategory.BLOCKS, 1.0F, 1.0F);
			world.emitGameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		}
		return ActionResult.SUCCESS;
	}

	@Override
	protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		int stage = state.get(STAGE);
		BlockPos above = pos.up();
		if (stage == SALT && world.hasRain(above)) {
			world.setBlockState(pos, state.with(STAGE, BRINE));
			return;
		}
		if ((stage == BRINE || stage == DRYING) && world.isDay() && world.isSkyVisible(above) && !world.isRaining()) {
			float temperature = world.getBiome(pos).value().getTemperature();
			float chance = temperature >= 1.5F ? 0.9F : temperature >= 0.8F ? 0.35F : 0.12F;
			if (random.nextFloat() < chance) {
				world.setBlockState(pos, state.with(STAGE, stage + 1));
				if (stage + 1 == SALT) {
					world.playSound(null, pos, ModSounds.SALT_PAN_DRY, SoundCategory.BLOCKS, 0.5F, 1.0F);
				}
			}
		}
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		int stage = state.get(STAGE);
		if ((stage == BRINE || stage == DRYING) && world.isDay() && random.nextInt(3) == 0) {
			world.addParticleClient(ParticleTypes.WHITE_ASH,
				pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.3, pos.getZ() + 0.2 + random.nextDouble() * 0.6,
				0.0, 0.03, 0.0);
		}
	}

	@Override
	protected boolean hasComparatorOutput(BlockState state) {
		return true;
	}

	@Override
	protected int getComparatorOutput(BlockState state, World world, BlockPos pos, Direction direction) {
		return state.get(STAGE) * 5;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}
}
