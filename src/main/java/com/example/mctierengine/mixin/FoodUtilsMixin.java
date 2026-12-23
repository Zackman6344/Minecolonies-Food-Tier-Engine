package com.example.mctierengine.mixin;

import com.example.mctierengine.FoodHelper;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.util.FoodUtils;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodUtils.class)
public class FoodUtilsMixin {

    // Removed broken GUI injections (isFoodBuildingFood, etc.) because they don't exist in 1.21.
    // The GUI colors will be handled by RestaurantMenuMixin and RestaurantResourceMixin instead.

    // Keep the Saturation Fix
    @Inject(method = "getFoodValue", at = @At("HEAD"), cancellable = true, remap = false)
    private static void forceGoodFoodValue(ItemStack stack, FoodProperties food, double research, CallbackInfoReturnable<Double> cir) {
        try {
            if (food == null || stack.isEmpty()) return;

            if (FoodHelper.isOurFood(stack)) {
                // Use .nutrition() accessor for 1.21
                double value = (food.nutrition() * 1.0 * (1.0 + research)) / 1.2;
                cir.setReturnValue(value);
            }
        } catch (Throwable t) {}
    }

    @Redirect(
            method = {
                    "getBestFoodForCitizen",
                    "checkForFoodInBuilding"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/minecolonies/api/crafting/ItemStorage;getItem()Lnet/minecraft/world/item/Item;",
                    remap = false
            ),
            remap = false
    )
    private static Item redirectItemStorageCheck(ItemStorage storage) {
        return FoodHelper.getFakeItem(storage.getItemStack());
    }
}