package example.addon.utils.TpUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class StepMoveUtil {

    private static final Minecraft mc = Minecraft.getInstance();

    private static double maxStep() {
        return 10.0;
    }

    public static void moveInX(double blocks) {
        if (mc.player == null) return;

        Vec3 startPos = mc.player.position();
        double maxStep = maxStep();
        double distance = blocks;
        double direction = Math.signum(distance);
        int steps = (int) Math.ceil(Math.abs(distance) / maxStep);

        for (int i = 1; i <= steps; ++i) {
            double stepDistance = Math.min(maxStep, Math.abs(distance) - maxStep * (i - 1));
            double deltaX = direction * stepDistance;
            double newX = startPos.x + deltaX + maxStep * direction * (i - 1);

            PacketBufferUtils.sendPosition(newX, startPos.y, startPos.z);
        }

        PacketBufferUtils.sendPosition(startPos.x + blocks, startPos.y, startPos.z);
        mc.player.setPos(startPos.x + blocks, startPos.y, startPos.z);
    }

    public static void moveInZ(double blocks) {
        if (mc.player == null) return;

        Vec3 startPos = mc.player.position();
        double maxStep = maxStep();
        double distance = blocks;
        double direction = Math.signum(distance);
        int steps = (int) Math.ceil(Math.abs(distance) / maxStep);

        for (int i = 1; i <= steps; ++i) {
            double stepDistance = Math.min(maxStep, Math.abs(distance) - maxStep * (i - 1));
            double deltaZ = direction * stepDistance;
            double newZ = startPos.z + deltaZ + maxStep * direction * (i - 1);

            PacketBufferUtils.sendPosition(startPos.x, startPos.y, newZ);
        }

        PacketBufferUtils.sendPosition(startPos.x, startPos.y, startPos.z + blocks);
        mc.player.setPos(startPos.x, startPos.y, startPos.z + blocks);
    }

    public static void moveInY(double blocks) {
        if (mc.player == null) return;

        Vec3 startPos = mc.player.position();
        double maxStep = maxStep();
        double distance = blocks;
        double direction = Math.signum(distance);
        double absDistance = Math.abs(distance);
        int steps = (int) Math.ceil(absDistance / maxStep);

        for (int i = 1; i <= steps; ++i) {
            double stepDistance = Math.min(maxStep, absDistance - maxStep * (i - 1));
            double traveled = maxStep * (i - 1) + stepDistance;
            double newY = startPos.y + direction * traveled;

            PacketBufferUtils.sendPosition(startPos.x, newY, startPos.z);
        }

        PacketBufferUtils.sendPosition(startPos.x, startPos.y + blocks, startPos.z);
        mc.player.setPos(startPos.x, startPos.y + blocks, startPos.z);
    }

    public static void moveInXZ(double xBlocks, double zBlocks) {
        if (mc.player == null) return;

        Vec3 startPos = mc.player.position();
        double maxStep = maxStep();
        double totalDistance = Math.hypot(xBlocks, zBlocks);
        int steps = (int) Math.ceil(totalDistance / maxStep);

        for (int i = 1; i <= steps; ++i) {
            double t = (double) i / steps;
            double newX = startPos.x + xBlocks * t;
            double newZ = startPos.z + zBlocks * t;

            PacketBufferUtils.sendPosition(newX, startPos.y, newZ);
        }

        PacketBufferUtils.sendPosition(startPos.x + xBlocks, startPos.y, startPos.z + zBlocks);
        mc.player.setPos(startPos.x + xBlocks, startPos.y, startPos.z + zBlocks);
    }

    public static void moveInXYZ(double xBlocks, double yBlocks, double zBlocks) {
        if (mc.player == null) return;

        Vec3 startPos = mc.player.position();
        double maxStep = maxStep();
        double totalDistance = Math.sqrt(xBlocks * xBlocks + yBlocks * yBlocks + zBlocks * zBlocks);
        int steps = (int) Math.ceil(totalDistance / maxStep);

        for (int i = 1; i <= steps; ++i) {
            double t = (double) i / steps;
            double newX = startPos.x + xBlocks * t;
            double newY = startPos.y + yBlocks * t;
            double newZ = startPos.z + zBlocks * t;

            PacketBufferUtils.sendPosition(newX, newY, newZ);
        }

        PacketBufferUtils.sendPosition(startPos.x + xBlocks, startPos.y + yBlocks, startPos.z + zBlocks);
        mc.player.setPos(startPos.x + xBlocks, startPos.y + yBlocks, startPos.z + zBlocks);
    }

    public static void moveChargeY(double blocks) {
        if (mc.player == null) return;

        Vec3 startPos = mc.player.position();

        if (Math.abs(blocks) > 10.0) {
            int standingPackets = (int) Math.abs(blocks / 10.0);

            for (int i = 0; i < standingPackets; ++i) {
                PacketBufferUtils.sendPosition(startPos.x, startPos.y, startPos.z);
            }
        }

        PacketBufferUtils.sendPosition(startPos.x, startPos.y + blocks, startPos.z);
        mc.player.setPos(startPos.x, startPos.y + blocks, startPos.z);
    }

    public static void cancelVelocity() {
        if (mc.player == null) return;

        mc.player.setDeltaMovement(0.0, 0.0, 0.0);

        Vec3 velocity = mc.player.getDeltaMovement();
        if (velocity.x != 0.0 || velocity.y != 0.0 || velocity.z != 0.0) {
            mc.player.setDeltaMovement(0.0, 0.0, 0.0);
        }

        mc.player.syncVelocity = true;
    }
}
