package net.errorcraft.itematic.access.world.level;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface LevelAccess {
    default void itematic$playSound(@Nullable Entity except, Vec3 pos, SoundEvent sound, SoundSource source, float volume, float pitch) {}
}
