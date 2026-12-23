package com.example.mctierengine.mixin;

import com.example.mctierengine.FoodHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.minecolonies.core.client.gui.modules.building.RestaurantMenuModuleWindow$1")
public class RestaurantTooltipMixin {

    @Redirect(
            method = "updateElement",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"),
            remap = true
    )
    private Item proxyItemForTooltip(ItemStack stack) {
        return FoodHelper.getGuiItem(stack);
    }
}
