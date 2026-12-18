package net.errorcraft.itematic.world.item;

import net.errorcraft.itematic.world.action.ActionEventMap;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class ItemEvents {
    public static final ItemEvent USE = new ItemEvent();
    public static final ItemEvent STOPPED_USING = new ItemEvent();
    public static final ItemEvent FINISHED_USING = new ItemEvent();
    public static final ItemEvent BEFORE_USE_ON_BLOCK = new ItemEvent();
    public static final ItemEvent USE_ON_BLOCK = new ItemEvent();
    public static final ItemEvent BROKE_BLOCK = new ItemEvent();
    public static final ItemEvent BEFORE_USE_ON_ENTITY = new ItemEvent();
    public static final ItemEvent USE_ON_ENTITY = new ItemEvent();
    public static final ItemEvent HIT_ENTITY = new ItemEvent();
    public static final ItemEvent EAT_ITEM = new ItemEvent();
    public static final ItemEvent PLACED_BLOCK = new ItemEvent();
    public static final ItemEvent TRANSFORMED_BLOCK = new ItemEvent();
    public static final ItemEvent DAMAGE_ITEM = new ItemEvent();
    public static final ItemEvent BREAK_ITEM = new ItemEvent();
    public static final ItemEvent USE_TOOL = new ItemEvent();
    public static final ItemEvent SPAWN_ENTITY = new ItemEvent();
    public static final ItemEvent USE_WEAPON = new ItemEvent();
    public static final ItemEvent EQUIP_ITEM = new ItemEvent();
    public static final ItemEvent CONSUME_ITEM = new ItemEvent();
    public static final ItemEvent THROW_PROJECTILE = new ItemEvent();
    public static final ItemEvent BEFORE_DEATH_HOLDER = new ItemEvent();

    private ItemEvents() {}

    public static ActionEventMap.Builder<ItemEvent> mapBuilder() {
        return ActionEventMap.builder();
    }

    public static void bootstrap(WritableRegistry<ItemEvent> registry) {
        Registry.register(registry, "use", USE);
        Registry.register(registry, "stopped_using", STOPPED_USING);
        Registry.register(registry, "finished_using", FINISHED_USING);
        Registry.register(registry, "before_use_on_block", BEFORE_USE_ON_BLOCK);
        Registry.register(registry, "use_on_block", USE_ON_BLOCK);
        Registry.register(registry, "broke_block", BROKE_BLOCK);
        Registry.register(registry, "before_use_on_entity", BEFORE_USE_ON_ENTITY);
        Registry.register(registry, "use_on_entity", USE_ON_ENTITY);
        Registry.register(registry, "hit_entity", HIT_ENTITY);
        Registry.register(registry, "eat_item", EAT_ITEM);
        Registry.register(registry, "placed_block", PLACED_BLOCK);
        Registry.register(registry, "transformed_block", TRANSFORMED_BLOCK);
        Registry.register(registry, "damage_item", DAMAGE_ITEM);
        Registry.register(registry, "break_item", BREAK_ITEM);
        Registry.register(registry, "use_tool", USE_TOOL);
        Registry.register(registry, "spawn_entity", SPAWN_ENTITY);
        Registry.register(registry, "use_weapon", USE_WEAPON);
        Registry.register(registry, "equip_item", EQUIP_ITEM);
        Registry.register(registry, "consume_item", CONSUME_ITEM);
        Registry.register(registry, "throw_projectile", THROW_PROJECTILE);
        Registry.register(registry, "before_death_holder", BEFORE_DEATH_HOLDER);
    }
}
