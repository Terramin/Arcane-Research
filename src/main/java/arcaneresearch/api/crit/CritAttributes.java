package arcaneresearch.api.crit;

import arcaneresearch.Arcaneresearch;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.common.lib.compat.RegistryObject;





public final class CritAttributes {


    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, Arcaneresearch.MODID);





    public static final RegistryObject<Attribute> CRIT_CHANCE = RegistryObject.of(ATTRIBUTES.register("crit_chance",
            () -> new RangedAttribute("attribute.arcaneresearch.crit_chance", 5.0D, 0.0D, 100.0D).setSyncable(true)));





    public static final RegistryObject<Attribute> CRIT_DAMAGE = RegistryObject.of(ATTRIBUTES.register("crit_damage",
            () -> new RangedAttribute("attribute.arcaneresearch.crit_damage", 150.0D, 0.0D, 1000.0D).setSyncable(true)));

    private CritAttributes() {
    }





    public static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        if (!event.has(EntityTypes.PLAYER, CRIT_CHANCE.holder())) {
            event.add(EntityTypes.PLAYER, CRIT_CHANCE.holder());
        }
        if (!event.has(EntityTypes.PLAYER, CRIT_DAMAGE.holder())) {
            event.add(EntityTypes.PLAYER, CRIT_DAMAGE.holder());
        }
    }
}
