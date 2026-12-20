package arcaneresearch.client.renderers.compat;

import arcaneresearch.compat.LayerClass;
import arcaneresearch.compat.RenderOrder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Compatibility shim that turns legacy immediate-mode (1.20.1) vertex writes into
 * 26.4 submit nodes.
 *
 * <p>1.20.1's {@code BufferSource} flushed whenever the requested RenderType changed,
 * which preserved submission order across types but was invisible. 26.4 batches custom
 * geometry per RenderType (a HashMap in {@code SimpleFeatureRenderPhase}), so the
 * cross-type order is lost inside one bucket. This implementation records contiguous
 * runs of the same RenderType - the exact granularity 1.20.1 flushed at - and replays
 * every run through its own order bucket as dictated by the {@link Policy}.</p>
 */
public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType type);

    enum Policy {
        /**
         * Order only where depth cannot decide: solid runs share one bucket, consecutive
         * additive runs share one bucket, every alpha or x-ray run gets a fresh bucket.
         */
        SEQUENTIAL,
        /** Every run gets its own bucket (needed for coplanar opaque overlays). */
        STRICT_PER_RUN,
        /** Runs are grouped into buckets by a caller supplied category. */
        BY_CATEGORY
    }

    final class BufferSource implements MultiBufferSource {
        private final PoseStack poseStack;
        private final SubmitNodeCollector collector;
        private final Policy policy;
        private final ToIntFunction<RenderType> category;
        private final List<Run> runs = new ArrayList<>();
        private Run openRun;

        public BufferSource(PoseStack poseStack, SubmitNodeCollector collector) {
            this(poseStack, collector, Policy.SEQUENTIAL);
        }

        public BufferSource(PoseStack poseStack, SubmitNodeCollector collector, Policy policy) {
            this(poseStack, collector, policy, type -> 0);
        }

        public BufferSource(PoseStack poseStack, SubmitNodeCollector collector, Policy policy,
                            ToIntFunction<RenderType> category) {
            this.poseStack = poseStack;
            this.collector = collector;
            this.policy = policy;
            this.category = category;
        }

        public PoseStack poseStack() {
            return this.poseStack;
        }

        public SubmitNodeCollector collector() {
            return this.collector;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            Run run = this.openRun;
            if (run == null || run.type() != type) {
                run = new Run(type, new RecordingVertexConsumer(), LayerClass.of(type));
                this.runs.add(run);
                this.openRun = run;
            }
            return run.recording();
        }

        public void endBatch() {
            flush(this.runs);
            this.runs.clear();
            this.openRun = null;
        }

        public void endBatch(RenderType type) {
            List<Run> matching = new ArrayList<>();
            this.runs.removeIf(run -> {
                if (run.type() == type) {
                    matching.add(run);
                    return true;
                }
                return false;
            });
            if (this.openRun != null && this.openRun.type() == type) {
                this.openRun = null;
            }
            flush(matching);
        }

        private void flush(List<Run> batch) {
            if (batch.isEmpty() || this.collector == null) {
                return;
            }
            switch (this.policy) {
                case SEQUENTIAL -> this.flushSequential(batch);
                case STRICT_PER_RUN -> this.flushStrict(batch);
                case BY_CATEGORY -> this.flushByCategory(batch);
            }
        }

        private void flushSequential(List<Run> batch) {
            // Solid geometry is resolved by the depth buffer, and 26.4 always executes
            // the solid phase before the translucent one, so ordering it is pointless.
            int additive = -1;
            boolean lastAdditive = false;
            for (Run run : batch) {
                int bucket;
                switch (run.layerClass()) {
                    case XRAY -> bucket = RenderOrder.next(this.collector, RenderOrder.ALWAYS_ON_TOP);
                    case ADDITIVE -> {
                        if (lastAdditive && additive >= 0) {
                            bucket = additive;
                        } else {
                            additive = bucket = RenderOrder.next(this.collector, RenderOrder.WORLD);
                        }
                    }
                    case ALPHA -> {
                        additive = -1;
                        bucket = RenderOrder.next(this.collector, RenderOrder.WORLD);
                    }
                    default -> bucket = RenderOrder.DEFAULT;
                }
                lastAdditive = run.layerClass() == LayerClass.ADDITIVE;
                submit(this.collector, this.poseStack, bucket, run);
            }
        }

        private void flushStrict(List<Run> batch) {
            for (Run run : batch) {
                int band = run.layerClass() == LayerClass.XRAY
                        ? RenderOrder.ALWAYS_ON_TOP : RenderOrder.WORLD;
                submit(this.collector, this.poseStack, RenderOrder.next(this.collector, band), run);
            }
        }

        private void flushByCategory(List<Run> batch) {
            int base = RenderOrder.next(this.collector, RenderOrder.WORLD);
            int max = RenderOrder.WORLD + RenderOrder.BAND_SIZE - 1;
            for (Run run : batch) {
                int bucket = Math.clamp((long) base + this.category.applyAsInt(run.type()),
                        RenderOrder.WORLD, max);
                submit(this.collector, this.poseStack, bucket, run);
            }
        }

        private static void submit(SubmitNodeCollector collector, PoseStack poseStack, int bucket, Run run) {
            collector.order(bucket).submitCustomGeometry(
                    poseStack, run.type(), (pose, buffer) -> run.recording().replay(buffer));
        }

        private record Run(RenderType type, RecordingVertexConsumer recording, LayerClass layerClass) {
        }
    }
}
