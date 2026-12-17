package net.errorcraft.itematic.mixin.world.entity.projectile.throwableitemprojectile;

import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(IceBall.class)
public abstract class IceBallExtender extends ThrowableItemProjectileExtender {
    protected IceBallExtender(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected ResourceKey<Item> getDefaultItemId() {
        return ItemIds.ICE_BALL;
    }
}
