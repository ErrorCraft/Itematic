package net.errorcraft.itematic.mixin.world.entity.monster.zombie;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.errorcraft.itematic.mixin.world.entity.MobExtender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.RangedZombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RangedZombie.class)
public abstract class RangedZombieExtender extends MobExtender {
    protected RangedZombieExtender(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @WrapOperation(
        method = {
            "performRangedAttack",
            "shouldDoRangedAttack"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"
        )
    )
    private boolean isItemCheckId(ItemStack instance, Object o, Operation<Boolean> original) {
        return instance.is(this.rangedWeaponItem());
    }

    @WrapOperation(
        method = "performRangedAttack",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack newItemStackUseCreateStack(ItemLike item, Operation<ItemStack> original) {
        return this.level().itematic$createStack(this.rangedWeaponItem());
    }

    @Unique
    protected abstract ResourceKey<Item> rangedWeaponItem();
}
