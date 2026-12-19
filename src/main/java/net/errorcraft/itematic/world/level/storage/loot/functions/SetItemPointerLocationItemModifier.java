package net.errorcraft.itematic.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.world.action.context.PositionTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.Set;

public class SetItemPointerLocationItemModifier extends LootItemConditionalFunction.ContextUser {
    public static final MapCodec<SetItemPointerLocationItemModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).and(
        PositionTarget.CODEC.fieldOf("position").forGetter(setItemPointerLocation -> setItemPointerLocation.position)
    ).apply(instance, SetItemPointerLocationItemModifier::new));

    private final PositionTarget position;

    private SetItemPointerLocationItemModifier(Optional<Holder<LootItemCondition>> condition, PositionTarget position) {
        super(condition);
        this.position = position;
    }

    public static Builder<?> builder(PositionTarget position) {
        return simpleBuilder(conditions -> new SetItemPointerLocationItemModifier(conditions, position));
    }

    @Override
    public MapCodec<? extends ContextUser> codec() {
        return CODEC;
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        Vec3 pos = context.getOptional(this.position.contextParam());
        if (pos == null) {
            return stack;
        }

        stack.set(
            DataComponents.LODESTONE_TRACKER,
            new LodestoneTracker(
                Optional.of(GlobalPos.of(
                    context.getLevel().dimension(),
                    BlockPos.containing(pos)
                )),
                true
            )
        );
        return stack;
    }

    @Override
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(this.position.contextParam());
    }
}
