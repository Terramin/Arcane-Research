package arcaneresearch.ingametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;

 
public final class SignPersistenceSimulationTest {

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

    private SignPersistenceSimulationTest() {
    }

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
        SignText front = sign.getText(SignTextSlot.FRONT).asMutable()
                .setLine(0, Component.literal("persisted"))
                .asImmutable();
        sign.setText(front, SignTextSlot.FRONT);

        
        CompoundTag tag = sign.saveWithFullMetadata(level.registryAccess());
        BlockEntity reloaded = BlockEntity.loadStatic(pos, level.getBlockState(pos), tag,
                level.registryAccess());
        if (!(reloaded instanceof SignBlockEntity reloadedSign)) {
            helper.fail("sign did not reload from nbt: " + reloaded);
            return;
        }

        String line = reloadedSign.getText(SignTextSlot.FRONT).getMessages(false).get(0).getString();
        if (!"persisted".equals(line)) {
            helper.fail("sign text lost after reload: '" + line + "'");
            return;
        }
        
        
        if (reloadedSign.getType() != ModBlockEntities.SIGN.get()) {
            helper.fail("sign reloaded with wrong block entity type: " + reloadedSign.getType());
            return;
        }
        helper.succeed();
    }
}
