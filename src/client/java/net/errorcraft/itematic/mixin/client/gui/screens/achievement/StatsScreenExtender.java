package net.errorcraft.itematic.mixin.client.gui.screens.achievement;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.errorcraft.itematic.access.client.gui.screens.achievement.StatsScreenAccess;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.world.item.component.BlockPlacerComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@Mixin(StatsScreen.class)
public abstract class StatsScreenExtender implements StatsScreenAccess {
    @Shadow
    @Final
    private StatsCounter stats;

    @Override
    public StatsCounter itematic$stats() {
        return this.stats;
    }

    @Mixin(StatsScreen.ItemStatisticsList.class)
    @SuppressWarnings({
        "rawtypes",
        "unchecked"
    })
    public static class ItemStatisticsListExtender extends ContainerObjectSelectionList {
        @Shadow
        @Final
        private static List<StatType<Item>> ITEM_COLUMNS;

        @Shadow
        @Final
        private static List<StatType<Block>> BLOCK_COLUMNS;

        @Shadow
        @Final
        StatsScreen this$0;

        public ItemStatisticsListExtender(Minecraft minecraft, int width, int height, int y, int itemHeight) {
            super(minecraft, width, height, y, itemHeight);
        }

        @Inject(
            method = "<init>",
            at = @At(
                value = "INVOKE",
                target = "Lcom/google/common/collect/Sets;newIdentityHashSet()Ljava/util/Set;"
            )
        )
        private void storeItemsSet(StatsScreen statsScreen, Minecraft minecraft, CallbackInfo info, @Share("items") LocalRef<Set<Holder<Item>>> items) {
            if (minecraft.level == null) {
                items.set(Set.of());
            } else {
                items.set(this.entries(minecraft.level.registryAccess()));
            }
        }

        @Redirect(
            method = "<init>",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/core/DefaultedRegistry;iterator()Ljava/util/Iterator;"
            )
        )
        private <T> Iterator<T> iteratorUseEmptyIterator(DefaultedRegistry<T> instance) {
            return Collections.emptyIterator();
        }

        @Redirect(
            method = "<init>",
            at = @At(
                value = "INVOKE",
                target = "Ljava/util/Set;isEmpty()Z"
            )
        )
        private <T> boolean isEmptyUseHolderSet(Set<T> instance, @Share("items") LocalRef<Set<Holder<Item>>> items) {
            return items.get().isEmpty();
        }

        @Inject(
            method = "<init>",
            at = @At(
                value = "INVOKE",
                target = "Ljava/util/Set;iterator()Ljava/util/Iterator;"
            )
        )
        private void addEntries(StatsScreen statsScreen, Minecraft minecraft, CallbackInfo info, @Share("items") LocalRef<Set<Holder<Item>>> items) {
            for (Holder<Item> item : items.get()) {
                StatsScreen.ItemStatisticsList.ItemRow itemRow = StatsScreenAccessor.ItemStatisticsListAccessor.ItemRowAccessor.create((StatsScreen.ItemStatisticsList)(Object) this, null);
                itemRow.itematic$setItem(item);
                this.addEntry(itemRow);
            }
        }

        @Unique
        private Set<Holder<Item>> entries(RegistryAccess registries) {
            StatsCounter statHandler = this.this$0.itematic$stats();
            Set<Holder<Item>> entries = new HashSet<>();
            Registry<Item> items = registries.lookupOrThrow(Registries.ITEM);
            Registry<Block> blocks = registries.lookupOrThrow(Registries.BLOCK);
            for (Holder<Item> item : items.asHolderIdMap()) {
                for (StatType<Item> statType : ITEM_COLUMNS) {
                    if (this.hasNoStatFor(statType, item, statHandler)) {
                        continue;
                    }

                    entries.add(item);
                    break;
                }
            }

            for (Holder<Block> block : blocks.asHolderIdMap()) {
                for (StatType<Block> statType : BLOCK_COLUMNS) {
                    if (this.hasNoStatFor(statType, block, statHandler)) {
                        continue;
                    }

                    ResourceKey<Item> itemId = block.value().itematic$asItemId();
                    items.get(itemId).ifPresent(entries::add);
                    break;
                }
            }

            entries.removeIf(item -> item.is(BlockItemIds.AIR.item()));
            return entries;
        }

        @Unique
        private <T> boolean hasNoStatFor(StatType<T> statType, Holder<T> holder, StatsCounter statHandler) {
            if (!statType.itematic$contains(holder)) {
                return true;
            }

            return statHandler.getValue(statType.itematic$get(holder)) <= 0;
        }

        @Mixin(targets = "net/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRowComparator")
        public static class ItemRowComparatorExtender {
            @ModifyConstant(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                constant = @Constant(
                    classValue = BlockItem.class,
                    ordinal = 0
                )
            )
            private boolean instanceOfBlockItemForFirstItemUseDataComponent(Object reference, Class<BlockItem> clazz, @Local(name = "one", argsOnly = true) StatsScreen.ItemStatisticsList.ItemRow one, @Share("firstBlockPlacer") LocalRef<BlockPlacerComponent> firstBlockPlacerReference) {
                BlockPlacerComponent firstBlockPlacer = one.itematic$item()
                    .value()
                    .components()
                    .get(ItematicDataComponents.BLOCK_PLACER);
                if (firstBlockPlacer == null) {
                    return false;
                }

                firstBlockPlacerReference.set(firstBlockPlacer);
                return true;
            }

            @ModifyConstant(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                constant = @Constant(
                    classValue = BlockItem.class,
                    ordinal = 0
                ),
                slice = @Slice(
                    from = @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/world/item/BlockItem;getBlock()Lnet/minecraft/world/level/block/Block;"
                    )
                )
            )
            private boolean instanceOfBlockItemForSecondItemUseDataComponent(Object reference, Class<BlockItem> clazz, @Local(name = "two", argsOnly = true) StatsScreen.ItemStatisticsList.ItemRow two, @Share("secondBlockPlacer") LocalRef<BlockPlacerComponent> secondBlockPlacerReference) {
                BlockPlacerComponent secondBlockPlacer = two.itematic$item()
                    .value()
                    .components()
                    .get(ItematicDataComponents.BLOCK_PLACER);
                if (secondBlockPlacer == null) {
                    return false;
                }

                secondBlockPlacerReference.set(secondBlockPlacer);
                return true;
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;getItem()Lnet/minecraft/world/item/Item;"
                )
            )
            @Nullable
            private Item getItemUseNull(StatsScreen.ItemStatisticsList.ItemRow instance) {
                return null;
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BlockItem;getBlock()Lnet/minecraft/world/level/block/Block;"
                )
            )
            @Nullable
            private Block getBlockUseNull(BlockItem instance) {
                return null;
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/stats/StatsCounter;getValue(Lnet/minecraft/stats/StatType;Ljava/lang/Object;)I",
                    ordinal = 0
                ),
                slice = @Slice(
                    from = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;BLOCK_COLUMNS:Ljava/util/List;",
                        opcode = Opcodes.GETSTATIC
                    ),
                    to = @At(
                        value = "FIELD:LAST",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;sortColumn:Lnet/minecraft/stats/StatType;",
                        opcode = Opcodes.GETFIELD
                    )
                )
            )
            private <T> int getStatForFirstBlockUseDataComponent(StatsCounter instance, StatType<Block> type, T key, @Share("firstBlockPlacer") LocalRef<BlockPlacerComponent> firstBlockPlacerReference) {
                return instance.getValue(type.itematic$get(firstBlockPlacerReference.get().block().defaultBlock()));
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/stats/StatsCounter;getValue(Lnet/minecraft/stats/StatType;Ljava/lang/Object;)I",
                    ordinal = 1
                ),
                slice = @Slice(
                    from = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;BLOCK_COLUMNS:Ljava/util/List;",
                        opcode = Opcodes.GETSTATIC
                    ),
                    to = @At(
                        value = "FIELD:LAST",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;sortColumn:Lnet/minecraft/stats/StatType;",
                        opcode = Opcodes.GETFIELD
                    )
                )
            )
            private <T> int getStatForSecondBlockUseDataComponent(StatsCounter instance, StatType<Block> type, T key, @Share("secondBlockPlacer") LocalRef<BlockPlacerComponent> secondBlockPlacerReference) {
                return instance.getValue(type.itematic$get(secondBlockPlacerReference.get().block().defaultBlock()));
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/stats/StatsCounter;getValue(Lnet/minecraft/stats/StatType;Ljava/lang/Object;)I",
                    ordinal = 0
                ),
                slice = @Slice(
                    from = @At(
                        value = "FIELD:LAST",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;sortColumn:Lnet/minecraft/stats/StatType;",
                        opcode = Opcodes.GETFIELD
                    )
                )
            )
            private <T> int getStatForFirstItemUseHolder(StatsCounter instance, StatType<Item> type, T key, StatsScreen.ItemStatisticsList.ItemRow one) {
                return instance.getValue(type.itematic$get(one.itematic$item()));
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/stats/StatsCounter;getValue(Lnet/minecraft/stats/StatType;Ljava/lang/Object;)I",
                    ordinal = 1
                ),
                slice = @Slice(
                    from = @At(
                        value = "FIELD:LAST",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;sortColumn:Lnet/minecraft/stats/StatType;",
                        opcode = Opcodes.GETFIELD
                    )
                )
            )
            private <T> int getStatForSecondItemUseHolder(StatsCounter instance, StatType<Item> type, T key, @Local(name = "two", argsOnly = true) StatsScreen.ItemStatisticsList.ItemRow two) {
                return instance.getValue(type.itematic$get(two.itematic$item()));
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;getId(Lnet/minecraft/world/item/Item;)I"
                )
            )
            private int getRawIdReturnZero(Item item) {
                return 0;
            }

            @Redirect(
                method = "compare(Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;)I",
                at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Integer;compare(II)I",
                    ordinal = 0
                )
            )
            private int compareUseHolders(int x, int y, StatsScreen.ItemStatisticsList.ItemRow one, StatsScreen.ItemStatisticsList.ItemRow two) {
                return one.itematic$item().compareTo(two.itematic$item());
            }
        }

        @Mixin(StatsScreen.ItemStatisticsList.ItemRow.class)
        public static class ItemRowExtender implements ItemStatisticsListAccess.ItemRowAccess {
            @Shadow
            @Final
            private StatsScreen.ItemStatisticsList.ItemRow.ItemRowWidget itemRowWidget;

            @Unique
            private Holder<Item> item;

            @Redirect(
                method = "<init>",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;getDefaultInstance()Lnet/minecraft/world/item/ItemStack;"
                )
            )
            private ItemStack useEmptyStack(Item instance) {
                return ItemStack.EMPTY;
            }

            @ModifyConstant(
                method = "extractContent",
                constant = @Constant(
                    classValue = BlockItem.class,
                    ordinal = 0
                )
            )
            private boolean instanceOfBlockItemUseDataComponent(Object reference, Class<BlockItem> clazz, @Share("blockPlacer") LocalRef<BlockPlacerComponent> blockPlacerReference) {
                BlockPlacerComponent blockPlacer = this.item.value()
                    .components()
                    .get(ItematicDataComponents.BLOCK_PLACER);
                if (blockPlacer == null) {
                    return false;
                }

                blockPlacerReference.set(blockPlacer);
                return true;
            }

            @Redirect(
                method = "extractContent",
                at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList$ItemRow;item:Lnet/minecraft/world/item/Item;",
                    opcode = Opcodes.GETFIELD
                )
            )
            @Nullable
            private Item getItemUseNull(StatsScreen.ItemStatisticsList.ItemRow instance) {
                return null;
            }

            @Redirect(
                method = "extractContent",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BlockItem;getBlock()Lnet/minecraft/world/level/block/Block;"
                )
            )
            @Nullable
            private Block getBlockUseNull(BlockItem instance) {
                return null;
            }

            @Redirect(
                method = "extractContent",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/stats/StatType;get(Ljava/lang/Object;)Lnet/minecraft/stats/Stat;",
                    ordinal = 0
                ),
                slice = @Slice(
                    from = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;BLOCK_COLUMNS:Ljava/util/List;",
                        opcode = Opcodes.GETSTATIC
                    )
                )
            )
            private <T> Stat<Block> getStatUseHolder(StatType<Block> instance, T argument, @Share("blockPlacer") LocalRef<BlockPlacerComponent> blockPlacerReference) {
                return instance.itematic$get(blockPlacerReference.get().block().defaultBlock());
            }

            @Redirect(
                method = "extractContent",
                at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/stats/StatType;get(Ljava/lang/Object;)Lnet/minecraft/stats/Stat;",
                    ordinal = 0
                ),
                slice = @Slice(
                    from = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen$ItemStatisticsList;ITEM_COLUMNS:Ljava/util/List;",
                        opcode = Opcodes.GETSTATIC
                    )
                )
            )
            private <T> Stat<Item> getStatUseHolder(StatType<Item> instance, T argument) {
                return instance.itematic$get(this.item);
            }

            @Override
            public Holder<Item> itematic$item() {
                return this.item;
            }

            @Override
            public void itematic$setItem(Holder<Item> item) {
                this.item = item;
                this.itemRowWidget.itematic$setStack(new ItemStack(item));
            }
        }
    }
}
