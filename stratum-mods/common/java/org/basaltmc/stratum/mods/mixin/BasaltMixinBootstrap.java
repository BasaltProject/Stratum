package org.basaltmc.stratum.mods.mixin;

import org.spongepowered.asm.service.IMixinServiceBootstrap;

public final class BasaltMixinBootstrap implements IMixinServiceBootstrap {
    @Override
    public String getName() {
        return "Basalt";
    }

    @Override
    public String getServiceClassName() {
        return BasaltMixinService.class.getName();
    }

    @Override
    public void bootstrap() {}
}
