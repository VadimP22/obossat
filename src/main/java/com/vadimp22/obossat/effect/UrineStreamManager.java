package com.vadimp22.obossat.effect;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import com.vadimp22.obossat.particle.ObossatParticles;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class UrineStreamManager {
	public static final int DURATION_TICKS = 200;
	private static final int PARTICLES_PER_TICK = 2;
	private static final double BASE_SPEED = 0.55D;
	private static final double SPREAD = 0.035D;
	private static final double PELVIS_HEIGHT_FACTOR = 0.5D;
	private static final double FORWARD_MARGIN = 0.05D;

	private static final Map<UUID, ActiveStream> ACTIVE_STREAMS = new HashMap<>();

	private UrineStreamManager() {
	}

	public static void start(ServerPlayer player) {
		ACTIVE_STREAMS.put(player.getUUID(), new ActiveStream(player));
	}

	public static void clear() {
		ACTIVE_STREAMS.clear();
	}

	public static void onEndServerTick(MinecraftServer server) {
		if (ACTIVE_STREAMS.isEmpty()) {
			return;
		}

		Iterator<Map.Entry<UUID, ActiveStream>> iterator = ACTIVE_STREAMS.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, ActiveStream> entry = iterator.next();
			ActiveStream stream = entry.getValue();
			ServerPlayer currentPlayer = server.getPlayerList().getPlayer(entry.getKey());

			if (currentPlayer == null
					|| currentPlayer != stream.player
					|| currentPlayer.isRemoved()
					|| !currentPlayer.isAlive()) {
				iterator.remove();
				continue;
			}

			emitStream(currentPlayer);

			stream.remainingTicks--;
			if (stream.remainingTicks <= 0) {
				iterator.remove();
			}
		}
	}

	private static void emitStream(ServerPlayer player) {
		ServerLevel level = player.level();
		Vec3 base = player.position();
		double yawRadians = Math.toRadians(player.getYRot());
		double horizontalX = -Math.sin(yawRadians);
		double horizontalZ = Math.cos(yawRadians);
		double forwardOffset = player.getBbWidth() * 0.5D + FORWARD_MARGIN;
		double originX = base.x + horizontalX * forwardOffset;
		double originY = base.y + player.getBbHeight() * PELVIS_HEIGHT_FACTOR;
		double originZ = base.z + horizontalZ * forwardOffset;
		Vec3 look = player.getViewVector(1.0F).normalize();
		RandomSource random = level.getRandom();

		for (int i = 0; i < PARTICLES_PER_TICK; i++) {
			double vx = look.x * BASE_SPEED + randomJitter(random);
			double vy = look.y * BASE_SPEED + randomJitter(random);
			double vz = look.z * BASE_SPEED + randomJitter(random);
			level.sendParticles(
					ObossatParticles.URINE,
					originX, originY, originZ,
					0,
					vx, vy, vz,
					1.0D
			);
		}
	}

	private static double randomJitter(RandomSource random) {
		return (random.nextDouble() * 2.0D - 1.0D) * SPREAD;
	}

	private static final class ActiveStream {
		private final ServerPlayer player;
		private int remainingTicks;

		private ActiveStream(ServerPlayer player) {
			this.player = player;
			this.remainingTicks = DURATION_TICKS;
		}
	}
}
