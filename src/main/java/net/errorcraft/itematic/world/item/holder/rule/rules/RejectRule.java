package net.errorcraft.itematic.world.item.holder.rule.rules;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRule;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemInstance;
import org.apache.commons.lang3.math.Fraction;

public class RejectRule implements ItemHolderRule {
    public static final RejectRule INSTANCE = new RejectRule();
    public static final MapCodec<RejectRule> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<ByteBuf, RejectRule> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final Type<RejectRule> TYPE = new Type<>(CODEC, STREAM_CODEC);

    private RejectRule() {}

    @Override
    public Type<?> type() {
        return TYPE;
    }

    @Override
    public DataResult<Fraction> occupancy(ItemInstance item) {
        return DataResult.error(() -> "Reject item holder rule does not have occupancy");
    }

    @Override
    public boolean canOccupy(ItemInstance item) {
        return false;
    }
}
