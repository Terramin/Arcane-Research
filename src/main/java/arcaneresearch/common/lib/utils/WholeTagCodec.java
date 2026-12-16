package arcaneresearch.common.lib.utils;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.KeyCompressor;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

import java.util.stream.Stream;









public final class WholeTagCodec {
    public static final MapCodec<CompoundTag> MAP_CODEC = MapCodec.of(new Encoder(), new Decoder());

    private WholeTagCodec() {
    }

    private static final class Encoder implements MapEncoder<CompoundTag> {
        @Override
        public <T> RecordBuilder<T> encode(CompoundTag input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            for (String key : input.keySet()) {
                Tag value = input.get(key);
                if (value != null) {
                    prefix.add(key, NbtOps.INSTANCE.convertTo(ops, value));
                }
            }
            return prefix;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.empty();
        }

        @Override
        public <T> KeyCompressor<T> compressor(DynamicOps<T> ops) {
            return new KeyCompressor<>(ops, Stream.empty());
        }
    }

    private static final class Decoder implements MapDecoder<CompoundTag> {
        @Override
        public <T> DataResult<CompoundTag> decode(DynamicOps<T> ops, MapLike<T> input) {
            CompoundTag tag = new CompoundTag();
            input.entries().forEach(pair -> {
                String key = ops.getStringValue(pair.getFirst()).getOrThrow();
                Tag value = ops.convertTo(NbtOps.INSTANCE, pair.getSecond());
                tag.put(key, value);
            });
            return DataResult.success(tag);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.empty();
        }

        @Override
        public <T> KeyCompressor<T> compressor(DynamicOps<T> ops) {
            return new KeyCompressor<>(ops, Stream.empty());
        }
    }
}
