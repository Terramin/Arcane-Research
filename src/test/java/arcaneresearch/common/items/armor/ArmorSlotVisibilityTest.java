package arcaneresearch.common.items.armor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Броня: слот определяется по модели, видимость не протекает между слотами")
class ArmorSlotVisibilityTest {

    private static HumanoidModel<HumanoidRenderState> bake(MeshDefinition mesh) {
        return new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
    }

    private static ArmorModelSet<HumanoidModel<HumanoidRenderState>> armorSet() {
        ArmorModelSet<MeshDefinition> meshes =
                HumanoidModel.createArmorMeshSet(CubeDeformation.NONE, CubeDeformation.NONE);
        return new ArmorModelSet<>(
                bake(meshes.head()), bake(meshes.chest()), bake(meshes.legs()), bake(meshes.feet()));
    }

    private static HumanoidModel<HumanoidRenderState> fullModel() {
        return bake(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F));
    }

    private static void assertVisible(HumanoidModel<HumanoidRenderState> model,
                                      boolean head, boolean body, boolean arms, boolean legs) {
        assertEquals(head, model.head.visible, "head");
        assertEquals(head, model.hat.visible, "hat");
        assertEquals(body, model.body.visible, "body");
        assertEquals(arms, model.rightArm.visible, "right_arm");
        assertEquals(arms, model.leftArm.visible, "left_arm");
        assertEquals(legs, model.rightLeg.visible, "right_leg");
        assertEquals(legs, model.leftLeg.visible, "left_leg");
    }

    @Test
    @DisplayName("каждая модель ArmorModelSet даёт свой слот")
    void slotIsDetectedFromTheArmorModel() {
        ArmorModelSet<HumanoidModel<HumanoidRenderState>> set = armorSet();
        assertEquals(0, ArmorClientExtensions.slot(set.head()));
        assertEquals(1, ArmorClientExtensions.slot(set.chest()));
        assertEquals(2, ArmorClientExtensions.slot(set.legs()));
        assertEquals(3, ArmorClientExtensions.slot(set.feet()));
    }

    @Test
    @DisplayName("видимость соответствует слоту")
    void visibilityMatchesTheSlot() {
        ArmorModelSet<HumanoidModel<HumanoidRenderState>> set = armorSet();

        HumanoidModel<HumanoidRenderState> model = fullModel();
        ArmorClientExtensions.applySlotVisibility(set.head(), model);
        assertVisible(model, true, false, false, false);

        model = fullModel();
        ArmorClientExtensions.applySlotVisibility(set.chest(), model);
        assertVisible(model, false, true, true, false);

        model = fullModel();
        ArmorClientExtensions.applySlotVisibility(set.legs(), model);
        assertVisible(model, false, true, false, true);

        model = fullModel();
        ArmorClientExtensions.applySlotVisibility(set.feet(), model);
        assertVisible(model, false, false, false, true);
    }

    @Test
    @DisplayName("повторное применение для другого слота не накапливает видимость")
    void visibilityDoesNotAccumulateBetweenSlots() {
        ArmorModelSet<HumanoidModel<HumanoidRenderState>> set = armorSet();
        HumanoidModel<HumanoidRenderState> model = fullModel();
        ArmorClientExtensions.applySlotVisibility(set.head(), model);
        ArmorClientExtensions.applySlotVisibility(set.chest(), model);
        assertVisible(model, false, true, true, false);
        ArmorClientExtensions.applySlotVisibility(set.feet(), model);
        assertVisible(model, false, false, false, true);
    }

    @Test
    @DisplayName("модель кэшируется отдельно на каждый слот")
    void modelsAreCachedPerSlot() {
        ArmorClientExtensions.SlotModels<String> cache = new ArmorClientExtensions.SlotModels<>();
        AtomicInteger calls = new AtomicInteger();
        Function<ModelLayerLocation, String> factory = layer -> "model" + calls.incrementAndGet();
        ModelLayerLocation layer = new ModelLayerLocation(
                Identifier.fromNamespaceAndPath("arcaneresearch", "test_layer"), "main");

        assertEquals("model1", cache.get(layer, 0, factory));
        assertEquals("model2", cache.get(layer, 1, factory));
        assertEquals("model3", cache.get(layer, 2, factory));
        assertEquals("model4", cache.get(layer, 3, factory));
        assertEquals("model1", cache.get(layer, 0, factory));
        assertEquals("model3", cache.get(layer, 2, factory));
        assertEquals(4, calls.get());
    }
}
