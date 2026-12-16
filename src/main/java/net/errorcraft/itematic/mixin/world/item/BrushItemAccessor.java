package net.errorcraft.itematic.mixin.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BrushItem.class)
public interface BrushItemAccessor {
    @Accessor("USE_DURATION")
    static int useDuration() {
        throw new AssertionError();
    }

    @Invoker("calculateHitResult")
    HitResult itematic$calculateHitResult(final Player player);
}
