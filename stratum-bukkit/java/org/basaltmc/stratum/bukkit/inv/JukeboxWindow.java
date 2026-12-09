package org.basaltmc.stratum.bukkit.inv;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.JukeboxInventory;
import org.bukkit.inventory.view.JukeboxView;

final class JukeboxWindow extends BasaltInventoryView implements JukeboxView {
    JukeboxWindow(HumanEntity player, JukeboxInventory top, Component title, int containerId) {
        super(player, top, title, false, containerId);
        kind("jukebox");
    }

    @Override
    public JukeboxInventory getTopInventory() {
        return (JukeboxInventory) top;
    }

    @Override
    BasaltInventoryView opened(Component title, int containerId) {
        return new JukeboxWindow(player, getTopInventory(), title, containerId);
    }
}
