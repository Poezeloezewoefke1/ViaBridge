package net.saltshallows.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.saltshallows.ShallowsMod;

/** Every sound is a new sound event; sounds.json points them at vanilla audio files. */
public final class ModSounds {
	public static final SoundEvent ROSE_SALT_BREAK = register("block.rose_salt.break");
	public static final SoundEvent ROSE_SALT_STEP = register("block.rose_salt.step");
	public static final SoundEvent ROSE_SALT_PLACE = register("block.rose_salt.place");
	public static final SoundEvent ROSE_SALT_HIT = register("block.rose_salt.hit");
	public static final SoundEvent ROSE_SALT_FALL = register("block.rose_salt.fall");

	public static final SoundEvent SALT_CRUST_BREAK = register("block.salt_crust.break");
	public static final SoundEvent SALT_CRUST_STEP = register("block.salt_crust.step");
	public static final SoundEvent SALT_CRUST_PLACE = register("block.salt_crust.place");
	public static final SoundEvent SALT_CRUST_HIT = register("block.salt_crust.hit");
	public static final SoundEvent SALT_CRUST_FALL = register("block.salt_crust.fall");

	public static final SoundEvent SALT_PAN_FILL = register("block.salt_pan.fill");
	public static final SoundEvent SALT_PAN_HARVEST = register("block.salt_pan.harvest");
	public static final SoundEvent SALT_PAN_DRY = register("block.salt_pan.dry");
	public static final SoundEvent SALT_LAMP_ON = register("block.salt_lamp.on");
	public static final SoundEvent SALT_LAMP_OFF = register("block.salt_lamp.off");

	public static final SoundEvent FLAMINGO_AMBIENT = register("entity.flamingo.ambient");
	public static final SoundEvent FLAMINGO_HURT = register("entity.flamingo.hurt");
	public static final SoundEvent FLAMINGO_DEATH = register("entity.flamingo.death");
	public static final SoundEvent FLAMINGO_STEP = register("entity.flamingo.step");
	public static final SoundEvent FLAMINGO_EAT = register("entity.flamingo.eat");
	public static final SoundEvent FLAMINGO_SHED = register("entity.flamingo.shed");

	public static final SoundEvent BRINE_SHRIMP_AMBIENT = register("entity.brine_shrimp.ambient");
	public static final SoundEvent BRINE_SHRIMP_HURT = register("entity.brine_shrimp.hurt");
	public static final SoundEvent BRINE_SHRIMP_DEATH = register("entity.brine_shrimp.death");
	public static final SoundEvent BRINE_SHRIMP_FLOP = register("entity.brine_shrimp.flop");
	public static final SoundEvent BUCKET_EMPTY_BRINE_SHRIMP = register("item.bucket.empty_brine_shrimp");
	public static final SoundEvent BUCKET_FILL_BRINE_SHRIMP = register("item.bucket.fill_brine_shrimp");

	public static final SoundEvent BRINED_AMBIENT = register("entity.brined.ambient");
	public static final SoundEvent BRINED_HURT = register("entity.brined.hurt");
	public static final SoundEvent BRINED_DEATH = register("entity.brined.death");
	public static final SoundEvent BRINED_STEP = register("entity.brined.step");
	public static final SoundEvent BRINED_WAKE = register("entity.brined.wake");
	public static final SoundEvent BRINED_DISSOLVE = register("entity.brined.dissolve");

	public static final SoundEvent SALT_FLATS_ADDITIONS = register("ambient.salt_flats.additions");

	public static final BlockSoundGroup ROSE_SALT = new BlockSoundGroup(1.0F, 1.0F,
		ROSE_SALT_BREAK, ROSE_SALT_STEP, ROSE_SALT_PLACE, ROSE_SALT_HIT, ROSE_SALT_FALL);
	public static final BlockSoundGroup SALT_CRUST = new BlockSoundGroup(1.0F, 1.0F,
		SALT_CRUST_BREAK, SALT_CRUST_STEP, SALT_CRUST_PLACE, SALT_CRUST_HIT, SALT_CRUST_FALL);

	private static SoundEvent register(String name) {
		var id = ShallowsMod.id(name);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void init() {
	}

	private ModSounds() {
	}
}
