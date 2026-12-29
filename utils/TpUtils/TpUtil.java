package example.addon.utils.TpUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class TpUtil {

    private static final Minecraft mc = Minecraft.getInstance();

    public static void teleport(double x, double y, double z) {
        if (mc.player == null || mc.level == null) return;

        if (voidProtection) {
            y = Math.max(y, VOID_FLOOR);
        }

        Vec3 current = mc.player.position();
        Vec3 goal = new Vec3(x, y, z);

        try {
            determineAndQueueMovement(current, goal);
        } catch (Exception e) {
            System.out.println("Teleport failed");
        }
    }

    public static void moveY(double deltaY) {
        if (mc.player == null || mc.level == null) return;

        Vec3 startPos = mc.player.position();
        double step = 0.25;
        int steps = (int) Math.ceil(Math.abs(deltaY) / step);
        boolean pathClear = true;

        for (int i = 1; i <= steps; ++i) {
            double t = (double) i / steps;
            double y = startPos.y + deltaY * t;

            BlockPos pos1 = new BlockPos((int) startPos.x, (int) y, (int) startPos.z);
            BlockPos pos2 = pos1.above();

            if (isPassable(pos1) && isPassable(pos2)) continue;

            pathClear = false;
            break;
        }

        if (pathClear) {
            StepMoveUtil.moveInY(deltaY);
        } else {
            StepMoveUtil.moveChargeY(deltaY);
        }
    }

    public static void smartMoveY(double deltaY) {
        if (mc.player == null || mc.level == null) return;

        Vec3 startPos = mc.player.position();
        double direction = Math.signum(deltaY);
        double step = 1.0;
        int steps = (int) Math.ceil(Math.abs(deltaY) / step);

        ArrayList<Double> allYs = new ArrayList<>();
        for (int i = 0; i < steps; ++i) {
            allYs.add(startPos.y + direction * i * step);
        }
        allYs.add(startPos.y + deltaY);

        recursiveMove(allYs, startPos.x, startPos.z);
    }

    private static boolean determineAndQueueMovement(Vec3 current, Vec3 goal) {
        double dx = goal.x - current.x;
        double dy = goal.y - current.y;
        double dz = goal.z - current.z;

        if (checkStraightPathXYZ(current, goal)) {
            StepMoveUtil.moveInXYZ(dx, dy, dz);
            return true;
        }

        XZPathType path1 = getValidXZPath(current, goal);
        if (path1 != null) {
            performXZMovement(path1, dx, dz);
            smartMoveY(dy);
            return true;
        }

        Vec3 verticalGoal = new Vec3(current.x, goal.y, current.z);
        XZPathType path2 = getValidXZPath(verticalGoal, goal);
        if (path2 != null) {
            smartMoveY(dy);
            performXZMovement(path2, dx, dz);
            return true;
        }

        return findVerticalClearance(current, goal);
    }

    private static XZPathType getValidXZPath(Vec3 start, Vec3 end) {
        Vec3 sameYEnd = new Vec3(end.x, start.y, end.z);
        if (checkStraightPath(start, sameYEnd)) {
            return XZPathType.DIAGONAL;
        }

        Vec3 zTarget = new Vec3(start.x, start.y, end.z);
        if (checkStraightPath(start, zTarget) && checkStraightPath(zTarget, sameYEnd)) {
            return XZPathType.Z_THEN_X;
        }

        Vec3 xTarget = new Vec3(end.x, start.y, start.z);
        if (checkStraightPath(start, xTarget) && checkStraightPath(xTarget, sameYEnd)) {
            return XZPathType.X_THEN_Z;
        }

        return null;
    }

    private static void performXZMovement(XZPathType type, double dx, double dz) {
        switch (type) {
            case DIAGONAL -> StepMoveUtil.moveInXZ(dx, dz);
            case Z_THEN_X -> {
                StepMoveUtil.moveInZ(dz);
                StepMoveUtil.moveInX(dx);
            }
            case X_THEN_Z -> {
                StepMoveUtil.moveInX(dx);
                StepMoveUtil.moveInZ(dz);
            }
        }
    }

    private static boolean findVerticalClearance(Vec3 current, Vec3 goal) {
        double dx = goal.x - current.x;
        double dz = goal.z - current.z;
        double currentY = current.y;
        int attempts = 0;

        while (attempts++ < 999) {
            currentY += 2.0;
            Vec3 upPoint = new Vec3(current.x, currentY, current.z);
            Vec3 finalGoal = new Vec3(goal.x, currentY, goal.z);

            XZPathType fallbackPath = getValidXZPath(upPoint, finalGoal);
            if (fallbackPath == null) continue;

            double up = currentY - current.y;
            double down = currentY - goal.y;

            smartMoveY(up);
            performXZMovement(fallbackPath, dx, dz);
            smartMoveY(-down);
            return true;
        }

        return false;
    }

    private static boolean checkStraightPathXYZ(Vec3 start, Vec3 end) {
        Vec3 direction = end.subtract(start);
        double distance = direction.length();
        if (distance == 0.0) return true;

        Vec3 normalizedDir = direction.normalize();

        AABB playerBoxOriginal = mc.player.getBoundingBox();
        double halfWidth = (playerBoxOriginal.maxX - playerBoxOriginal.minX) / 2.0;
        double height = playerBoxOriginal.maxY - playerBoxOriginal.minY;

        int steps = (int) Math.ceil(distance * 16.0);

        for (int i = 0; i <= steps; ++i) {
            double ratio = (double) i / steps;
            Vec3 checkPos = start.add(normalizedDir.scale(distance * ratio));

            AABB playerBox = new AABB(
                checkPos.x - halfWidth, checkPos.y, checkPos.z - halfWidth,
                checkPos.x + halfWidth, checkPos.y + height, checkPos.z + halfWidth
            );

            if (!mc.level.noCollision(playerBox)) return false;
        }

        return true;
    }

    private static boolean checkStraightPath(Vec3 start, Vec3 end) {
        double[] offsets = {-0.3, 0.0, 0.3};

        for (double xOffset : offsets) {
            for (double zOffset : offsets) {
                if (!checkPathWithOffset(start, end, xOffset, zOffset)) return false;
            }
        }

        return true;
    }

    private static boolean checkPathWithOffset(Vec3 start, Vec3 end, double xOffset, double zOffset) {
        double maxDelta = Math.max(Math.abs(end.x - start.x), Math.max(Math.abs(end.y - start.y), Math.abs(end.z - start.z)));
        int steps = (int) Math.ceil(maxDelta);

        for (int i = 0; i <= steps; ++i) {
            double ratio = steps > 0 ? (double) i / steps : 0.0;
            Vec3 checkPos = new Vec3(
                start.x + (end.x - start.x) * ratio + xOffset,
                start.y + (end.y - start.y) * ratio,
                start.z + (end.z - start.z) * ratio + zOffset
            );

            BlockPos pos1 = BlockPos.containing(checkPos.x, checkPos.y, checkPos.z);
            BlockPos pos2 = pos1.above();

            if (!isPassable(pos1) || !isPassable(pos2)) return false;
        }

        return true;
    }

    private static boolean isPassable(BlockPos pos) {
        BlockState state = mc.level.getBlockState(pos);
        return state.getCollisionShape(mc.level, pos).isEmpty();
    }

    private static boolean isPassableAtOffsets(Vec3 pos) {
        double[] offsets = {-0.3, 0.0, 0.3};

        for (double xOffset : offsets) {
            for (double zOffset : offsets) {
                BlockPos foot = BlockPos.containing(Math.floor(pos.x + xOffset), Math.floor(pos.y), Math.floor(pos.z + zOffset));
                BlockPos head = foot.above();

                if (!isPassable(foot) || !isPassable(head)) return false;
            }
        }

        return true;
    }

    private static void recursiveMove(List<Double> ys, double baseX, double baseZ) {
        int blockedCount = 0;

        for (int i = 0; i < ys.size(); ++i) {
            double y = ys.get(i);
            Vec3 pos = new Vec3(baseX, y, baseZ);

            if (i == ys.size() - 1 || isPassableAtOffsets(pos)) continue;
            ++blockedCount;
        }

        double segmentDelta = ys.get(ys.size() - 1) - ys.get(0);

        if (blockedCount == 0) {
            StepMoveUtil.moveInY(segmentDelta);
        } else {
            StepMoveUtil.moveChargeY(segmentDelta);
        }
    }

    private static void processSegment(List<Double> segment, double baseX, double baseZ) {
        if (segment.size() < 2) return;

        double delta = segment.get(segment.size() - 1) - segment.get(0);
        Vec3 mid = new Vec3(baseX, segment.get(0), baseZ);

        boolean isAir = isPassableAtOffsets(mid);

        if (isAir) {
            StepMoveUtil.moveInY(delta);
        } else {
            StepMoveUtil.moveChargeY(delta);
        }
    }

    public enum XZPathType {
        DIAGONAL,
        Z_THEN_X,
        X_THEN_Z
    }

    private static final double VOID_FLOOR = -64.0;
    private static boolean voidProtection = true;
}
