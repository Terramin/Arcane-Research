package arcaneresearch.common.entities.monster;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModItems;
public class EntityBrainyZombie extends Zombie {
    public EntityBrainyZombie(EntityType<? extends EntityBrainyZombie> type, Level level) {
        super(type, level);
    }
    public EntityBrainyZombie(Level level) {
        super(ModEntities.BRAINY_ZOMBIE.get(), level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 25.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0);
    }
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean wasRecentlyHit) {
        super.dropCustomDeathLoot(level, source, wasRecentlyHit);
        int lootingLevel = 0;
        if (source.getEntity() instanceof net.minecraft.world.entity.LivingEntity killer) {
            lootingLevel = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel(
                    level.registryAccess()
                            .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                            .get(net.minecraft.world.item.enchantment.Enchantments.LOOTING).orElseThrow(),
                    killer);
        }
        if (random.nextInt(10) - lootingLevel <= 4) {
            this.spawnAtLocation(level, new ItemStack(ModItems.ZOMBIE_BRAIN.get()), 1.5f);
        }
    }
    @Override
    public int getArmorValue() {
        return super.getArmorValue() + 1;
    }
}
