package arcaneresearch.client.renderers.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

 
public final class RecordingVertexConsumer implements VertexConsumer {
    private final List<Consumer<VertexConsumer>> operations = new ArrayList<>();

    public void replay(VertexConsumer target) {
        for (Consumer<VertexConsumer> operation : this.operations) {
            operation.accept(target);
        }
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.operations.add(buffer -> buffer.addVertex(x, y, z));
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        this.operations.add(buffer -> buffer.setColor(r, g, b, a));
        return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
        this.operations.add(buffer -> buffer.setColor(color));
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.operations.add(buffer -> buffer.setUv(u, v));
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        this.operations.add(buffer -> buffer.setUv1(u, v));
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        this.operations.add(buffer -> buffer.setUv2(u, v));
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        this.operations.add(buffer -> buffer.setUv3(u, v));
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        this.operations.add(buffer -> buffer.setNormal(x, y, z));
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        this.operations.add(buffer -> buffer.setLineWidth(width));
        return this;
    }
}
