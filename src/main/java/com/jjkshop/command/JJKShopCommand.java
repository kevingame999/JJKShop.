package com.jjkshop.command;

import com.jjkshop.economy.Economy;
import com.jjkshop.shop.ShopManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

public final class JJKShopCommand {

    private JJKShopCommand() {
    }

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("jjkshop")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ctx -> apply(ctx, false)))))
                .then(Commands.literal("set")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(ctx -> apply(ctx, true)))))
                .then(Commands.literal("restock")
                        .executes(ctx -> {
                            ShopManager.get().restock(ctx.getSource().getServer());
                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("command.jjkshop.restocked"), true);
                            return 1;
                        })));
    }

    private static int apply(CommandContext<CommandSourceStack> ctx, boolean absolute) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");

        if (absolute) {
            Economy.setCoins(target, amount);
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("command.jjkshop.set", amount, target.getDisplayName()), true);
        } else {
            Economy.addCoins(target, amount);
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("command.jjkshop.give", amount, target.getDisplayName()), true);
        }
        return amount;
    }
}
