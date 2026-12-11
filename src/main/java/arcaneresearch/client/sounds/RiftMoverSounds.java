package arcaneresearch.client.sounds;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.function.BooleanSupplier;

/** Client-side helper to start a rift mover loop sound. */
@OnlyIn(Dist.CLIENT)
public final class RiftMoverSounds {
    private RiftMoverSounds() {
    }

    public static void play(SoundEvent sound, BlockPos pos, BooleanSupplier keepPlaying) {
        Minecraft.getInstance().getSoundManager().play(
                new RiftMoverSoundInstance(sound, pos, keepPlaying));
    }
}
