package com.example.mctierengine;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.Registries;

public class FoodHelper {

    // Define Tags
    private static final TagKey<Item> TIER_1_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("mctier", "tier_1"));
    private static final TagKey<Item> TIER_2_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("mctier", "tier_2"));
    private static final TagKey<Item> TIER_3_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("mctier", "tier_3"));

    /**
     * General check: Is this one of our compatible items?
     */
    public static boolean isOurFood(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.has(DataComponents.FOOD) &&
                (stack.is(TIER_1_TAG) || stack.is(TIER_2_TAG) || stack.is(TIER_3_TAG));
    }

    // --- GUI STRATEGY (Fake Items) ---
    public static Item getGuiItem(ItemStack stack) {
        return getFakeItem(stack);
    }

    public static Item getFakeItem(ItemStack stack) {
        if (stack.is(TIER_3_TAG)) return getModItemOrFallback("minecolonies:hand_pie", Items.GOLDEN_CARROT);
        if (stack.is(TIER_2_TAG)) return getModItemOrFallback("minecolonies:manchet_bread", Items.COOKED_BEEF);
        if (stack.is(TIER_1_TAG)) return getModItemOrFallback("minecolonies:cheddar_cheese", Items.BREAD);

        return stack.getItem();
    }

    private static Item getModItemOrFallback(String id, Item fallback) {
        ResourceLocation loc = ResourceLocation.tryParse(id);
        if (loc == null) return fallback;
        Item item = BuiltInRegistries.ITEM.get(loc);
        if (item == Items.AIR) return fallback;
        return item;
    }

    // --- LOGIC STRATEGY (Direct Checks for Mixins) ---
    // These were missing, causing your crash!
    public static boolean isTier3(ItemStack stack) { return stack.is(TIER_3_TAG); }
    public static boolean isTier2(ItemStack stack) { return stack.is(TIER_2_TAG); }
    public static boolean isTier1(ItemStack stack) { return stack.is(TIER_1_TAG); }
}