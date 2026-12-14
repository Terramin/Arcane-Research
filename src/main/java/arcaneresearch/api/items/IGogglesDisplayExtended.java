package arcaneresearch.api.items;

import net.minecraft.world.phys.Vec3;

public interface IGogglesDisplayExtended {
    // TODO: String[] is nullable, mutable and unlocalizable; callers must null-check and the text is
    //  drawn raw (TileInfusionMatrix returns lang keys like "stability.NORMAL"). Prefer List<Component>.
    String[] getIGogglesText();

    default Vec3 getIGogglesTextOffset() {
        return Vec3.ZERO;
    }
}
