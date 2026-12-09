package net.saltshallows.entity;

import java.util.EnumSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.saltshallows.block.SaltLampBlock;
import net.saltshallows.registry.ModBlocks;
import net.saltshallows.registry.ModSounds;
import org.jetbrains.annotations.Nullable;

/**
 * The Brined: an old salt miner, preserved in a crust of salt.
 * <ul>
 *   <li>Found <b>dormant</b> in Salt Mines: a crusted statue that does nothing while any lit
 *       Salt Lamp is within 8 blocks.</li>
 *   <li>With no lit lamp nearby, a dormant Brined cracks awake when a player comes close.
 *       Hitting it also wakes it (the crust halves the first hit).</li>
 *   <li>Awake, it fights like a zombie and its salty touch causes Slowness.</li>
 *   <li>Water and rain dissolve it, so it avoids water: a bucket is a real weapon.</li>
 *   <li>A few roam the Salt Flats at night, already awake.</li>
 * </ul>
 */
public class BrinedEntity extends ZombieEntity {
	private static final TrackedData<Boolean> DORMANT = DataTracker.registerData(BrinedEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> WAKING = DataTracker.registerData(BrinedEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int WAKE_TIME = 30;

	public BrinedEntity(EntityType<? extends BrinedEntity> type, World world) {
		super(type, world);
		this.setPathfindingPenalty(PathNodeType.WATER, -1.0F);
	}

	public static DefaultAttributeContainer.Builder createBrinedAttributes() {
		return ZombieEntity.createZombieAttributes()
			.add(EntityAttributes.ARMOR, 4.0)
			.add(EntityAttributes.MOVEMENT_SPEED, 0.22F);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		this.goalSelector.add(0, new DormantGoal(this, EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK, Goal.Control.JUMP)));
		this.targetSelector.add(0, new DormantGoal(this, EnumSet.of(Goal.Control.TARGET)));
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(DORMANT, false);
		builder.add(WAKING, 0);
	}

	public boolean isDormant() {
		return this.dataTracker.get(DORMANT);
	}

	public boolean isWaking() {
		return this.dataTracker.get(WAKING) > 0;
	}

	public void setDormant(boolean dormant) {
		this.dataTracker.set(DORMANT, dormant);
		if (dormant) {
			this.setTarget(null);
			this.getNavigation().stop();
		}
	}

	/** Starts the 1.5 second "cracking" animation, after which the Brined is awake. */
	public void startWaking() {
		if (this.isDormant() && !this.isWaking()) {
			this.dataTracker.set(WAKING, WAKE_TIME);
			this.playSound(ModSounds.BRINED_WAKE, 1.0F, 1.0F);
		}
	}

	@Override
	protected void mobTick(ServerWorld world) {
		super.mobTick(world);
		if (!this.isDormant()) {
			return;
		}
		int waking = this.dataTracker.get(WAKING);
		if (waking > 0) {
			this.dataTracker.set(WAKING, waking - 1);
			if (waking % 6 == 0) {
				world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, ModBlocks.SALT_CRUST.getDefaultState()),
					this.getX(), this.getBodyY(0.6), this.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
			}
			if (waking == 1) {
				this.setDormant(false);
				this.playSound(ModSounds.BRINED_AMBIENT, 1.2F, 0.8F);
			}
			return;
		}
		if (this.age % 10 == 0) {
			PlayerEntity player = world.getClosestPlayer(this, 10.0);
			if (player != null && !player.isCreative() && !player.isSpectator() && !SaltLampBlock.isWarded(world, this.getBlockPos())) {
				this.startWaking();
			}
		}
	}

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (this.isDormant()) {
			amount *= 0.5F;
			this.startWaking();
		}
		return super.damage(world, source, amount);
	}

	@Override
	public boolean tryAttack(ServerWorld world, Entity target) {
		boolean hit = super.tryAttack(world, target);
		if (hit && target instanceof LivingEntity living) {
			float difficulty = world.getLocalDifficulty(this.getBlockPos()).getLocalDifficulty();
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60 * (int) Math.max(1.0F, difficulty)), this);
		}
		return hit;
	}

	@Override
	public boolean hurtByWater() {
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getEntityWorld().isClient() && this.isTouchingWaterOrRain() && this.random.nextInt(4) == 0) {
			this.getEntityWorld().addParticleClient(ParticleTypes.WHITE_ASH,
				this.getParticleX(0.6), this.getRandomBodyY(), this.getParticleZ(0.6), 0.0, 0.05, 0.0);
		}
		if (!this.getEntityWorld().isClient() && this.isTouchingWaterOrRain() && this.age % 20 == 0) {
			this.playSound(ModSounds.BRINED_DISSOLVE, 0.6F, 1.2F);
		}
	}

	@Override
	protected boolean burnsInDaylight() {
		return false;
	}

	@Override
	protected boolean canConvertInWater() {
		return false;
	}

	@Nullable
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
		EntityData data = super.initialize(world, difficulty, spawnReason, entityData);
		this.setCanPickUpLoot(false);
		return data;
	}

	@Override
	protected void writeCustomData(WriteView view) {
		super.writeCustomData(view);
		view.putBoolean("Dormant", this.isDormant());
	}

	@Override
	protected void readCustomData(ReadView view) {
		super.readCustomData(view);
		this.setDormant(view.getBoolean("Dormant", false));
	}

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return this.isDormant() ? null : ModSounds.BRINED_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.BRINED_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.BRINED_DEATH;
	}

	@Override
	protected SoundEvent getStepSound() {
		return ModSounds.BRINED_STEP;
	}

	/** Holds every movement/target control while the Brined sleeps, like a sitting wolf. */
	static class DormantGoal extends Goal {
		private final BrinedEntity brined;

		DormantGoal(BrinedEntity brined, EnumSet<Goal.Control> controls) {
			this.brined = brined;
			this.setControls(controls);
		}

		@Override
		public boolean canStart() {
			return this.brined.isDormant();
		}

		@Override
		public void start() {
			this.brined.getNavigation().stop();
			this.brined.setTarget(null);
		}

		@Override
		public void tick() {
			this.brined.getNavigation().stop();
		}
	}
}
