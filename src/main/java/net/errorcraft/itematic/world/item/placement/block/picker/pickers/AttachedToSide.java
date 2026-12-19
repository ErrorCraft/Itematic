package net.errorcraft.itematic.world.item.placement.block.picker.pickers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPicker;
import net.errorcraft.itematic.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record AttachedToSide(Holder<Block> attachedBlock, Holder<Block> otherBlock, Direction attachedSide) implements BlockPicker<AttachedToSide> {
    public static final MapCodec<AttachedToSide> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Blocks.CODEC.fieldOf("attached_block").forGetter(AttachedToSide::attachedBlock),
        Blocks.CODEC.fieldOf("other_block").forGetter(AttachedToSide::otherBlock),
        Direction.CODEC.fieldOf("attached_side").forGetter(AttachedToSide::attachedSide)
    ).apply(instance, AttachedToSide::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, AttachedToSide> STREAM_CODEC = StreamCodec.composite(
        Blocks.STREAM_CODEC, AttachedToSide::attachedBlock,
        Blocks.STREAM_CODEC, AttachedToSide::otherBlock,
        Direction.STREAM_CODEC, AttachedToSide::attachedSide,
        AttachedToSide::new
    );
    public static final Type<AttachedToSide> TYPE = new Type<>(CODEC, STREAM_CODEC);

    @Override
    public Type<AttachedToSide> type() {
        return TYPE;
    }

    @Override
    public Holder<Block> defaultBlock() {
        return this.attachedBlock;
    }

    @Override
    public @Nullable BlockState placementState(BlockPlaceContext context) {
        BlockState state = this.otherBlock.value().getStateForPlacement(context);
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction == this.attachedSide.getOpposite()) {
                continue;
            }
            BlockState actualState = direction == this.attachedSide ? this.attachedBlock.value().getStateForPlacement(context) : state;
            if (actualState != null && actualState.canSurvive(level, pos)) {
                return actualState;
            }
        }
        return null;
    }
}
