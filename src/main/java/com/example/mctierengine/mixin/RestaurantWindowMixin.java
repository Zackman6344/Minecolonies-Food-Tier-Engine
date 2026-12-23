package com.example.mctierengine.mixin;

import com.example.mctierengine.FoodHelper;
import com.minecolonies.api.crafting.ItemStorage;
import com.minecolonies.api.items.IMinecoloniesFoodItem;
import com.minecolonies.core.client.gui.modules.building.RestaurantMenuModuleWindow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Mixin(RestaurantMenuModuleWindow.class)
public class RestaurantWindowMixin {

    @Redirect(
            method = "updateStockList",
            at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/crafting/ItemStorage;getItem()Lnet/minecraft/world/item/Item;"),
            remap = false
    )
    private Item redirectWarningCheck(ItemStorage storage) {
        return FoodHelper.getGuiItem(storage.getItemStack());
    }

    @Redirect(
            method = "applySorting",
            at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"),
            remap = false
    )
    private void hijackSorting(List<ItemStorage> list, Comparator<ItemStorage> originalComparator) {
        list.sort((o1, o2) -> {
            Item item1 = FoodHelper.getGuiItem(o1.getItemStack());
            Item item2 = FoodHelper.getGuiItem(o2.getItemStack());

            int score1 = item1 instanceof IMinecoloniesFoodItem f1 ? f1.getTier() * -100 : -getNutrition(o1.getItemStack());
            int score2 = item2 instanceof IMinecoloniesFoodItem f2 ? f2.getTier() * -100 : -getNutrition(o2.getItemStack());

            int scoreComparison = Integer.compare(score1, score2);
            if (scoreComparison != 0) {
                return scoreComparison;
            }

            return o1.getItemStack().getHoverName().getString().toLowerCase(Locale.US)
                    .compareTo(o2.getItemStack().getHoverName().getString().toLowerCase(Locale.US));
        });
    }

    private int getNutrition(ItemStack stack) {
        var foodProps = stack.getFoodProperties(null);
        return foodProps != null ? foodProps.nutrition() : 0;
    }
}
