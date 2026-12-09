package net.saltshallows.mixin;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.biome.source.util.VanillaBiomeParameters;
import net.saltshallows.registry.ModFeatures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Places the Salt Flats in the overworld, in hot and dry climates: the "positive weirdness"
 * half of every desert, plus the flat, positive-weirdness part of savannas.
 * Measured on six seeds: about 2% of the map, nearest one 300-2300 blocks from spawn.
 */
@Mixin(VanillaBiomeParameters.class)
public abstract class VanillaBiomeParametersMixin {
	private static final long FLAT_EROSION = MultiNoiseUtil.toLong(0.05F);

	@ModifyVariable(method = "writeOverworldBiomeParameters", at = @At("HEAD"), argsOnly = true)
	private Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> shallows$addSaltFlats(
		Consumer<Pair<MultiNoiseUtil.NoiseHypercube, RegistryKey<Biome>>> parameters) {
		return pair -> {
			MultiNoiseUtil.NoiseHypercube cube = pair.getFirst();
			boolean flat = cube.erosion().min() >= FLAT_EROSION;
			boolean positiveWeirdness = cube.weirdness().min() >= 0L;
			boolean surface = cube.depth().min() == 0L && cube.depth().max() == 0L;
			RegistryKey<Biome> biome = pair.getSecond();
			boolean hotAndDry = biome == BiomeKeys.DESERT || (biome == BiomeKeys.SAVANNA && flat);
			if (hotAndDry && positiveWeirdness && surface) {
				parameters.accept(Pair.of(cube, ModFeatures.SALT_FLATS));
			} else {
				parameters.accept(pair);
			}
		};
	}
}
