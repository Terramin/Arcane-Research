package arcaneresearch.common.container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.entities.monster.EntityPech;
/**
 * Legacy Pech trade inventory.
 * <p>
 * Kept as-is: {@link arcaneresearch.common.menu.PechMenu} uses an anonymous {@code SimpleContainer}
 * for its trades, so there is no named current type to delegate to.
 *
 * @deprecated use {@link arcaneresearch.common.menu.PechMenu}.
 */
@Deprecated
public class InventoryPech extends SimpleContainer {
    private final EntityPech merchant;
    private final Player thePlayer;
    public InventoryPech(ContainerListener listener, Player player, EntityPech merchant) {
        super(5);
        if (listener != null) {
            addListener(listener);
        }
        this.thePlayer = player;
        this.merchant = merchant;
    }
    @Override
    public boolean stillValid(Player player) {
        return merchant != null && merchant.isTamed();
    }
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0;
    }
}
