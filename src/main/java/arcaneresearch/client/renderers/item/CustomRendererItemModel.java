package arcaneresearch.client.renderers.item;

import it.unimi.dsi.fastutil.ints.IntList;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class CustomRendererItemModel implements ItemModel {
    private static final Supplier<Vector3fc[]> UNIT_EXTENTS =
            () -> new Vector3fc[]{new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(1.0F, 1.0F, 1.0F)};
    private final ItemModel base;
    private final SpecialModelRenderer<ItemSpecialArg> specialRenderer;
    private final boolean replaceBase;
    private final boolean specialFirst;

    public CustomRendererItemModel(ItemModel base, SpecialModelRenderer<ItemSpecialArg> specialRenderer) {
        this(base, specialRenderer, false);
    }

    public CustomRendererItemModel(ItemModel base, SpecialModelRenderer<ItemSpecialArg> specialRenderer,
                                   boolean replaceBase) {
        this(base, specialRenderer, replaceBase, false);
    }

    public CustomRendererItemModel(ItemModel base, SpecialModelRenderer<ItemSpecialArg> specialRenderer,
                                   boolean replaceBase, boolean specialFirst) {
        this.base = base;
        this.specialRenderer = specialRenderer;
        this.replaceBase = replaceBase;
        this.specialFirst = specialFirst;
    }

    public ItemModel base() {
        return this.base;
    }

    /// Lets subclasses reorder or retype baked quads before they reach the
    /// output layer (the jar uses it to draw its liquid with a separate,
    /// depth-write-free render type).
    protected ItemQuads processQuads(ItemQuads quads) {
        return quads;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
                       ItemDisplayContext displayContext, @Nullable ClientLevel level,
                       @Nullable ItemOwner owner, int seed) {
        ItemSpecialArg argument = new ItemSpecialArg(item, displayContext);
        if (this.specialFirst) {
            CapturingState probe = new CapturingState(new ItemStackRenderState(), this);
            this.base.update(probe, item, resolver, displayContext, level, owner, seed);
            ItemStackRenderState.LayerRenderState layer = output.newLayer();
            copyTransform(probe.lastLayer(), layer);
            layer.setupSpecialModel(this.specialRenderer, argument);
            this.base.update(output, item, resolver, displayContext, level, owner, seed);
            output.appendModelIdentityElement(argument);
            return;
        }
        CapturingState capture = new CapturingState(output, this);
        this.base.update(capture, item, resolver, displayContext, level, owner, seed);
        output.appendModelIdentityElement(argument);
        CapturingLayer captured = capture.lastLayer();
        if (this.replaceBase && captured != null) {
            captured.setupSpecialModel(this.specialRenderer, argument);
            return;
        }
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        copyTransform(captured, layer);
        layer.setupSpecialModel(this.specialRenderer, argument);
    }

    private static void copyTransform(@Nullable CapturingLayer captured,
                                      ItemStackRenderState.LayerRenderState layer) {
        if (captured == null) {
            layer.setExtents(UNIT_EXTENTS);
            return;
        }
        if (captured.itemTransform() != null) {
            layer.setItemTransform(captured.itemTransform());
        }
        if (captured.localTransform() != null) {
            layer.setLocalTransform(captured.localTransform());
        }
        layer.setExtents(captured.extents() != null ? captured.extents() : UNIT_EXTENTS);
        layer.setUsesBlockLight(captured.usesBlockLight());
        if (captured.particleMaterial() != null) {
            layer.setParticleMaterial(captured.particleMaterial());
        }
        layer.setFoilType(captured.foilType());
    }

    private static final class CapturingState extends ItemStackRenderState {
        private final ItemStackRenderState delegate;
        private final CustomRendererItemModel owner;
        private CapturingLayer last;

        private CapturingState(ItemStackRenderState delegate, CustomRendererItemModel owner) {
            this.delegate = delegate;
            this.owner = owner;
        }

        private CapturingLayer lastLayer() {
            return this.last;
        }

        @Override
        public LayerRenderState newLayer() {
            this.last = new CapturingLayer(this.delegate, this.delegate.newLayer(), this.owner);
            return this.last;
        }

        @Override
        public void ensureCapacity(int requestedCount) {
            this.delegate.ensureCapacity(requestedCount);
        }

        @Override
        public void setAnimated() {
            this.delegate.setAnimated();
        }

        @Override
        public void appendModelIdentityElement(Object element) {
            this.delegate.appendModelIdentityElement(element);
        }

        @Override
        public void setOversizedInGui(boolean oversizedInGui) {
            this.delegate.setOversizedInGui(oversizedInGui);
        }

        @Override
        public void clear() {
            this.delegate.clear();
        }
    }

    private static final class CapturingLayer extends ItemStackRenderState.LayerRenderState {
        private final ItemStackRenderState.LayerRenderState real;
        private final CustomRendererItemModel owner;
        private ItemTransform itemTransform;
        private Matrix4fc localTransform;
        private Supplier<Vector3fc[]> extents;
        private boolean usesBlockLight;
        private Material.@Nullable Baked particleMaterial;
        private ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.NONE;

        private CapturingLayer(ItemStackRenderState outer, ItemStackRenderState.LayerRenderState real,
                               CustomRendererItemModel owner) {
            outer.super();
            this.real = real;
            this.owner = owner;
        }

        private ItemTransform itemTransform() {
            return this.itemTransform;
        }

        private Matrix4fc localTransform() {
            return this.localTransform;
        }

        private Supplier<Vector3fc[]> extents() {
            return this.extents;
        }

        private boolean usesBlockLight() {
            return this.usesBlockLight;
        }

        private Material.@Nullable Baked particleMaterial() {
            return this.particleMaterial;
        }

        private ItemStackRenderState.FoilType foilType() {
            return this.foilType;
        }

        @Override
        public void setQuads(ItemQuads quads) {
            this.real.setQuads(this.owner.processQuads(quads));
        }

        @Override
        public void setUsesBlockLight(boolean usesBlockLight) {
            this.usesBlockLight = usesBlockLight;
            this.real.setUsesBlockLight(usesBlockLight);
        }

        @Override
        public void setExtents(Supplier<Vector3fc[]> extents) {
            this.extents = extents;
            this.real.setExtents(extents);
        }

        @Override
        public void setParticleMaterial(Material.Baked particleMaterial) {
            this.particleMaterial = particleMaterial;
            this.real.setParticleMaterial(particleMaterial);
        }

        @Override
        public void setItemTransform(ItemTransform transform) {
            this.itemTransform = transform;
            this.real.setItemTransform(transform);
        }

        @Override
        public void setLocalTransform(Matrix4fc transform) {
            this.localTransform = transform;
            this.real.setLocalTransform(transform);
        }

        @Override
        public <T> void setupSpecialModel(SpecialModelRenderer<T> renderer, @Nullable T argument) {
            this.real.setupSpecialModel(renderer, argument);
        }

        @Override
        public void setFoilType(ItemStackRenderState.FoilType foilType) {
            this.foilType = foilType;
            this.real.setFoilType(foilType);
        }

        @Override
        public IntList tintLayers() {
            return this.real.tintLayers();
        }

        @Override
        public void clear() {
            this.real.clear();
        }
    }
}
