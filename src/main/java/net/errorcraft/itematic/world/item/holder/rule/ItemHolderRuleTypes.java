package net.errorcraft.itematic.world.item.holder.rule;

import net.errorcraft.itematic.world.item.holder.rule.rules.FractionRule;
import net.errorcraft.itematic.world.item.holder.rule.rules.OccupancyHeldItemsWithPenaltyRule;
import net.errorcraft.itematic.world.item.holder.rule.rules.RejectRule;
import net.minecraft.core.Registry;

public class ItemHolderRuleTypes {
    private ItemHolderRuleTypes() {}

    public static ItemHolderRule.Type<?> bootstrap(Registry<ItemHolderRule.Type<?>> registry) {
        Registry.register(registry, "reject", RejectRule.TYPE);
        Registry.register(registry, "occupancy_held_items_with_penalty", OccupancyHeldItemsWithPenaltyRule.TYPE);
        return Registry.register(registry, "fraction", FractionRule.TYPE);
    }
}
