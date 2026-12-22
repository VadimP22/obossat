package com.vadimp22.obossat.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class UrineParticle extends SingleQuadParticle {
	private static final float GRAVITY = 1.0F;
	private static final float FRICTION = 0.98F;
	private static final int MIN_LIFETIME = 20;
	private static final int LIFETIME_VARIATION = 5;
	private static final float SIZE = 0.12F;
	private static final float RED = 1.0F;
	private static final float GREEN = 0.85F;
	private static final float BLUE = 0.10F;

	public UrineParticle(ClientLevel level, double x, double y, double z,
			double xd, double yd, double zd, TextureAtlasSprite sprite) {
		super(level, x, y, z, sprite);
		this.xd = xd;
		this.yd = yd;
		this.zd = zd;
		this.gravity = GRAVITY;
		this.friction = FRICTION;
		this.hasPhysics = true;
		this.lifetime = MIN_LIFETIME + this.random.nextInt(LIFETIME_VARIATION);
		this.quadSize = SIZE;
		this.setColor(RED, GREEN, BLUE);
	}

	@Override
	protected SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.OPAQUE;
	}
}
