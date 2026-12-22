package com.vadimp22.obossat.client;

import java.util.List;

import com.vadimp22.obossat.client.particle.UrineParticle;
import com.vadimp22.obossat.particle.ObossatParticles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class ObossatClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ParticleProviderRegistry.getInstance().register(
				ObossatParticles.URINE,
				sprites -> (options, level, x, y, z, xd, yd, zd, random) -> {
					List<TextureAtlasSprite> availableSprites =
							sprites == null ? null : sprites.getSprites();

					if (availableSprites == null || availableSprites.isEmpty()) {
						return null;
					}

					return new UrineParticle(level, x, y, z, xd, yd, zd, availableSprites.getFirst());
				}
		);
	}
}
