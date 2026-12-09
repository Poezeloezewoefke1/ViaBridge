package net.saltshallows.world;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.saltshallows.registry.ModBlocks;

/** A small, lumpy spire of Rose Salt with Salt Crystals on top, rising out of the crust. */
public class SaltSpireFeature extends Feature<DefaultFeatureConfig> {
	public SaltSpireFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random random = context.getRandom();
		BlockPos origin = context.getOrigin();
		BlockState ground = world.getBlockState(origin.down());
		if (!ground.isOf(ModBlocks.SALT_CRUST) && !ground.isOf(ModBlocks.ROSE_SALT)) {
			return false;
		}
		int height = 2 + random.nextInt(4);
		column(world, origin, height);
		for (Direction dir : Direction.Type.HORIZONTAL) {
			if (random.nextFloat() < 0.6F) {
				column(world, origin.offset(dir), 1 + random.nextInt(Math.max(1, height - 1)));
			}
		}
		return true;
	}

	private static void column(StructureWorldAccess world, BlockPos base, int height) {
		BlockPos.Mutable pos = base.mutableCopy();
		// sink the column into the ground so it never floats
		while (pos.getY() > world.getBottomY() && world.isAir(pos.down())) {
			pos.move(Direction.DOWN);
		}
		for (int i = 0; i < height; i++) {
			if (!world.isAir(pos) && !world.getBlockState(pos).isReplaceable()) {
				return;
			}
			world.setBlockState(pos, ModBlocks.ROSE_SALT.getDefaultState(), Block.NOTIFY_LISTENERS);
			pos.move(Direction.UP);
		}
		if (world.isAir(pos)) {
			world.setBlockState(pos, ModBlocks.SALT_CRYSTAL.getDefaultState(), Block.NOTIFY_LISTENERS);
		}
	}
}
