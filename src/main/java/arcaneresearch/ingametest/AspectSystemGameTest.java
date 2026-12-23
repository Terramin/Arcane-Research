package arcaneresearch.ingametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.invscan.InvScanServer;

/**
 * In-game checks for the aspect system: scanner identity, lookup cascade and
 * the reloadable derived layer.
 */
@GameTestHolder(Arcaneresearch.MODID)
public final class AspectSystemGameTest {

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private AspectSystemGameTest() {
    }

    /** Potions, books and tools must not share one display cache entry. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 20000)
    @PrefixGameTestTemplate(false)
    public static void scanIdentityIsComponentAware(GameTestHelper helper) {
        ItemStack swiftness = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.SWIFTNESS);
        ItemStack healing = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.HEALING);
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
    @GameTest(template = "default_3x3x3", timeoutTicks = 20000)
    @PrefixGameTestTemplate(false)
    public static void emptyExactDoesNotShadow(GameTestHelper helper) {
        ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
        damaged.getOrCreateTag().putInt("Damage", 5);
        AspectHelper.registerObjectTag(damaged, new AspectList());
        AspectHelper.registerObjectTag(BuiltInRegistries.ITEM.getKey(Items.DIAMOND_SWORD),
                new AspectList().add(Aspect.FIRE, 3));

        AspectList found = AspectHelper.getObjectAspects(damaged);
        if (found == null || found.getAmount(Aspect.FIRE) != 3) {
            helper.fail("empty exact entry shadowed the bare registration: " + found);
            return;
        }
        helper.succeed();
    }

    /** Cosmetic NBT must not drop the registered identity. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 20000)
    @PrefixGameTestTemplate(false)
    public static void cosmeticComponentsAreIgnored(GameTestHelper helper) {
        ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
        damaged.getOrCreateTag().putInt("Damage", 5);
        AspectHelper.registerObjectTag(damaged, new AspectList().add(Aspect.FIRE, 7));

        ItemStack named = damaged.copy();
        CompoundTag display = new CompoundTag();
        display.putString("Name", "renamed");
        named.getOrCreateTag().put("display", display);

        AspectList found = AspectHelper.getObjectAspects(named);
        if (found == null || found.getAmount(Aspect.FIRE) != 7) {
            helper.fail("custom name dropped the damage-keyed registration: " + found);
            return;
        }
        helper.succeed();
    }

    /** Reload drops only the derived layer, and publishes one generation. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 20000)
    @PrefixGameTestTemplate(false)
    public static void reloadDropsDerivedOnly(GameTestHelper helper) {
        String failure = null;
        try {
            ItemStack direct = new ItemStack(Items.STONE);
            AspectHelper.registerObjectTag(direct, new AspectList().add(Aspect.AIR, 1));
            ItemStack derived = new ItemStack(Items.STONE);
            derived.getOrCreateTag().putString("derived", "yes");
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
