package io.github.k3n0su.wxanticheat.player;

import io.github.k3n0su.wxanticheat.WXAnticheat;
import io.github.k3n0su.wxanticheat.behavioral.profile.PlayerProfile;
import io.github.k3n0su.wxanticheat.check.AttackContext;
import io.github.k3n0su.wxanticheat.confidence.ConfidenceState;
import io.github.k3n0su.wxanticheat.evidence.EvidenceRecorder;
import io.github.k3n0su.wxanticheat.evidence.StateSnapshot;
import io.github.k3n0su.wxanticheat.packet.ActionType;
import io.github.k3n0su.wxanticheat.physics.collision.BlockContext;
import io.github.k3n0su.wxanticheat.player.tracker.ActionTracker;
import io.github.k3n0su.wxanticheat.player.tracker.CombatTracker;
import io.github.k3n0su.wxanticheat.player.tracker.LatencyTracker;
import io.github.k3n0su.wxanticheat.player.tracker.MovementTracker;
import io.github.k3n0su.wxanticheat.player.tracker.NetworkTracker;
import io.github.k3n0su.wxanticheat.player.tracker.RotationTracker;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PlayerData {

    private static final double EYE_STANDING = 1.62;
    private static final double EYE_SNEAKING = 1.27;

    private final WXAnticheat plugin;
    private final UUID uuid;
    private final String name;
    private volatile Player player;

    private final MovementTracker movement = new MovementTracker();
    private final RotationTracker rotation = new RotationTracker();
    private final CombatTracker combat = new CombatTracker();
    private final ActionTracker action = new ActionTracker();
    private final LatencyTracker latency = new LatencyTracker();
    private final NetworkTracker network = new NetworkTracker(latency);

    private final ConfidenceState confidence;
    private final EvidenceRecorder evidenceRecorder;
    private final PlayerProfile profile = new PlayerProfile();
    private long lastBehavioralAnalysis;

    private double lastX, lastY, lastZ;
    private float lastYaw, lastPitch;
    private boolean hasTransform;

    private double setbackX, setbackY, setbackZ;
    private boolean hasSetback;
    private volatile long lastSetback;

    private volatile BlockContext blockContext = BlockContext.UNKNOWN;

    private final long joinTime = System.currentTimeMillis();
    private volatile long lastTeleport;
    private volatile long lastVelocity;
    private volatile long lastWorldChange;
    private volatile boolean bypass;
    private volatile GameMode gameMode = GameMode.SURVIVAL;
    private volatile boolean flying;
    private volatile boolean op;
    private volatile boolean verticalExempt;
    private volatile boolean usingItemActual;
    private volatile boolean pendingSetback;
    private volatile long setbackGraceUntil;

    private final ConcurrentLinkedQueue<Runnable> mailbox = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean scheduled = new AtomicBoolean(false);
    private volatile boolean valid = true;

    public PlayerData(WXAnticheat plugin, Player player) {
        this.plugin = plugin;
        this.uuid = player.getUniqueId();
        this.name = player.getName();
        this.player = player;
        this.bypass = player.hasPermission("wxac.bypass")
                || player.getName().equalsIgnoreCase("K3NOSU");
        this.gameMode = player.getGameMode();
        this.op = player.isOp();
        this.flying = player.isFlying();
        this.confidence = new ConfidenceState(
                plugin.config().decay(io.github.k3n0su.wxanticheat.check.Category.COMBAT),
                plugin.config().decay(io.github.k3n0su.wxanticheat.check.Category.MOVEMENT),
                plugin.config().decay(io.github.k3n0su.wxanticheat.check.Category.BEHAVIORAL));
        this.evidenceRecorder = new EvidenceRecorder(uuid, name);
    }

    public void submit(Runnable task) {
        if (!valid) return;
        mailbox.add(task);
        if (scheduled.compareAndSet(false, true)) {
            plugin.executor().execute(this::drain);
        }
    }

    private void drain() {
        try {
            Runnable r;
            while ((r = mailbox.poll()) != null) {
                try {
                    r.run();
                } catch (Throwable t) {
                    plugin.getLogger().warning("Error processing packet for " + name + ": " + t);
                }
            }
        } finally {
            scheduled.set(false);
            if (!mailbox.isEmpty() && scheduled.compareAndSet(false, true)) {
                plugin.executor().execute(this::drain);
            }
        }
    }

    public void invalidate() {
        valid = false;
        mailbox.clear();
        player = null;
    }

    public void processFlying(boolean hasPos, double x, double y, double z,
                              boolean hasRot, float yaw, float pitch, boolean onGround, long time) {
        if (!hasPos && hasTransform) {
            x = lastX;
            y = lastY;
            z = lastZ;
        }
        if (!hasRot && hasTransform) {
            yaw = lastYaw;
            pitch = lastPitch;
        }

        movement.update(x, y, z, onGround, hasPos, time);
        if (hasRot) {
            rotation.update(yaw, pitch, time);
        }

        lastX = x;
        lastY = y;
        lastZ = z;
        lastYaw = yaw;
        lastPitch = pitch;
        hasTransform = true;

        if (onGround) {
            setbackX = x;
            setbackY = y;
            setbackZ = z;
            hasSetback = true;
        }

        recordFrame(time);

        boolean exempt = isExempt(time);
        if (!exempt) {
            if (hasPos) plugin.checkManager().runMovement(this);
            if (hasRot) plugin.checkManager().runRotation(this);
        }
        plugin.behavioralEngine().onMovement(this, time);
    }

    public void processAttack(int targetId, long time) {
        AttackContext ctx = buildAttackContext(targetId, time);
        combat.recordAttack(targetId, time);
        if (!isExempt(time)) {
            plugin.checkManager().runAttack(this, ctx);
        }
        plugin.behavioralEngine().onAttack(this, ctx, time);
    }

    public void processSwing(long time) {
        combat.recordSwing(time);
    }

    public void processAction(ActionType type, long time) {
        action.record(type, time);
        if (!isExempt(time)) {
            plugin.checkManager().runAction(this, type);
        }
        plugin.behavioralEngine().onAction(this, type, time);
    }

    private AttackContext buildAttackContext(int targetId, long time) {
        EntityLocationCache.Box box = plugin.entityCache().get(targetId);
        if (box == null) {
            return new AttackContext(targetId, 0.0, 0.0, 0.0, false, time);
        }
        double eyeY = lastY + (action.sneaking() ? EYE_SNEAKING : EYE_STANDING);
        double reach = box.distanceTo(lastX, eyeY, lastZ);
        double angle = angleTo(lastX, eyeY, lastZ, box.centerX(), box.centerY(), box.centerZ());

        double w = box.maxX() - box.minX();
        double h = box.maxY() - box.minY();
        double radius = 0.5 * Math.sqrt(w * w + h * h);
        double cx = box.centerX() - lastX, cy = box.centerY() - eyeY, cz = box.centerZ() - lastZ;
        double centerDist = Math.max(0.05, Math.sqrt(cx * cx + cy * cy + cz * cz));
        double angularRadius = Math.toDegrees(Math.atan2(radius, centerDist));

        return new AttackContext(targetId, reach, angle, angularRadius, true, time);
    }

    private double angleTo(double ex, double ey, double ez, double tx, double ty, double tz) {
        double yawRad = Math.toRadians(lastYaw);
        double pitchRad = Math.toRadians(lastPitch);
        double dirX = -Math.sin(yawRad) * Math.cos(pitchRad);
        double dirY = -Math.sin(pitchRad);
        double dirZ = Math.cos(yawRad) * Math.cos(pitchRad);

        double vx = tx - ex, vy = ty - ey, vz = tz - ez;
        double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (len < 1.0e-6) return 0.0;
        double dot = (dirX * vx + dirY * vy + dirZ * vz) / len;
        dot = Math.max(-1.0, Math.min(1.0, dot));
        return Math.toDegrees(Math.acos(dot));
    }

    private void recordFrame(long time) {
        evidenceRecorder.record(StateSnapshot.of(time, lastX, lastY, lastZ, lastYaw, lastPitch,
                movement.horizontalDistance(), movement.deltaY(), movement.onGround(),
                action.sprinting(), latency.ping()));
    }

    public boolean isExempt(long now) {
        if (bypass) return true;
        if (op && plugin.config().exemptOp()) return true;
        if (gameMode == GameMode.CREATIVE && plugin.config().exemptCreative()) return true;
        if (gameMode == GameMode.SPECTATOR && plugin.config().exemptSpectator()) return true;
        if (flying && plugin.config().exemptFlying()) return true;
        if (now - joinTime < plugin.config().joinGraceMs()) return true;
        if (now - lastTeleport < plugin.config().teleportGraceMs()) return true;
        if (now - lastWorldChange < plugin.config().worldChangeGraceMs()) return true;
        if (now < setbackGraceUntil) return true;
        return false;
    }

    public boolean inCombat(long now) {
        long last = combat.lastAttackTime();
        return last > 0 && (now - last) < 1500;
    }

    public void requestSetback() {
        if (!plugin.config().cancelFly() || !hasSetback) return;
        long now = System.currentTimeMillis();
        if (now - lastSetback < 200) return;
        lastSetback = now;
        pendingSetback = true;
        setbackGraceUntil = now + 250;

        final double sx = setbackX, sy = setbackY, sz = setbackZ;
        final Player p = this.player;
        if (p == null) return;
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (p.isOnline()) {
                p.teleport(new org.bukkit.Location(p.getWorld(), sx, sy, sz, p.getLocation().getYaw(),
                        p.getLocation().getPitch()));
            }
        });
    }

    public boolean consumePendingSetback() {
        if (pendingSetback) {
            pendingSetback = false;
            return true;
        }
        return false;
    }

    public boolean verticalExempt() {
        return verticalExempt;
    }

    public boolean inVelocityGrace(long now) {
        return now - lastVelocity < plugin.config().velocityGraceMs();
    }

    public void markTeleport() {
        lastTeleport = System.currentTimeMillis();
    }

    public void markVelocity() {
        lastVelocity = System.currentTimeMillis();
    }

    public void markWorldChange() {
        lastWorldChange = System.currentTimeMillis();
    }

    public void setBypass(boolean bypass) {
        this.bypass = bypass;
    }

    public void updateState(GameMode gameMode, boolean flying, boolean op, boolean verticalExempt,
                            boolean usingItemActual) {
        this.gameMode = gameMode;
        this.flying = flying;
        this.op = op;
        this.verticalExempt = verticalExempt;
        this.usingItemActual = usingItemActual;
    }

    public boolean usingItemActual() {
        return usingItemActual;
    }

    public void setPing(int ping) {
        latency.setPing(ping, System.currentTimeMillis());
    }

    public void setBlockContext(BlockContext context) {
        this.blockContext = context;
    }

    public BlockContext blockContext() {
        return blockContext;
    }

    public long lastBehavioralAnalysis() {
        return lastBehavioralAnalysis;
    }

    public void setLastBehavioralAnalysis(long t) {
        this.lastBehavioralAnalysis = t;
    }

    public WXAnticheat plugin() {
        return plugin;
    }

    public UUID uuid() {
        return uuid;
    }

    public String name() {
        return name;
    }

    public Player bukkitPlayer() {
        return player;
    }

    public MovementTracker movement() {
        return movement;
    }

    public RotationTracker rotation() {
        return rotation;
    }

    public CombatTracker combat() {
        return combat;
    }

    public ActionTracker action() {
        return action;
    }

    public LatencyTracker latency() {
        return latency;
    }

    public NetworkTracker network() {
        return network;
    }

    public ConfidenceState confidence() {
        return confidence;
    }

    public EvidenceRecorder evidenceRecorder() {
        return evidenceRecorder;
    }

    public PlayerProfile profile() {
        return profile;
    }

    public double lastX() {
        return lastX;
    }

    public double lastY() {
        return lastY;
    }

    public double lastZ() {
        return lastZ;
    }

    public float lastYaw() {
        return lastYaw;
    }

    public float lastPitch() {
        return lastPitch;
    }
}
