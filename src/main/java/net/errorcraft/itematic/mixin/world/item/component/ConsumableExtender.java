package net.errorcraft.itematic.mixin.world.item.component;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(Consumable.class)
public class ConsumableExtender {
    @Unique
    private static final ScopedValue<ItemStack> ITEM_STACK = ScopedValue.newInstance();

    @ModifyExpressionValue(
        method = "emitParticlesAndSounds",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/item/component/Consumable;hasConsumeParticles:Z",
            opcode = Opcodes.GETFIELD
        )
    )
    private boolean useDataComponent(boolean original, @Local(name = "itemStack", argsOnly = true) ItemStack itemStack) {
        return itemStack.has(ItematicDataComponents.HAS_USE_PARTICLES);
    }

    @WrapOperation(
        method = "emitParticlesAndSounds",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"
        )
    )
    private void passItemStack(Optional<Holder<SoundEvent>> instance, Consumer<Holder<SoundEvent>> action, Operation<Void> original, @Local(name = "itemStack", argsOnly = true) ItemStack itemStack) {
        ScopedValue.where(ITEM_STACK, itemStack)
            .run(() -> original.call(instance, action));
    }

    @ModifyExpressionValue(
        method = "lambda$emitParticlesAndSounds$0",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/item/component/Consumable;animation:Lnet/minecraft/world/item/ItemUseAnimation;",
            opcode = Opcodes.GETFIELD
        )
    )
    private ItemUseAnimation useDataComponent(ItemUseAnimation original) {
        return ITEM_STACK.get().getUseAnimation();
    }

    @ModifyExpressionValue(
        method = "getConsumingSound",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/item/component/Consumable;sound:Ljava/util/Optional;",
            opcode = Opcodes.GETFIELD
        )
    )
    private Optional<Holder<SoundEvent>> useDataComponent(Optional<Holder<SoundEvent>> original, @Local(name = "itemStack", argsOnly = true) ItemStack itemStack) {
        return Optional.ofNullable(itemStack.get(ItematicDataComponents.USE_SOUND));
    }
}
