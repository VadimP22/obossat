package com.vadimp22.obossat;

import com.vadimp22.obossat.commands.Commands;
import com.vadimp22.obossat.effect.UrineStreamManager;
import com.vadimp22.obossat.particle.ObossatParticles;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Obossat implements ModInitializer {
	public static final String MOD_ID = "obossat";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Hello Fabric world!");
		ObossatParticles.register();
		ServerTickEvents.END_SERVER_TICK.register(UrineStreamManager::onEndServerTick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> UrineStreamManager.clear());
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> Commands.register(dispatcher));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
