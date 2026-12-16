package arcaneresearch.common.golems.seals;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.api.golems.ISealDisplayer;
import arcaneresearch.api.golems.seals.ISeal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItemSealPlacer extends Item implements ISealDisplayer {

    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.ENTITIES);
    private static final String SEAL_KEY_BLANK = "blank";

    private final String sealKey;
    private final boolean isBlank;

    public ItemSealPlacer(String sealKey) {
        super(RegistrationId.item(new Item.Properties()).stacksTo(64));
        this.sealKey = sealKey;
        this.isBlank = SEAL_KEY_BLANK.equals(sealKey);
    }

    public static ItemSealPlacer createBlank() {
        return new ItemSealPlacer(SEAL_KEY_BLANK);
    }

    public static ItemSealPlacer create(String sealKey) {
        return new ItemSealPlacer(sealKey);
    }

    private static String stripNamespace(String sealKey) {
        int colon = sealKey.indexOf(':');
        return colon >= 0 ? sealKey.substring(colon + 1) : sealKey;
    }

    private static Map<String, Item> sealItems;





    private static Map<String, Item> sealItems() {
        if (sealItems == null) {
            Map<String, Item> items = new HashMap<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item instanceof ItemSealPlacer placer && !placer.isBlank) {
                    items.putIfAbsent(placer.sealKey, item);
                }
            }
            sealItems = items;
        }
        return sealItems;
    }

    public static ItemStack getSealStack(String sealKey) {
        Item item = sealItems().get(sealKey);
        if (item == null) {
            String bare = stripNamespace(sealKey);
            for (Map.Entry<String, Item> entry : sealItems().entrySet()) {
                if (stripNamespace(entry.getKey()).equals(bare)) {
                    item = entry.getValue();
                    break;
                }
            }
        }
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public String getSealKey() {
        return sealKey;
    }

    private InteractionResult tryPlaceSeal(Level level, BlockPos pos, Direction side, Player player, ItemStack stack) {
        if (!player.mayUseItemAt(pos, side, stack)) {
            return InteractionResult.FAIL;
        }
        ISeal sealTemplate = SealHandler.getSeal(sealKey);
        if (sealTemplate == null) {
            return InteractionResult.FAIL;
        }
        if (!sealTemplate.canPlaceAt(level, pos, side)) {
            return InteractionResult.FAIL;
        }
        ISeal seal;
        try {
            seal = sealTemplate.getClass().getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Failed to instantiate seal '{}'", sealKey, e);
            return InteractionResult.FAIL;
        }
        if (!SealHandler.addSealEntity(level, pos, side, seal, player)) {
            return InteractionResult.FAIL;
        }
        CreativeHelper.consumeOne(player, stack);
        return InteractionResult.SUCCESS;
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        if (isBlank) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.FAIL;
        }
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }
        return tryPlaceSeal(level, context.getClickedPos(), context.getClickedFace(),
                player, context.getItemInHand());
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (isBlank || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }
        return tryPlaceSeal(level, context.getClickedPos(), context.getClickedFace(), player, stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        if (isBlank) {
            return Component.translatable("item.arcaneresearch.seal.blank");
        }
        return Component.translatable("item.arcaneresearch.seal." + stripNamespace(sealKey));
    }
}