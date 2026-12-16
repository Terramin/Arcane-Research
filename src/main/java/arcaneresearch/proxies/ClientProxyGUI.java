package arcaneresearch.proxies;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import arcaneresearch.client.gui.screens.*;
import arcaneresearch.common.menu.*;







public class ClientProxyGUI {

    public Object getClientGuiElement(int id, Player player, Level level, BlockPos pos, int entityId) {
        return switch (id) {
            case 12 -> new ResearchBrowserScreen();
            default -> null;
        };
    }

    public Object getClientGuiElement(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        if (menu instanceof ArcaneWorkbenchMenu m) {
            return new ArcaneWorkbenchScreen(m, playerInventory, title);
        } else if (menu instanceof ResearchTableMenu m) {
            return new ResearchTableScreen(m, playerInventory, title);
        } else if (menu instanceof SmelterMenu m) {
            return new SmelterScreen(m, playerInventory, title);
        } else if (menu instanceof PechMenu m) {
            return new PechScreen(m, playerInventory, title);
        } else if (menu instanceof TurretMenu m) {
            return new TurretScreen(m, playerInventory, title);
        } else if (menu instanceof ThaumatoriumMenu m) {
            return new ThaumatoriumScreen(m, playerInventory, title);
        } else if (menu instanceof ArcaneBoreMenu m) {
            return new ArcaneBoreScreen(m, playerInventory, title);
        } else if (menu instanceof HandMirrorMenu m) {
            return new HandMirrorScreen(m, playerInventory, title);
        } else if (menu instanceof FocusPouchMenu m) {
            return new FocusPouchScreen(m, playerInventory, title);
        } else if (menu instanceof SpaMenu m) {
            return new SpaScreen(m, playerInventory, title);
        } else if (menu instanceof FocalManipulatorMenu m) {
            return new FocalManipulatorScreen(m, playerInventory, title);
        } else if (menu instanceof GolemBuilderMenu m) {
            return new GolemBuilderScreen(m, playerInventory, title);
        } else if (menu instanceof PotionSprayerMenu m) {
            return new PotionSprayerScreen(m, playerInventory, title);
        } else if (menu instanceof VoidSiphonMenu m) {
            return new VoidSiphonScreen(m, playerInventory, title);
        } else if (menu instanceof HungryChestMenu m) {
            return new HungryChestScreen(m, playerInventory, title);
        } else if (menu instanceof SealMenu m) {
            return new SealScreen(m, playerInventory, title);
        } else if (menu instanceof LogisticsMenu m) {
            return new LogisticsScreen(m, playerInventory, title);
        }
        return null;
    }
}
