package thaumicenergistics.init;

// EN: Creative tab for the ported addon.
// RU: Креативный таб портированного аддона.

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;

public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    public static void init() {
        // Forces static registration.
    }

    public static final RegistryObject<CreativeModeTab> THAUMIC_ENERGISTICS =
            ThaumicEnergistics.CREATIVE_TABS.register("thaumicenergistics", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thaumicenergistics"))
                    .icon(() -> new ItemStack(ThEItems.ESSENTIA_CELL_1K.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ThEItems.ESSENTIA_CELL_1K.get());
                        output.accept(ThEItems.ESSENTIA_CELL_4K.get());
                        output.accept(ThEItems.ESSENTIA_CELL_16K.get());
                        output.accept(ThEItems.ESSENTIA_CELL_64K.get());
                        output.accept(ThEParts.ESSENTIA_STORAGE_BUS.get());
                        output.accept(ThEParts.ESSENTIA_IMPORT_BUS.get());
                        output.accept(ThEParts.ESSENTIA_EXPORT_BUS.get());
                        output.accept(ThEParts.ESSENTIA_TERMINAL.get());
                        output.accept(ThEParts.ARCANE_TERMINAL.get());
                        output.accept(ThEBlocks.INFUSION_PROVIDER_ITEM.get());
                        output.accept(ThEItems.COALESCENCE_CORE.get());
                        output.accept(ThEItems.DIFFUSION_CORE.get());
                        output.accept(ThEItems.ARCANE_UPGRADE.get());
                    })
                    .build());
}
