package net.errorcraft.itematic.world.item.holder.rule.rules;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.errorcraft.itematic.network.codec.ItematicStreamCodecs;
import net.errorcraft.itematic.world.item.behavior.behaviors.ItemHolderItemBehavior;
import net.errorcraft.itematic.world.item.holder.BundleContentsUtil;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRule;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemInstance;
import org.apache.commons.lang3.math.Fraction;

public record OccupancyHeldItemsWithPenaltyRule(Fraction penalty) implements ItemHolderRule {
    public static final MapCodec<OccupancyHeldItemsWithPenaltyRule> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ItemHolderItemBehavior.CAPACITY_CODEC.fieldOf("penalty").forGetter(OccupancyHeldItemsWithPenaltyRule::penalty)
    ).apply(instance, OccupancyHeldItemsWithPenaltyRule::new));
    public static final StreamCodec<ByteBuf, OccupancyHeldItemsWithPenaltyRule> STREAM_CODEC = ItematicStreamCodecs.FRACTION.map(OccupancyHeldItemsWithPenaltyRule::new, OccupancyHeldItemsWithPenaltyRule::penalty);
    public static final Type<OccupancyHeldItemsWithPenaltyRule> TYPE = new Type<>(CODEC, STREAM_CODEC);

    public static OccupancyHeldItemsWithPenaltyRule of(Fraction fraction) {
        return new OccupancyHeldItemsWithPenaltyRule(fraction);
    }

    @Override
    public Type<?> type() {
        return TYPE;
    }

    @Override
    public DataResult<Fraction> occupancy(ItemInstance item) {
        DataResult<Fraction> occupancyHeldItems = BundleContentsUtil.occupancy(item);
        if (occupancyHeldItems != null) {
            return occupancyHeldItems.map(occupancy -> occupancy.add(this.penalty));
        }

        return DataResult.success(this.penalty);
    }

    @Override
    public boolean canOccupy(ItemInstance item) {
        return true;
    }
}
