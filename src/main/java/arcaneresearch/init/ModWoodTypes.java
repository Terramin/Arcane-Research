package arcaneresearch.init;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public class ModWoodTypes {
    public static final WoodType GREATWOOD =
            WoodType.register(new WoodType("arcaneresearch:greatwood", BlockSetType.OAK));
    public static final WoodType SILVERWOOD =
            WoodType.register(new WoodType("arcaneresearch:silverwood", BlockSetType.OAK));
    public static final WoodType WARPWOOD =
            WoodType.register(new WoodType("arcaneresearch:warpwood", BlockSetType.OAK));
}
