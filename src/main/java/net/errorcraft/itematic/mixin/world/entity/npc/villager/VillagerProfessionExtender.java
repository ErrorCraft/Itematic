package net.errorcraft.itematic.mixin.world.entity.npc.villager;

import com.google.common.collect.ImmutableSet;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.errorcraft.itematic.access.world.entity.npc.villager.VillagerProfessionAccess;
import net.errorcraft.itematic.tags.ItematicItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VillagerProfession.class)
public class VillagerProfessionExtender implements VillagerProfessionAccess {
    @Unique
    @Nullable
    private TagKey<Item> gatherableItems;

    @ModifyExpressionValue(
        method = "register(Lnet/minecraft/core/WritableRegistry;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lcom/google/common/collect/ImmutableSet;Lcom/google/common/collect/ImmutableSet;Lnet/minecraft/sounds/SoundEvent;Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;)V",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/network/chat/Component;Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lcom/google/common/collect/ImmutableSet;Lcom/google/common/collect/ImmutableSet;Lnet/minecraft/sounds/SoundEvent;Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;)Lnet/minecraft/world/entity/npc/villager/VillagerProfession;"
        )
    )
    private static VillagerProfession setGatherableItemsTag(VillagerProfession original, @Local(name = "requestedItems", argsOnly = true) ImmutableSet<Item> requestedItems) {
        if (!requestedItems.isEmpty()) {
            original.itematic$setGatherableItems(ItematicItemTags.FARMER_VILLAGER_GATHERABLE_ITEMS);
        }

        return original;
    }

    @Override
    public @Nullable TagKey<Item> itematic$gatherableItems() {
        return this.gatherableItems;
    }

    @Override
    public void itematic$setGatherableItems(TagKey<Item> gatherableItems) {
        this.gatherableItems = gatherableItems;
    }
}
