package net.errorcraft.itematic.mixin.world.level.block.state;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.world.item.ItemInteractions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

public class BlockBehaviourExtender {
    @Mixin(BlockBehaviour.BlockStateBase.class)
    public static class BlockStateBaseExtender {
        @WrapMethod(
            method = "useItemOn"
        )
        private InteractionResult useDataComponent(ItemStack itemStack, Level level, Player player, InteractionHand hand, BlockHitResult hitResult, Operation<InteractionResult> original) {
            System.out.println("use item on block: " + itemStack.get(ItematicDataComponents.BLOCK_ITEM_INTERACTION_MOMENT));
            if (itemStack.get(ItematicDataComponents.BLOCK_ITEM_INTERACTION_MOMENT) == ItemInteractions.Moment.BEFORE) {
                UseOnContext context = new UseOnContext(level, player, hand, itemStack, hitResult);
                InteractionResult result = itemStack.useOn(context);
                System.out.println(result);
                System.out.println(result.consumesAction());
                if (result.consumesAction()) {
                    return result;
                }
            }

            return original.call(itemStack, level, player, hand, hitResult);
        }
    }
}
