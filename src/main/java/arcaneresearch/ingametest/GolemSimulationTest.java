package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.parts.GolemAddon;
import arcaneresearch.api.golems.parts.GolemArm;
import arcaneresearch.api.golems.parts.GolemHead;
import arcaneresearch.api.golems.parts.GolemLeg;
import arcaneresearch.api.golems.parts.GolemMaterial;
import arcaneresearch.common.golems.EntityArcaneresearchGolem;
import arcaneresearch.common.golems.GolemHoming;
import arcaneresearch.common.golems.GolemProperties;
import arcaneresearch.common.golems.GolemStats;
import arcaneresearch.common.golems.ItemGolemPlacer;
import arcaneresearch.common.golems.ai.PathNavigateGolemAir;
import arcaneresearch.common.golems.ai.PathNavigateGolemGround;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * In-game simulation of the golem: spawning, part-derived stats, rank progression, item
 * storage, navigation traits, persistence, combat, dismantling and placing.
 */
@GameTestHolder(Arcaneresearch.MODID)
public final class GolemSimulationTest {

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private GolemSimulationTest() {
    }

    // ---------------------------------------------------------------- tests

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void statsFollowParts(GameTestHelper helper) {
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(1, 1, 1), parts(1, 1, 2, 0, 1));

        helper.assertEntityProperty(golem, g -> g.getProperties().hasTrait(EnumGolemTrait.SMART),
                "smart", true);
        helper.assertEntityProperty(golem, g -> g.getProperties().hasTrait(EnumGolemTrait.FIGHTER),
                "fighter", true);
        // The ARMORED addon cancels FRAGILE from the smart head and is not added itself.
        helper.assertEntityProperty(golem, g -> g.getProperties().hasTrait(EnumGolemTrait.FRAGILE),
                "fragile", false);
        helper.assertEntityProperty(golem, g -> g.getProperties().hasTrait(EnumGolemTrait.ARMORED),
                "armored", false);

        helper.assertEntityProperty(golem, g -> g.getMaxHealth(), "max health", 30.0f);
        helper.assertEntityProperty(golem, g -> g.getArmorValue(), "armor", 8);
        // Spawn bonuses are added as attribute modifiers, so compare the base value.
        helper.assertEntityProperty(golem, g -> g.getAttribute(Attributes.FOLLOW_RANGE).getBaseValue(),
                "follow range base", 40.0);
        helper.assertEntityProperty(golem, g -> g.getStepHeight(), "step height", 0.6f);

        helper.assertTrue(Math.abs(golem.getAttributeValue(Attributes.ATTACK_DAMAGE) - 4.5) < 1.0E-4,
                "attack damage should be 4.5 (iron 3 x brutal 1.5), was "
                        + golem.getAttributeValue(Attributes.ATTACK_DAMAGE));
        helper.assertTrue(Math.abs(golem.getGolemMoveSpeed()
                        - GolemStats.moveSpeed(golem.getProperties())) < 1.0E-4,
                "move speed should match the stat table");
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void rankProgression(GameTestHelper helper) {
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(1, 1, 1), parts(0, 1, 0, 0, 0));
        golem.setRankXp(0);

        golem.addRankXp(1000);
        helper.assertEntityProperty(golem, g -> g.getProperties().getRank(), "rank after 1000 xp", 1);

        golem.addRankXp(4000);
        helper.assertEntityProperty(golem, g -> g.getProperties().getRank(), "rank after 5000 xp", 2);

        // Rank 2 needs 9000, rank 3 needs 16000: one call can cross several ranks.
        golem.addRankXp(9000 + 16000 + 100);
        helper.assertEntityProperty(golem, g -> g.getProperties().getRank(), "rank after 25100 xp", 4);
        helper.assertEntityProperty(golem, g -> g.getRankXp(), "remaining xp", 100);

        golem.addRankXp(-50);
        helper.assertEntityProperty(golem, g -> g.getProperties().getRank(), "rank after negative xp", 4);

        EntityArcaneresearchGolem notSmart = spawnGolem(helper, new BlockPos(2, 1, 1), parts(0, 0, 0, 0, 0));
        notSmart.setRankXp(0);
        notSmart.addRankXp(1000);
        helper.assertEntityProperty(notSmart, g -> g.getProperties().getRank(), "dumb golem rank", 0);
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void haulerStorage(GameTestHelper helper) {
        EntityArcaneresearchGolem hauler = spawnGolem(helper, new BlockPos(1, 1, 1), parts(0, 0, 0, 0, 3));
        helper.assertEntityProperty(hauler, g -> g.getCarrying().size(), "hauler slots", 2);

        ItemStack dirt = new ItemStack(Items.DIRT, 64);
        helper.assertTrue(hauler.holdItem(dirt.copy()).isEmpty(), "first stack should be stored");
        helper.assertTrue(hauler.holdItem(dirt.copy()).isEmpty(), "second stack should use the off hand");
        helper.assertFalse(hauler.canCarry(dirt, false), "full golem cannot carry another stack");
        helper.assertTrue(hauler.isCarrying(dirt), "golem should report carrying dirt");

        ItemStack overflow = hauler.holdItem(new ItemStack(Items.DIRT, 10));
        helper.assertTrue(overflow.getCount() == 10, "overflow should be returned");

        ItemStack dropped = hauler.dropItem(ItemStack.EMPTY);
        helper.assertTrue(dropped.getCount() == 64, "main hand should be dropped");
        helper.assertTrue(hauler.getCarrying().get(0).getCount() == 64,
                "off hand should compact into the main hand");
        helper.assertTrue(hauler.getCarrying().get(1).isEmpty(), "off hand should be empty after compaction");

        EntityArcaneresearchGolem single = spawnGolem(helper, new BlockPos(2, 1, 1), parts(0, 0, 0, 0, 0));
        helper.assertEntityProperty(single, g -> g.getCarrying().size(), "single slot", 1);
        single.holdItem(dirt.copy());
        helper.assertTrue(single.holdItem(new ItemStack(Items.DIRT, 10)).getCount() == 10,
                "non-hauler has only one slot");
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void navigationFollowsMovementTraits(GameTestHelper helper) {
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(1, 1, 1), parts(0, 0, 0, 3, 0));
        helper.assertTrue(golem.getNavigation() instanceof PathNavigateGolemAir,
                "flyer should use air navigation");

        golem.setProperties(parts(0, 0, 0, 2, 0));
        finalizeGolem(helper, golem);
        helper.assertTrue(golem.getNavigation() instanceof WallClimberNavigation,
                "climber should use wall climber navigation");

        golem.setProperties(parts(0, 0, 0, 0, 0));
        finalizeGolem(helper, golem);
        helper.assertTrue(golem.getNavigation() instanceof PathNavigateGolemGround,
                "walker should use golem ground navigation");
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void saveLoadRoundTrip(GameTestHelper helper) {
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(1, 1, 1), parts(4, 1, 4, 3, 1));
        UUID owner = UUID.randomUUID();
        golem.setOwned(true);
        golem.setOwnerUUID(owner);
        golem.setRankXp(777);
        golem.setGolemColor((byte) 5);

        CompoundTag tag = new CompoundTag();
        golem.saveWithoutId(tag);

        EntityArcaneresearchGolem loaded = ModEntities.ARCANERESEARCH_GOLEM.get().create(helper.getLevel());
        helper.assertTrue(loaded != null, "could not create a golem for loading");
        loaded.load(tag);

        helper.assertTrue(loaded.getProperties().toLong() == golem.getProperties().toLong(),
                "properties should survive save/load");
        helper.assertEntityProperty(loaded, g -> g.getRankXp(), "rank xp", 777);
        helper.assertEntityProperty(loaded, g -> g.getGolemColor(), "color", (byte) 5);
        helper.assertEntityProperty(loaded, g -> g.isOwned(), "owned", true);
        helper.assertTrue(owner.equals(loaded.getOwnerUUID()), "owner uuid should survive save/load");
        helper.assertTrue(loaded.hasRestriction()
                        && loaded.getRestrictCenter().equals(golem.getRestrictCenter()),
                "home restriction should survive save/load");
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void meleeAttackKillsAndGrantsXp(GameTestHelper helper) {
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(1, 1, 1), parts(1, 1, 2, 0, 0));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 1));
        zombie.setHealth(1.0f);

        boolean hit = golem.doHurtTarget(zombie);
        helper.assertTrue(hit, "golem attack should hit");
        helper.assertTrue(zombie.isDeadOrDying(), "zombie should die from the hit");
        helper.assertEntityProperty(golem, g -> g.getRankXp(), "kill xp", 8);
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void placerSpawnsConfiguredGolem(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos supportPos = new BlockPos(1, 0, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        BlockPos absoluteSupport = helper.absolutePos(supportPos);
        player.moveTo(absoluteSupport.getX() + 0.5, absoluteSupport.getY() + 1,
                absoluteSupport.getZ() + 0.5, 0.0f, 0.0f);

        GolemProperties props = parts(3, 3, 1, 1, 2);
        ItemStack placer = ItemGolemPlacer.createGolemStack(ModItems.GOLEM_PLACER.get(), props, 321);
        player.setItemInHand(InteractionHand.MAIN_HAND, placer);
        helper.assertTrue(player.mayUseItemAt(absoluteSupport.above(), Direction.UP, placer),
                "mock player may not place at the spawn position");
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absoluteSupport), Direction.UP, absoluteSupport, false));
        InteractionResult result = placer.useOn(context);
        helper.assertTrue(result.consumesAction(), "placer interaction failed: " + result);

        List<EntityArcaneresearchGolem> golems = helper.getEntities(
                ModEntities.ARCANERESEARCH_GOLEM.get(), supportPos.above(), 2.0);
        helper.assertTrue(golems.size() == 1, "expected exactly one placed golem, got " + golems.size()
                + " (nearby: " + helper.getLevel().getEntities(
                ModEntities.ARCANERESEARCH_GOLEM.get(),
                player.getBoundingBox().inflate(16.0), Entity::isAlive).size() + ")");
        EntityArcaneresearchGolem placed = golems.get(0);
        helper.assertTrue(placed.getProperties().toLong() == props.toLong(),
                "placer should apply the stored parts");
        helper.assertEntityProperty(placed, g -> g.getRankXp(), "placer xp", 321);
        helper.assertEntityProperty(placed, g -> g.isOwned(), "placed golem owned", true);
        helper.assertTrue(player.getUUID().equals(placed.getOwnerUUID()),
                "placed golem should belong to the placer");
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void strangerCannotDismantle(GameTestHelper helper) {
        Player stranger = helper.makeMockPlayer();
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(1, 1, 1), parts(2, 2, 3, 1, 1));
        golem.setOwned(true);
        golem.setOwnerUUID(stranger.getUUID());
        golem.setRankXp(55);

        stranger.setShiftKeyDown(true);
        stranger.interactOn(golem, InteractionHand.MAIN_HAND);
        helper.assertTrue(!golem.isRemoved(),
                "a player that cannot be resolved as the owner must not dismantle the golem");
        helper.assertEntityProperty(golem, g -> g.getRankXp(), "rank xp", 55);
        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void teleportsBackToRestriction(GameTestHelper helper) {
        EntityArcaneresearchGolem golem = spawnGolem(helper, new BlockPos(2, 1, 2), parts(0, 0, 0, 0, 0));
        BlockPos relativeHome = new BlockPos(1, 1, 1);
        BlockPos home = helper.absolutePos(relativeHome);
        golem.restrictTo(home, 32);
        helper.setBlock(relativeHome.above(), Blocks.STONE);
        helper.assertTrue(helper.getLevel().getBlockState(home.above()).blocksMotion(),
                "ceiling block was not placed");
        helper.assertTrue(golem.hasRestriction() && golem.getRestrictCenter().equals(home),
                "restriction center is " + golem.getRestrictCenter());

        GolemHoming.teleportToRestriction(golem);
        helper.assertTrue(golem.blockPosition().equals(home),
                "golem should be back at its home " + home + ", was " + golem.blockPosition());
        helper.succeed();
    }

    // ---------------------------------------------------------------- helpers

    private static EntityArcaneresearchGolem spawnGolem(GameTestHelper helper, BlockPos pos,
                                                        GolemProperties props) {
        EntityArcaneresearchGolem golem = helper.spawn(ModEntities.ARCANERESEARCH_GOLEM.get(), pos);
        golem.setValidSpawn();
        golem.setProperties(props);
        finalizeGolem(helper, golem);
        return golem;
    }

    private static void finalizeGolem(GameTestHelper helper, EntityArcaneresearchGolem golem) {
        golem.finalizeSpawn(helper.getLevel(),
                helper.getLevel().getCurrentDifficultyAt(golem.blockPosition()),
                MobSpawnType.COMMAND, null, null);
    }

    private static GolemProperties parts(int material, int head, int arms, int legs, int addon) {
        GolemProperties props = new GolemProperties();
        props.setMaterial(GolemMaterial.getById(material));
        props.setHead(GolemHead.getById(head));
        props.setArms(GolemArm.getById(arms));
        props.setLegs(GolemLeg.getById(legs));
        props.setAddon(GolemAddon.getById(addon));
        return props;
    }
}
