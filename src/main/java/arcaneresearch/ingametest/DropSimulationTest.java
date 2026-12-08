package arcaneresearch.ingametest;

import java.util.ArrayList;
import java.util.List;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.blocks.world.ore.AspectBlockCrystal;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import arcaneresearch.common.items.tools.GearExtras;
import arcaneresearch.common.necromancy.SoulDrops;
import arcaneresearch.common.necromancy.Souls;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Simulation tests for mod drops. The entity test uses deterministic
 * {@link SoulDrops}; the ore test calls {@link Block#getDrops} with a real
 * {@link ServerLevel}, correct tool, and server-side loot context.
 */
@GameTestHolder(Arcaneresearch.MODID)
public final class DropSimulationTest {
    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private DropSimulationTest() {
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void entityDropSimulation(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));

        Item bloodSwordItem = ForgeRegistries.ITEMS.getValue(GearExtras.BLOOD_SWORD);
        if (bloodSwordItem == null) {
            helper.fail("Blood sword item is not registered: " + GearExtras.BLOOD_SWORD);
            return;
        }
        ItemStack bloodSword = new ItemStack(bloodSwordItem);
        bloodSword.getOrCreateTag().putBoolean("arcaneresearch:active", true);
        player.setItemSlot(EquipmentSlot.MAINHAND, bloodSword);

        Souls.MobAspect recipe = Souls.MobAspect.forEntity(zombie);
        if (recipe == null) {
            helper.fail("No Souls.MobAspect recipe for zombie");
            return;
        }

        List<ItemEntity> drops = new ArrayList<>();
        drops.add(new ItemEntity(level, zombie.getX(), zombie.getY(), zombie.getZ(),
                new ItemStack(Items.DIRT))); // original drop must be cleared by SoulDrops

        DamageSource source = level.damageSources().playerAttack(player);
        if (!source.is(DamageTypes.PLAYER_ATTACK)) {
            helper.fail("Simulated source is not minecraft:player_attack");
            return;
        }

        LivingDropsEvent event = new LivingDropsEvent(zombie, source, drops, 0, true);
        SoulDrops.onDrops(event);

        if (event.getDrops().size() != 3) {
            helper.fail("Blood Sword zombie drop count mismatch. expected=3 actual=" + event.getDrops().size()
                    + " drops=" + event.getDrops());
            return;
        }
        if (event.getDrops().stream().anyMatch(drop -> drop.getItem().is(Items.DIRT))) {
            helper.fail("Original zombie drops were not cleared");
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (!(stack.getItem() instanceof Souls.SoulAspectItem)) {
                helper.fail("Non-soul drop from Blood Sword zombie: " + stack);
                return;
            }
            if (stack.isEmpty() || stack.getCount() != 1) {
                helper.fail("Soul drop stack mismatch: " + stack);
                return;
            }
        }

        List<Aspect> expected = recipe.aspects();
        for (int i = 0; i < expected.size(); i++) {
            ItemStack soul = event.getDrops().stream().toList().get(i).getItem();
            Aspect actual = Souls.SoulAspectItem.aspectOf(soul);
            if (actual != expected.get(i)) {
                helper.fail("Soul aspect mismatch at " + i + ". expected=" + expected.get(i) + " actual=" + actual);
                return;
            }
        }

        helper.succeed();
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void oreDropSimulation(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);

        // Deterministic custom ore drop: one crystal per size + 1, so SIZE=2 => 3.
        BlockState crystalState = ModBlocks.CRYSTAL_AIR.get().defaultBlockState()
                .setValue(AspectBlockCrystal.SIZE, 2)
                .setValue(AspectBlockCrystal.GENERATION, 1);
        level.setBlock(pos, crystalState, 3);

        List<ItemStack> crystalDrops = Block.getDrops(crystalState, level, pos, null, player, tool);
        if (crystalDrops.size() != 3) {
            helper.fail("Crystal ore drop count mismatch. expected=3 actual=" + crystalDrops.size()
                    + " drops=" + crystalDrops);
            return;
        }
        for (ItemStack drop : crystalDrops) {
            if (!drop.is(ModItems.CRYSTAL_ESSENCE.get())) {
                helper.fail("Crystal ore dropped wrong item: " + drop);
                return;
            }
            if (ItemCrystalEssence.getAspect(drop) != Aspect.AIR) {
                helper.fail("Crystal ore dropped wrong aspect. expected=" + Aspect.AIR
                        + " actual=" + ItemCrystalEssence.getAspect(drop) + " stack=" + drop);
                return;
            }
            if (drop.getCount() != 1) {
                helper.fail("Crystal ore drop count per item mismatch: " + drop);
                return;
            }
            if (!ItemStack.isSameItemSameTags(drop, ArcaneresearchApiHelper.makeCrystal(Aspect.AIR))) {
                helper.fail("Crystal ore drop NBT mismatch: " + drop);
                return;
            }
        }

        // Real datapack-driven ore: Cinnabar Ore -> Quicksilver, correct pickaxe required.
        BlockState cinnabar = ModBlocks.CINNABAR_ORE.get().defaultBlockState();
        BlockPos cinnabarPos = helper.absolutePos(new BlockPos(1, 2, 0));
        level.setBlock(cinnabarPos, cinnabar, 3);
        player.setItemSlot(EquipmentSlot.MAINHAND, tool); // canHarvestBlock reads the player's held tool

        if (!cinnabar.canHarvestBlock(level, cinnabarPos, player)) {
            helper.fail("Diamond pickaxe cannot harvest Cinnabar Ore");
            return;
        }
        List<ItemStack> cinnabarDrops = Block.getDrops(cinnabar, level, cinnabarPos, null, player, tool);
        if (cinnabarDrops.isEmpty()) {
            helper.fail("Cinnabar Ore produced no drops");
            return;
        }
        if (cinnabarDrops.stream().noneMatch(stack -> stack.is(ModItems.QUICKSILVER.get()))) {
            helper.fail("Cinnabar Ore did not drop Quicksilver. drops=" + cinnabarDrops);
            return;
        }
        if (cinnabarDrops.stream().anyMatch(ItemStack::isEmpty)) {
            helper.fail("Cinnabar Ore produced empty drop");
            return;
        }

        helper.succeed();
    }
}
