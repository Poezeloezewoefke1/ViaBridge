package net.saltshallows.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.SchoolingFishEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.saltshallows.registry.ModItems;
import net.saltshallows.registry.ModSounds;

/**
 * Brine Shrimp: tiny pink crustaceans that swarm in brine pools.
 * Food for Flamingos (and, through vanilla tags, for Axolotls and Frogs). Can be caught in a bucket.
 */
public class BrineShrimpEntity extends SchoolingFishEntity {
	public BrineShrimpEntity(EntityType<? extends BrineShrimpEntity> type, World world) {
		super(type, world);
	}

	public static boolean canShrimpSpawn(EntityType<BrineShrimpEntity> type, WorldAccess world, SpawnReason reason, BlockPos pos, Random random) {
		return world.getFluidState(pos).isIn(FluidTags.WATER) && world.getFluidState(pos.down()).isIn(FluidTags.WATER);
	}

	@Override
	public int getMaxGroupSize() {
		return 8;
	}

	@Override
	public ItemStack getBucketItem() {
		return new ItemStack(ModItems.BRINE_SHRIMP_BUCKET);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.BRINE_SHRIMP_AMBIENT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.BRINE_SHRIMP_DEATH;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.BRINE_SHRIMP_HURT;
	}

	@Override
	protected SoundEvent getFlopSound() {
		return ModSounds.BRINE_SHRIMP_FLOP;
	}

	@Override
	public SoundEvent getBucketFillSound() {
		return ModSounds.BUCKET_FILL_BRINE_SHRIMP;
	}
}
