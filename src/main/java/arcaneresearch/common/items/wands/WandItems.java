package arcaneresearch.common.items.wands;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.items.wands.foci.*;
import arcaneresearch.common.lib.wands.WandRegistry;

public class WandItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(BuiltInRegistries.ITEM, Arcaneresearch.MODID);
    public static final RegistryObject<Item> WAND = RegistryObject.of(RegistrationId.register(ITEMS, "wand", ItemWand::new));
    public static final RegistryObject<Item> WAND_CAP = RegistryObject.of(RegistrationId.register(ITEMS, "wand_cap", ItemWandCap::new));
    public static final RegistryObject<Item> WAND_ROD = RegistryObject.of(RegistrationId.register(ITEMS, "wand_rod", ItemWandRod::new));
    public static final RegistryObject<Item> WAND_FOCUS_FIRE = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_fire", ItemFocusFire::new));
    public static final RegistryObject<Item> WAND_FOCUS_FROST = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_frost", ItemFocusFrost::new));
    public static final RegistryObject<Item> WAND_FOCUS_SHOCK = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_shock", ItemFocusShock::new));
    public static final RegistryObject<Item> WAND_FOCUS_EXCAVATION = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_excavation", ItemFocusExcavation::new));
    public static final RegistryObject<Item> WAND_FOCUS_BUILDER = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_builder", ItemFocusBuilder::new));
    public static final RegistryObject<Item> WAND_FOCUS_TRADE = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_trade", ItemFocusTrade::new));
    public static final RegistryObject<Item> WAND_FOCUS_HOLE = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_hole", ItemFocusPortableHole::new));
    public static final RegistryObject<Item> WAND_FOCUS_GRAPPLE = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_grapple", ItemFocusGrapple::new));
    public static final RegistryObject<Item> WAND_FOCUS_SHARD = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_shard", ItemFocusShard::new));
    public static final RegistryObject<Item> WAND_FOCUS_PRIMAL = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_primal", ItemFocusPrimal::new));
    public static final RegistryObject<Item> WAND_FOCUS_HELLBAT = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_hellbat", ItemFocusHellbat::new));
    public static final RegistryObject<Item> WAND_FOCUS_PECH = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_pech", ItemFocusPech::new));
    public static final RegistryObject<Item> WAND_FOCUS_WARDING = RegistryObject.of(RegistrationId.register(ITEMS, "wand_focus_warding", ItemFocusWarding::new));
    public static final RegistryObject<Item> WAND_PECH_BLAST = RegistryObject.of(RegistrationId.register(ITEMS, "wand_pech_blast",
            () -> new Item(RegistrationId.item(new Item.Properties()))));

    private WandItems() {
    }

    public static ItemStack createWandStack() {
        if (!WAND.isPresent()) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(WAND.get());
    }

    public static void initWands() {
        WandRegistry.initWands();
        WandTriggers.registerTriggers();
    }
}
