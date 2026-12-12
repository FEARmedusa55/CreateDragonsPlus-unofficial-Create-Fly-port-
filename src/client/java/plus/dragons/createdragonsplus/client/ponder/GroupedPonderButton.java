package plus.dragons.createdragonsplus.client.ponder;

import com.zurrtum.create.catnip.registry.RegisteredObjectsHelper;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import com.zurrtum.create.client.ponder.foundation.ui.PonderButton;
import com.zurrtum.create.client.ponder.foundation.ui.PonderUI;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * One Ponder tag card standing for several entries. It cycles through them, and scrolling over it picks one.
 *
 * <p>Based on the button from Create: Dragons Plus 1.11.9 (LGPL-3.0-or-later), drawn without its
 * cross-fade, which relied on drawing calls 26.3 no longer has.
 */
public class GroupedPonderButton extends PonderButton {
    private static final int LAYER_OFFSET = 3;

    private final PonderTagGroups.ResolvedGroup group;
    private final List<ItemStack> stacks;
    private final PonderGroupCycle cycle;

    public GroupedPonderButton(int x, int y, PonderTagGroups.ResolvedGroup group) {
        super(x, y);
        this.group = group;
        this.stacks = group.members().stream()
                .map(id -> new ItemStack(RegisteredObjectsHelper.getItemOrBlock(id))).toList();
        this.cycle = new PonderGroupCycle(stacks.size());
        updateSelection();
    }

    public Identifier selectedId() {
        return group.members().get(cycle.selected());
    }

    public boolean hasScene() {
        return PonderIndex.getSceneAccess().doScenesExistForId(selectedId());
    }

    private void updateSelection() {
        showing(stacks.get(cycle.selected()));
        setMessage(stacks.get(cycle.selected()).getHoverName());
    }

    @Override
    public void tick() {
        super.tick();
        int before = cycle.selected();
        cycle.tick(isHovered);
        if (before != cycle.selected()) {
            updateSelection();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (!isVisible() || !isMouseOver(mouseX, mouseY) || deltaY == 0) {
            return false;
        }
        cycle.select(deltaY > 0 ? -1 : 1);
        updateSelection();
        return true;
    }

    @Override
    public void doRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        if (!isVisible()) {
            return;
        }
        // outlines of the cards behind this one
        for (int layer = Math.min(2, stacks.size() - 1); layer > 0; layer--) {
            int offset = layer * LAYER_OFFSET;
            graphics.fill(getX() + offset, getY() - offset, getX() + offset + width, getY() - offset + height, 0x30101020);
            graphics.outline(getX() + offset, getY() - offset, width, height, 0x60c0c0ff);
        }
        super.doRender(graphics, mouseX, mouseY, partialTicks);
        String count = Integer.toString(stacks.size());
        var font = Minecraft.getInstance().font;
        graphics.text(font, count, getX() + width - font.width(count) + 1, getY() + height - 6, 0xFFFFFFFF);
    }

    public List<Component> getGroupTooltip() {
        cycle.settle();
        var tooltip = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), stacks.get(cycle.selected())));
        tooltip.add(Component.empty());
        tooltip.add(group.title().copy().withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("create_dragons_plus.ponder.group.position",
                cycle.selected() + 1, stacks.size()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("create_dragons_plus.ponder.group.scroll").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable(hasScene() ? "create_dragons_plus.ponder.group.open"
                : "create_dragons_plus.ponder.group.no_scene").withStyle(ChatFormatting.DARK_GRAY));
        return tooltip;
    }
}
