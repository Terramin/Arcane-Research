package arcaneresearch.common.items.casters;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.common.lib.wands.StackSerialization;
import arcaneresearch.common.menu.FocusPouchMenu;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class ItemFocusPouch extends Item implements ICurioItem {

    public static final int INVENTORY_SIZE = 18;
    private static final String BELT_SLOT = "belt";

    public ItemFocusPouch() {
        super(RegistrationId.item(new Item.Properties())
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON));
    }

    @Override
    public @NotNull InteractionResult use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean clientSide = level.isClientSide();

        if (!clientSide && player instanceof ServerPlayer serverPlayer) {
            final InteractionHand usedHand = hand;
            serverPlayer.openMenu(new MenuProvider() {
                @Override
                public @NotNull Component getDisplayName() {
                    return Component.translatable("container.arcaneresearch.focus_pouch");
                }

                @Override
                public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player menuPlayer) {
                    return new FocusPouchMenu(containerId, playerInventory, usedHand);
                }

                @Override
                public void writeClientSideData(@NotNull AbstractContainerMenu menu, @NotNull RegistryFriendlyByteBuf buffer) {
                    // The client-side menu is built from this data, so it must carry the hand
                    // that was actually used (main or off hand).
                    buffer.writeEnum(usedHand);
                }
            });
        }

        return InteractionResult.SUCCESS;
    }

    public NonNullList<ItemStack> getInventory(ItemStack item) {
        return getInventory(item, StackSerialization.registryAccess());
    }

    public NonNullList<ItemStack> getInventory(ItemStack item, HolderLookup.Provider registries) {
        NonNullList<ItemStack> stackList = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        if (item == null || !item.has(DataComponents.CUSTOM_DATA)) {
            return stackList;
        }
        CompoundTag tag = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ContainerHelper.loadAllItems(
                TagValueInput.create(ProblemReporter.DISCARDING, registries, tag), stackList);
        return stackList;
    }

    public void setInventory(ItemStack item, NonNullList<ItemStack> stackList) {
        setInventory(item, stackList, StackSerialization.registryAccess());
    }

    public void setInventory(ItemStack item, NonNullList<ItemStack> stackList,
                             HolderLookup.Provider registries) {
        if (item == null || stackList == null) {
            return;
        }
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        // Keep unrelated custom data already present on the pouch and only replace the item list.
        output.store(item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
        ContainerHelper.saveAllItems(output, stackList);
        CustomData.set(DataComponents.CUSTOM_DATA, item, output.buildResult());
    }

    public int getFociCount(ItemStack item) {
        return getFociCount(item, StackSerialization.registryAccess());
    }

    public int getFociCount(ItemStack item, HolderLookup.Provider registries) {
        if (item == null) {
            return 0;
        }

        NonNullList<ItemStack> inv = getInventory(item, registries);
        int count = 0;
        for (ItemStack stack : inv) {
            if (stack != null && !stack.isEmpty() && stack.getItem() instanceof FocusItem) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        HolderLookup.Provider contextRegistries = context.registries();
        HolderLookup.Provider registries = contextRegistries != null
                ? contextRegistries : StackSerialization.registryAccess();
        int count = getFociCount(stack, registries);
        if (count > 0) {
            tooltip.accept(Component.translatable("item.arcaneresearch.focus_pouch.contents", count, INVENTORY_SIZE)
                    .withStyle(style -> style.withColor(0x808080)));
        } else {
            tooltip.accept(Component.translatable("item.arcaneresearch.focus_pouch.empty")
                    .withStyle(style -> style.withColor(0x808080)));
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (slotContext == null) {
            return false;
        }
        return BELT_SLOT.equals(slotContext.identifier());
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }
}