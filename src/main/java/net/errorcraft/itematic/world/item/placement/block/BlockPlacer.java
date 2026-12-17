package net.errorcraft.itematic.world.item.placement.block;

import net.errorcraft.itematic.mixin.world.item.BlockItemAccessor;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.context.ItemStackExchanger;
import net.errorcraft.itematic.world.action.context.PositionTarget;
import net.errorcraft.itematic.world.item.ItemEvents;
import net.errorcraft.itematic.world.item.ItemStacks;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPicker;
import net.errorcraft.itematic.world.phys.shapes.CollisionContexts;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

public class BlockPlacer {
    private final ActionContext context;
    private final BlockPicker<?> block;
    private final BlockPlaceContext placeContext;
    private final boolean operatorOnly;
    @Nullable
    private final Holder<SoundEvent> placeSound;

    private BlockPlacer(ActionContext context, BlockPicker<?> block, BlockPlaceContext placeContext, boolean operatorOnly, @Nullable Holder<SoundEvent> placeSound) {
        this.context = context;
        this.block = block;
        this.placeContext = placeContext;
        this.operatorOnly = operatorOnly;
        this.placeSound = placeSound;
    }

    public static BlockPlacer of(BlockPlaceContext context, ItemStackExchanger stackExchanger, BlockPicker<?> block, boolean operatorOnly, @Nullable Holder<SoundEvent> placeSound) {
        return new BlockPlacer(
            context.itematic$actionContext(stackExchanger),
            block,
            context,
            operatorOnly,
            placeSound
        );
    }

    @Nullable
    public static BlockPlacer of(ActionContext context, PositionTarget position, BlockPicker<?> block, boolean operatorOnly, @Nullable Holder<SoundEvent> placeSound) {
        BlockPlaceContext placeContext = context.blockPlaceContext(position, block);
        if (placeContext == null) {
            return null;
        }

        return new BlockPlacer(context, block, placeContext, operatorOnly, placeSound);
    }

    public boolean place() {
        if (!this.placeContext.canPlace()) {
            return false;
        }

        LivingEntity placer = this.context.get(LootContextParams.THIS_ENTITY, LivingEntity.class);
        BlockPlaceContext updatedPlaceContext = this.block.placeContext(this.placeContext);
        BlockState blockState = this.placementState(placer, updatedPlaceContext);
        if (blockState == null) {
            return false;
        }

        BlockPos pos = updatedPlaceContext.getClickedPos();
        if (!this.context.level().setBlock(pos, blockState, Block.UPDATE_ALL_IMMEDIATE)) {
            return false;
        }

        this.placed(blockState, pos, placer);
        return true;
    }

    private void placed(BlockState blockState, BlockPos pos, @Nullable LivingEntity placer) {
        Level level = this.context.level();
        ItemStack stack = this.context.getOrDefault(
            LootContextParams.TOOL,
            ItemStacks::fromItemInstance,
            ItemStack.EMPTY
        );
        blockState = this.placeFromNbt(blockState, pos, stack);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null && placer instanceof Player playerPlacer) {
            blockEntity.itematic$placedFromItemStack(level, playerPlacer, blockState, pos, stack);
        }

        BlockItemAccessor.updateBlockEntityComponents(level, pos, stack);
        blockState.getBlock().setPlacedBy(level, pos, blockState, placer, stack);
        if (placer instanceof ServerPlayer playerPlacer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(playerPlacer, pos, stack);
        }

        stack.itematic$invokeEvent(ItemEvents.PLACED_BLOCK, this.context);
        BlockSoundSet blockSoundSet = blockState.getSounds(level);
        Holder<SoundEvent> placeSound = this.placeSound(blockSoundSet);
        if (placeSound != null) {
            level.playSound(
                placer,
                pos,
                placeSound,
                SoundSource.BLOCKS,
                (blockSoundSet.volume() + 1.0f) / 2.0f,
                blockSoundSet.pitch() * 0.8f
            );
        }

        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(placer, blockState));
    }

    @Nullable
    private Holder<SoundEvent> placeSound(BlockSoundSet blockSoundSet) {
        if (this.placeSound != null) {
            return this.placeSound;
        }

        return blockSoundSet.placeSound().orElse(null);
    }

    @Nullable
    private BlockState placementState(@Nullable LivingEntity placer, BlockPlaceContext updatedPlaceContext) {
        if (this.operatorOnly && placer instanceof Player playerPlacer && !playerPlacer.canUseGameMasterBlocks()) {
            return null;
        }

        BlockState state = this.block.placementState(updatedPlaceContext);
        return this.canPlace(state, updatedPlaceContext.getClickedPos(), placer) ? state : null;
    }

    private boolean canPlace(@Nullable BlockState state, BlockPos pos, @Nullable LivingEntity placer) {
        if (state == null) {
            return false;
        }

        CollisionContext shapeContext = CollisionContexts.ofNullable(placer);
        Level level = this.context.level();
        return state.canSurvive(level, pos) &&
            level.isUnobstructed(state, pos, shapeContext);
    }

    private BlockState placeFromNbt(BlockState state, BlockPos pos, ItemStack stack) {
        BlockItemStateProperties blockStateProperties = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        if (blockStateProperties.isEmpty()) {
            return state;
        }

        BlockState modifiedState = blockStateProperties.apply(state);
        if (modifiedState != state) {
            this.context.level().setBlock(pos, modifiedState, Block.UPDATE_CLIENTS);
        }

        return modifiedState;
    }
}
