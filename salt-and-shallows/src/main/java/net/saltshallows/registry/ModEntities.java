package net.saltshallows.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.Heightmap;
import net.saltshallows.ShallowsMod;
import net.saltshallows.entity.BrineShrimpEntity;
import net.saltshallows.entity.BrinedEntity;
import net.saltshallows.entity.FlamingoEntity;

public final class ModEntities {
	public static final EntityType<FlamingoEntity> FLAMINGO = register("flamingo",
		EntityType.Builder.create(FlamingoEntity::new, SpawnGroup.CREATURE).dimensions(0.6F, 1.5F).eyeHeight(1.35F).maxTrackingRange(10));
	public static final EntityType<BrineShrimpEntity> BRINE_SHRIMP = register("brine_shrimp",
		EntityType.Builder.create(BrineShrimpEntity::new, SpawnGroup.WATER_AMBIENT).dimensions(0.35F, 0.2F).eyeHeight(0.1F).maxTrackingRange(4));
	public static final EntityType<BrinedEntity> BRINED = register("brined",
		EntityType.Builder.create(BrinedEntity::new, SpawnGroup.MONSTER).dimensions(0.6F, 1.95F).eyeHeight(1.74F)
			.passengerAttachments(2.075F).vehicleAttachment(-0.7F).maxTrackingRange(8));

	private static <T extends net.minecraft.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, ShallowsMod.id(name));
		return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(FLAMINGO, FlamingoEntity.createFlamingoAttributes());
		FabricDefaultAttributeRegistry.register(BRINE_SHRIMP, BrineShrimpEntity.createFishAttributes());
		FabricDefaultAttributeRegistry.register(BRINED, BrinedEntity.createBrinedAttributes());

		SpawnRestriction.register(FLAMINGO, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, FlamingoEntity::canSpawn);
		SpawnRestriction.register(BRINE_SHRIMP, SpawnLocationTypes.IN_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BrineShrimpEntity::canShrimpSpawn);
		SpawnRestriction.register(BRINED, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDarkUnderSky);
	}

	private ModEntities() {
	}
}
