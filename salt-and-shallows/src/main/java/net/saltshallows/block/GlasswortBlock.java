package net.saltshallows.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Block;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.saltshallows.registry.ModBlocks;

/** Glasswort: a pink, salt-loving succulent. Grows on Salt Crust, sand and dirt. */
public class GlasswortBlock extends PlantBlock {
	public static final MapCodec<GlasswortBlock> CODEC = createCodec(GlasswortBlock::new);
	private static final VoxelShape SHAPE = Block.createColumnShape(12.0, 0.0, 10.0);

	public GlasswortBlock(AbstractBlock.Settings settings) {
		super(settings);
	}

	@Override
	public MapCodec<GlasswortBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
		return floor.isOf(ModBlocks.SALT_CRUST) || floor.isIn(BlockTags.DRY_VEGETATION_MAY_PLACE_ON);
	}
}
