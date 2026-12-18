package net.errorcraft.itematic.world.item.behavior.behaviors;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.world.item.behavior.ItemBehavior;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;

import java.util.List;

public record DispensableItemBehavior(Holder<List<DispenseBehavior>> behavior) implements ItemBehavior {
    public static final Codec<DispensableItemBehavior> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        DispenseBehavior.CODEC.fieldOf("behavior").forGetter(DispensableItemBehavior::behavior)
    ).apply(instance, DispensableItemBehavior::new));

    public static DispensableItemBehavior of(Holder<List<DispenseBehavior>> behavior) {
        return new DispensableItemBehavior(behavior);
    }

    @Override
    public void addComponents(DataComponentMap.Builder builder) {
        builder.set(DataComponents.DISPENSE_BEHAVIOR, this.behavior);
    }
}
