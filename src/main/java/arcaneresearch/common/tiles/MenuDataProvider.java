package arcaneresearch.common.tiles;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.common.extensions.IMenuProviderExtension;

import java.util.function.Consumer;







public record MenuDataProvider(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> dataWriter)
        implements MenuProvider, IMenuProviderExtension {

    @Override
    public Component getDisplayName() {
        return provider.getDisplayName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return provider.createMenu(containerId, inventory, player);
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        dataWriter.accept(buffer);
    }
}
