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
 * Places the Salt Flats in the overworld: the flattest, "positive weirdness" slices of
 * every desert climate become Salt Flats. Deserts still keep the rest of their area.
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
			if (pair.getSecond() == BiomeKeys.DESERT && flat && positiveWeirdness && surface) {
				parameters.accept(Pair.of(cube, ModFeatures.SALT_FLATS));
			} else {
				parameters.accept(pair);
			}
		};
	}
}
