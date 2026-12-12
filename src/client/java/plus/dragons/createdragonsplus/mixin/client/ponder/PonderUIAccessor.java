package plus.dragons.createdragonsplus.mixin.client.ponder;

import com.zurrtum.create.client.ponder.foundation.PonderTag;
import com.zurrtum.create.client.ponder.foundation.ui.PonderUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PonderUI.class)
public interface PonderUIAccessor {
    @Accessor("referredToByTag")
    void createDragonsPlus$setReferredToByTag(PonderTag tag);
}
