package net.errorcraft.itematic.world;

import net.minecraft.world.InteractionResult;

public class InteractionResults {
    private InteractionResults() {}

    // TODO: remove class?
    public static InteractionResult merge(InteractionResult first, InteractionResult second) {
        if (first == InteractionResult.FAIL || second == InteractionResult.FAIL) {
            return InteractionResult.FAIL;
        }

        return first.itematic$merge(second);
    }
}
