package net.errorcraft.itematic.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.util.SetCodec;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;

public record SideCheckPredicate(Set<Direction> sides) implements LootItemCondition.ContextUser {
    public static final MapCodec<SideCheckPredicate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        SetCodec.forEnum(Direction.CODEC).fieldOf("sides").forGetter(SideCheckPredicate::sides)
    ).apply(instance, SideCheckPredicate::new));

    public static LootItemCondition.Builder builder(Direction... sides) {
        return () -> new SideCheckPredicate(Set.of(sides));
    }

    @Override
    public MapCodec<? extends ContextUser> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(ItematicContextKeys.SIDE);
    }

    @Override
    public boolean test(LootContext context) {
        return this.sides.contains(context.getOptional(ItematicContextKeys.SIDE));
    }

    @Override
    public void validate(ValidationContext context) {}
}
