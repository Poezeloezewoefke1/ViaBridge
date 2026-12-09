package net.saltshallows.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.saltshallows.ShallowsMod;
import net.saltshallows.world.SaltFlatsSurfaceFeature;
import net.saltshallows.world.SaltSpireFeature;

public final class ModFeatures {
	public static final RegistryKey<Biome> SALT_FLATS = RegistryKey.of(RegistryKeys.BIOME, ShallowsMod.id("salt_flats"));

	public static final Feature<DefaultFeatureConfig> SALT_FLATS_SURFACE = Registry.register(Registries.FEATURE,
		ShallowsMod.id("salt_flats_surface"), new SaltFlatsSurfaceFeature(DefaultFeatureConfig.CODEC));
	public static final Feature<DefaultFeatureConfig> SALT_SPIRE = Registry.register(Registries.FEATURE,
		ShallowsMod.id("salt_spire"), new SaltSpireFeature(DefaultFeatureConfig.CODEC));

	public static void init() {
	}

	private ModFeatures() {
	}
}
