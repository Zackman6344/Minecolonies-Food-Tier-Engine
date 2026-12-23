package com.example.mctierengine;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class DumpFoodsCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("mctier").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("dumpfoods")
                                .executes(ctx -> dump(ctx, ""))
                                .then(Commands.argument("modIds", StringArgumentType.greedyString())
                                        .executes(ctx -> dump(ctx, StringArgumentType.getString(ctx, "modIds"))))));
    }

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static int dump(CommandContext<CommandSourceStack> ctx, String modIdsArg) {
        Set<String> filter = parseFilter(modIdsArg);

        String timestamp = LocalDateTime.now().format(TS);
        String filterPart = filter.isEmpty()
                ? "all"
                : String.join("-", new TreeSet<>(filter));
        String fileName = "mctier_foods_" + timestamp + "_" + filterPart + ".csv";
        Path file = ctx.getSource().getServer().getServerDirectory().resolve(fileName);
        List<String> lines = new ArrayList<>();
        lines.add("mod_id,item_id,nutrition,saturation,current_tier");

        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) continue;
            if (!filter.isEmpty() && !filter.contains(id.getNamespace())) continue;

            FoodProperties food = item.components().get(DataComponents.FOOD);
            if (food == null) continue;

            ItemStack stack = new ItemStack(item);
            String tier = FoodHelper.isTier3(stack) ? "3"
                    : FoodHelper.isTier2(stack) ? "2"
                    : FoodHelper.isTier1(stack) ? "1"
                    : "none";

            lines.add(String.format("%s,%s,%d,%.2f,%s",
                    id.getNamespace(), id, food.nutrition(), food.saturation(), tier));
            count++;
        }

        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
            final int finalCount = count;
            final Path finalFile = file;
            ctx.getSource().sendSuccess(() -> Component.literal(
                    "[mctier] Dumped " + finalCount + " foods to " + finalFile.toAbsolutePath()), false);
        } catch (IOException e) {
            ctx.getSource().sendFailure(Component.literal("[mctier] Failed to write CSV: " + e.getMessage()));
            return 0;
        }
        return count;
    }

    private static Set<String> parseFilter(String arg) {
        Set<String> out = new HashSet<>();
        if (arg != null && !arg.isBlank()) {
            for (String s : arg.split("[\\s,]+")) {
                if (!s.isBlank()) out.add(s.trim());
            }
        }
        return out;
    }
}
