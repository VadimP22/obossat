package com.vadimp22.obossat.effect;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class UrineStreamManager {
	public static final int DURATION_TICKS = 200;
	private static final int DROPLETS_PER_TICK = 1;
	private static final int MAX_DROPLET_AGE = 60;
	private static final double BASE_SPEED = 0.3D;
	private static final double GRAVITY = 0.04D;
	private static final double FRICTION = 0.98D;
	private static final double SPREAD = 0.035D;
	private static final double POSITION_JITTER = 0.015D;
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

			ServerLevel level = currentPlayer.level();
			updateDroplets(level, currentPlayer, stream);

			if (stream.remainingTicks > 0) {
				emitDroplets(level, currentPlayer, stream);
				stream.remainingTicks--;
			}

			if (stream.remainingTicks <= 0 && stream.droplets.isEmpty()) {
				iterator.remove();
			}
		}
	}

	private static void emitDroplets(ServerLevel level, ServerPlayer player, ActiveStream stream) {
		Vec3 origin = streamOrigin(player);
		Vec3 look = player.getViewVector(1.0F).normalize();
		RandomSource random = level.getRandom();

		for (int i = 0; i < DROPLETS_PER_TICK; i++) {
			Vec3 velocity = new Vec3(
					look.x * BASE_SPEED + randomJitter(random, SPREAD),
					look.y * BASE_SPEED + randomJitter(random, SPREAD),
					look.z * BASE_SPEED + randomJitter(random, SPREAD)
			);
			stream.droplets.add(new Droplet(origin, velocity));
			spawnHoney(level, origin);
		}
	}

	private static void updateDroplets(ServerLevel level, ServerPlayer player, ActiveStream stream) {
		if (stream.droplets.isEmpty()) {
			return;
		}

		Iterator<Droplet> iterator = stream.droplets.iterator();
		while (iterator.hasNext()) {
			Droplet droplet = iterator.next();
			droplet.velocity = droplet.velocity.add(0.0D, -GRAVITY, 0.0D);
			Vec3 nextPos = droplet.pos.add(droplet.velocity);

			BlockHitResult hit = level.clip(new ClipContext(
					droplet.pos, nextPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			if (hit.getType() != HitResult.Type.MISS) {
				iterator.remove();
				continue;
			}

			droplet.pos = nextPos;
			droplet.velocity = droplet.velocity.scale(FRICTION);
			droplet.age++;
			spawnHoney(level, droplet.pos);

			if (droplet.age >= MAX_DROPLET_AGE) {
				iterator.remove();
			}
		}
	}

	private static void spawnHoney(ServerLevel level, Vec3 position) {
		RandomSource random = level.getRandom();
		double x = position.x + randomJitter(random, POSITION_JITTER);
		double y = position.y + randomJitter(random, POSITION_JITTER);
		double z = position.z + randomJitter(random, POSITION_JITTER);

		level.sendParticles(
				ParticleTypes.FALLING_HONEY,
				x, y, z,
				0,
				0.0D, 0.0D, 0.0D,
				0.0D
		);
	}

	private static Vec3 streamOrigin(ServerPlayer player) {
		Vec3 base = player.position();
		double yawRadians = Math.toRadians(player.getYRot());
		double horizontalX = -Math.sin(yawRadians);
		double horizontalZ = Math.cos(yawRadians);
		double forwardOffset = player.getBbWidth() * 0.5D + FORWARD_MARGIN;
		return new Vec3(
				base.x + horizontalX * forwardOffset,
				base.y + player.getBbHeight() * PELVIS_HEIGHT_FACTOR,
				base.z + horizontalZ * forwardOffset
		);
	}

	private static double randomJitter(RandomSource random, double amplitude) {
		return (random.nextDouble() * 2.0D - 1.0D) * amplitude;
	}

	private static final class Droplet {
		private Vec3 pos;
		private Vec3 velocity;
		private int age;

		private Droplet(Vec3 pos, Vec3 velocity) {
			this.pos = pos;
			this.velocity = velocity;
		}
	}

	private static final class ActiveStream {
		private final ServerPlayer player;
		private final List<Droplet> droplets = new ArrayList<>();
		private int remainingTicks;

		private ActiveStream(ServerPlayer player) {
			this.player = player;
			this.remainingTicks = DURATION_TICKS;
		}
	}
}
