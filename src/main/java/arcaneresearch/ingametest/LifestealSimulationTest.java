package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.potions.PotionLifeLeach;
import arcaneresearch.init.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;

 
public final class LifestealSimulationTest {

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

    private LifestealSimulationTest() {
    }

     







    public static void lifeLeechHealsOnAttack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setHealth(player.getMaxHealth() - 10.0f);
        player.addEffect(new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.LIFE_LEACH.get()), 200, 2));

        float healthBefore = player.getHealth();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
        zombie.hurtServer(level, level.damageSources().playerAttack(player), 5.0f);

        float expected = healthBefore + PotionLifeLeach.healFor(2);
        if (Math.abs(player.getHealth() - expected) > 0.01f) {
            helper.fail("Life Leech: expected " + expected + " HP, got " + player.getHealth());
            return;
        }
        helper.succeed();
    }
}
