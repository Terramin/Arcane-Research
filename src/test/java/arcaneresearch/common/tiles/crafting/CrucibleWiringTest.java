package arcaneresearch.common.tiles.crafting;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@DisplayName("Тигель: регрессионные проверки исходника")
class CrucibleWiringTest {

    private static final Path JAVA = Path.of(System.getProperty(
            "arcaneresearch.resources.dir", Path.of("src", "main", "resources").toString()))
            .getParent().resolve("java");

    private static String java(String relativePath) {
        try {
            return Files.readString(JAVA.resolve(relativePath), StandardCharsets.UTF_8)
                    .replaceAll("\\s+", "");
        } catch (IOException e) {
            return fail("Cannot read " + relativePath, e);
        }
    }

    private static final String MANAGER =
            "arcaneresearch/common/lib/crafting/ArcaneresearchCraftingManager.java";
    private static final String TILE = "arcaneresearch/common/tiles/crafting/TileCrucible.java";
    private static final String BLOCK = "arcaneresearch/common/blocks/crafting/BlockCrucible.java";

    @Test
    @DisplayName("research gate requires a player and uses strict compound-aware checks")
    void researchGate() {
        String manager = java(MANAGER);
        int start = manager.indexOf("publicstaticCrucibleMatchfindMatchingCrucibleRecipe(");
        assertTrue(start >= 0);
        int end = manager.indexOf("privatestaticbooleanknowsRecipe(", start);
        String method = manager.substring(start, end);
        assertTrue(method.contains("player==null"));
        assertTrue(method.contains("knowsRecipe(player,"));
        assertTrue(manager.contains("knowsResearchStrict(player,research)"));
        int helper = manager.indexOf("privatestaticbooleanknowsRecipe(");
        assertTrue(helper >= 0);
        assertFalse(manager.substring(helper, helper + 300).contains("isResearchKnown"));
    }

    @Test
    @DisplayName("unknown items do not get a synthetic ENTROPY aspect")
    void noEntropyFallback() {
        String manager = java(MANAGER);
        assertFalse(manager.contains("fallback.add(Aspect.ENTROPY)"));
        assertTrue(manager.contains("returnret;"));
    }

    @Test
    @DisplayName("best matching recipe is chosen by vis size, not load order")
    void bestRecipeSelection() {
        String manager = java(MANAGER);
        assertFalse(manager.contains("intbestvis=0"));
        assertTrue(manager.contains("visSize()>highest"));
        assertTrue(manager.contains("ArcaneresearchApi.getCraftingRecipes().values()"));
    }

    @Test
    @DisplayName("fluid capability syncs the tile on real fill and drain")
    void fluidSync() {
        String tile = java(TILE);
        
        assertTrue(tile.contains("classSyncingFluidTankextendsFluidStacksResourceHandler"));
        assertTrue(tile.contains("try(Transactiontx=Transaction.openRoot())"));
        assertTrue(tile.contains("tx.commit()"));
        assertTrue(tile.contains("getCapability(BlockCapability"));
    }

    @Test
    @DisplayName("spill syncs even with no aspects; block update follows bucket interaction")
    void spillAndBlockUpdate() {
        String tile = java(TILE);
        int start = tile.indexOf("publicvoidspillRandom()");
        assertTrue(start >= 0);
        String method = tile.substring(start, start + 600);
        assertFalse(method.contains("aspects.size()<=0"));
        assertTrue(method.contains("markDirtyAndSync()"));

        String block = java(BLOCK);
        assertTrue(block.contains("sendBlockUpdated(pos,state,state,3)"));
    }

    @Test
    @DisplayName("essentia containers replace base aspects instead of merging them")
    void essentiaContainerReplacement() {
        String manager = java(MANAGER);
        assertTrue(manager.contains("AspectTagRules.containerAspects("));
        assertFalse(manager.contains("merged.add(tag,aspects.getAmount(tag))"));
        String rules = java("arcaneresearch/common/lib/crafting/AspectTagRules.java");
        assertTrue(rules.contains("returncontained.copy()"));
    }

    @Test
    @DisplayName("boiling event plays the spill sound")
    void boilSound() {
        String tile = java(TILE);
        assertTrue(tile.contains("playLocalSound("));
        assertTrue(tile.contains("ModSounds.SPILL.get()"));
    }

    @Test
    @DisplayName("string tag registrations are deferred until tags are bound")
    void deferredTagRegistration() {
        String api = java("arcaneresearch/api/ArcaneresearchApi.java");
        assertTrue(api.contains("flushPendingTags()"));
        assertTrue(api.contains("isBound()"));
        assertTrue(api.contains("Cannotresolveaspecttag"));

        String handler = java("arcaneresearch/common/lib/events/TagReloadHandler.java");
        assertTrue(handler.contains("TagsUpdatedEvent"));
        // The reload entry point rebuilds the retained tag layer and applies
        // any pending registration whose tag is now bound.
        assertTrue(handler.contains("ArcaneresearchApi.reloadAspectTags()"));
        assertTrue(api.contains("publicstaticvoidreloadAspectTags()"));
        assertTrue(api.contains("RETAINED_TAGS"));
    }

    @Test
    @DisplayName("ConfigAspects avoids item tags that do not exist in 1.20.1")
    void noMissingItemTags() {
        String config = java("arcaneresearch/common/config/ConfigAspects.java");
        for (String missing : new String[]{"minecraft:grass", "forge:dirt", "forge:vines",
                "forge:dusts/iron", "forge:dusts/gold", "forge:dusts/copper"}) {
            assertFalse(config.contains("\"" + missing + "\""), missing);
        }
        assertTrue(config.contains("newItemStack(Blocks.DIRT)"));
    }

    @Test
    @DisplayName("unknown items cache an empty aspect list instead of rescanning recipes")
    void emptyAspectsCached() {
        String manager = java(MANAGER);
        assertTrue(manager.contains("AspectListempty=newAspectList()"));
        assertTrue(manager.contains("registerObjectTag(stack,empty)"));
    }

    @Test
    @DisplayName("enchantments use the profile table and books read StoredEnchantments")
    void enchantmentAspects() {
        String manager = java(MANAGER);
        assertTrue(manager.contains("EnchantmentAspectRules.contribution("));
        assertTrue(manager.contains("EnchantmentAspectRules.vanillaRarityBonus("));
        assertFalse(manager.contains("Aspect.MAGIC,enchantments.size()*3"));
    }

    @Test
    @DisplayName("recipe recursion goes through getObjectTags, not a stripped-down helper")
    void recursionUsesObjectTags() {
        String manager = java(MANAGER);
        assertFalse(manager.contains("getTagsRecursive("));
        assertTrue(manager.contains("getObjectTags(cat,history)"));
        assertTrue(manager.contains("getObjectTags(stacks[0],history)"));
        assertTrue(manager.contains("getObjectTags(remainder,history)"));
    }

    @Test
    @DisplayName("object tags are culled to ten aspects")
    void cullingApplied() {
        String manager = java(MANAGER);
        assertTrue(manager.contains("OBJECT_ASPECT_CAP=10"));
        assertTrue(manager.contains("AspectHelper.cullTags(capAspects(aspects,ASPECT_CAP),OBJECT_ASPECT_CAP)"));
    }

    @Test
    @DisplayName("dispenser water bucket fills the crucible; full tank never falls through to smelting")
    void waterBucketHandling() {
        String block = java(BLOCK);
        assertTrue(block.contains("implementsLiquidBlockContainer"));
        assertTrue(block.contains("publicbooleancanPlaceLiquid("));
        assertTrue(block.contains("publicbooleanplaceLiquid("));
        assertTrue(block.contains("crucible.getTank().getFluidAmount()==0"));
        assertTrue(block.contains("TileCrucible.TANK_CAPACITY"));

        
        int start = block.indexOf("publicInteractionResultuseItemOn(");
        assertTrue(start >= 0);
        String method = block.substring(start, Math.min(block.length(), start + 3000))
                .replaceAll("\\s+", "");
        int capacity = method.indexOf("getFluidAmount()<crucible.getTank().getCapacity()");
        int success = method.indexOf("returnInteractionResult.SUCCESS", capacity);
        int smelt = method.indexOf("hit.getDirection()", capacity);
        assertTrue(capacity >= 0 && success > capacity && smelt > success,
                "water bucket must return SUCCESS before the smelting branch");
        assertTrue(method.contains("}}returnInteractionResult.SUCCESS;}"),
                "the SUCCESS return must sit outside the capacity check");
    }

    @Test
    @DisplayName("right click smelts exactly one item from the held stack")
    void oneItemPerClick() {
        String block = java(BLOCK);
        int start = block.indexOf("publicInteractionResultuseItemOn(");
        assertTrue(start >= 0);
        String method = block.substring(start, Math.min(block.length(), start + 3000))
                .replaceAll("\\s+", "");

        assertTrue(method.contains("single.setCount(1)"));
        assertTrue(method.contains("crucible.attemptSmelt(single,"));
        assertFalse(method.contains("crucible.attemptSmelt(heldItem.copy()"));

        
        int failure = method.indexOf("if(result==null||result.isEmpty())");
        int shrink = method.indexOf("CreativeHelper.consumeOne(player,heldItem)");
        int success = method.indexOf("returnInteractionResult.SUCCESS", shrink);
        assertTrue(failure >= 0 && shrink > failure && success > shrink,
                "stack must shrink only when the single item was consumed");
        assertFalse(method.contains("player.setItemInHand(hand)"));
    }

    @Test
    @DisplayName("crafting event is fired for the player with the crafted output")
    void craftingEventFired() {
        String tile = java(TILE);
        assertTrue(tile.contains("EventHooks.firePlayerCraftingEvent(player,out,"));
        assertTrue(tile.contains("newnet.minecraft.world.SimpleContainer(item.copy())"));
    }

    @Test
    @DisplayName("recipes with null aspects are skipped before matching")
    void nullAspectsSkippedBeforeMatch() {
        String manager = java(MANAGER);
        assertTrue(manager.contains("crucibleRecipe.getAspects()!=null"));
        assertTrue(manager.contains("legacy.getAspects()!=null"));
        assertTrue(manager.indexOf("crucibleRecipe.getAspects()!=null")
                < manager.indexOf(".matchesCrucible("));
        assertTrue(manager.indexOf("legacy.getAspects()!=null")
                < manager.indexOf("legacy.matches("));
    }

    @Test
    @DisplayName("overflow spill does not reset the periodic counter")
    void spillCounterIndependent() {
        String tile = java(TILE);
        int start = tile.indexOf("publicstaticvoidserverTick(");
        assertTrue(start >= 0);
        String method = tile.substring(start, start + 1400);
        assertTrue(method.contains("CrucibleRules.shouldSpill(vis)"));
        assertTrue(method.contains("tickCounter>=CrucibleRules.SPILL_INTERVAL"));
        
        assertFalse(method.replace("CrucibleRules.shouldSpill(vis)", "").contains("shouldSpill(vis)"));
    }

    @Test
    @DisplayName("heat counters and fluid height delegate to pure rules")
    void usesRules() {
        String tile = java(TILE);
        assertTrue(tile.contains("CrucibleRules.heatDelta("));
        assertTrue(tile.contains("CrucibleRules.shouldSyncHeat("));
        assertTrue(tile.contains("CrucibleRules.shouldSpill("));
        assertTrue(tile.contains("CrucibleRules.fluidHeight("));
        assertTrue(tile.contains("CrucibleRules.isHeated("));
    }

    @Test
    @DisplayName("item lookup uses the exact/damage-agnostic/cosmetic-agnostic/bare cascade")
    void strippedNbtCascade() {
        String helper = java("arcaneresearch/api/aspects/AspectHelper.java");
        assertTrue(helper.contains("objectTags.get(newObjectKey(itemId,patch))"));
        assertTrue(helper.contains("patch.forget(type->type==DataComponents.DAMAGE)"));
        assertTrue(helper.contains("withoutCosmetics(patch)"));
        assertTrue(helper.contains("objectTags.get(bare)"));
        String rules = java("arcaneresearch/api/aspects/AspectLookupRules.java");
        assertTrue(rules.contains("withoutDamage("));
        assertTrue(rules.contains("Collections.sort(keys)"));
        assertTrue(rules.contains("result.add(itemId.toString())"));
    }

    @Test
    @DisplayName("NBT entity variants are registered and resolved against entity data")
    void entityNbtVariants() {
        String api = java("arcaneresearch/api/ArcaneresearchApi.java");
        assertTrue(api.contains("AspectHelper.registerEntityVariant(id,conditions,aspects)"));
        String helper = java("arcaneresearch/api/aspects/AspectHelper.java");
        assertTrue(helper.contains("entity.saveWithoutId(output)"));
        assertTrue(helper.contains("EntityTagRules.matches(tag,variant.conditions())"));
    }

    @Test
    @DisplayName("JEI and tooltips use the same capped aspect list as the crucible")
    void unifiedCull() {
        String jei = java("arcaneresearch/compat/jei/aspect/AspectSourcesCategory.java");
        assertTrue(jei.contains("ArcaneresearchCraftingManager.getObjectTags(stack)"));
        assertFalse(jei.contains("AspectHelper.getObjectAspects(stack)"));

        String tooltip = java("arcaneresearch/client/lib/events/AspectTooltipEvents.java");
        assertTrue(tooltip.contains("AspectHelper.cullTags(essentiaItem.getAspects(stack),"));
        assertTrue(tooltip.contains("ArcaneresearchCraftingManager.OBJECT_ASPECT_CAP"));
        int start = tooltip.indexOf("onGatherTooltipComponents(");
        int end = tooltip.indexOf("publicstaticvoidregisterFactory(", start);
        assertTrue(start >= 0 && end > start);
        String method = tooltip.substring(start, end);
        assertTrue(method.contains("event.getItemStack()"));
        assertTrue(method.contains("AspectIconRow"));
        assertFalse(method.contains("resolveTooltipAspects("));
        assertTrue(tooltip.contains("ArcaneresearchCraftingManager::getObjectTags"),
                "the tooltip path must resolve through the same capped aspect lookup");
        assertFalse(tooltip.contains("ignoreContainedAspects()"));
    }

    @Test
    @DisplayName("duplicate registrations are gone and override/merge helpers exist")
    void duplicateRegistrationHelpers() {
        String helper = java("arcaneresearch/api/aspects/AspectHelper.java");
        assertTrue(helper.contains("publicstaticvoidputOverride("));
        assertTrue(helper.contains("publicstaticvoidputMerge("));
        assertTrue(helper.contains("merged.merge(aspect,aspects.getAmount(aspect))"));

        String api = java("arcaneresearch/api/ArcaneresearchApi.java");
        assertTrue(api.contains("publicstaticvoidputMerge(ItemStack"));

        String config = java("arcaneresearch/common/config/ConfigAspects.java");
        assertEqualsCount(config, "newItemStack(Blocks.GRASS_BLOCK)", 1);
        assertEqualsCount(config, "newItemStack(ModItems.CELESTIAL_NOTES_SUN.get())", 1);
        assertTrue(config.contains("newItemStack(ModItems.CELESTIAL_NOTES_SUN.get()),newAspectList().add(Aspect.MIND,5).add(Aspect.DARKNESS,5).add(Aspect.LIGHT,5)"));
    }

    @Test
    @DisplayName("amulet and NBT-marked labels have aspect registrations")
    void amuletAndLabelAspects() {
        String config = java("arcaneresearch/common/config/ConfigAspects.java");
        assertTrue(config.contains("newItemStack(ModItems.CRIMSON_CULT_AMULET.get())"));
        assertTrue(config.contains("add(Aspect.ELDRITCH,"));
        assertTrue(config.contains("privatestaticvoidregisterFilledLabelAspects()"));
        assertTrue(config.contains("putString(\"aspect\",aspect.getTag())"));
    }

    @Test
    @DisplayName("warp: counter cast, warden type and Death Gaze cone follow the original")
    void warpParity() {
        String events = java("arcaneresearch/common/lib/events/WarpEvents.java");
        assertTrue(events.contains("WarpRules.nextCounter(warpCounter,gearWarp)"));

        String outcomes = java("arcaneresearch/common/lib/warp/WarpOutcomes.java");
        assertEqualsCount(outcomes, "warpEffect(newMobEffectInstance(", 7);
        assertTrue(outcomes.contains("private static MobEffectInstance warpEffect(".replace(" ", "")));

        String rules = java("arcaneresearch/common/lib/utils/WarpRules.java");
        assertTrue(rules.contains("(int)(counter-Math.max(5.0,"));
        
        
        assertTrue(events.contains("WarpVisionRules.isLyingInCone(target,apex,axis,0.75f)"));
        assertTrue(events.contains("newClipContext(playerEyes,entity.getEyePosition()"));

        String warden = java("arcaneresearch/common/entities/monster/boss/EntityEldritchWarden.java");
        assertTrue(warden.contains("3+level().getRandom().nextInt(3)"));
        assertTrue(warden.contains("IPlayerWarp.EnumWarpType.TEMPORARY"));
    }

    private static void assertEqualsCount(String source, String needle, int expected) {
        int count = 0;
        int index = 0;
        while ((index = source.indexOf(needle, index)) >= 0) {
            count++;
            index += needle.length();
        }
        org.junit.jupiter.api.Assertions.assertEquals(expected, count, needle);
    }
}
