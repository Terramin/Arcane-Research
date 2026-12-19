package arcaneresearch.ingametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.utils.WarpRules;
import arcaneresearch.init.ModEffects;
import arcaneresearch.init.ModItems;

 
public final class WarpSimulationTest {

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

    private WarpSimulationTest() {
    }

     




    public static void warpRules(GameTestHelper helper) {
        if (WarpRules.nextCounter(50, 0) != 35 || WarpRules.nextCounter(20, 0) != 11
                || WarpRules.nextCounter(50, 10) != 45) {
            helper.fail("warp counter drain does not match 1.12.2");
            return;
        }

        MobEffectInstance hunger = WarpRules.applyWarpCuratives(
                new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.UNNATURAL_HUNGER.get()), 100, 0), true);
        if (hunger == null || hunger.getEffect().value() != ModEffects.UNNATURAL_HUNGER.get()) {
            helper.fail("Unnatural Hunger effect must survive warp curatives");
            return;
        }

        MobEffectInstance gaze = WarpRules.applyWarpCuratives(
                new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.DEATH_GAZE.get()), 100, 0), false);
        if (gaze == null) {
            helper.fail("Death Gaze must survive warp curatives");
            return;
        }

        if (!WarpRules.isMilkImmune(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.UNNATURAL_HUNGER.get()))
                || !WarpRules.isMilkImmune(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.DEATH_GAZE.get()))
                || !WarpRules.isMilkImmune(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.VIS_EXHAUST.get()))
                || WarpRules.isMilkImmune(net.minecraft.world.effect.MobEffects.SPEED)) {
            helper.fail("warp effects must resist milk while ordinary effects do not");
            return;
        }
        helper.succeed();
    }
}
