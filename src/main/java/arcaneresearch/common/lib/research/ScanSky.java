package arcaneresearch.common.lib.research;

import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.items.IScribeTools;
import arcaneresearch.api.research.IScanThing;
import arcaneresearch.common.lib.scan.ScanAspects;
import arcaneresearch.common.lib.scan.ScanPlatform;
import arcaneresearch.common.lib.scan.ScanSkyModel;
import arcaneresearch.common.lib.utils.InventoryUtils;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.init.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Set;

/**
 * The celestial scan thing: studying the sun, the moon or a star with the
 * thaumometer.
 *
 * <p>Geometry lives in {@link ScanSkyAngles}, the platform sky values in
 * {@link ScanPlatform} and the celestial research key in
 * {@link ScanAspects#skyResearchKey}. This class only decides what note to
 * hand out and what to research.</p>
 */
public class ScanSky implements IScanThing {

    @Override
    public boolean checkThing(Player player, Object obj) {
        if (player == null) return false;
        if (obj != null) return false;
        if (player.getXRot() > 0.0f) return false;
        if (!player.level().canSeeSky(player.blockPosition().above())) return false;
        if (!player.level().dimension().equals(Level.OVERWORLD)) return false;
        if (!ArcaneresearchCapabilities.knowsResearchStrict(player, "CELESTIALSCANNING")) return false;
        return !ScanSkyModel.resolve(ScanPlatform.sky(player.level(), player),
                ScanAspects.aim(player), ScanPlatform.worldDay(player.level())).isNone();
    }

    @Override
    public void onSuccess(Player player, Object object) {
        if (player == null) return;
        if (object != null || player.getXRot() > 0.0f) return;

        Level level = player.level();
        if (!level.canSeeSky(player.blockPosition().above())) return;
        if (!ArcaneresearchCapabilities.knowsResearchStrict(player, "CELESTIALSCANNING")) return;

        ScanSkyModel.Result result = ScanSkyModel.resolve(ScanPlatform.sky(level, player),
                ScanAspects.aim(player), ScanPlatform.worldDay(level));
        if (result.isNone()) return;
        String key = result.key();
        if (ArcaneresearchCapabilities.isResearchKnown(player, key)) {
            player.sendOverlayMessage(Component.translatable("arcaneresearch.celestial.fail.1"));
            return;
        }
        if (hasScribingTools(player)
                && InventoryUtils.consumePlayerItem(player, new ItemStack(Items.PAPER), false, true)) {
            giveNote(player, result.noteMeta());
            ArcaneresearchApi.internalMethods.progressResearch(player, key);
        } else {
            player.sendOverlayMessage(Component.translatable("arcaneresearch.celestial.fail.2"));
        }
        cleanResearch(player, "CEL_" + ScanPlatform.worldDay(level) + "_");
    }

    private boolean hasScribingTools(Player player) {
        if (player == null) return false;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack != null && !stack.isEmpty() && stack.getItem() instanceof IScribeTools) {
                return true;
            }
        }
        return false;
    }

    private void giveNote(Player player, int meta) {
        ItemStack stack = switch (meta) {
            case 0  -> new ItemStack(ModItems.CELESTIAL_NOTES_SUN.get());
            case 1  -> new ItemStack(ModItems.CELESTIAL_NOTES_STARS_1.get());
            case 2  -> new ItemStack(ModItems.CELESTIAL_NOTES_STARS_2.get());
            case 3  -> new ItemStack(ModItems.CELESTIAL_NOTES_STARS_3.get());
            case 4  -> new ItemStack(ModItems.CELESTIAL_NOTES_STARS_4.get());
            case 5  -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_1.get());
            case 6  -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_2.get());
            case 7  -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_3.get());
            case 8  -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_4.get());
            case 9  -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_5.get());
            case 10 -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_6.get());
            case 11 -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_7.get());
            case 12 -> new ItemStack(ModItems.CELESTIAL_NOTES_MOON_8.get());
            default -> ItemStack.EMPTY;
        };
        if (stack.isEmpty()) return;
        PlayerItemHelper.give(player, stack);
    }

    private void cleanResearch(Player player, String dayPrefix) {
        if (player == null) return;

        var knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge == null) return;

        Set<String> research = knowledge.getResearchList();
        String playerName = player.getName().getString();

        if (research == null || research.isEmpty()) {
            ResearchManager.syncList.put(playerName, true);
            return;
        }

        ArrayList<String> toRemove = null;
        for (String key : research) {
            if (key != null && key.startsWith("CEL_") && !key.startsWith(dayPrefix)) {
                if (toRemove == null) toRemove = new ArrayList<>();
                toRemove.add(key);
            }
        }
        if (toRemove != null) {
            for (String key : toRemove) {
                knowledge.removeResearch(key);
            }
        }
        ResearchManager.syncList.put(playerName, true);
    }

    @Override
    public String getResearchKey(Player player, Object object) {
        return "";
    }
}
