package arcaneresearch.common.items.resources;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Port of Thaumcraft 1.7.10 ItemEldritchObject.
 * Variants: 0=eye,1=crimson rites,2=runed tablet,3=primordial pearl shard placeholder,4=obelisk placer.
 */
public class ItemEldritchObject extends Item {
    public static final String TAG_TYPE = "eldritch_type";

    public ItemEldritchObject() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static ItemStack of(Item item, int type) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(TAG_TYPE, type);
        return stack;
    }

    public static int getType(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0;
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(TAG_TYPE);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "." + getType(stack);
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return switch (getType(stack)) {
            case 2 -> Rarity.RARE;
            case 3 -> Rarity.EPIC;
            default -> Rarity.UNCOMMON;
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int type = getType(stack);
        tooltip.add(Component.translatable("item.arcaneresearch.eldritch_object.text." + type).withStyle(ChatFormatting.DARK_PURPLE));
    }
}
