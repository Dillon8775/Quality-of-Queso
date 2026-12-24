package net.dillon.qualityofqueso.command;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.dillon.dillonlib.command.ClientCommandFeedback;
import net.dillon.dillonlib.task.ClientTasks;
import net.dillon.qualityofqueso.sound.OtherSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;

import java.net.URI;
import java.util.function.Function;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.sound.ModSoundEvents.getSoundFromRegistration;
import static net.dillon.qualityofqueso.util.data.CustomItemGroup.filePath;

/**
 * The command to open the custom item groups file.
 */
public class QuesoCustomItemGroupsCommand {

    /**
     * Executes the command.
     */
    public static void execute() {
        if (!modEnabled()) {
            return;
        }

        Blaze3D.openPath(filePath());

        LocalPlayer player = getLocalPlayer();
        if (player == null) {
            return;
        }

        player.sendSystemMessage(Component.translatable("qualityofqueso.custom_item_groups_command")
                .withStyle(ChatFormatting.GREEN)
                .withStyle(
                        Style.EMPTY
                                .withHoverEvent(
                                        new HoverEvent.ShowText(Component.translatable("qualityofqueso.custom_item_groups_command.open_file"))
                                )
                                .withClickEvent(
                                        new ClickEvent.OpenFile(filePath())
                                )
                )
        );

        player.sendSystemMessage(
                Component.translatable("qualityofqueso.custom_item_groups_command.help")
                        .withStyle(ChatFormatting.GOLD)
                        .withStyle(
                                Style.EMPTY
                                        .withHoverEvent(
                                                new HoverEvent.ShowText(Component.translatable("qualityofqueso.custom_item_groups_command.help.tooltip"))
                                        )
                                        .withClickEvent(
                                                new ClickEvent.OpenUrl(URI.create("https://www.gamergeeks.net/apps/minecraft/give-command-generator"))
                                        )
                        )
        );

        player.sendSystemMessage(
                Component.translatable("qualityofqueso.custom_item_groups_command.restart_required")
                        .withStyle(ChatFormatting.RED)
        );

        ClientTasks.playLocalSoundToLocalPlayer(getSoundFromRegistration(OtherSoundEvents.FILE_OPENED.sound()), 0.2F, 1.0F);
    }

    /**
     * @return the {@code /quesocustomitemgroups} command.
     */
    public static <S> LiteralArgumentBuilder<S> create(Function<S, ClientCommandFeedback> feedback) {
        return LiteralArgumentBuilder.<S>literal("queso_custom_item_groups")
                .executes(context -> {
                    execute();
                    return 1;
                });
    }
}