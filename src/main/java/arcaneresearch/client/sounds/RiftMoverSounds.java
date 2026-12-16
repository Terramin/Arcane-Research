package arcaneresearch.client.sounds;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import java.util.function.BooleanSupplier;

 
public final class RiftMoverSounds {
    private RiftMoverSounds() {
    }

    public static void play(SoundEvent sound, BlockPos pos, BooleanSupplier keepPlaying) {
        Minecraft.getInstance().getSoundManager().play(
                new RiftMoverSoundInstance(sound, pos, keepPlaying));
    }
}
