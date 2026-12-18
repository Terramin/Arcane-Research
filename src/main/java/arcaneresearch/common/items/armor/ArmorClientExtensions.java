package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.armor.CultistPlateArmorModel;
import arcaneresearch.client.models.armor.CultistRobeArmorModel;
import arcaneresearch.client.models.armor.FortressArmorModel;
import arcaneresearch.client.models.armor.GogglesHeadModel;
import arcaneresearch.client.models.armor.LeaderArmorModel;
import arcaneresearch.client.models.armor.RobeArmorModel;
import arcaneresearch.client.models.armor.ThaumiumArmorModel;
import arcaneresearch.client.models.armor.VoidArmorModel;
import arcaneresearch.client.models.armor.VoidRobeArmorModel;
import arcaneresearch.common.items.tainted.TaintedItems;
import arcaneresearch.common.items.tools.IchorGear;
import arcaneresearch.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;













@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ArmorClientExtensions {
    private static final SlotModels<Model> BAKED = new SlotModels<>();
    private static final Map<ModelLayerLocation, Function<ModelPart, Model>> FACTORIES = new HashMap<>();

    static {
        FACTORIES.put(ThaumiumArmorModel.LAYER_LOCATION, ThaumiumArmorModel::new);
        FACTORIES.put(ThaumiumArmorModel.INNER_LAYER_LOCATION, ThaumiumArmorModel::new);
        FACTORIES.put(VoidArmorModel.LAYER_LOCATION, VoidArmorModel::new);
        FACTORIES.put(VoidArmorModel.INNER_LAYER_LOCATION, VoidArmorModel::new);
        FACTORIES.put(VoidRobeArmorModel.LAYER_LOCATION, VoidRobeArmorModel::new);
        FACTORIES.put(RobeArmorModel.LAYER_LOCATION, RobeArmorModel::new);
        FACTORIES.put(RobeArmorModel.INNER_LAYER_LOCATION, RobeArmorModel::new);
        FACTORIES.put(FortressArmorModel.LAYER_LOCATION, FortressArmorModel::new);
        FACTORIES.put(CultistPlateArmorModel.LAYER_LOCATION, CultistPlateArmorModel::new);
        FACTORIES.put(CultistRobeArmorModel.LAYER_LOCATION, CultistRobeArmorModel::new);
        FACTORIES.put(LeaderArmorModel.LAYER_LOCATION, LeaderArmorModel::new);
        FACTORIES.put(GogglesHeadModel.EMPTY_ARMOR_LAYER_LOCATION,
                part -> new HumanoidModel<net.minecraft.client.renderer.entity.state.HumanoidRenderState>(part));
    }

    private ArmorClientExtensions() {
    }

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {

        event.registerItem(equipmentArmor(ThaumiumArmorModel.LAYER_LOCATION, ThaumiumArmorModel.INNER_LAYER_LOCATION),
                ModItems.THAUMIUM_HELM.get(), ModItems.THAUMIUM_CHEST.get(),
                ModItems.THAUMIUM_LEGS.get(), ModItems.THAUMIUM_BOOTS.get());

        event.registerItem(equipmentArmor(VoidArmorModel.LAYER_LOCATION, VoidArmorModel.INNER_LAYER_LOCATION),
                ModItems.VOID_HELM.get(), ModItems.VOID_CHEST.get(),
                ModItems.VOID_LEGS.get(), ModItems.VOID_BOOTS.get());

        event.registerItem(equipmentArmor(VoidRobeArmorModel.LAYER_LOCATION, null),
                ModItems.VOID_ROBE_HELM.get(), ModItems.VOID_ROBE_CHEST.get(), ModItems.VOID_ROBE_LEGS.get());

        event.registerItem(equipmentArmor(RobeArmorModel.LAYER_LOCATION, RobeArmorModel.INNER_LAYER_LOCATION),
                ModItems.CLOTH_CHEST.get(), ModItems.CLOTH_LEGS.get(), ModItems.CLOTH_BOOTS.get());

        event.registerItem(equipmentArmor(FortressArmorModel.LAYER_LOCATION, null),
                ModItems.FORTRESS_HELM.get(), ModItems.FORTRESS_CHEST.get(), ModItems.FORTRESS_LEGS.get());

        event.registerItem(equipmentArmor(CultistRobeArmorModel.LAYER_LOCATION, null),
                ModItems.CRIMSON_ROBE_HELM.get(), ModItems.CRIMSON_ROBE_CHEST.get(), ModItems.CRIMSON_ROBE_LEGS.get());

        event.registerItem(equipmentArmor(CultistPlateArmorModel.LAYER_LOCATION, null),
                ModItems.CRIMSON_PLATE_HELM.get(), ModItems.CRIMSON_PLATE_CHEST.get(), ModItems.CRIMSON_PLATE_LEGS.get());

        event.registerItem(equipmentArmor(LeaderArmorModel.LAYER_LOCATION, null),
                ModItems.CRIMSON_PRAETOR_HELM.get(), ModItems.CRIMSON_PRAETOR_CHEST.get(),
                ModItems.CRIMSON_PRAETOR_LEGS.get());

        event.registerItem(equipmentArmor(FortressArmorModel.LAYER_LOCATION, null),
                TaintedItems.SHADOWFORTRESS_HELMET.get(), TaintedItems.SHADOWFORTRESS_CHESTPLATE.get(),
                TaintedItems.SHADOWFORTRESS_LEGGINGS.get());
        event.registerItem(equipmentArmor(FortressArmorModel.LAYER_LOCATION, null),
                TaintedItems.VOIDFORTRESS_HELMET.get(), TaintedItems.VOIDFORTRESS_CHESTPLATE.get(),
                TaintedItems.VOIDFORTRESS_LEGGINGS.get());

        event.registerItem(equipmentArmor(GogglesHeadModel.EMPTY_ARMOR_LAYER_LOCATION, null),
                ModItems.GOGGLES.get());


        event.registerItem(equipmentArmor(), ModItems.CRIMSON_BOOTS.get(), ModItems.TRAVELLER_BOOTS.get(),
                AwakenedArmor.cowl(), AwakenedArmor.robes(), AwakenedArmor.leggings(), AwakenedArmor.boots(),
                item(IchorGear.ICHORCLOTH_COWL), item(IchorGear.ICHORCLOTH_ROBE),
                item(IchorGear.ICHORCLOTH_LEGGINGS), item(IchorGear.ICHORCLOTH_BOOTS));
    }

    private static net.minecraft.world.item.Item item(Identifier id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id);
    }





    private static IClientItemExtensions equipmentArmor() {
        return equipmentArmor(null, null);
    }










    private static IClientItemExtensions equipmentArmor(@Nullable ModelLayerLocation outerLayer,
                                                         @Nullable ModelLayerLocation innerLayer) {
        return new IClientItemExtensions() {
            @Override
            public Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layerType,
                                               Model original) {
                boolean inner = layerType == EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS;
                ModelLayerLocation layer = inner && innerLayer != null ? innerLayer : outerLayer;
                if (layer == null || !(original instanceof HumanoidModel<?> humanoid)) {
                    return original;
                }
                return baked(layer, slot(humanoid));
            }

            @Override
            public Model getGenericArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layerType,
                                              Model original) {
                Model replacement = getHumanoidArmorModel(stack, layerType, original);
                if (replacement != original
                        && original instanceof HumanoidModel<?> originalHumanoid
                        && replacement instanceof HumanoidModel<?> replacementHumanoid) {
                    ClientHooks.copyModelProperties(originalHumanoid, replacementHumanoid);
                    applySlotVisibility(originalHumanoid, replacementHumanoid);
                }
                return replacement;
            }

            @Override
            public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType layerType,
                                              EquipmentClientInfo.Layer layer, Identifier fallback) {
                return equipmentTexture(layer.textureId(), fallback);
            }
        };
    }

    static int slot(HumanoidModel<?> model) {
        if (!model.head.isEmpty()) {
            return 0;
        }
        if (!model.body.isEmpty() && (!model.rightArm.isEmpty() || !model.leftArm.isEmpty())) {
            return 1;
        }
        if (!model.body.isEmpty()) {
            return 2;
        }
        return 3;
    }

    static void applySlotVisibility(HumanoidModel<?> original, HumanoidModel<?> model) {
        model.head.visible = false;
        model.hat.visible = false;
        model.body.visible = false;
        model.rightArm.visible = false;
        model.leftArm.visible = false;
        model.rightLeg.visible = false;
        model.leftLeg.visible = false;
        switch (slot(original)) {
            case 0 -> {
                model.head.visible = true;
                model.hat.visible = true;
            }
            case 1 -> {
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
            }
            case 2 -> {
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            default -> {
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
        }
    }





    private static Identifier equipmentTexture(Identifier textureId, Identifier fallback) {
        if (!Arcaneresearch.MODID.equals(textureId.getNamespace())) {
            return fallback;
        }
        return Identifier.fromNamespaceAndPath(textureId.getNamespace(),
                "textures/entity/armor/" + textureId.getPath() + ".png");
    }

    private static Model baked(ModelLayerLocation layer, int slot) {
        return BAKED.get(layer, slot,
                l -> FACTORIES.get(l).apply(Minecraft.getInstance().getEntityModels().bakeLayer(l)));
    }

    static final class SlotModels<T> {
        private final Map<ModelLayerLocation, Map<Integer, T>> models = new HashMap<>();

        T get(ModelLayerLocation layer, int slot, Function<ModelLayerLocation, T> factory) {
            return this.models.computeIfAbsent(layer, ignored -> new HashMap<>())
                    .computeIfAbsent(slot, ignored -> factory.apply(layer));
        }
    }
}
