package arcaneresearch.client.renderers.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.compat.LayerClass;
import arcaneresearch.compat.RenderOrder;
import arcaneresearch.compat.TestRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Порядок буферов: политики SEQUENTIAL и STRICT_PER_RUN")
class MultiBufferSourcePolicyTest {

    /** Records every order bucket the source submits into, in submission order. */
    private static final class RecordingStorage extends SubmitNodeStorage {
        private final List<Integer> orders = new ArrayList<>();

        @Override
        public SubmitNodeCollection order(int order) {
            this.orders.add(order);
            return super.order(order);
        }
    }

    private static MultiBufferSource.BufferSource source(RecordingStorage storage) {
        return new MultiBufferSource.BufferSource(new PoseStack(), storage);
    }

    private static List<Integer> usedBuckets(RecordingStorage storage) {
        return new ArrayList<>(storage.getSubmitsPerOrder().keySet());
    }

    @Test
    @DisplayName("SEQUENTIAL: подряд идущие solid-раны делят нулевой бакет")
    void sequentialMergesConsecutiveSolidRuns() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = source(storage);

        source.getBuffer(TestRenderTypes.of(LayerClass.SOLID));
        source.getBuffer(TestRenderTypes.of(LayerClass.SOLID));
        source.endBatch();

        assertEquals(List.of(RenderOrder.DEFAULT, RenderOrder.DEFAULT), storage.orders);
        assertEquals(List.of(RenderOrder.DEFAULT), usedBuckets(storage));
    }

    @Test
    @DisplayName("SEQUENTIAL: подряд идущие additive-раны делят один бакет")
    void sequentialMergesConsecutiveAdditiveRuns() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = source(storage);

        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.endBatch();

        assertEquals(List.of(RenderOrder.WORLD, RenderOrder.WORLD), storage.orders);
        assertEquals(List.of(RenderOrder.WORLD), usedBuckets(storage));
    }

    @Test
    @DisplayName("SEQUENTIAL: разные виды блендинга получают возрастающие бакеты")
    void sequentialSplitsDifferentBlendKinds() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = source(storage);

        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.getBuffer(TestRenderTypes.of(LayerClass.ALPHA));
        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.getBuffer(TestRenderTypes.of(LayerClass.XRAY));
        source.getBuffer(TestRenderTypes.of(LayerClass.SOLID));
        source.endBatch();

        assertEquals(List.of(
                RenderOrder.WORLD,
                RenderOrder.WORLD + 1,
                RenderOrder.WORLD + 2,
                RenderOrder.ALWAYS_ON_TOP,
                RenderOrder.DEFAULT), storage.orders);
    }

    @Test
    @DisplayName("SEQUENTIAL: alpha сбрасывает склейку additive-ранов")
    void sequentialRestartsAdditiveAfterAlpha() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = source(storage);

        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.getBuffer(TestRenderTypes.of(LayerClass.ALPHA));
        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.endBatch();

        assertEquals(List.of(RenderOrder.WORLD, RenderOrder.WORLD + 1, RenderOrder.WORLD + 2),
                storage.orders);
    }

    @Test
    @DisplayName("STRICT_PER_RUN: каждый ран получает свой бакет")
    void strictPerRunGivesEveryRunItsOwnBucket() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = new MultiBufferSource.BufferSource(
                new PoseStack(), storage, MultiBufferSource.Policy.STRICT_PER_RUN);

        RenderType solid = TestRenderTypes.of(LayerClass.SOLID);
        source.getBuffer(solid);
        source.getBuffer(TestRenderTypes.of(LayerClass.SOLID));
        source.getBuffer(TestRenderTypes.of(LayerClass.XRAY));
        source.endBatch();

        assertEquals(List.of(
                RenderOrder.WORLD,
                RenderOrder.WORLD + 1,
                RenderOrder.ALWAYS_ON_TOP), storage.orders);
    }

    @Test
    @DisplayName("endBatch(type) сбрасывает только этот тип, остальное остаётся открытым")
    void endBatchOfOneTypeOnlyFlushesThatType() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = source(storage);
        RenderType solid = TestRenderTypes.of(LayerClass.SOLID);
        RenderType additive = TestRenderTypes.of(LayerClass.ADDITIVE);

        source.getBuffer(solid);
        source.getBuffer(additive);
        source.getBuffer(solid);
        source.endBatch(solid);

        assertEquals(List.of(RenderOrder.DEFAULT, RenderOrder.DEFAULT), storage.orders);

        source.endBatch();
        assertEquals(List.of(RenderOrder.DEFAULT, RenderOrder.DEFAULT, RenderOrder.WORLD),
                storage.orders);
    }

    @Test
    @DisplayName("BY_CATEGORY: смещение категории ограничено WORLD-диапазоном")
    void byCategoryClampsIntoWorldBand() {
        RecordingStorage storage = new RecordingStorage();
        MultiBufferSource.BufferSource source = new MultiBufferSource.BufferSource(
                new PoseStack(), storage, MultiBufferSource.Policy.BY_CATEGORY,
                type -> Integer.MAX_VALUE);

        source.getBuffer(TestRenderTypes.of(LayerClass.SOLID));
        source.getBuffer(TestRenderTypes.of(LayerClass.ADDITIVE));
        source.endBatch();

        int max = RenderOrder.WORLD + RenderOrder.BAND_SIZE - 1;
        assertEquals(List.of(max, max), storage.orders);
    }
}
