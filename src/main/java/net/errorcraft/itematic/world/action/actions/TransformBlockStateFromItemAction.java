package net.errorcraft.itematic.world.action.actions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.Action;
import net.errorcraft.itematic.world.action.ActionType;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.context.PositionTarget;
import net.errorcraft.itematic.world.item.ItemStacks;
import net.errorcraft.itematic.world.level.storage.loot.ItemStackTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public record TransformBlockStateFromItemAction(PositionTarget position, LootContext.ItemStackTarget item) implements Action<TransformBlockStateFromItemAction> {
    public static final MapCodec<TransformBlockStateFromItemAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        PositionTarget.CODEC.fieldOf("position").forGetter(TransformBlockStateFromItemAction::position),
        ItemStackTargets.CODEC.fieldOf("item").forGetter(TransformBlockStateFromItemAction::item)
    ).apply(instance, TransformBlockStateFromItemAction::new));

    public static TransformBlockStateFromItemAction of(PositionTarget position, LootContext.ItemStackTarget item) {
        return new TransformBlockStateFromItemAction(position, item);
    }

    @Override
    public ActionType<TransformBlockStateFromItemAction> type() {
        return ActionType.TRANSFORM_BLOCK_STATE_FROM_ITEM;
    }

    @Override
    public boolean execute(ActionContext context) {
        Vec3 pos = context.get(this.position.contextParam());
        if (pos == null) {
            return false;
        }

        ItemInstance item = context.getOrDefault(this.item.contextParam(), ItemStack.EMPTY);
        Holder<BlockTransformer> blockTransformer = item.get(DataComponents.BLOCK_TRANSFORMER);
        if (blockTransformer == null) {
            return false;
        }

        UseOnContext useOnContext = new UseOnContext(
            context.level(),
            context.get(LootContextParams.THIS_ENTITY, Player.class),
            context.getOrDefault(ItematicContextKeys.HAND, InteractionHand.MAIN_HAND),
            ItemStacks.fromItemInstance(item),
            new BlockHitResult(
                pos,
                context.getOrDefault(ItematicContextKeys.SIDE, Direction.UP),
                BlockPos.containing(pos),
                false,
                false
            )
        );
        return blockTransformer.value()
            .transformBlock(useOnContext)
            .consumesAction();
    }
}
