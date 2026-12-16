package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.aspects.Aspect;
import net.minecraft.world.item.Item;

public class ItemPrimalArrow extends Item {
    public static final int AIR = 0;
    public static final int FIRE = 1;
    public static final int WATER = 2;
    public static final int EARTH = 3;
    public static final int ORDER = 4;
    public static final int ENTROPY = 5;
    private final int type;

    public ItemPrimalArrow(int type) {
        super(RegistrationId.item(new Item.Properties()));
        this.type = type;
    }

    public static Aspect aspectFor(int type) {
        return switch (type) {
            case FIRE -> Aspect.FIRE;
            case WATER -> Aspect.WATER;
            case EARTH -> Aspect.EARTH;
            case ORDER -> Aspect.ORDER;
            case ENTROPY -> Aspect.ENTROPY;
            default -> Aspect.AIR;
        };
    }

    public int getType() {
        return this.type;
    }
}
