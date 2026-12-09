package net.saltshallows.entity;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.AnimalMateGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.saltshallows.registry.ModEntities;
import net.saltshallows.registry.ModItems;
import net.saltshallows.registry.ModSounds;
import net.saltshallows.registry.ModTags;
import org.jetbrains.annotations.Nullable;

/**
 * Flamingo: a wading bird of the Salt Flats.
 * <ul>
 *   <li>Wades through shallow water and hunts Brine Shrimp swimming in the pools.</li>
 *   <li>Eating shrimp turns it pink. A pink flamingo sheds a Feather every 5-10 minutes.
 *       Without shrimp it fades back to pale and stops shedding.</li>
 *   <li>Tempted and bred with a Bucket of Brine Shrimp (you get the water bucket back).</li>
 *   <li>Stands on one leg when resting. Flutters when falling. Flees wolves and foxes.</li>
 * </ul>
 */
public class FlamingoEntity extends AnimalEntity {
	private static final TrackedData<Boolean> PINK = DataTracker.registerData(FlamingoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	/** Ticks a single meal of shrimp keeps a flamingo pink (two in-game days). */
	public static final int PINK_DURATION = 48000;

	public float flapProgress;
	public float lastFlapProgress;
	public float wingDeviation;
	public float lastWingDeviation;
	private float flapSpeed = 1.0F;
	/** Client-side: ticks spent standing still, used for the one-legged pose. */
	public int restingTicks;

	private int pinkTicks;
	private int shedTimer;
	private int huntCooldown;

	public FlamingoEntity(EntityType<? extends FlamingoEntity> type, World world) {
		super(type, world);
		this.setPathfindingPenalty(PathNodeType.WATER, 0.0F);
		this.shedTimer = this.random.nextInt(6000) + 6000;
	}

	public static DefaultAttributeContainer.Builder createFlamingoAttributes() {
		return AnimalEntity.createAnimalAttributes()
			.add(EntityAttributes.MAX_HEALTH, 10.0)
			.add(EntityAttributes.MOVEMENT_SPEED, 0.25);
	}

	public static boolean canSpawn(EntityType<FlamingoEntity> type, WorldAccess world, SpawnReason reason, BlockPos pos, Random random) {
		return world.getBlockState(pos.down()).isIn(ModTags.FLAMINGOS_SPAWNABLE_ON) && world.getBaseLightLevel(pos, 0) > 8;
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new EscapeDangerGoal(this, 1.6));
		this.goalSelector.add(2, new AnimalMateGoal(this, 1.0));
		this.goalSelector.add(3, new TemptGoal(this, 1.1, stack -> stack.isOf(ModItems.BRINE_SHRIMP_BUCKET), false));
		this.goalSelector.add(4, new FleeEntityGoal<>(this, WolfEntity.class, 10.0F, 1.3, 1.6));
		this.goalSelector.add(4, new FleeEntityGoal<>(this, FoxEntity.class, 8.0F, 1.3, 1.6));
		this.goalSelector.add(5, new HuntShrimpGoal(this));
		this.goalSelector.add(6, new FollowParentGoal(this, 1.1));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.9));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
		this.goalSelector.add(9, new LookAroundGoal(this));
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(PINK, false);
	}

	public boolean isPink() {
		return this.dataTracker.get(PINK);
	}

	/** Called whenever the flamingo eats shrimp, from a bucket or from a pool. */
	public void feedShrimp() {
		this.pinkTicks = PINK_DURATION;
		this.dataTracker.set(PINK, true);
		this.heal(2.0F);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack.isOf(ModItems.BRINE_SHRIMP_BUCKET);
	}

	@Override
	protected void eat(PlayerEntity player, Hand hand, ItemStack stack) {
		if (stack.isOf(ModItems.BRINE_SHRIMP_BUCKET)) {
			player.setStackInHand(hand, ItemUsage.exchangeStack(stack, player, new ItemStack(Items.WATER_BUCKET)));
			this.feedShrimp();
		} else {
			super.eat(player, hand, stack);
		}
	}

	@Nullable
	@Override
	public PassiveEntity createChild(ServerWorld world, PassiveEntity mate) {
		return ModEntities.FLAMINGO.create(world, SpawnReason.BREEDING);
	}

	@Nullable
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
		// wild adults have been eating shrimp all their lives
		if (spawnReason != SpawnReason.BREEDING) {
			this.pinkTicks = PINK_DURATION / 2 + this.random.nextInt(PINK_DURATION / 2);
			this.dataTracker.set(PINK, true);
		}
		return super.initialize(world, difficulty, spawnReason, entityData);
	}

	@Override
	public void tickMovement() {
		super.tickMovement();
		// wing flapping, like a chicken: slows falls
		this.lastFlapProgress = this.flapProgress;
		this.lastWingDeviation = this.wingDeviation;
		this.wingDeviation = MathHelper.clamp(this.wingDeviation + (this.isOnGround() || this.isTouchingWater() ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
		if (!this.isOnGround() && this.flapSpeed < 1.0F) {
			this.flapSpeed = 1.0F;
		}
		this.flapSpeed *= 0.9F;
		Vec3d v = this.getVelocity();
		if (!this.isOnGround() && !this.isTouchingWater() && v.y < 0.0) {
			this.setVelocity(v.multiply(1.0, 0.6, 1.0));
		}
		this.flapProgress += this.flapSpeed * 2.0F;

		if (this.getEntityWorld().isClient()) {
			boolean still = this.getVelocity().horizontalLengthSquared() < 1.0E-4 && this.isOnGround();
			this.restingTicks = still ? this.restingTicks + 1 : 0;
			return;
		}
		if (this.huntCooldown > 0) {
			this.huntCooldown--;
		}
		if (this.pinkTicks > 0 && --this.pinkTicks == 0) {
			this.dataTracker.set(PINK, false);
		}
		if (this.isAlive() && !this.isBaby() && this.isPink() && --this.shedTimer <= 0
			&& this.getEntityWorld() instanceof ServerWorld serverWorld) {
			this.playSound(ModSounds.FLAMINGO_SHED, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
			this.dropItem(serverWorld, Items.FEATHER);
			this.emitGameEvent(net.minecraft.world.event.GameEvent.ENTITY_PLACE);
			this.shedTimer = this.random.nextInt(6000) + 6000;
		}
	}

	@Override
	public boolean handleFallDamage(double fallDistance, float damagePerDistance, DamageSource damageSource) {
		return false;
	}

	@Override
	protected void writeCustomData(WriteView view) {
		super.writeCustomData(view);
		view.putInt("PinkTicks", this.pinkTicks);
		view.putInt("ShedTime", this.shedTimer);
	}

	@Override
	protected void readCustomData(ReadView view) {
		super.readCustomData(view);
		this.pinkTicks = view.getInt("PinkTicks", 0);
		this.shedTimer = view.getInt("ShedTime", 6000);
		this.dataTracker.set(PINK, this.pinkTicks > 0);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.FLAMINGO_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.FLAMINGO_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.FLAMINGO_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(ModSounds.FLAMINGO_STEP, 0.15F, 1.0F);
	}

	/** Wades to a nearby Brine Shrimp and eats it. */
	static class HuntShrimpGoal extends Goal {
		private final FlamingoEntity flamingo;
		@Nullable
		private BrineShrimpEntity target;
		private int ticks;

		HuntShrimpGoal(FlamingoEntity flamingo) {
			this.flamingo = flamingo;
			this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
		}

		@Override
		public boolean canStart() {
			if (this.flamingo.isBaby() || this.flamingo.huntCooldown > 0 || this.flamingo.getRandom().nextInt(40) != 0) {
				return false;
			}
			List<BrineShrimpEntity> shrimp = this.flamingo.getEntityWorld().getEntitiesByClass(BrineShrimpEntity.class,
				this.flamingo.getBoundingBox().expand(10.0, 4.0, 10.0), s -> s.isAlive() && s.isTouchingWater());
			if (shrimp.isEmpty()) {
				return false;
			}
			this.target = shrimp.get(this.flamingo.getRandom().nextInt(shrimp.size()));
			return true;
		}

		@Override
		public boolean shouldContinue() {
			return this.target != null && this.target.isAlive() && this.ticks < 200 && this.flamingo.squaredDistanceTo(this.target) < 256.0;
		}

		@Override
		public void start() {
			this.ticks = 0;
		}

		@Override
		public void stop() {
			this.target = null;
			this.flamingo.getNavigation().stop();
		}

		@Override
		public boolean shouldRunEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			if (this.target == null) {
				return;
			}
			this.ticks++;
			this.flamingo.getLookControl().lookAt(this.target, 30.0F, 30.0F);
			if (this.ticks % 10 == 1) {
				this.flamingo.getNavigation().startMovingTo(this.target, 1.0);
			}
			if (this.flamingo.squaredDistanceTo(this.target) < 2.6) {
				if (this.flamingo.getEntityWorld() instanceof ServerWorld world) {
					world.spawnParticles(ParticleTypes.SPLASH, this.target.getX(), this.target.getY() + 0.2, this.target.getZ(), 8, 0.2, 0.1, 0.2, 0.0);
				}
				this.flamingo.playSound(ModSounds.FLAMINGO_EAT, 1.0F, 1.0F);
				this.target.discard();
				this.flamingo.feedShrimp();
				this.flamingo.huntCooldown = 2400 + this.flamingo.getRandom().nextInt(1200);
				this.target = null;
			}
		}
	}
}
