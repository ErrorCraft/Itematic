package net.errorcraft.itematic.mixin.commands.arguments;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.errorcraft.itematic.stats.ItematicStats;
import net.errorcraft.itematic.world.scores.criteria.ItematicObjectiveCriteria;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.stats.StatType;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.Iterator;
import java.util.Optional;

@Mixin(ObjectiveCriteriaArgument.class)
public abstract class ObjectiveCriteriaArgumentExtender implements SerializableArgument.ContextFree<ObjectiveCriteria> {
    @Shadow
    public abstract ObjectiveCriteria parse(StringReader reader) throws CommandSyntaxException;

    @Unique
    private static final ScopedValue<HolderGetter.Provider> REGISTRIES = ScopedValue.newInstance();

    @Redirect(
        method = "parse(Lcom/mojang/brigadier/StringReader;)Lnet/minecraft/world/scores/criteria/ObjectiveCriteria;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/scores/criteria/ObjectiveCriteria;byName(Ljava/lang/String;)Ljava/util/Optional;"
        )
    )
    private Optional<ObjectiveCriteria> useDynamicRegistry(String name) {
        return ItematicObjectiveCriteria.byName(name, REGISTRIES.get()::lookup);
    }

    @ModifyExpressionValue(
        method = "listSuggestions",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/Registry;iterator()Ljava/util/Iterator;"
        ),
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/stats/StatType;getRegistry()Lnet/minecraft/core/Registry;"
            )
        )
    )
    private <T> Iterator<Holder.Reference<T>> useDynamicRegistry(Iterator<T> original, CommandContext<? extends SuggestionContext> context, @Local(name = "type") StatType<T> type) {
        return context.getSource()
            .holderLookups()
            .lookupOrThrow(type.getRegistry().key())
            .listElements()
            .iterator();
    }

    @Redirect(
        method = "listSuggestions",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/commands/arguments/ObjectiveCriteriaArgument;getName(Lnet/minecraft/stats/StatType;Ljava/lang/Object;)Ljava/lang/String;"
        )
    )
    @SuppressWarnings("unchecked")
    private <T> String useRegistryEntry(ObjectiveCriteriaArgument instance, StatType<T> type, Object value) {
        return ItematicStats.statName(type, (Holder.Reference<T>) value);
    }

    @Override
    public ObjectiveCriteria parse(StringReader reader, ParseContext context) throws CommandSyntaxException {
        // Exists so we have access to the registries once again
        return ScopedValue.where(REGISTRIES, context.holderGetters())
            .call(() -> this.parse(reader));
    }

    @Override
    public ArgumentType<ObjectiveCriteria> toBrigadier() {
        // Must retain the context in order to call the correct parse method
        return new SerializableArgument.ContextfulBrigadierWrapper<>(this);
    }
}
