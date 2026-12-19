package net.errorcraft.itematic.core.dispenser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.util.ItematicUtil;
import net.errorcraft.itematic.util.SetCodec;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.Action;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.Set;

public record ActionDispenseBehavior(Holder<ActionEntry> action, Offset offset, Set<Stop> stopWhen) implements DispenseBehavior {
    public static final MapCodec<ActionDispenseBehavior> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ActionEntry.CODEC.fieldOf("action").forGetter(ActionDispenseBehavior::action),
        Offset.CODEC.optionalFieldOf("offset", Offset.DEFAULT).forGetter(ActionDispenseBehavior::offset),
        Stop.SET_CODEC.optionalFieldOf("stop_when", Stop.DEFAULT).forGetter(ActionDispenseBehavior::stopWhen)
    ).apply(instance, ActionDispenseBehavior::new));

    public static Builder builder(ActionEntry action) {
        return new Builder(action);
    }

    public static Builder builder(Action<?> action) {
        return new Builder(ActionEntry.of(action));
    }

    public static Builder builder(SequenceHandler.Builder<?, ?> handler) {
        return new Builder(ActionEntry.of(handler));
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        Direction side = source.state().getValue(DispenserBlock.FACING);
        Vec3 outputPos = this.offset.position(source);
        ActionContext context = ActionContext.builder(source.level())
            .stackExchanger(side, outputPos, dispensed)
            .add(LootContextParams.ORIGIN, source.center())
            .add(ItematicContextKeys.INTERACTED_POSITION, outputPos)
            .add(ItematicContextKeys.SIDE, side)
            .add(LootContextParams.TOOL, dispensed)
            .add(LootContextParams.BLOCK_STATE, source.state())
            .add(LootContextParams.BLOCK_ENTITY, source.blockEntity())
            .build();
        Optional<Boolean> result = this.action.value().execute(context);
        if (result.isEmpty()) {
            return this.fail(Stop.NOT_RUN);
        }

        if (result.get()) {
            return DispenseResult.success(context.resultStack());
        }

        return this.fail(Stop.FAILED);
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MAP_CODEC;
    }

    private DispenseResult fail(Stop stop) {
        return this.stopWhen.contains(stop)
            ? DispenseResult.stoppingFailure()
            : DispenseResult.failure();
    }

    public record Offset(Vec3 local, Vec3 directionalStep, Vec3 world) {
        private static final Vec3 DEFAULT_LOCAL_OFFSET = new Vec3(0.0d, 0.0d, 1.0d);
        public static final Codec<Offset> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Vec3.CODEC.optionalFieldOf("local", DEFAULT_LOCAL_OFFSET).forGetter(Offset::local),
            Vec3.CODEC.optionalFieldOf("directional_step", Vec3.ZERO).forGetter(Offset::directionalStep),
            Vec3.CODEC.optionalFieldOf("world", Vec3.ZERO).forGetter(Offset::world)
        ).apply(instance, Offset::new));
        public static final Offset DEFAULT = new Offset(DEFAULT_LOCAL_OFFSET, Vec3.ZERO, Vec3.ZERO);

        public static Offset ofDirectionalStep(double stepX, double stepY, double stepZ) {
            return new Offset(
                Vec3.ZERO,
                new Vec3(stepX, stepY, stepZ),
                Vec3.ZERO
            );
        }

        public static Offset of(double forwards, double constantX, double constantY, double constantZ) {
            return new Offset(
                new Vec3(0.0d, 0.0d, forwards),
                Vec3.ZERO,
                new Vec3(constantX, constantY, constantZ)
            );
        }

        public Vec3 position(BlockSource pointer) {
            Direction side = pointer.state().getValue(DispenserBlock.FACING);
            return pointer.center()
                .add(ItematicUtil.rotateRightHandedLocalVector(this.local, side))
                .add(this.directionalStep.multiply(side.getUnitVec3()))
                .add(this.world);
        }
    }

    public enum Stop implements StringRepresentable {
        NOT_RUN("not_run"),
        FAILED("failed");

        public static final Set<Stop> DEFAULT = Set.of();
        public static final Codec<Stop> CODEC = StringRepresentable.fromEnum(Stop::values);
        public static final Codec<Set<Stop>> SET_CODEC = SetCodec.forEnum(Stop.CODEC);

        private final String name;

        Stop(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static class Builder {
        private final Holder<ActionEntry> entry;
        private Offset offset = Offset.DEFAULT;
        private Set<Stop> stopWhen = Stop.DEFAULT;

        private Builder(ActionEntry entry) {
            this.entry = Holder.direct(entry);
        }

        public ActionDispenseBehavior build() {
            return new ActionDispenseBehavior(this.entry, this.offset, this.stopWhen);
        }

        public Builder offset(Offset offset) {
            this.offset = offset;
            return this;
        }

        public Builder stopWhen(Stop... stopWhen) {
            this.stopWhen = Set.of(stopWhen);
            return this;
        }
    }
}
