package dev.leancull.cull;

/**
 * A cone around the camera that encloses the whole screen, tested against bounding spheres.
 * No Minecraft types, so it can be unit tested. Render thread only. Allocates nothing.
 */
public final class ViewCone {
    private static double fx, fy, fz = 1, halfAngle = Math.PI;

    /** yaw/pitch in Minecraft's convention (degrees). */
    public static void update(float yaw, float pitch, double verticalFov, double aspect, double marginDegrees) {
        double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
        fx = -Math.sin(y) * Math.cos(p);
        fy = -Math.sin(p);
        fz = Math.cos(y) * Math.cos(p);
        double t = Math.tan(Math.toRadians(Math.min(verticalFov, 170)) / 2);
        // angle to the screen's corner, not just its side edge
        halfAngle = Math.atan(t * Math.sqrt(1 + aspect * aspect)) + Math.toRadians(marginDegrees);
    }

    /** dx/dy/dz: sphere centre relative to the camera. */
    public static boolean isVisible(double dx, double dy, double dz, double radius, double safeDistance) {
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance <= radius + safeDistance) return true;
        double limit = halfAngle + Math.asin(Math.min(1, radius / distance));
        return limit >= Math.PI || (dx * fx + dy * fy + dz * fz) / distance >= Math.cos(limit);
    }
}
