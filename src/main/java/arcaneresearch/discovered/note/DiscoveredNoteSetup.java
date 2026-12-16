package arcaneresearch.discovered.note;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.helper.IDsHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.discovered.table.DiscoveredTableResearch;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class DiscoveredNoteSetup {
    public static final String NOTE_ID = "research_notes";
    public static final String DISCOVERY_ID = "discovery";
    private static Item noteItem;
    private static Item discoveryItem;

    public static Item getNoteItem() {
        return noteItem != null ? noteItem : Item.byId(0);
    }

    public static Item getDiscoveryItem() {
        return discoveryItem != null ? discoveryItem : Item.byId(0);
    }

    @SubscribeEvent
    public static void onRegisterItems(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.ITEM)) {
            event.register(Registries.ITEM,
                    IDsHelper.mod(NOTE_ID),
                    () -> RegistrationId.with(IDsHelper.mod(NOTE_ID), ItemDiscoveredResearchNote::new));
            event.register(Registries.ITEM,
                    IDsHelper.mod(DISCOVERY_ID),
                    () -> RegistrationId.with(IDsHelper.mod(DISCOVERY_ID), ItemDiscoveredResearchNote::new));
            noteItem = BuiltInRegistries.ITEM.getValue(IDsHelper.mod(NOTE_ID));
            discoveryItem = BuiltInRegistries.ITEM.getValue(IDsHelper.mod(DISCOVERY_ID));
        }
    }

    @SubscribeEvent
    public static void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> tab = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                IDsHelper.mod("arcaneresearch_tab"));
        if (event.getTabKey().equals(tab) && noteItem != null) {
            LinkedHashSet<String> keys = new LinkedHashSet<>(NOTE_KEYS);
            keys.addAll(DiscoveredTableResearch.discoveryKeys());
            for (String key : keys) {
                ItemStack note = makeNote(key);
                if (note != null) {
                    event.accept(note);
                }
            }
        }
    }

    private static final List<String> NOTE_KEYS = Arrays.asList(
            "ALUMENTUM", "ARCANESPA", "BATHSALTS", "BOOTSTRAVELLER", "CENTRIFUGE",
            "FOCUSADVANCED", "FOCUSBOLT", "FOCUSBREAK", "FOCUSCLOUD", "FOCUSCURSE",
            "FOCUSELEMENTAL", "FOCUSEXCHANGE", "FOCUSFLUX", "FOCUSGREATER", "FOCUSHEAL",
            "FOCUSMINE", "FOCUSPLAN", "FOCUSPROJECTILE", "FOCUSRIFT", "FOCUSSCATTER",
            "FOCUSSPELLBAT", "FOCUSSPLIT", "INFUSION", "INFUSIONBOOST", "INFUSIONSTABLE",
            "METALPURIFICATION", "POTIONSPRAYER", "RECHARGEPEDESTAL", "SANESOAP",
            "THAUMATORIUM", "VISAMULET", "VISBATTERY", "WORKBENCHCHARGER");

    private static ItemStack makeNote(String key) {
        AspectList required = DiscoveredTableResearch.requiredAspects(key);
        if (required == null || required.size() <= 0) {
            return null;
        }
        ItemStack stack = DiscoveredNotes.createNote(key, required);
        if (stack == null || stack.isEmpty()) {
            return stack;
        }
        NoteData data = NoteData.read(stack);
        data.revealed = true;
        NoteData.write(stack, data);
        return stack;
    }

    

    private static int noteColor(ItemStack stack, int tintIndex) {
        try {
            return arcaneresearch.helper.TintHelper.researchNoteColor(
                    stack, tintIndex, NoteData.read(stack));
        } catch (Exception e) {
            return 0xFFFFFF;
        }
    }

}
