package arcaneresearch.common.golems;

import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.parts.GolemAddon;
import arcaneresearch.api.golems.parts.GolemArm;
import arcaneresearch.api.golems.parts.GolemHead;
import arcaneresearch.api.golems.parts.GolemLeg;
import arcaneresearch.api.golems.parts.GolemMaterial;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns golem properties into the item components returned when a golem is dismantled or dies.
 */
public final class GolemPartComponents {

    private GolemPartComponents() {
    }

    public static ItemStack[] generate(IGolemProperties props) {
        GolemMaterial material = props.getMaterial();
        if (material == null) {
            return new ItemStack[0];
        }
        List<ItemStack> components = new ArrayList<>();
        add(components, material.componentBase, 2);
        add(components, material.componentMechanism, 1);

        GolemArm arms = props.getArms();
        if (arms != null) {
            addFromTemplate(components, arms.components, material);
        }
        GolemLeg legs = props.getLegs();
        if (legs != null) {
            addFromTemplate(components, legs.components, material);
        }
        GolemHead head = props.getHead();
        if (head != null) {
            addFromTemplate(components, head.components, material);
        }
        GolemAddon addon = props.getAddon();
        if (addon != null) {
            addFromTemplate(components, addon.components, material);
        }
        return components.toArray(new ItemStack[0]);
    }

    private static void addFromTemplate(List<ItemStack> components, Object[] template, GolemMaterial material) {
        if (template == null) {
            return;
        }
        for (Object entry : template) {
            if (entry instanceof ItemStack stack) {
                add(components, stack, 1);
            } else if (entry instanceof String key) {
                if (key.equalsIgnoreCase("base")) {
                    add(components, material.componentBase, 1);
                } else if (key.equalsIgnoreCase("mech")) {
                    add(components, material.componentMechanism, 1);
                }
            }
        }
    }

    private static void add(List<ItemStack> components, ItemStack newItem, int multiplier) {
        if (newItem == null || newItem.isEmpty()) {
            return;
        }
        for (ItemStack stack : components) {
            if (ItemStack.isSameItemSameTags(stack, newItem)) {
                stack.grow(newItem.getCount() * multiplier);
                return;
            }
        }
        ItemStack copy = newItem.copy();
        copy.setCount(copy.getCount() * multiplier);
        components.add(copy);
    }
}
