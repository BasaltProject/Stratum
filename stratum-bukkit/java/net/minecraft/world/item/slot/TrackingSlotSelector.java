// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.item.slot;
import net.minecraft.world.item.ItemStack;
public class TrackingSlotSelector implements SlotSelector {
    public boolean trySelectSlot(ItemStack itemInSlot) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.item.slot.TrackingSlotSelector#trySelectSlot");
    }
    public int selectedCount() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.item.slot.TrackingSlotSelector#selectedCount");
    }
    public SlotSelector limit(int limit) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("world.item.slot.TrackingSlotSelector");
    }
    public SlotSelector filter(java.util.function.Predicate<? super ItemStack> predicate) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("world.item.slot.TrackingSlotSelector");
    }
}
