// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.commands.arguments;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.Validatable;
public class ValidationWrapper<T extends Validatable> {
    private final Holder<T> result;

    private ValidationWrapper(Holder<T> result, ContextKeySet contextKeySet) {
        this.result = result;
    }
    public Optional<String> getRegisteredNameIfPresent() {
        return result.getRegisteredNameIfPresent();
    }
    public Holder<T> validateAndGet(ContextKeySet expectedKeySet) throws CommandSyntaxException {
        return result;
    }
    public interface Provider {
        ValidationWrapper.Provider IMMEDIATE = null;
        ValidationWrapper.Provider LAZY = null;
        <V extends Validatable> ValidationWrapper<V> getOrCreate(Holder<V> element, ContextKeySet contextKeySet) throws CommandSyntaxException;
        class Collecting implements ValidationWrapper.Provider {
            public <V extends Validatable> ValidationWrapper<V> getOrCreate(Holder<V> element, ContextKeySet contextKeySet) throws CommandSyntaxException {
                throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.ValidationWrapper.Provider.Collecting#getOrCreate");
            }
            public void validateAll(ProblemReporter.Collector problemReporter) {
                throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.ValidationWrapper.Provider.Collecting#validateAll");
            }
            static class HolderValidators<V extends Validatable> {
                private HolderValidators(Holder<V> holder) {
                    
                }
                public ValidationWrapper<V> getOrCreateWrapper(ContextKeySet contextKeySet) {
                    throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.ValidationWrapper.Provider.Collecting.HolderValidators#getOrCreateWrapper");
                }
                public void validateAll(ProblemReporter problems) {
                    throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.ValidationWrapper.Provider.Collecting.HolderValidators#validateAll");
                }
                public void markAllAsValidated() {
                    throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.commands.arguments.ValidationWrapper.Provider.Collecting.HolderValidators#markAllAsValidated");
                }
            }
        }
    }
}
