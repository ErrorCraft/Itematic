package net.errorcraft.itematic.world.action.sequence.handler;

import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.FirstToPassRequirements;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.FirstToSucceed;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.Passing;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.Randomize;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.Unchecked;
import net.minecraft.core.Registry;

public class SequenceHandlerTypes {
    private SequenceHandlerTypes() {}

    public static MapCodec<? extends SequenceHandler<?>> bootstrap(Registry<MapCodec<? extends SequenceHandler<?>>> registry) {
        Registry.register(registry, "unchecked", Unchecked.CODEC);
        Registry.register(registry, "first_to_pass_requirements", FirstToPassRequirements.CODEC);
        Registry.register(registry, "passing", Passing.CODEC);
        Registry.register(registry, "first_to_succeed", FirstToSucceed.CODEC);
        return Registry.register(registry, "randomize", Randomize.CODEC);
    }
}
