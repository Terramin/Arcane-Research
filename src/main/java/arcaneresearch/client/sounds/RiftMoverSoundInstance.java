package arcaneresearch.client.sounds;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import java.util.function.BooleanSupplier;

 
public class RiftMoverSoundInstance extends AbstractTickableSoundInstance {
    private final BooleanSupplier keepPlaying;

    public RiftMoverSoundInstance(SoundEvent sound, BlockPos pos, BooleanSupplier keepPlaying) {
        super(sound, SoundSource.BLOCKS, RandomSource.create());
        this.keepPlaying = keepPlaying;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.7f;
        this.pitch = 1.0f;
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
    }

    @Override
    public void tick() {
        if (!keepPlaying.getAsBoolean()) {
            stop();
        }
    }
}
