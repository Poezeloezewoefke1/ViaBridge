package net.saltshallows.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.block.WireOrientation;
import net.saltshallows.registry.ModSounds;
import org.jetbrains.annotations.Nullable;

/**
 * A glowing lamp carved from rose salt crystals.
 * <ul>
 *   <li>Lit by default; a redstone signal puts it OUT (the opposite of a Redstone Lamp).</li>
 *   <li>Any lit Salt Lamp keeps every Brined within {@link #WARD_RADIUS} blocks asleep.</li>
 * </ul>
 */
public class SaltLampBlock extends Block {
	public static final MapCodec<SaltLampBlock> CODEC = createCodec(SaltLampBlock::new);
	public static final BooleanProperty LIT = Properties.LIT;
	public static final int WARD_RADIUS = 8;

	public SaltLampBlock(AbstractBlock.Settings settings) {
		super(settings);
		this.setDefaultState(this.getDefaultState().with(LIT, true));
	}

	@Override
	public MapCodec<SaltLampBlock> getCodec() {
		return CODEC;
	}

	@Nullable
	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return this.getDefaultState().with(LIT, !ctx.getWorld().isReceivingRedstonePower(ctx.getBlockPos()));
	}

	@Override
	protected void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, @Nullable WireOrientation wireOrientation, boolean notify) {
		if (world.isClient()) {
			return;
		}
		boolean shouldBeLit = !world.isReceivingRedstonePower(pos);
		if (state.get(LIT) != shouldBeLit) {
			if (shouldBeLit) {
				// relight with a short delay, like a redstone lamp turning off
				world.scheduleBlockTick(pos, this, 4);
			} else {
				world.setBlockState(pos, state.with(LIT, false), Block.NOTIFY_LISTENERS);
				world.playSound(null, pos, ModSounds.SALT_LAMP_OFF, SoundCategory.BLOCKS, 0.6F, 1.0F);
			}
		}
	}

	@Override
	protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if (!state.get(LIT) && !world.isReceivingRedstonePower(pos)) {
			world.setBlockState(pos, state.with(LIT, true), Block.NOTIFY_LISTENERS);
			world.playSound(null, pos, ModSounds.SALT_LAMP_ON, SoundCategory.BLOCKS, 0.6F, 1.0F);
		}
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (state.get(LIT) && random.nextInt(4) == 0) {
			double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.8;
			double y = pos.getY() + 0.2 + random.nextDouble() * 0.7;
			double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.8;
			world.addParticleClient(ParticleTypes.WAX_OFF, x, y, z, 0.0, 0.02, 0.0);
		}
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	/** True if a lit Salt Lamp is within the ward radius of {@code center}. */
	public static boolean isWarded(World world, BlockPos center) {
		return BlockPos.findClosest(center, WARD_RADIUS, WARD_RADIUS / 2,
			p -> world.getBlockState(p).getBlock() instanceof SaltLampBlock && world.getBlockState(p).get(LIT)).isPresent();
	}
}
