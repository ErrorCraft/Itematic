package net.errorcraft.itematic.world.item.placement.block.picker;

import net.errorcraft.itematic.world.item.placement.block.picker.pickers.AttachedToSide;
import net.errorcraft.itematic.world.item.placement.block.picker.pickers.Simple;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class BlockPickerTypes {
    private BlockPickerTypes() {}

    public static void bootstrap(WritableRegistry<BlockPicker.Type<?>> registry) {
        Registry.register(registry, "simple", Simple.TYPE);
        Registry.register(registry, "attached_to_side", AttachedToSide.TYPE);
    }
}
