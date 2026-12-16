package arcaneresearch.api.items;

import net.minecraft.world.phys.Vec3;

public interface IGogglesDisplayExtended {


    String[] getIGogglesText();

    default Vec3 getIGogglesTextOffset() {
        return Vec3.ZERO;
    }
}
