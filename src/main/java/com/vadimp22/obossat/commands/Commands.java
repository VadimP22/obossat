package com.vadimp22.obossat.commands;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

public final class Commands {
	private static final ObossatCommand OBOSSAT_COMMAND = new ObossatCommand();

	private Commands() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(net.minecraft.commands.Commands.literal("obossat")
				.requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
				.executes(OBOSSAT_COMMAND));
	}
}
