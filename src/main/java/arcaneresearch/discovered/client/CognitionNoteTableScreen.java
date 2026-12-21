package arcaneresearch.discovered.client;

import arcaneresearch.helper.GuiBlitHelper;
import arcaneresearch.helper.IDsHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.lib.AspectRenderer;
import arcaneresearch.discovered.note.ItemDiscoveredResearchNote;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.api.research.notes.NoteDisplay;
import arcaneresearch.discovered.note.DiscoveredNotes;
import arcaneresearch.discovered.table.CognitionNoteTableMenu;
import arcaneresearch.discovered.table.CognitionNoteTableTile;
import org.jetbrains.annotations.NotNull;

public class CognitionNoteTableScreen extends AbstractContainerScreen<CognitionNoteTableMenu> {
    private static final Identifier BG =
            IDsHelper.mod("textures/gui/guiresearchtable.png");
    private static final Identifier PARCHMENT =
            IDsHelper.mod("textures/misc/parchment.png");
    private static final Identifier UNKNOWN_ICON =
            IDsHelper.mod("textures/aspects/_unknown.png");

    private float popupScale = 0.05F;
    private long buttonCooldown;
    private final List<int[]> coords = new ArrayList<>();
    private final List<NoteData.AspectRequirement> diagram = new ArrayList<>();
    private ItemStack cachedNoteSource = ItemStack.EMPTY;
    private NoteData cachedNoteData;

    public CognitionNoteTableScreen(CognitionNoteTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 240, 242);
        inventoryLabelY = 148;
    }

    private boolean buttonActive() {
        return buttonCooldown <= System.currentTimeMillis() && isResearchActive();
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        drawBackground(graphics, graphics.mouseX(), graphics.mouseY());
    }

    private void drawBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        GuiBlitHelper.blit(graphics, BG, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        GuiBlitHelper.blit(graphics, BG, leftPos + 76, topPos + 40, 241, buttonActive() ? 0 : 15, 15, 15, 256, 256);
        boolean safe = menu.isSafe();
        GuiBlitHelper.blit(graphics, BG, leftPos + 51, topPos + 130, safe ? 109 : 87, 246, 29, 7, 256, 256);
        int safeX = mouseX - leftPos - 51;
        int safeY = mouseY - topPos - 130;
        if (safeX >= 0 && safeY >= 0 && safeX < 29 && safeY < 7) {
            String mode = Component.translatable(safe
                    ? "gui.arcaneresearch.cognition.cursory"
                    : "gui.arcaneresearch.cognition.thorough").getString();
            graphics.pose().pushMatrix();
            graphics.pose().translate(leftPos + 65.0F, topPos + 142.0F);
            graphics.pose().scale(0.65F, 0.65F);
            graphics.text(font, mode, -font.width(mode) / 2, 0, 0xFFAEAE5E, false);
            graphics.pose().popMatrix();
        }
        NoteData note = noteData();
        for (int a = 0; a < CognitionNoteTableTile.INPUT_COUNT; a++) {
            Aspect aspect = menu.getTagAspect(a);
            if (aspect == null) {
                continue;
            }
            String tag = aspect.getTag();
            float opacity = note != null && tag != null && note.failed(tag) >= 10 ? 0.15F : 1.0F;
            AspectRenderer.drawAspect(graphics, leftPos + 48, topPos + 32 + 16 * a,
                    aspect, menu.getTagAmount(a), (int) menu.getTagBonus(a), opacity, false);
        }
        drawResearchData(graphics, note, leftPos + 167, topPos + 76);
        drawPopup(graphics, mouseX, mouseY);
    }

    private NoteData noteData() {
        ItemStack note = menu.getNoteStack();
        if (note == null || note.isEmpty() || !(note.getItem() instanceof ItemDiscoveredResearchNote)) {
            cachedNoteSource = ItemStack.EMPTY;
            cachedNoteData = null;
            return null;
        }
        if (!ItemStack.matches(note, cachedNoteSource)) {
            cachedNoteSource = note.copy();
            cachedNoteData = NoteData.read(note);
        }
        return cachedNoteData;
    }

    private void drawResearchData(GuiGraphicsExtractor graphics, NoteData note, int x, int y) {
        coords.clear();
        diagram.clear();
        if (note == null || note.key() == null) {
            return;
        }
        float total = note.progress();
        for (NoteData.AspectRequirement requirement : note.requirements()) {
            if (requirement.aspect() == null) {
                continue;
            }
            if (requirement.progress() > 0.0F || total >= NoteDisplay.TEXT_REVEALED_PROGRESS) {
                diagram.add(requirement);
            }
        }
        if (diagram.isEmpty()) {
            return;
        }
        int count = diagram.size();
        float slice = 360.0F / count;
        float rotation = -90.0F;
        for (int a = 0; a < count; a++) {
            float progress = diagram.get(a).progress();
            float radius = 15.0F + 40.0F * progress;
            int px = (int) (x + Mth.cos(rotation / 180.0F * Mth.PI) * radius) - 8;
            int py = (int) (y + Mth.sin(rotation / 180.0F * Mth.PI) * radius) - 8;
            rotation += slice;
            coords.add(new int[]{px, py});
        }
        for (int a = 0; a < count; a++) {
            NoteData.AspectRequirement requirement = diagram.get(a);
            if (!NoteDisplay.isAspectVisible(requirement)
                    && total < NoteDisplay.DIAGRAM_REVEALED_PROGRESS) {
                GuiBlitHelper.blit(graphics, UNKNOWN_ICON, coords.get(a)[0], coords.get(a)[1],
                        0, 0, 16, 16, 16, 16);
            } else {
                AspectRenderer.drawAspect(graphics, coords.get(a)[0], coords.get(a)[1],
                        requirement.aspect(), 0, 0, 1.0F, false);
            }
        }
        if (count > 1) {
            for (int a = 0; a < count; a++) {
                float instability = 1.0F - (diagram.get(a).progress() + total) / 2.0F;
                int[] point = coords.get(a);
                DiscoveredGuiLines.unstable(graphics, x, y, point[0] + 8, point[1] + 8, instability, 0.5F);
                if (count > 2) {
                    for (int b = a + 1; b < count; b++) {
                        int[] other = coords.get(b);
                        DiscoveredGuiLines.unstable(graphics, other[0] + 8, other[1] + 8,
                                point[0] + 8, point[1] + 8, instability, 0.5F);
                    }
                }
            }
        }
        for (int a = 0; a < count; a++) {
            if (diagram.get(a).progress() >= 1.0F) {
                int px = coords.get(a)[0];
                int py = coords.get(a)[1];
                DiscoveredGuiLines.unstable(graphics, px - 1, py - 1, px - 1, py + 17, 0.3F, 1.0F);
                DiscoveredGuiLines.unstable(graphics, px - 1, py - 1, px + 17, py - 1, 0.3F, 1.0F);
                DiscoveredGuiLines.unstable(graphics, px + 17, py - 1, px + 17, py + 17, 0.3F, 1.0F);
                DiscoveredGuiLines.unstable(graphics, px - 1, py + 17, px + 17, py + 17, 0.3F, 1.0F);
            }
        }
    }

    private void drawPopup(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int hx = mouseX - leftPos - 103;
        int hy = mouseY - topPos - 12;
        if (hx >= 0 && hy >= 0 && hx < 17 && hy < 17) {
            popupScale *= 1.25F;
            if (popupScale > 0.48F) {
                popupScale = 0.48F;
            }
        } else if (popupScale > 0.05F) {
            popupScale *= 0.75F;
            if (popupScale < 0.05F) {
                popupScale = 0.05F;
            }
        }
        if (popupScale <= 0.05F) {
            return;
        }
        NoteData data = noteData();
        if (data == null || data.key() == null) {
            return;
        }
        Component desc = describe(data.key());
        if (desc == null) {
            return;
        }
        DiscoveredNoteText.Fit fit = DiscoveredNoteText.parchmentFit(
                font, desc, !NoteDisplay.isTextRevealed(data), 130, 1.0F, 150.0F, 0.5F);
        List<FormattedCharSequence> lines = fit.lines();
        float scale = fit.scale();
        graphics.pose().pushMatrix();
        graphics.pose().translate(leftPos + 105.0F, topPos + 14.0F);
        graphics.pose().scale(popupScale, popupScale);
        GuiBlitHelper.blit(graphics, PARCHMENT, 0, 0, 0, 0, 256, 256, 256, 256);
        graphics.pose().scale(1.5F, 1.5F);
        graphics.pose().scale(scale, scale);
        float totalH = lines.size() * font.lineHeight;
        float startY = 80.0F / scale - totalH / 2.0F;
        for (int i = 0; i < lines.size(); i++) {
            graphics.text(font, lines.get(i), (int) (22.0F / scale),
                    (int) (startY + i * font.lineHeight), 0xFF201510, false);
        }
        graphics.pose().popMatrix();
    }

    private boolean isResearchActive() {
        if (menu.getTagAspect(0) == null) {
            return false;
        }
        ItemStack note = menu.getNoteStack();
        if (note == null || note.isEmpty()) {
            return menu.getSlot(CognitionNoteTableTile.PAPER_SLOT).hasItem();
        }
        NoteData data = noteData();
        return data != null && !data.isComplete();
    }

    private Component describe(String key) {
        return DiscoveredNotes.researchText(key);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // 26.4 renumbered mouse buttons (MOUSE_BUTTON_LEFT is 1, not 0), so use
        // the semantic check instead of comparing against the legacy 0.
        if (event.isLeftMouse() && minecraft != null && minecraft.gameMode != null) {
            int x = (int) event.x() - leftPos;
            int y = (int) event.y() - topPos;
            if (x >= 76 && x < 91 && y >= 40 && y < 55 && buttonActive()) {
                minecraft.gameMode.handleInventoryButtonClick(
                        menu.containerId, CognitionNoteTableMenu.BUTTON_RESEARCH);
                buttonCooldown = System.currentTimeMillis() + 150L;
                return true;
            }
            if (x >= 51 && x < 130 && y >= 128 && y < 140
                    && buttonCooldown <= System.currentTimeMillis()) {
                minecraft.gameMode.handleInventoryButtonClick(
                        menu.containerId, CognitionNoteTableMenu.BUTTON_TOGGLE_SAFE);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractTooltip(graphics, graphics.mouseX(), graphics.mouseY());
    }

    private void extractTooltip(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = mouseX - leftPos;
        int y = mouseY - topPos;
        if (x >= 76 && x < 91 && y >= 40 && y < 55) {
            graphics.setTooltipForNextFrame(
                    Component.translatable("gui.arcaneresearch.cognition.do_research"), mouseX, mouseY);
            return;
        }
        for (int i = 0; i < CognitionNoteTableTile.INPUT_COUNT; i++) {
            Aspect aspect = menu.getTagAspect(i);
            if (aspect == null) {
                continue;
            }
            String tag = aspect.getTag();
            if (tag == null) {
                continue;
            }
            int ix = leftPos + 48;
            int iy = topPos + 32 + i * 16;
            if (mouseX >= ix && mouseX < ix + 16 && mouseY >= iy && mouseY < iy + 16) {
                List<Component> lines = new ArrayList<>();
                lines.add(Component.translatable("arcaneresearch.aspect." + tag));
                graphics.setTooltipForNextFrame(font, lines, Optional.empty(), mouseX, mouseY);
            }
        }
        NoteData note = noteData();
        if (note == null || note.key() == null) {
            return;
        }
        int limit = Math.min(diagram.size(), coords.size());
        for (int a = 0; a < limit; a++) {
            int mx = mouseX - coords.get(a)[0];
            int my = mouseY - coords.get(a)[1];
            if (mx >= 0 && my >= 0 && mx < 16 && my < 16) {
                NoteData.AspectRequirement requirement = diagram.get(a);
                Aspect aspect = requirement.aspect();
                if (aspect == null || aspect.getTag() == null) {
                    continue;
                }
                String tag = aspect.getTag();
                List<Component> lines = new ArrayList<>(
                        List.of(Component.translatable("arcaneresearch.aspect." + tag)));
                float progress = requirement.progress();
                if (progress > NoteDisplay.ASPECT_PERCENT_PROGRESS) {
                    lines.add(Component.literal(String.valueOf((int) (progress * 100.0F)))
                            .append(Component.translatable("arcaneresearch.thaumcraft.discoveryprogress")));
                }
                graphics.setTooltipForNextFrame(font, lines, Optional.empty(), mouseX, mouseY);
            }
        }
    }

    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics) {
    }
}
