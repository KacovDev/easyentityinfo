package kacov.easyentityinfo;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.*;

public class EasyEntityInfoCommand {

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {

        dispatcher.register(literal("easyentityinfo")

            .then(literal("toggle").executes(ctx -> {
                EasyEntityInfoConfig.INSTANCE.enabled =
                        !EasyEntityInfoConfig.INSTANCE.enabled;
                EasyEntityInfoConfig.save();
                return 1;
            }))

            .then(literal("position")
                .then(argument("x", IntegerArgumentType.integer())
                .then(argument("y", IntegerArgumentType.integer())
                .executes(ctx -> {
                    EasyEntityInfoConfig.INSTANCE.guiX =
                            IntegerArgumentType.getInteger(ctx, "x");
                    EasyEntityInfoConfig.INSTANCE.guiY =
                            IntegerArgumentType.getInteger(ctx, "y");
                    EasyEntityInfoConfig.save();
                    return 1;
                }))))


            .then(literal("showitems")
                .then(argument("value", BoolArgumentType.bool()).executes(ctx -> {
                    EasyEntityInfoConfig.INSTANCE.showItems =
                            BoolArgumentType.getBool(ctx, "value");
                    EasyEntityInfoConfig.save();
                    return 1;
                })))

            .then(literal("showplayermodel")
                .then(argument("value", BoolArgumentType.bool()).executes(ctx -> {
                    EasyEntityInfoConfig.INSTANCE.showPlayerModel =
                            BoolArgumentType.getBool(ctx, "value");
                    EasyEntityInfoConfig.save();
                    return 1;
                })))

            .then(literal("showhealth")
                .then(argument("value", BoolArgumentType.bool()).executes(ctx -> {
                    EasyEntityInfoConfig.INSTANCE.showHealth =
                            BoolArgumentType.getBool(ctx, "value");
                    EasyEntityInfoConfig.save();
                    return 1;
                })))

            .then(literal("shownametag")
                .then(argument("value", BoolArgumentType.bool()).executes(ctx -> {
                    EasyEntityInfoConfig.INSTANCE.showNameTag =
                            BoolArgumentType.getBool(ctx, "value");
                    EasyEntityInfoConfig.save();
                    return 1;
                })))
        );
    }
}
