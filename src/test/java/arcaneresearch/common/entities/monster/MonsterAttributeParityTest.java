package arcaneresearch.common.entities.monster;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.common.entities.monster.boss.EntityArcaneresearchBoss;
import arcaneresearch.common.entities.monster.boss.EntityCultistLeader;
import arcaneresearch.common.entities.monster.boss.EntityCultistPortalGreater;
import arcaneresearch.common.entities.monster.boss.EntityEldritchGolem;
import arcaneresearch.common.entities.monster.boss.EntityEldritchWarden;
import arcaneresearch.common.entities.monster.boss.EntityTaintacleGiant;
import arcaneresearch.common.entities.monster.cult.EntityCultist;
import arcaneresearch.common.entities.monster.cult.EntityCultistCleric;
import arcaneresearch.common.entities.monster.cult.EntityCultistKnight;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
import arcaneresearch.common.entities.monster.tainted.EntityTaintSeed;
import arcaneresearch.common.entities.monster.tainted.EntityTaintSeedPrime;
import arcaneresearch.common.entities.monster.tainted.EntityTaintSwarm;
import arcaneresearch.common.entities.monster.tainted.EntityTaintacle;
import arcaneresearch.common.entities.monster.tainted.EntityTaintacleSmall;
import arcaneresearch.common.entities.monster.tainted.EntityTaintCrawler;
import arcaneresearch.testutil.TestGame;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Монстры: паритет атрибутов с 1.20.1")
class MonsterAttributeParityTest {

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
        bindNeoForgeAttribute("SWIM_SPEED");
        bindNeoForgeAttribute("GLIDING_FLIGHT");
    }

    @SuppressWarnings("unchecked")
    private static void bindNeoForgeAttribute(String fieldName) {
        try {
            Class<?> owner = Class.forName("net.neoforged.neoforge.common.NeoForgeMod");
            Field field = owner.getDeclaredField(fieldName);
            field.setAccessible(true);
            Holder<Attribute> current = (Holder<Attribute>) field.get(null);
            if (current.isBound()) {
                return;
            }
            Attribute attribute = new RangedAttribute(
                    "attribute.name.neoforge." + fieldName.toLowerCase(Locale.ROOT), 0.0, 0.0, 2048.0)
                    .setSyncable(true);
            Holder<Attribute> bound = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method staticFieldBase = unsafeClass.getMethod("staticFieldBase", Field.class);
            Method staticFieldOffset = unsafeClass.getMethod("staticFieldOffset", Field.class);
            Method putObject = unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);
            putObject.invoke(unsafe, staticFieldBase.invoke(unsafe, field),
                    staticFieldOffset.invoke(unsafe, field), bound);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot bind NeoForge attribute " + fieldName, e);
        }
    }

    private record Stat(Holder<Attribute> attribute, double value, String label) {
    }

    private static Stat hp(double value) {
        return new Stat(Attributes.MAX_HEALTH, value, "max health");
    }

    private static Stat damage(double value) {
        return new Stat(Attributes.ATTACK_DAMAGE, value, "attack damage");
    }

    private static Stat speed(double value) {
        return new Stat(Attributes.MOVEMENT_SPEED, value, "movement speed");
    }

    private static Stat flyingSpeed(double value) {
        return new Stat(Attributes.FLYING_SPEED, value, "flying speed");
    }

    private static Stat followRange(double value) {
        return new Stat(Attributes.FOLLOW_RANGE, value, "follow range");
    }

    private static Stat armor(double value) {
        return new Stat(Attributes.ARMOR, value, "armor");
    }

    private static Stat knockbackResistance(double value) {
        return new Stat(Attributes.KNOCKBACK_RESISTANCE, value, "knockback resistance");
    }

    private static Stat reinforcements(double value) {
        return new Stat(Attributes.SPAWN_REINFORCEMENTS_CHANCE, value, "reinforcements chance");
    }

    private static void assertStats(AttributeSupplier.Builder builder, Stat... stats) {
        AttributeSupplier supplier = builder.build();
        for (Stat stat : stats) {
            assertEquals(stat.value(), supplier.getBaseValue(stat.attribute()), 1.0E-6, stat.label());
        }
    }

    @Test
    @DisplayName("зомби и паук разума")
    void zombieAndSpiderFamiliesMatch() {
        assertStats(EntityBrainyZombie.createAttributes(), hp(25.0), damage(5.0), reinforcements(0.0));
        assertStats(EntityGiantBrainyZombie.createAttributes(), hp(60.0), damage(7.0), reinforcements(0.0));
        assertStats(EntityInhabitedZombie.createAttributes(), hp(30.0), damage(5.0), reinforcements(0.0));
        assertStats(EntityMindSpider.createAttributes(), hp(1.0), damage(1.0));
    }

    @Test
    @DisplayName("эльдрические мобы")
    void eldritchMobsMatch() {
        assertStats(EntityEldritchCrab.createAttributes(), hp(20.0), damage(4.0), speed(0.3));
        assertStats(EntityEldritchGuardian.createAttributes(), hp(50.0), followRange(40.0),
                speed(0.28), damage(7.0), armor(4.0), knockbackResistance(0.5));
    }

    @Test
    @DisplayName("летающие мобы и слизень")
    void flyingMobsAndSlimeMatch() {
        assertStats(EntityFireBat.createAttributes(), hp(5.0), damage(1.0),
                flyingSpeed(0.5), speed(0.25));
        assertStats(EntitySpellBat.createAttributes(), hp(5.0), damage(1.0), speed(0.3));
        assertStats(EntityWisp.createAttributes(), hp(22.0), damage(3.0),
                flyingSpeed(0.5), speed(0.25));
        assertStats(EntityThaumicSlime.createAttributes(), speed(0.3));
    }

    @Test
    @DisplayName("печ")
    void pechMatches() {
        assertStats(EntityPech.createAttributes(), hp(30.0), damage(6.0), speed(0.5), armor(2.0));
    }

    @Test
    @DisplayName("заражённые мобы")
    void taintedMobsMatch() {
        assertStats(EntityTaintacle.createAttributes(), hp(50.0), damage(7.0), speed(0.0));
        assertStats(EntityTaintacleSmall.createAttributes(), hp(5.0), damage(2.0), speed(0.0));
        assertStats(EntityTaintCrawler.createAttributes(), hp(8.0), speed(0.275), damage(2.0));
        assertStats(EntityTaintSeed.createAttributes(), hp(75.0), damage(4.0), speed(0.0));
        assertStats(EntityTaintSeedPrime.createAttributes(), hp(150.0), damage(7.0), speed(0.0));
        assertStats(EntityTaintSwarm.createAttributes(), hp(30.0), damage(2.0),
                flyingSpeed(0.5), speed(0.25));
    }

    @Test
    @DisplayName("культисты и порталы")
    void cultistsAndPortalsMatch() {
        assertStats(EntityCultist.createAttributes(), followRange(32.0), speed(0.3),
                damage(4.0), hp(20.0));
        assertStats(EntityCultistCleric.createAttributes(), followRange(32.0), speed(0.3),
                damage(3.0), hp(24.0));
        assertStats(EntityCultistKnight.createAttributes(), followRange(32.0), speed(0.3),
                damage(4.0), hp(30.0));
        assertStats(EntityCultistPortalLesser.createAttributes(), hp(100.0), damage(0.0),
                knockbackResistance(1.0), armor(4.0));
        assertStats(EntityCultistPortalGreater.createAttributes(), hp(500.0), damage(0.0),
                knockbackResistance(1.0), armor(5.0));
    }

    @Test
    @DisplayName("боссы")
    void bossesMatch() {
        assertStats(EntityArcaneresearchBoss.createBossAttributes(),
                knockbackResistance(0.95), followRange(40.0));
        assertStats(EntityCultistLeader.createAttributes(), hp(150.0), damage(5.0), speed(0.32),
                knockbackResistance(0.95), followRange(40.0));
        assertStats(EntityEldritchGolem.createAttributes(), hp(400.0), damage(10.0), speed(0.3),
                armor(6.0), knockbackResistance(0.95), followRange(40.0));
        assertStats(EntityEldritchWarden.createAttributes(), hp(400.0), damage(10.0), speed(0.33),
                armor(8.0), knockbackResistance(0.95), followRange(40.0));
        assertStats(EntityTaintacleGiant.createAttributes(), hp(175.0), damage(9.0), speed(0.0));
    }
}
