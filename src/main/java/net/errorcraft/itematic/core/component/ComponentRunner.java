package net.errorcraft.itematic.core.component;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;

import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;

public class ComponentRunner<T> {
    private final DataComponentGetter components;
    private final Predicate<T> applyCondition;
    private final BinaryOperator<T> merger;
    private T value;
    private boolean cancelled = false;

    public ComponentRunner(DataComponentGetter components, T initialValue, Predicate<T> applyCondition, BinaryOperator<T> merger) {
        this.components = components;
        this.applyCondition = applyCondition;
        this.merger = merger;
        this.value = initialValue;
    }

    public T result() {
        return this.value;
    }

    public <C> ComponentRunner<T> run(DataComponentType<C> type, Function<C, T> applier) {
        return this.run(type, applier, _ -> false);
    }

    public <C> ComponentRunner<T> run(DataComponentType<C> type, Function<C, T> applier, Predicate<T> shouldCancel) {
        if (this.cancelled || !this.applyCondition.test(this.value)) {
            return this;
        }

        C component = this.components.get(type);
        if (component == null) {
            return this;
        }

        T result = applier.apply(component);
        if (!this.applyCondition.test(result)) {
            this.value = result;
            return this;
        }

        this.value = this.merger.apply(this.value, applier.apply(component));
        if (shouldCancel.test(result)) {
            this.cancelled = true;
        }

        return this;
    }
}
