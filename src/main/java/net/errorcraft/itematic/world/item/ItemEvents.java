package net.errorcraft.itematic.world.item;

import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.world.action.event.CancellableEventEntry;
import net.errorcraft.itematic.world.action.event.EventEntry;
import net.errorcraft.itematic.world.action.event.NormalEventEntry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;

import java.util.function.UnaryOperator;

public class ItemEvents {
    public static final DataComponentType<NormalEventEntry> USE = registerNormal("use");
    public static final DataComponentType<NormalEventEntry> STOPPED_USING = registerNormal("stopped_using");
    public static final DataComponentType<NormalEventEntry> FINISHED_USING = registerNormal("finished_using");
    public static final DataComponentType<CancellableEventEntry> BEFORE_USE_ON_BLOCK = registerCancellable("before_use_on_block");
    public static final DataComponentType<NormalEventEntry> USE_ON_BLOCK = registerNormal("use_on_block");
    public static final DataComponentType<NormalEventEntry> BROKE_BLOCK = registerNormal("broke_block");
    public static final DataComponentType<CancellableEventEntry> BEFORE_USE_ON_ENTITY = registerCancellable("before_use_on_entity");
    public static final DataComponentType<NormalEventEntry> USE_ON_ENTITY = registerNormal("use_on_entity");
    public static final DataComponentType<NormalEventEntry> HIT_ENTITY = registerNormal("hit_entity");
    public static final DataComponentType<NormalEventEntry> EAT_ITEM = registerNormal("eat_item");
    public static final DataComponentType<NormalEventEntry> PLACED_BLOCK = registerNormal("placed_block");
    public static final DataComponentType<NormalEventEntry> TRANSFORMED_BLOCK = registerNormal("transformed_block");
    public static final DataComponentType<NormalEventEntry> DAMAGE_ITEM = registerNormal("damage_item");
    public static final DataComponentType<NormalEventEntry> BREAK_ITEM = registerNormal("break_item");
    public static final DataComponentType<NormalEventEntry> USE_TOOL = registerNormal("use_tool");
    public static final DataComponentType<NormalEventEntry> SPAWN_ENTITY = registerNormal("spawn_entity");
    public static final DataComponentType<NormalEventEntry> USE_WEAPON = registerNormal("use_weapon");
    public static final DataComponentType<NormalEventEntry> EQUIP_ITEM = registerNormal("equip_item");
    public static final DataComponentType<NormalEventEntry> CONSUME_ITEM = registerNormal("consume_item");
    public static final DataComponentType<NormalEventEntry> THROW_PROJECTILE = registerNormal("throw_projectile");
    public static final DataComponentType<NormalEventEntry> BEFORE_DEATH_HOLDER = registerNormal("before_death_holder");

    private ItemEvents() {}

    public static void init() {}

    private static DataComponentType<NormalEventEntry> registerNormal(String id) {
        return register(id, builder -> builder.persistent(NormalEventEntry.CODEC));
    }

    private static DataComponentType<CancellableEventEntry> registerCancellable(String id) {
        return register(id, builder -> builder.persistent(CancellableEventEntry.CODEC));
    }

    private static <T extends EventEntry> DataComponentType<T> register(String id, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(
            ItematicBuiltInRegistries.ITEM_EVENT,
            id,
            builder.apply(DataComponentType.builder()).build()
        );
    }
}
