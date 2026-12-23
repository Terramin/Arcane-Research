package arcaneresearch.ingametest;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.invscan.InvScanServer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/**
 * In-game checks for the aspect system: scanner identity, lookup cascade and
 * the reloadable derived layer.
 */
public final class AspectSystemGameTest {

    private AspectSystemGameTest() {
    }

    /** Potions, books and tools must not share one display cache entry. */
    public static void scanIdentityIsComponentAware(GameTestHelper helper) {
        ItemStack swiftness = PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS);
        ItemStack healing = PotionContents.createItemStack(Items.POTION, Potions.HEALING);
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);

        if (InvScanServer.displayScanKey(swiftness)
                .equals(InvScanServer.displayScanKey(healing))) {
            helper.fail("two different potions share one display scan key");
            return;
        }
        if (InvScanServer.displayScanKey(swiftness)
                .equals(InvScanServer.displayScanKey(book))) {
            helper.fail("a potion and a book share one display scan key");
            return;
        }
        // The wallet key stays legacy on purpose so existing progress survives.
        if (!InvScanServer.itemScanKey(swiftness).equals(InvScanServer.itemScanKey(healing))) {
            helper.fail("wallet key changed; existing scan progress would be lost");
            return;
        }
        helper.succeed();
    }

    /** An empty exact entry must not hide a broader registration. */
    public static void emptyExactDoesNotShadow(GameTestHelper helper) {
        ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
        damaged.set(DataComponents.DAMAGE, 5);
        AspectHelper.registerObjectTag(damaged, new AspectList());
        AspectHelper.registerObjectTag(
                BuiltInRegistries.ITEM.getKey(Items.DIAMOND_SWORD),
                new AspectList().add(Aspect.FIRE, 3));

        AspectList found = AspectHelper.getObjectAspects(damaged);
        if (found == null || found.getAmount(Aspect.FIRE) != 3) {
            helper.fail("empty exact entry shadowed the bare registration: " + found);
            return;
        }
        helper.succeed();
    }

    /** Cosmetic components must not drop the registered identity. */
    public static void cosmeticComponentsAreIgnored(GameTestHelper helper) {
        ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
        damaged.set(DataComponents.DAMAGE, 5);
        AspectHelper.registerObjectTag(damaged, new AspectList().add(Aspect.FIRE, 7));

        ItemStack named = damaged.copy();
        named.set(DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal("renamed"));
        AspectList found = AspectHelper.getObjectAspects(named);
        if (found == null || found.getAmount(Aspect.FIRE) != 7) {
            helper.fail("custom name dropped the damage-keyed registration: " + found);
            return;
        }
        helper.succeed();
    }

    /** Reload drops only the derived layer, and publishes one generation. */
    public static void reloadDropsDerivedOnly(GameTestHelper helper) {
        String failure = null;
        try {
            ItemStack direct = new ItemStack(Items.STONE);
            AspectHelper.registerObjectTag(direct, new AspectList().add(Aspect.AIR, 1));
            ItemStack derived = new ItemStack(Items.STONE);
            derived.set(DataComponents.CUSTOM_NAME,
                    net.minecraft.network.chat.Component.literal("derived"));
            AspectHelper.putDerivedOverride(derived, new AspectList().add(Aspect.WATER, 2));

            long before = AspectHelper.aspectGeneration();
            AspectHelper.beginBatch();
            AspectHelper.clearDerivedTags();
            AspectHelper.registerObjectTag(derived, new AspectList().add(Aspect.WATER, 3));
            AspectHelper.endBatch();

            if (AspectHelper.aspectGeneration() != before + 1) {
                failure = "a reload batch must publish exactly one generation";
            } else if (AspectHelper.getObjectAspects(direct) == null) {
                failure = "a direct registration was dropped by the reload";
            } else {
                AspectList rebuilt = AspectHelper.getObjectAspects(derived);
                if (rebuilt == null || rebuilt.getAmount(Aspect.WATER) != 3) {
                    failure = "the derived entry was not rebuilt: " + rebuilt;
                }
            }
        } finally {
            // Other game tests share this static store: rebuild the real
            // data-derived layer before leaving.
            arcaneresearch.api.ArcaneresearchApi.reloadAspectTags();
        }
        if (failure != null) {
            helper.fail(failure);
            return;
        }
        helper.succeed();
    }
}
