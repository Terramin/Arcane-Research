package arcaneresearch.compat;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Semantic class of a render layer, used by the buffer-order policies instead of
 * guessing from {@link RenderType#hasBlending()} alone.
 *
 * <ul>
 *   <li>{@link #SOLID} - opaque, depth-writing. Order is decided by the depth buffer.</li>
 *   <li>{@link #ADDITIVE} - order-independent additive glow (no depth write). Consecutive
 *       runs may share one bucket.</li>
 *   <li>{@link #ALPHA} - alpha-blended translucency that needs back-to-front or an
 *       explicit submission order.</li>
 *   <li>{@link #XRAY} - overlay that ignores depth; always routed to
 *       {@link RenderOrder#ALWAYS_ON_TOP} and drawn last.</li>
 * </ul>
 *
 * <p>The registry is an identity map (RenderType does not override equals) with weak
 * keys, so dynamically created render types do not leak. Unknown types fall back to
 * {@code hasBlending() ? ALPHA : SOLID}.</p>
 *
 * <p>Depth-state note for emissive entity layers ({@code entityTranslucentEmissive},
 * {@code eyes}): 26.4 renders them depth-tested but without depth write, where 1.20.1
 * wrote depth. No-write is kept intentionally. These layers are glows drawn over a model
 * that already wrote depth, so a second write only lets the glow occlude itself or the
 * next layer; the 1.20.1 look came from the additive/translucent blend, not from the
 * glow's depth. A specific effect that needs the glow to occlude later geometry should
 * get its own depth-writing pipeline instead of switching the shared type.</p>
 */
public enum LayerClass {
    SOLID,
    ADDITIVE,
    ALPHA,
    XRAY;

    private static final Map<RenderType, LayerClass> REGISTRY =
            Collections.synchronizedMap(new WeakHashMap<>());

    public static void register(RenderType type, LayerClass layerClass) {
        if (type != null && layerClass != null) {
            REGISTRY.put(type, layerClass);
        }
    }

    public static LayerClass of(RenderType type) {
        LayerClass known = REGISTRY.get(type);
        if (known != null) {
            return known;
        }
        return type.hasBlending() ? ALPHA : SOLID;
    }

    public boolean blended() {
        return this != SOLID;
    }
}
