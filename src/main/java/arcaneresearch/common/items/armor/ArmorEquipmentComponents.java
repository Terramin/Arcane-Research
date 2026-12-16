package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.items.tools.IchorGear;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;









@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class ArmorEquipmentComponents {
    private ArmorEquipmentComponents() {
    }

    @SubscribeEvent
    public static void modifyComponents(ModifyDefaultComponentsEvent event) {
        equip(event, IchorGear.ICHORCLOTH_COWL, ArmorType.HELMET);
        equip(event, IchorGear.ICHORCLOTH_ROBE, ArmorType.CHESTPLATE);
        equip(event, IchorGear.ICHORCLOTH_LEGGINGS, ArmorType.LEGGINGS);
        equip(event, IchorGear.ICHORCLOTH_BOOTS, ArmorType.BOOTS);
    }

    private static void equip(ModifyDefaultComponentsEvent event, Identifier id, ArmorType type) {
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item == null || item == Items.AIR) {
            return;
        }
        event.modify(item, (components, context, ignored) -> components.set(DataComponents.EQUIPPABLE,
                Equippable.builder(type.getSlot())
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON)
                        .setAsset(ArcaneArmorMaterials.ICHORCLOTH_ASSET)
                        .build()));
    }
}
