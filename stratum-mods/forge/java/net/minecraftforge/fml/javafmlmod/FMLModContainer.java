package net.minecraftforge.fml.javafmlmod;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.forgespi.language.IModInfo;

/** Basalt's container: the official one only builds from the module layers its own launcher creates. */
public class FMLModContainer extends ModContainer {
    private final BusGroup modBus;
    private final FMLJavaModLoadingContext context;
    private Object instance;

    public FMLModContainer(IModInfo info) {
        super(info);
        modBus = BusGroup.create("modBusFor" + info.getModId(), IModBusEvent.class);
        context = new FMLJavaModLoadingContext(this);
        contextExtension = () -> context;
    }

    public FMLJavaModLoadingContext basaltContext() {
        return context;
    }

    public void basaltInstance(Object mod) {
        instance = mod;
    }

    @Override
    public boolean matches(Object mod) {
        return mod == instance;
    }

    @Override
    public Object getMod() {
        return instance;
    }

    @Override
    public BusGroup getModBusGroup() {
        return modBus;
    }
}
