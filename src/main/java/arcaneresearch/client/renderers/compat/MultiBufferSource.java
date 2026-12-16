package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.MultiBufferSource;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

 







public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType type);

    final class BufferSource implements MultiBufferSource {
        private final PoseStack poseStack;
        private final SubmitNodeCollector collector;
        private final Map<RenderType, RecordingVertexConsumer> buffers = new LinkedHashMap<>();

        public BufferSource(PoseStack poseStack, SubmitNodeCollector collector) {
            this.poseStack = poseStack;
            this.collector = collector;
        }

        public PoseStack poseStack() {
            return this.poseStack;
        }

        public SubmitNodeCollector collector() {
            return this.collector;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return this.buffers.computeIfAbsent(type, ignored -> new RecordingVertexConsumer());
        }

         
        public void endBatch() {
            if (this.collector == null || this.buffers.isEmpty()) {
                this.buffers.clear();
                return;
            }
            this.buffers.forEach((type, recording) -> this.collector.submitCustomGeometry(
                    this.poseStack, type, (pose, buffer) -> recording.replay(buffer)));
            this.buffers.clear();
        }

        public void endBatch(RenderType type) {
            RecordingVertexConsumer recording = this.buffers.remove(type);
            if (recording != null && this.collector != null) {
                this.collector.submitCustomGeometry(
                        this.poseStack, type, (pose, buffer) -> recording.replay(buffer));
            }
        }
    }
}
