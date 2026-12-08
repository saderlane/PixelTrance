package net.saderlane.pixeltrance.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.saderlane.pixeltrance.hypno.HypnoData;
import net.saderlane.pixeltrance.networking.packet.SuggestionS2C;

import java.util.Optional;

public class SuggestCommand {

    private static int DURATION = 120;

    public SuggestCommand(CommandDispatcher<CommandSourceStack> dispatcher) {

        // /suggest
        dispatcher.register(Commands.literal("suggest")
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(this::cmdSuggestSubliminal)
                        )
                )
        );



    }

    private int cmdSuggestSubliminal(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        // Get player who called the suggestion
        ServerPlayer player = context.getSource().getPlayerOrException();
        // Get the target being suggested
        ServerPlayer target = EntityArgument.getPlayer(context, "target");
        // Get suggestion message
        String message = StringArgumentType.getString(context, "message");

        boolean isInfluencer = Optional.of(player.getUUID()).equals(HypnoData.getInfluencerUUID(target)); // Is the player UUID == influencer ID of the subject
        boolean targetHypnotized = HypnoData.getTrance(target) >= HypnoData.MAX; // Is the target at max hypnosis

        String targetName = target.getName().getString(); // variable for the name cause i got tired of typing it out

        if (isInfluencer) {
            if (targetHypnotized) {
                context.getSource().sendSuccess(() ->
                        Component.literal(targetName + " hears " + message), false);
                PacketDistributor.sendToPlayer(target, new SuggestionS2C(message, DURATION));
                return 1;
            }
            else {
                context.getSource().sendFailure(Component.literal(targetName + " heard nothing: Trance not completed."));
                return 0;
            }
        }
        else {
            context.getSource().sendFailure(Component.literal(targetName + " heard nothing: Subject not hypnotized."));
            return 0;
        }
    }
}
