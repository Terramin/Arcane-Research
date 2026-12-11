package arcaneresearch.client.sounds;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.function.BooleanSupplier;

/** Looping hum of the rift mover devices, stopped when the device stops working. */
@OnlyIn(Dist.CLIENT)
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
