package net.errorcraft.itematic.world.item.equipment;

import net.errorcraft.itematic.world.action.context.ItemStackExchanger;
import net.minecraft.world.InteractionHand;

public class EquippableUtil {
    public static final ScopedValue<ItemStackExchanger> ON_EQUIP_ITEM_STACK_EXCHANGER = ScopedValue.newInstance();
    public static final ScopedValue<InteractionHand> ON_EQUIP_HAND = ScopedValue.newInstance();

    private EquippableUtil() {}
}
