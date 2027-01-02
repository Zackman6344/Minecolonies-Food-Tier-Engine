package com.example.mctierengine.mixin;

import com.example.mctierengine.FoodHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.minecolonies.core.client.gui.modules.building.RestaurantMenuModuleWindow$2")
public class RestaurantResourceTooltipMixin {

    /**
     * Optional: this redirect targets an older MineColonies GUI layout where the
     * resource list read the item's type via ItemStack.getItem(). Newer snapshots
     * (e.g. 1.1.1451) no longer make that call in $2.updateElement, so the
     * injection is skipped instead of failing startup.
     */
    @Redirect(
            method = "updateElement",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;",
                    ordinal = 1
            ),
            require = 0,
            remap = true
    )
    private Item proxyItemForResourceList(ItemStack stack) {
        return FoodHelper.getGuiItem(stack);
    }
}
