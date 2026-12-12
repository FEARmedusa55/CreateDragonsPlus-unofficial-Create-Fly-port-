package plus.dragons.createdragonsplus.mixin.client.ponder;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import org.spongepowered.asm.mixin.Mixin;
import plus.dragons.createdragonsplus.client.ponder.PonderTagGroups;

@Mixin(PonderIndex.class)
public abstract class PonderIndexMixin {
    @WrapMethod(method = "registerAll")
    private static void createDragonsPlus$collectTagGroups(Operation<Void> original) {
        PonderTagGroups.beginRegistration();
        try {
            original.call();
            PonderTagGroups.endRegistration();
        } finally {
            PonderTagGroups.abortRegistration();
        }
    }
}
