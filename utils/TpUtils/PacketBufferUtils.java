package example.addon.utils.TpUtils;

import example.addon.mixin.ConnectionAccessor;
import io.netty.channel.Channel;
import meteordevelopment.meteorclient.mixininterface.IServerboundMovePlayerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Queue;

public class PacketBufferUtils {

    private static final Minecraft mc = Minecraft.getInstance();
    private static final Queue<Packet<?>> packets = new LinkedList<>();

    public static void sendPosition(double x, double y, double z) {
        addPositionPacket(new ServerboundMovePlayerPacket.Pos(x, y, z, false, true));
    }

    public static void sendPositionTagged(double x, double y, double z, float yaw, float pitch, int tag) {
        ServerboundMovePlayerPacket.PosRot packet =
                new ServerboundMovePlayerPacket.PosRot(x, y, z, yaw, pitch, false, false);

        if (packet instanceof IServerboundMovePlayerPacket movePacket) {
            movePacket.meteor$setTag(tag);
        }

        addPositionPacket(packet);
    }

    public static void sendPureRotation(float yaw, float pitch, boolean onGround) {
        packets.add(new ServerboundMovePlayerPacket.Rot(yaw, pitch, onGround, false));
    }

    public static void sendAttack(Entity entity) {
        if (mc.player == null || entity == null) return;
        packets.add(new ServerboundAttackPacket(entity.getId()));
    }

    public static void sendAttack(int entityId) {
        if (mc.player == null) return;
        packets.add(new ServerboundAttackPacket(entityId));
    }

    public static void addPacket(Packet<?> packet) {
        if (packet == null) return;

        if (packet instanceof ServerboundMovePlayerPacket move && move.hasPosition()) {
            addPositionPacket(packet);
        } else {
            packets.add(packet);
        }
    }

    public static void addRawPacket(Packet<?> packet) {
        if (packet == null) return;
        packets.add(packet);
    }

    public static void clearPending() {
        packets.clear();
    }

    public static int pendingCount() {
        return packets.size();
    }

    private static void addPositionPacket(Packet<?> packet) {
        if (moveFix) {
            packets.add(packet);
            packets.add(ServerboundClientTickEndPacket.INSTANCE);
        } else {
            packets.add(packet);
        }
    }

    public static void flushPackets() {
        if (mc.getConnection() == null || packets.isEmpty()) return;

        Connection connection = mc.getConnection().getConnection();
        Channel channel = ((ConnectionAccessor) connection).getChannel();

        Runnable flushTask = () -> {
            while (!packets.isEmpty()) {
                Packet<?> packet = packets.poll();
                if (packet == null) continue;
                channel.write(packet);
            }
            channel.flush();
        };

        if (channel.eventLoop().inEventLoop()) {
            flushTask.run();
        } else {
            channel.eventLoop().execute(flushTask);
        }
    }

    public static void sendPackets(Collection<Packet<?>> externalPackets) {
        if (mc.getConnection() == null || externalPackets == null || externalPackets.isEmpty()) return;

        Connection connection = mc.getConnection().getConnection();
        Channel channel = ((ConnectionAccessor) connection).getChannel();

        Runnable sendTask = () -> {
            for (Packet<?> packet : externalPackets) {
                if (packet == null) continue;
                channel.write(packet);
            }
            channel.flush();
        };

        if (channel.eventLoop().inEventLoop()) {
            sendTask.run();
        } else {
            channel.eventLoop().execute(sendTask);
        }
    }

    private static boolean moveFix = true;
}
