package net.fabricmc.fabric.impl.base.event;

/** Replaces Fabric's retargeted call sites, which need composed method handles Shim cannot link, with plain events. */
public final class StableInvoker<T> {
    final T object = null;
    int retargets;

    static <T> ArrayBackedEvent<T> createEvent(Class<? super T> type, CombinedInvokerFactory<T> factory) {
        return new ArrayBackedEvent<>(type, factory);
    }

    synchronized void update(T[] listeners, CombinedInvokerFactory<T> factory) {}

    synchronized void install(T invoker) {}

    T current() {
        return object;
    }
}
