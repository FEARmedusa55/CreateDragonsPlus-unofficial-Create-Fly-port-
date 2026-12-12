package plus.dragons.createdragonsplus.mixin.client.ponder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.catnip.gui.ScreenOpener;
import com.zurrtum.create.client.ponder.foundation.PonderTag;
import com.zurrtum.create.client.ponder.foundation.ui.AbstractPonderScreen;
import com.zurrtum.create.client.ponder.foundation.ui.PonderButton;
import com.zurrtum.create.client.ponder.foundation.ui.PonderTagScreen;
import com.zurrtum.create.client.ponder.foundation.ui.PonderUI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import plus.dragons.createdragonsplus.client.ponder.GroupedPonderButton;
import plus.dragons.createdragonsplus.client.ponder.PonderTagGroups;

/** Shows grouped entries of a tag as one card each. */
@Mixin(PonderTagScreen.class)
public abstract class PonderTagScreenMixin extends AbstractPonderScreen {
    @Shadow @Final private PonderTag tag;
    @Shadow @Final protected List<PonderTagScreen.ItemEntry> items;
    @Unique private Map<Identifier, PonderTagGroups.ResolvedGroup> createDragonsPlus$groups = Map.of();

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0))
    private void createDragonsPlus$collapseGroups(CallbackInfo ci) {
        var entries = new LinkedHashMap<Identifier, PonderTagScreen.ItemEntry>();
        for (var entry : items) {
            if (entry.item() != null && entry.item().asItem() != Items.AIR) {
                entries.putIfAbsent(entry.key(), entry);
            }
        }
        var groups = new LinkedHashMap<Identifier, PonderTagGroups.ResolvedGroup>();
        items.clear();
        for (var entry : PonderTagGroups.collapse(tag.getId(), List.copyOf(entries.keySet()))) {
            items.add(entries.get(entry.id()));
            if (entry.group() != null) {
                groups.put(entry.id(), entry.group());
            }
        }
        createDragonsPlus$groups = groups;
    }

    @WrapOperation(method = "init", at = @At(value = "NEW",
            target = "(II)Lcom/zurrtum/create/client/ponder/foundation/ui/PonderButton;", ordinal = 0))
    private PonderButton createDragonsPlus$groupButton(int x, int y, Operation<PonderButton> original,
                                                       @Local PonderTagScreen.ItemEntry entry) {
        var group = createDragonsPlus$groups.get(entry.key());
        return group == null ? original.call(x, y) : new GroupedPonderButton(x, y, group);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void createDragonsPlus$openSelectedMember(CallbackInfo ci) {
        for (var child : children()) {
            if (child instanceof GroupedPonderButton button) {
                button.withCallback((mouseX, mouseY) -> {
                    if (!button.hasScene()) {
                        return;
                    }
                    centerScalingOn(mouseX, mouseY);
                    var screen = PonderUI.of(button.selectedId());
                    ((PonderUIAccessor) screen).createDragonsPlus$setReferredToByTag(tag);
                    ScreenOpener.transitionTo(screen);
                });
            }
        }
    }

    @Inject(method = "renderWindowForeground", at = @At("HEAD"), cancellable = true)
    private void createDragonsPlus$groupTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                float partialTicks, CallbackInfo ci) {
        for (var child : children()) {
            if (child instanceof GroupedPonderButton button && button.isVisible() && button.isMouseOver(mouseX, mouseY)) {
                List<Component> lines = button.getGroupTooltip();
                graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
                ci.cancel();
                return;
            }
        }
    }
}
