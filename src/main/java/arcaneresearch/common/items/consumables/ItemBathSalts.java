package arcaneresearch.common.items.consumables;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Соль для ванны: компонент очищающей жидкости спа и мыла. В выпавшем виде
 * живёт недолго ({@link #ENTITY_LIFESPAN} тиков), а в воде при исчезновении
 * превращается в очищающую жидкость (см. {@link BathSaltsEvents}).
 */
public class ItemBathSalts extends Item {

    /** Время жизни выпавшего предмета, тиков (как в оригинале). */
    public static final int ENTITY_LIFESPAN = 200;

    public ItemBathSalts() {
        super(new Item.Properties());
    }

    @Override
    public int getEntityLifespan(ItemStack itemStack, Level level) {
        return ENTITY_LIFESPAN;
    }
}
