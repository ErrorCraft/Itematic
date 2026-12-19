package net.errorcraft.itematic.world.item.placement.block.picker.pickers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPicker;
import net.errorcraft.itematic.world.level.block.Blocks;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record Simple(Holder<Block> block) implements BlockPicker<Simple> {
    public static final MapCodec<Simple> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Blocks.CODEC.fieldOf("block").forGetter(Simple::block)
    ).apply(instance, Simple::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Simple> STREAM_CODEC = Blocks.STREAM_CODEC.map(
        Simple::new,
        Simple::block
    );
    public static final Type<Simple> TYPE = new Type<>(CODEC, STREAM_CODEC);

    @Override
    public Type<Simple> type() {
        return TYPE;
    }

    @Override
    public Holder<Block> defaultBlock() {
        return this.block;
    }

    @Override
    public @Nullable BlockState placementState(BlockPlaceContext context) {
        return this.block.value().getStateForPlacement(context);
    }
}
