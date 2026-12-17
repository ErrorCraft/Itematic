package net.errorcraft.itematic.mixin.world.item.equipment;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.context.ItemStackExchanger;
import net.errorcraft.itematic.world.item.ItemEvents;
import net.errorcraft.itematic.world.item.equipment.EquippableUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Equippable.class)
public class EquippableExtender {
    @Shadow
    @Final
    @Mutable
    private boolean dispensable;

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/item/equipment/Equippable;dispensable:Z",
            opcode = Opcodes.PUTFIELD
        )
    )
    private void doNotUseDispensableField(Equippable instance, boolean value, Operation<Void> original) {
        this.dispensable = true;
    }

    @ModifyReturnValue(
        method = "swapWithEquipmentSlot",
        at = @At("RETURN")
    )
    private InteractionResult invokeEquipItemEventAndExchangeResultStack(InteractionResult original, ItemStack inHand, Player player) {
        ItemStackExchanger stackExchanger = EquippableUtil.ON_EQUIP_ITEM_STACK_EXCHANGER.get();
        if (original.consumesAction() && player.level() instanceof ServerLevel level) {
            ActionContext context = ActionContext.builder(level)
                .stackExchanger(stackExchanger)
                .add(LootContextParams.THIS_ENTITY, player)
                .add(LootContextParams.ORIGIN, player.position())
                .add(LootContextParams.TOOL, inHand)
                .add(ItematicContextKeys.HAND, EquippableUtil.ON_EQUIP_HAND.get())
                .build();
            inHand.itematic$invokeEvent(ItemEvents.EQUIP_ITEM, context);
        }

        return original.itematic$exchanged(stackExchanger::exchange);
    }

    @WrapOperation(
        method = "swapWithEquipmentSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/stats/StatType;get(Ljava/lang/Object;)Lnet/minecraft/stats/Stat;"
        )
    )
    private <T> Stat<Item> getStatUseHolder(StatType<Item> instance, T argument, Operation<Stat<T>> original, ItemStack inHand) {
        return instance.itematic$get(inHand.typeHolder());
    }
}
