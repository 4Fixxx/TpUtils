# TpUtils
Utils for 26.3 you can use in your meteor addon.

##### TpUtil
```
TpUtil.teleport(double x, double y, double z)
TpUtil.moveY(double deltaY)
TpUtil.smartMoveY(double deltaY)
```
```
private static boolean voidProtection = true; // void protection
private static final double VOID_FLOOR = -64.0; // lowest teleportation possible
```

##### PacketBufferUtils
```
PacketBufferUtils.sendPosition(double x, double y, double z)
PacketBufferUtils.sendPositionTagged(double x, double y, double z, float yaw, float pitch, int tag)
PacketBufferUtils.sendPureRotation(float yaw, float pitch, boolean onGround)
PacketBufferUtils.sendAttack(Entity entity)
PacketBufferUtils.sendAttack(int entityId)
PacketBufferUtils.addPacket(Packet<?> packet)
PacketBufferUtils.addRawPacket(Packet<?> packet)
PacketBufferUtils.clearPending()
PacketBufferUtils.pendingCount()
PacketBufferUtils.flushPackets()
PacketBufferUtils.sendPackets(Collection<Packet<?>> externalPackets)
```
```
private static boolean moveFix = true; // 26.3 one pos packet limit bypass
```

##### StepMoveUtil
```
StepMoveUtil.moveInX(double blocks)
StepMoveUtil.moveInZ(double blocks)
StepMoveUtil.moveInY(double blocks)
StepMoveUtil.moveInXZ(double xBlocks, double zBlocks)
StepMoveUtil.moveInXYZ(double xBlocks, double yBlocks, double zBlocks)
StepMoveUtil.moveChargeY(double blocks)
StepMoveUtil.cancelVelocity()
```

##### ConnectionAccessor (mixin)
```
ConnectionAccessor.getChannel()
```

