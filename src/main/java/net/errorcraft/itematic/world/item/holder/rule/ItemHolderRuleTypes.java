package net.errorcraft.itematic.world.item.holder.rule;

import net.errorcraft.itematic.world.item.holder.rule.rules.FractionRule;
import net.errorcraft.itematic.world.item.holder.rule.rules.OccupancyHeldItemsWithPenaltyRule;
import net.errorcraft.itematic.world.item.holder.rule.rules.RejectRule;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class ItemHolderRuleTypes {
    private ItemHolderRuleTypes() {}

    public static void bootstrap(WritableRegistry<ItemHolderRule.Type<?>> registry) {
        Registry.register(registry, "reject", RejectRule.TYPE);
        Registry.register(registry, "occupancy_held_items_with_penalty", OccupancyHeldItemsWithPenaltyRule.TYPE);
        Registry.register(registry, "fraction", FractionRule.TYPE);
    }
}
