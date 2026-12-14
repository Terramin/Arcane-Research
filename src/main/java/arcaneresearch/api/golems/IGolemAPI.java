package arcaneresearch.api.golems;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IGolemAPI {
    LivingEntity getGolemEntity();

    IGolemProperties getProperties();

    void setProperties(IGolemProperties prop);

    Level getGolemWorld();

    /**
     * Stores as much of the stack as the golem can carry.
     *
     * @param stack items to store; may be shrunk by the golem while merging
     * @return the remainder that did not fit, empty when everything was stored
     */
    ItemStack holdItem(ItemStack stack);

    /**
     * Removes items from the golem's storage.
     *
     * @param stack the items to remove; null or empty drops the first stored stack entirely
     * @return the removed part, empty when nothing matched
     */
    ItemStack dropItem(ItemStack stack);

    boolean canCarry(ItemStack stack, boolean partial);

    int canCarryAmount(ItemStack stack);

    boolean isCarrying(ItemStack stack);

    NonNullList<ItemStack> getCarrying();

    void addRankXp(int xp);

    byte getGolemColor();

    void swingArm();

    boolean isInCombat();
}
