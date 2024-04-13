package com.nyfaria.newnpcmod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class FlightSpeedCommand {
    public static void register(CommandDispatcher<CommandSourceStack> pDispatcher) {
        pDispatcher.register(Commands.literal("flightspeed").requires((p_137812_) -> {
                    return p_137812_.hasPermission(2);
                }).then(Commands.argument("number", DoubleArgumentType.doubleArg())
                        .executes(ctx -> {
                            double speed = DoubleArgumentType.getDouble(ctx, "number");
                            ctx.getSource().getPlayerOrException().getAbilities().setFlyingSpeed((float) speed * 0.05f);
                            ctx.getSource().getPlayerOrException().onUpdateAbilities();
                            return 1;
                        })
                )
        );
    }
}
