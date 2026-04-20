package dev.swill.clientinvis;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public final class PacketTeleportController {
    private PacketTeleportController() {
    }

    public static boolean teleportForwardWithPackets(MinecraftClient client, double distance, int steps) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return false;
        }
        Vec3d destination = resolveForwardDestination(player, distance);
        return teleportToWithPackets(client, destination, steps);
    }

    public static boolean teleportToWithPackets(MinecraftClient client, Vec3d destination, int steps) {
        ClientPlayerEntity player = client.player;
        if (player == null || player.networkHandler == null || client.world == null) {
            return false;
        }

        Vec3d start = player.getPos();

        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3d phase = start.lerp(destination, t);
            player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    phase.x,
                    phase.y,
                    phase.z,
                    player.isOnGround(),
                    false
            ));
        }

        player.setPosition(destination.x, destination.y, destination.z);
        return true;
    }

    private static Vec3d resolveForwardDestination(ClientPlayerEntity player, double distance) {
        HitResult hit = player.raycast(distance, 1.0f, false);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult bhr = (BlockHitResult) hit;
            return Vec3d.ofCenter(bhr.getBlockPos()).add(0.0, 0.1, 0.0);
        }

        Vec3d look = player.getRotationVector().normalize();
        return player.getPos().add(look.multiply(distance));
    }
}
