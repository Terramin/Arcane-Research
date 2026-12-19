package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.items.armor.ArcaneArmorMaterials;
import java.util.Optional;
public class InhabitedZombieRenderer extends ZombieRenderer {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/czombie.png");
    // 1.20.1 ItemCultistPlateArmor#getArmorTexture swapped the texture for
    // inhabited zombies. 26.4 picks the equipment asset from the item, so the
    // render state's equipment stacks are remapped to a zombie-specific asset.
    private static final ResourceKey<EquipmentAsset> ZOMBIE_PLATE_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID,
                    Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "cultist_plate_zombie"));
    public InhabitedZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return TEXTURE;
    }
    @Override
    public void extractRenderState(Zombie entity, ZombieRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.headEquipment = zombieAsset(state.headEquipment);
        state.chestEquipment = zombieAsset(state.chestEquipment);
        state.legsEquipment = zombieAsset(state.legsEquipment);
        state.feetEquipment = zombieAsset(state.feetEquipment);
    }
    private static ItemStack zombieAsset(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()
                || !equippable.assetId().get().equals(ArcaneArmorMaterials.CULTIST_PLATE_ASSET)) {
            return stack;
        }
        ItemStack copy = stack.copy();
        copy.set(DataComponents.EQUIPPABLE, new Equippable(
                equippable.slot(),
                equippable.equipSound(),
                Optional.of(ZOMBIE_PLATE_ASSET),
                equippable.cameraOverlay(),
                equippable.allowedEntities(),
                equippable.dispensable(),
                equippable.swappable(),
                equippable.damageOnHurt(),
                equippable.equipOnInteract(),
                equippable.canBeSheared(),
                equippable.shearingSound()));
        return copy;
    }
}
