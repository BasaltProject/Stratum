// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.gizmos;
public interface GizmoCollector {
    GizmoProperties IGNORED = new GizmoProperties() {
        public GizmoProperties withEntityHitboxes() {
            return this;
        }
        public GizmoProperties setAlwaysOnTop() {
            return this;
        }
        public GizmoProperties persistForMillis(int milliseconds) {
            return this;
        }
        public GizmoProperties fadeOut() {
            return this;
        }
    };
    GizmoCollector NOOP = gizmo -> IGNORED;
    GizmoProperties add(Gizmo gizmo);
}
