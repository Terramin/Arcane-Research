package arcaneresearch.client.renderers.item;

import arcaneresearch.common.blocks.essentia.JarFacing;
import net.minecraft.world.item.ItemDisplayContext;

 
public final class JarItemLabelSide {
    private JarItemLabelSide() {
    }

     




    public static int yawDegrees(ItemDisplayContext transform) {
        if (transform == ItemDisplayContext.GUI || transform == ItemDisplayContext.FIXED
                || transform == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || transform == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            return JarFacing.labelYawDegrees(JarFacing.NORTH);
        }
        if (transform == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            return JarFacing.labelYawDegrees(JarFacing.EAST);
        }
        if (transform == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return JarFacing.labelYawDegrees(JarFacing.WEST);
        }
        return JarFacing.labelYawDegrees(JarFacing.SOUTH);
    }

     
    public static String name(int yawDegrees) {
        return switch (yawDegrees) {
            case 90 -> "EAST";
            case 180 -> "NORTH";
            case 270 -> "WEST";
            default -> "SOUTH";
        };
    }
}
