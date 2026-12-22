package com.vadimp22.obossat.particle;

import com.vadimp22.obossat.Obossat;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ObossatParticles {
	public static final SimpleParticleType URINE = FabricParticleTypes.simple();

	private ObossatParticles() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Obossat.id("urine"), URINE);
	}
}
