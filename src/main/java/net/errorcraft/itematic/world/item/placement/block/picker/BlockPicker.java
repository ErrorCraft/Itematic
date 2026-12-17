package net.errorcraft.itematic.world.item.placement.block.picker;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.core.registries.ItematicRegistries;
import net.errorcraft.itematic.util.ItematicCodecs;
import net.errorcraft.itematic.world.item.placement.block.picker.pickers.Simple;
import net.errorcraft.itematic.world.level.block.Blocks;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface BlockPicker<T extends BlockPicker<T>> {
    Codec<BlockPicker<?>> TYPED_CODEC = ItematicBuiltInRegistries.BLOCK_PICKER_TYPE.byNameCodec()
        .dispatch(BlockPicker::type, Type::codec);
    Codec<BlockPicker<?>> CODEC = Codec.lazyInitialized(() -> ItematicCodecs.withAlternative(
        TYPED_CODEC,
        Blocks.CODEC,
        Simple::new,
        BlockPicker::wrap
    ));
    StreamCodec<RegistryFriendlyByteBuf, BlockPicker<?>> STREAM_CODEC = ByteBufCodecs.registry(ItematicRegistries.BLOCK_PICKER_TYPE)
        .dispatch(BlockPicker::type, Type::streamCodec);

    Type<T> type();
    Holder<Block> defaultBlock();
    @Nullable
    BlockState placementState(BlockPlaceContext context);
    default BlockPlaceContext placeContext(BlockPlaceContext context) {
        return this.defaultBlock().value().itematic$blockPlaceContext(context);
    }

    private static Either<BlockPicker<?>, Holder<Block>> wrap(BlockPicker<?> blockPicker) {
        if (blockPicker instanceof Simple(Holder<Block> block)) {
            return Either.right(block);
        }

        return Either.left(blockPicker);
    }

    record Type<T extends BlockPicker<T>>(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {}
}
