package arcaneresearch.common.crops;

import arcaneresearch.api.aspects.Aspect;
import net.minecraft.util.StringRepresentable;

/** Model variant of an infused crop. Every non-primal aspect uses GENERIC. */
public enum CropKind implements StringRepresentable {
    AER("aer"),
    IGNIS("ignis"),
    AQUA("aqua"),
    TERRA("terra"),
    ORDO("ordo"),
    PERDITIO("perditio"),
    GENERIC("generic");

    private final String name;

    CropKind(String name) {
        this.name = name;
    }

    public static CropKind of(Aspect aspect) {
        if (aspect == null) {
            return GENERIC;
        }
        Aspect primal = primalOf(aspect);
        if (primal == Aspect.AIR) return AER;
        if (primal == Aspect.FIRE) return IGNIS;
        if (primal == Aspect.WATER) return AQUA;
        if (primal == Aspect.EARTH) return TERRA;
        if (primal == Aspect.ORDER) return ORDO;
        if (primal == Aspect.ENTROPY) return PERDITIO;
        return GENERIC;
    }

    public static Aspect primalOf(Aspect aspect) {
        if (aspect == null) {
            return null;
        }
        if (aspect.isPrimal()) {
            return aspect;
        }
        Aspect[] components = aspect.getComponents();
        if (components == null || components.length != 2) {
            return aspect;
        }
        Aspect first = primalOf(components[0]);
        return first != null ? first : primalOf(components[1]);
    }

    public int modelIndex() {
        return ordinal() + 1;
    }

    public String getSerializedName() {
        return name;
    }
}
