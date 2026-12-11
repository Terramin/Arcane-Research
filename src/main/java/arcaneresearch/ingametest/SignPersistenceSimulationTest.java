package arcaneresearch.ingametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;

/** In-game simulation test: sign text must survive a chunk save + reload. */
@GameTestHolder(Arcaneresearch.MODID)
public final class SignPersistenceSimulationTest {

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private SignPersistenceSimulationTest() {
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void signTextSurvivesNbtReload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));

        level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 3);
        level.setBlock(pos, ModBlocks.GREATWOOD_SIGN.get().defaultBlockState(), 3);

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity sign)) {
            helper.fail("no sign block entity at " + pos + ": " + blockEntity);
            return;
        }
        SignText front = sign.getFrontText().setMessage(0, Component.literal("persisted"));
        sign.setText(front, true);

        // Exactly what a chunk save followed by a chunk reload does.
        CompoundTag tag = sign.saveWithFullMetadata();
        BlockEntity reloaded = BlockEntity.loadStatic(pos, level.getBlockState(pos), tag);
        if (!(reloaded instanceof SignBlockEntity reloadedSign)) {
            helper.fail("sign did not reload from nbt: " + reloaded);
            return;
        }

        String line = reloadedSign.getFrontText().getMessage(0, false).getString();
        if (!"persisted".equals(line)) {
            helper.fail("sign text lost after reload: '" + line + "'");
            return;
        }
        // The client matches sign update packets against the block entity type, so a reloaded
        // sign must keep the Arcaneresearch type instead of falling back to minecraft:sign.
        if (reloadedSign.getType() != ModBlockEntities.SIGN.get()) {
            helper.fail("sign reloaded with wrong block entity type: " + reloadedSign.getType());
            return;
        }
        helper.succeed();
    }
}
