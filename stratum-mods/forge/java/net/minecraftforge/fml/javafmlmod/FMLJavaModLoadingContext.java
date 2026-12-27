package net.minecraftforge.fml.javafmlmod;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModLoadingContext;

public class FMLJavaModLoadingContext extends ModLoadingContext {
    private final FMLModContainer container;

    FMLJavaModLoadingContext(FMLModContainer container) {
        super(container);
        this.container = container;
    }

    public BusGroup getModBusGroup() {
        return container.getModBusGroup();
    }

    public FMLModContainer getContainer() {
        return container;
    }
}
