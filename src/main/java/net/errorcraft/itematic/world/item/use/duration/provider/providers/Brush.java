package net.errorcraft.itematic.world.item.use.duration.provider.providers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.mixin.world.item.BrushItemAccessor;
import net.errorcraft.itematic.world.item.use.duration.provider.UseDurationProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;

import java.util.OptionalInt;

public record Brush(UseDurationProvider amount) implements UseDurationProvider {
    public static final MapCodec<Brush> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        UseDurationProvider.CODEC.fieldOf("amount").forGetter(Brush::amount)
    ).apply(instance, Brush::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Brush> STREAM_CODEC = StreamCodec.composite(
        UseDurationProvider.STREAM_CODEC, Brush::amount,
        Brush::new
    );
    public static final Type<Brush> TYPE = new Type<>(CODEC, STREAM_CODEC);

    public static Brush of(int ticks) {
        return new Brush(new Constant(ticks));
    }

    @Override
    public Type<?> type() {
        return TYPE;
    }

    @Override
    public OptionalInt get(ItemStack stack, LivingEntity user) {
        if (mayStartUsing(user)) {
            return this.amount.get(stack, user);
        }

        return OptionalInt.empty();
    }

    private static boolean mayStartUsing(LivingEntity user) {
        if (!(user instanceof Player player)) {
            return false;
        }

        return ((BrushItemAccessor) Items.BRUSH).itematic$calculateHitResult(player).getType() == HitResult.Type.BLOCK;
    }
}
