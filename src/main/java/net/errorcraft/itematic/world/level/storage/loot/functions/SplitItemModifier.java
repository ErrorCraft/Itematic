package net.errorcraft.itematic.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Optional;

public class SplitItemModifier extends LootItemConditionalFunction {
    public static final MapCodec<SplitItemModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).and(
        ContextIntProviders.CODEC.fieldOf("count").forGetter(split -> split.count)
    ).apply(instance, SplitItemModifier::new));

    private final Holder<ContextIntProvider> count;

    private SplitItemModifier(Optional<Holder<LootItemCondition>> condition, Holder<ContextIntProvider> count) {
        super(condition);
        this.count = count;
    }

    public static Builder<?> builder(int count) {
        return simpleBuilder(conditions -> new SplitItemModifier(
            conditions,
            ContextIntProviders.exactly(count)
        ));
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        LivingEntity holder = context.getOptional(LootContextParams.THIS_ENTITY) instanceof LivingEntity target ? target : null;
        return stack.consumeAndReturn(
            this.count.value().getInt(context),
            holder
        );
    }

    @Override
    protected void validateCustom(ValidationContext context) {
        Validatable.validateHolder(context, "count", this.count);
    }
}
