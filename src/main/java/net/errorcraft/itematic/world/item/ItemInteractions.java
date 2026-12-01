package net.errorcraft.itematic.world.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.component.SwingAnimation;

import java.util.function.IntFunction;

public record ItemInteractions(SwingAnimation animation, Moments moments) {
    public static final Codec<ItemInteractions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        SwingAnimation.CODEC.optionalFieldOf("animation", SwingAnimation.DEFAULT).forGetter(ItemInteractions::animation),
        Moments.CODEC.optionalFieldOf("moments", Moments.DEFAULT).forGetter(ItemInteractions::moments)
    ).apply(instance, ItemInteractions::new));
    public static final ItemInteractions DEFAULT = new ItemInteractions(SwingAnimation.DEFAULT, Moments.DEFAULT);

    public static Builder builder() {
        return new Builder();
    }

    public void addComponents(DataComponentMap.Builder builder) {
        builder.set(DataComponents.INTERACT_ANIMATION, this.animation);
        this.moments.addComponents(builder);
    }

    public record Moments(Moment block) {
        public static final Codec<Moments> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Moment.CODEC.optionalFieldOf("block", Moment.DEFAULT).forGetter(Moments::block)
        ).apply(instance, Moments::new));
        public static final Moments DEFAULT = new Moments(Moment.DEFAULT);

        public void addComponents(DataComponentMap.Builder builder) {
            builder.set(ItematicDataComponents.BLOCK_ITEM_INTERACTION_MOMENT, this.block);
        }
    }

    public enum Moment implements StringRepresentable {
        BEFORE(0, "before"),
        AFTER(1, "after");

        public static final Codec<Moment> CODEC = StringRepresentable.fromEnum(Moment::values);
        private static final IntFunction<Moment> BY_ID = ByIdMap.continuous(
            Moment::id,
            values(),
            ByIdMap.OutOfBoundsStrategy.ZERO
        );
        public static final StreamCodec<ByteBuf, Moment> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Moment::id);
        public static final Moment DEFAULT = AFTER;

        private final int id;
        private final String name;

        Moment(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public int id() {
            return this.id;
        }
    }

    public static class Builder {
        private Moments moments = Moments.DEFAULT;

        public ItemInteractions build() {
            return new ItemInteractions(
                SwingAnimation.DEFAULT,
                this.moments
            );
        }

        public Builder moments(Moments moments) {
            this.moments = moments;
            return this;
        }
    }
}
