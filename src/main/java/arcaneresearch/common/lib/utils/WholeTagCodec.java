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

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;




public final class WholeTagCodec {
    public static final MapCodec<CompoundTag> MAP_CODEC = MapCodec.of(new Encoder(), new Decoder());

    private WholeTagCodec() {
    }

    /**
     * A codec that copies only the given keys when decoding. Use it when a
     * compound shares a tag with other data (for example the block-entity
     * metadata) so loading does not copy the whole tag.
     */
    public static MapCodec<CompoundTag> filtered(String... ownedKeys) {
        return MapCodec.of(new Encoder(), new Decoder(keys(ownedKeys), null));
    }

    /**
     * A codec that writes its compound into a child with the given name and
     * reads that child back. For backward compatibility with existing saves,
     * when the child is absent the decoder falls back to the legacy flat
     * layout (the entries of the whole map).
     */
    public static MapCodec<CompoundTag> child(String childName) {
        return MapCodec.of(new ChildEncoder(childName), new Decoder(Set.of(), childName));
    }

    /**
     * Combines {@link #child(String)} and {@link #filtered(String...)}: the
     * payload lives in the named child (legacy saves are still flat), and only
     * the given keys are copied from either layout.
     */
    public static MapCodec<CompoundTag> child(String childName, String... ownedKeys) {
        return MapCodec.of(new ChildEncoder(childName), new Decoder(keys(ownedKeys), childName));
    }

    private static Set<String> keys(String[] ownedKeys) {
        return new LinkedHashSet<>(Arrays.asList(ownedKeys));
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

    private static final class ChildEncoder implements MapEncoder<CompoundTag> {
        private final String childName;

        private ChildEncoder(String childName) {
            this.childName = childName;
        }

        @Override
        public <T> RecordBuilder<T> encode(CompoundTag input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return prefix.add(childName, NbtOps.INSTANCE.convertTo(ops, input));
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
        private final Set<String> ownedKeys;
        private final @Nullable String childName;

        private Decoder() {
            this(Set.of(), null);
        }

        private Decoder(Set<String> ownedKeys, @Nullable String childName) {
            this.ownedKeys = ownedKeys;
            this.childName = childName;
        }

        @Override
        public <T> DataResult<CompoundTag> decode(DynamicOps<T> ops, MapLike<T> input) {
            if (childName != null) {
                T child = input.get(childName);
                if (child != null) {
                    MapLike<T> childMap = ops.getMap(child).result().orElse(null);
                    if (childMap != null) {
                        return decodeEntries(ops, childMap);
                    }
                }
            }
            // Legacy layout: the payload was stored flat in the parent map.
            return decodeEntries(ops, input);
        }

        private <T> DataResult<CompoundTag> decodeEntries(DynamicOps<T> ops, MapLike<T> input) {
            CompoundTag tag = new CompoundTag();
            input.entries().forEach(pair -> {
                String key = ops.getStringValue(pair.getFirst()).getOrThrow();
                if (!ownedKeys.isEmpty() && !ownedKeys.contains(key)) {
                    return;
                }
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
