package net.errorcraft.itematic.world.item.placement.block.picker;

import net.errorcraft.itematic.world.item.placement.block.picker.pickers.AttachedToSide;
import net.errorcraft.itematic.world.item.placement.block.picker.pickers.Simple;
import net.minecraft.core.Registry;

public class BlockPickerTypes {
    private BlockPickerTypes() {}

    public static BlockPicker.Type<?> bootstrap(Registry<BlockPicker.Type<?>> registry) {
        Registry.register(registry, "simple", Simple.TYPE);
        return Registry.register(registry, "attached_to_side", AttachedToSide.TYPE);
    }
}
