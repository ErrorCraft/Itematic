package net.errorcraft.itematic.world.item.holder.rule.rules;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.errorcraft.itematic.network.codec.ItematicStreamCodecs;
import net.errorcraft.itematic.world.item.behavior.behaviors.ItemHolderItemBehavior;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRule;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemInstance;
import org.apache.commons.lang3.math.Fraction;

public record FractionRule(Fraction fraction) implements ItemHolderRule {
    public static final MapCodec<FractionRule> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ItemHolderItemBehavior.CAPACITY_CODEC.fieldOf("fraction").forGetter(FractionRule::fraction)
    ).apply(instance, FractionRule::new));
    public static final StreamCodec<ByteBuf, FractionRule> STREAM_CODEC = ItematicStreamCodecs.FRACTION.map(FractionRule::new, FractionRule::fraction);
    public static final Type<FractionRule> TYPE = new Type<>(CODEC, STREAM_CODEC);

    public static FractionRule of(Fraction fraction) {
        return new FractionRule(fraction);
    }

    @Override
    public Type<?> type() {
        return TYPE;
    }

    @Override
    public DataResult<Fraction> occupancy(ItemInstance item) {
        return DataResult.success(this.fraction);
    }

    @Override
    public boolean canOccupy(ItemInstance item) {
        return true;
    }
}
