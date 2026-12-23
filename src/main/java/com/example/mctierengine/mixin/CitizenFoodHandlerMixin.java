package com.example.mctierengine.mixin;

import com.example.mctierengine.FoodHelper;
import com.minecolonies.api.entity.citizen.citizenhandlers.ICitizenFoodHandler;
import com.minecolonies.core.entity.citizen.citizenhandlers.CitizenFoodHandler;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Collection;

@Mixin(CitizenFoodHandler.class)
public abstract class CitizenFoodHandlerMixin {

    @Inject(method = "getFoodHappinessStats", at = @At("RETURN"), cancellable = true, remap = false)
    private void boostFoodStats(CallbackInfoReturnable<ICitizenFoodHandler.CitizenFoodStats> cir) {
        ICitizenFoodHandler.CitizenFoodStats original = cir.getReturnValue();
        int qualityCount = 0;

        ICitizenFoodHandler self = (ICitizenFoodHandler) (Object) this;
        Collection<Item> history = self.getLastEatenFoods();

        if (history != null) {
            for (Item item : history) {
                if (isQualityFood(item)) {
                    qualityCount++;
                }
            }
        }
        cir.setReturnValue(new ICitizenFoodHandler.CitizenFoodStats(original.diversity(), qualityCount));
    }

    private boolean isQualityFood(Item item) {
        ItemStack stack = new ItemStack(item);
        if (FoodHelper.isOurFood(stack)) return true;
        return item instanceof com.minecolonies.api.items.IMinecoloniesFoodItem;
    }
}