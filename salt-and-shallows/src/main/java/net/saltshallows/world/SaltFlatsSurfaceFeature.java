package net.saltshallows.world;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.saltshallows.registry.ModBlocks;
import net.saltshallows.registry.ModFeatures;
import net.saltshallows.registry.ModTags;

/**
 * Paints the Salt Flats surface once per chunk:
 * <ul>
 *   <li>a white Salt Crust top layer, with a layer of Rose Salt underneath;</li>
 *   <li>a net of pink polygon "cracks" (Rose Salt) like real salt flats;</li>
 *   <li>wide, one-block-deep sheets of water ("the shallows") that mirror the sky.</li>
 * </ul>
 */
public class SaltFlatsSurfaceFeature extends Feature<DefaultFeatureConfig> {
	private static final int CELL = 7;
	private static final int FLOOD_SCALE = 28;

	public SaltFlatsSurfaceFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		ChunkPos chunk = new ChunkPos(context.getOrigin());
		BlockState crust = ModBlocks.SALT_CRUST.getDefaultState();
		BlockState roseSalt = ModBlocks.ROSE_SALT.getDefaultState();
		BlockPos.Mutable pos = new BlockPos.Mutable();
		boolean placed = false;

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = chunk.getStartX() + dx;
				int z = chunk.getStartZ() + dz;
				int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
				pos.set(x, top, z);
				if (!world.getBiome(pos).matchesKey(ModFeatures.SALT_FLATS) || !world.getBlockState(pos).isIn(ModTags.SALT_FLATS_REPLACEABLE)) {
					continue;
				}
				boolean ridge = isRidge(x, z);
				boolean flooded = !ridge && floodValue(x, z) > 0.6 && isBasin(world, x, top, z);
				world.setBlockState(pos, flooded ? Blocks.WATER.getDefaultState() : ridge ? roseSalt : crust, Block.NOTIFY_LISTENERS);

				int depth = 3 + (int) (hash(x, z, 91) * 3.0);
				for (int i = 1; i <= depth; i++) {
					pos.setY(top - i);
					if (!world.getBlockState(pos).isIn(ModTags.SALT_FLATS_REPLACEABLE)) {
						break;
					}
					world.setBlockState(pos, i == 1 && flooded ? crust : roseSalt, Block.NOTIFY_LISTENERS);
				}
				placed = true;
			}
		}
		return placed;
	}

	/** Water may only sit where no neighbour is lower, so it can never spill. */
	private static boolean isBasin(StructureWorldAccess world, int x, int y, int z) {
		return world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x + 1, z) - 1 >= y
			&& world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x - 1, z) - 1 >= y
			&& world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z + 1) - 1 >= y
			&& world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z - 1) - 1 >= y;
	}

	/** Cellular (Voronoi) edges: true on the thin border between two cells. */
	private static boolean isRidge(int x, int z) {
		int cx = Math.floorDiv(x, CELL);
		int cz = Math.floorDiv(z, CELL);
		double d1 = Double.MAX_VALUE;
		double d2 = Double.MAX_VALUE;
		for (int ox = -1; ox <= 1; ox++) {
			for (int oz = -1; oz <= 1; oz++) {
				int gx = cx + ox;
				int gz = cz + oz;
				double px = (gx + hash(gx, gz, 17)) * CELL;
				double pz = (gz + hash(gx, gz, 31)) * CELL;
				double d = Math.sqrt((px - x) * (px - x) + (pz - z) * (pz - z));
				if (d < d1) {
					d2 = d1;
					d1 = d;
				} else if (d < d2) {
					d2 = d;
				}
			}
		}
		return d2 - d1 < 0.85;
	}

	/** Smooth value noise in [0, 1]. */
	private static double floodValue(int x, int z) {
		int gx = Math.floorDiv(x, FLOOD_SCALE);
		int gz = Math.floorDiv(z, FLOOD_SCALE);
		double fx = smooth((x - gx * (double) FLOOD_SCALE) / FLOOD_SCALE);
		double fz = smooth((z - gz * (double) FLOOD_SCALE) / FLOOD_SCALE);
		double a = MathHelper.lerp(fx, hash(gx, gz, 5), hash(gx + 1, gz, 5));
		double b = MathHelper.lerp(fx, hash(gx, gz + 1, 5), hash(gx + 1, gz + 1, 5));
		return MathHelper.lerp(fz, a, b);
	}

	private static double smooth(double t) {
		return t * t * (3.0 - 2.0 * t);
	}

	private static double hash(int x, int z, int salt) {
		long h = x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL ^ salt * 0x165667B19E3779F9L;
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		return (h >>> 11) * 0x1.0p-53;
	}
}
