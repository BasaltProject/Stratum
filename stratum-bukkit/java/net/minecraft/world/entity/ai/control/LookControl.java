// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.entity.ai.control;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface LookControl extends Control {
    default void setLookAt(Vec3 vec) {
        setLookAt(vec.x, vec.y, vec.z);
    }

    default void setLookAt(Entity target) {
        setLookAt(target.getX(), target.getEyeY(), target.getZ());
    }

    default void setLookAt(Entity target, float yMaxRotSpeed, float xMaxRotAngle) {
        setLookAt(target.getX(), target.getEyeY(), target.getZ(), yMaxRotSpeed, xMaxRotAngle);
    }

    void setLookAt(double x, double y, double z);

    void setLookAt(double x, double y, double z, float yMaxRotSpeed, float xMaxRotAngle);

    void tick();

    boolean isLookingAtTarget();

    Vec3 getWantedPosition();
}
