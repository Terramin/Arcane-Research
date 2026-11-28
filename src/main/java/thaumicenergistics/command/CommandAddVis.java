package thaumicenergistics.command;

// EN: Debug command migrated from 1.12 CommandBase to Brigadier.
// RU: Отладочная команда, перенесённая с CommandBase 1.12 на Brigadier.
// EN: NOTE(CMD-01): the old command was never registered; decide whether to keep it at all.
// RU: NOTE(CMD-01): старая команда никогда не регистрировалась; решить, нужна ли она.

import arcaneresearch.api.aura.AuraHelper;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import thaumicenergistics.ThaumicEnergistics;

@Mod.EventBusSubscriber(modid = ThaumicEnergistics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommandAddVis {
    private CommandAddVis() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("addvis")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", FloatArgumentType.floatArg())
                        .executes(CommandAddVis::addVis)));
    }

    private static int addVis(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        float amount = FloatArgumentType.getFloat(context, "amount");
        var source = context.getSource();
        AuraHelper.addVis(source.getLevel(), source.getPlayerOrException().blockPosition(), amount);
        source.sendSuccess(() -> Component.literal("Added " + amount + " vis to aura"), true);
        // EN: NOTE(CMD-01B): old command also targeted nearby aura nodes — not implemented.
        // RU: NOTE(CMD-01B): старая команда также воздействовала на ближайшие узлы ауры — не реализовано.
        return 1;
    }
}
