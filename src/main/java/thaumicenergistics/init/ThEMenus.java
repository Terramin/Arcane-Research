package thaumicenergistics.init;

// EN: Menu type registration. We use plain Forge menus instead of AE2's internal MenuTypeBuilder.
// RU: Регистрация типов меню. Используем обычные Forge-меню вместо внутреннего MenuTypeBuilder из AE2.

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.container.crafting.ContainerArcaneTerminal;
import thaumicenergistics.container.part.ContainerEssentiaBus;
import thaumicenergistics.container.part.EssentiaTerminalMenu;

public final class ThEMenus {
    private ThEMenus() {
    }

    public static final RegistryObject<MenuType<EssentiaTerminalMenu>> ESSENTIA_TERMINAL =
            ThaumicEnergistics.MENUS.register("essentia_terminal", ThEMenus::createEssentiaTerminalType);

    public static final RegistryObject<MenuType<ContainerArcaneTerminal>> ARCANE_TERMINAL =
            ThaumicEnergistics.MENUS.register("arcane_terminal", ThEMenus::createArcaneTerminalType);

    private static MenuType<ContainerArcaneTerminal> createArcaneTerminalType() {
        return IForgeMenuType.create((id, inventory, buf) -> {
            BlockPos pos = buf.readBlockPos();
            Direction side = buf.readEnum(Direction.class);
            Player player = inventory.player;
            BlockEntity host = player.level().getBlockEntity(pos);
            return new ContainerArcaneTerminal(ARCANE_TERMINAL.get(), id, inventory, host, pos, side, player);
        });
    }

    public static final RegistryObject<MenuType<ContainerEssentiaBus>> ESSENTIA_BUS =
            ThaumicEnergistics.MENUS.register("essentia_bus", ThEMenus::createEssentiaBusType);

    private static MenuType<ContainerEssentiaBus> createEssentiaBusType() {
        return IForgeMenuType.create((id, inventory, buf) -> {
            BlockPos pos = buf.readBlockPos();
            Direction side = buf.readEnum(Direction.class);
            BlockEntity host = inventory.player.level().getBlockEntity(pos);
            return new ContainerEssentiaBus(ESSENTIA_BUS.get(), id, inventory, pos, side,
                    ContainerEssentiaBus.findBus(host, side));
        });
    }

    private static MenuType<EssentiaTerminalMenu> createEssentiaTerminalType() {
        return IForgeMenuType.create((id, inventory, buf) ->
                new EssentiaTerminalMenu(ESSENTIA_TERMINAL.get(), id, inventory,
                        buf.readBlockPos(), buf.readEnum(Direction.class)));
    }

    public static void register() {
        // EN: Forces static initialization of menu types.
        // RU: Принудительная инициализация типов меню.
    }
}
