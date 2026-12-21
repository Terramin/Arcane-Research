package arcaneresearch.discovered.client;

import java.util.List;

import net.neoforged.api.distmarker.Dist;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.discovered.table.HexTableNetwork;
import arcaneresearch.discovered.table.HexUtils;
import arcaneresearch.discovered.table.MsgCombine;
import arcaneresearch.discovered.table.MsgDupe;
import arcaneresearch.discovered.table.MsgPlaceAspect;
import arcaneresearch.init.ModSounds;
import arcaneresearch.discovered.table.HexResearchNoteData.HexEntry;

public class HexTableInput {
    private final HexResearchTableScreen s;

    public HexTableInput(HexResearchTableScreen screen) {
        this.s = screen;
    }

    Aspect poolHit(double mx, double my) {
        if (s == null || !s.hasTools()) {
            return null;
        }
        List<Aspect> order = s.poolView();
        if (order == null) {
            return null;
        }
        int skip = s.page * 5;
        if (skip < 0) {
            skip = 0;
        }
        int baseX = s.left + HexTableDraw.POOL_X;
        int baseY = s.top + HexTableDraw.POOL_Y;
        int idx = 0;
        int shown = 0;
        for (Aspect aspect : order) {
            if (idx < skip) {
                idx++;
                continue;
            }
            if (shown >= 25) {
                break;
            }
            int xx = shown / 5 * 16;
            int yy = shown % 5 * 16;
            if (s.inZone(mx, my, baseX + xx, baseY + yy, 16, 16)) {
                if (aspect != null && s.shownAmount(aspect) + s.shownBonus(aspect) > 0) {
                    return aspect;
                }
                return null;
            }
            idx++;
            shown++;
        }
        return null;
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (s == null) {
            return false;
        }
        s.refreshNote();
        // 26.4 renumbered mouse buttons (MOUSE_BUTTON_LEFT is 1, not 0).
        if (button != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        if (s.inZone(mx, my, s.left + 35, s.top + 139, 32, 16)) {
            if (s.select1 != null && s.select2 != null
                    && System.nanoTime() - s.lastCombineClick > 200000000L) {
                s.lastCombineClick = System.nanoTime();
                s.sfx(ModSounds.CLACK.get(), 0.4F);
                s.sfx(ModSounds.HH_ON.get(), 0.3F);
                doCombine();
            }
            return true;
        }
        if (s.note != null && s.note.complete
                && s.inZone(mx, my, s.left + 37, s.top + 5, 24, 24)) {
            s.sfx(ModSounds.CLACK.get(), 0.4F);
            HexTableNetwork.sendToServer(new MsgDupe());
            return true;
        }
        if (s.inZone(mx, my, s.left + 27, s.top + 121, 24, 8)) {
            if (s.page > 0) {
                s.page--;
                s.sfx(ModSounds.KEY.get(), 0.3F);
            }
            return true;
        }
        if (s.inZone(mx, my, s.left + 51, s.top + 121, 24, 8)) {
            List<Aspect> pool = s.poolView();
            int poolSize = pool == null ? 0 : pool.size();
            if (s.page < s.lastPage(poolSize)) {
                s.page++;
                s.sfx(ModSounds.KEY.get(), 0.3F);
            }
            return true;
        }
        if (s.select1 != null && s.inZone(mx, my, s.left + 11, s.top + 137, 16, 16)) {
            s.select1 = null;
            s.sfx(ModSounds.HH_OFF.get(), 0.2F, s.jitterPitch());
            return true;
        }
        if (s.select2 != null && s.inZone(mx, my, s.left + 71, s.top + 137, 16, 16)) {
            s.select2 = null;
            s.sfx(ModSounds.HH_OFF.get(), 0.2F, s.jitterPitch());
            return true;
        }
        Aspect poolAspect = poolHit(mx, my);
        if (poolAspect != null) {
            s.dragging = true;
            s.dragged = poolAspect;
            s.dragX = mx;
            s.dragY = my;
            s.sfx(ModSounds.HH_OFF.get(), 0.2F, s.jitterPitch());
            return true;
        }
        HexUtils.Hex hex = s.sheetHex(mx, my);
        if (hex != null && s.note != null) {
            HexEntry entry = s.note.hexEntries.get(hex.toString());
            if (entry != null && entry.type == 2) {
                s.sfx(ModSounds.HH_ON.get(), 0.3F);
                s.sfx(ModSounds.ERASE.get(), 0.2F, s.jitterPitch());
                HexTableNetwork.sendToServer(new MsgPlaceAspect(hex.q, hex.r, ""));
                return true;
            }
        }
        return false;
    }

    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (s == null) {
            return false;
        }
        if (s.dragging) {
            s.dragX = mx;
            s.dragY = my;
            return true;
        }
        return false;
    }

    public boolean mouseReleased(double mx, double my, int button) {
        if (s == null) {
            return false;
        }
        // 26.4 renumbered mouse buttons (MOUSE_BUTTON_LEFT is 1, not 0).
        if (!s.dragging || button != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        s.dragging = false;
        Aspect drop = s.dragged;
        s.dragged = null;
        if (drop == null) {
            return true;
        }
        HexUtils.Hex hex = s.sheetHex(mx, my);
        if (hex != null) {
            String tag = drop.getTag();
            if (tag != null) {
                s.sfx(ModSounds.HH_ON.get(), 0.3F);
                s.sfx(ModSounds.WRITE.get(), 0.2F);
                HexTableNetwork.sendToServer(new MsgPlaceAspect(hex.q, hex.r, tag));
            }
            return true;
        }
        if (s.inZone(mx, my, s.left + 4, s.top + 130, 32, 32)) {
            s.select1 = drop;
            return true;
        }
        if (s.inZone(mx, my, s.left + 63, s.top + 130, 32, 32)) {
            s.select2 = drop;
            return true;
        }
        Aspect same = poolHit(mx, my);
        if (same != null && same == drop) {
            if (s.select1 == null) {
                s.select1 = drop;
            } else if (s.select2 == null) {
                s.select2 = drop;
            }
        }
        return true;
    }

    private void doCombine() {
        if (s == null) {
            return;
        }
        if (s.select1 != null && s.select2 != null) {
            String t1 = s.select1.getTag();
            String t2 = s.select2.getTag();
            if (t1 != null && t2 != null) {
                HexTableNetwork.sendToServer(new MsgCombine(t1, t2));
            }
        }
        s.select1 = null;
        s.select2 = null;
    }
}