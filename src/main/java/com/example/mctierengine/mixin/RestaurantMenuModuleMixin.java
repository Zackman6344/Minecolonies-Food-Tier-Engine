package com.example.mctierengine.mixin;

import com.example.mctierengine.FoodHelper;
import com.minecolonies.core.colony.buildings.modules.RestaurantMenuModule;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

@Mixin(RestaurantMenuModule.class)
public class RestaurantMenuModuleMixin {

    @Redirect(
            method = "addMenuItem",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z",
                    remap = false
            ),
            remap = false
    )
    private boolean bypassEdibleCheck(Predicate<ItemStack> predicate, Object itemObj) {
        try {
            ItemStack stack = (ItemStack) itemObj;
            if (FoodHelper.isOurFood(stack)) {
                return true;
            }
        } catch (Throwable t) {
        }
        return predicate.test((ItemStack) itemObj);
    }
}
