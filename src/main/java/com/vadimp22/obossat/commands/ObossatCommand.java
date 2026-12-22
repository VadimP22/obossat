package com.vadimp22.obossat.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.vadimp22.obossat.effect.UrineStreamManager;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ObossatCommand implements Command<CommandSourceStack> {
	@Override
	public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();

		if (player == null) {
			source.sendFailure(Component.literal("Только игрок может выполнить /obossat."));
			return 0;
		}

		UrineStreamManager.start(player);
		return Command.SINGLE_SUCCESS;
	}
}
