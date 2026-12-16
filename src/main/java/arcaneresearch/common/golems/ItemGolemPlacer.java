package arcaneresearch.common.golems;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.ISealDisplayer;
import arcaneresearch.init.ModEntities;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class ItemGolemPlacer extends Item implements ISealDisplayer {

    public ItemGolemPlacer() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(16).rarity(Rarity.UNCOMMON));
    }

    public static ItemStack createGolemStack(Item item, IGolemProperties props, int xp) {
        Objects.requireNonNull(props, "props");
        ItemStack stack = new ItemStack(item);
        net.minecraft.world.item.component.CustomData.update(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.putLong("props", props.toLong());
                    if (xp > 0) {
                        tag.putInt("xp", xp);
                    }
                });
        return stack;
    }

    public static ItemStack createDefaultStack(Item item) {
        return createGolemStack(item, new GolemProperties(), 0);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = level.getBlockState(pos);
        if (!blockState.isSolid()) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }

        BlockPos spawnPos = pos.relative(side);
        if (!player.mayUseItemAt(spawnPos, side, stack)) {
            return InteractionResult.FAIL;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        EntityArcaneresearchGolem golem = ModEntities.ARCANERESEARCH_GOLEM.get().create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);
        if (golem == null) {
            return InteractionResult.FAIL;
        }

        golem.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0.0f, 0.0f);
        golem.setValidSpawn();
        golem.setOwned(true);
        golem.setOwnerUUID(player.getUUID());

        CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (tag != null) {
            if (tag.contains("props")) {
                IGolemProperties props = GolemProperties.fromLong(tag.getLongOr("props", 0L));
                golem.setProperties(props);
            }
            if (tag.contains("xp")) {
                golem.setRankXp(tag.getIntOr("xp", 0));
            }
        }

        golem.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos),
                EntitySpawnReason.SPAWN_ITEM_USE, null);
        golem.setHomeTo(spawnPos, GolemStats.homeRadius(golem.getProperties()));

        if (serverLevel.addFreshEntity(golem)) {
            CreativeHelper.consumeOne(player, stack);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (tag != null && tag.contains("props")) {
            IGolemProperties props = GolemProperties.fromLong(tag.getLongOr("props", 0L));
            if (props.hasTrait(EnumGolemTrait.SMART)) {
                int rank = props.getRank();
                if (rank >= 10) {
                    tooltip.accept(Component.translatable("golem.rank")
                            .append(" " + rank)
                            .withStyle(ChatFormatting.GOLD));
                } else {
                    int xp = tag.contains("xp") ? tag.getIntOr("xp", 0) : 0;
                    long xpNeeded = (long) (rank + 1) * (rank + 1) * EntityArcaneresearchGolem.XP_MULTIPLIER;
                    tooltip.accept(Component.translatable("golem.rank")
                            .append(" " + rank + " ")
                            .withStyle(ChatFormatting.GOLD)
                            .append(Component.literal("(" + xp + "/" + xpNeeded + ")")
                                    .withStyle(ChatFormatting.DARK_GREEN)));
                }
            }
            if (props.getMaterial() != null && props.getMaterial().getLocalizedName() != null) {
                tooltip.accept(props.getMaterial().getLocalizedName().copy()
                        .withStyle(ChatFormatting.GREEN));
            }
            for (EnumGolemTrait trait : props.getTraits()) {
                if (trait != null) {
                    tooltip.accept(Component.literal("-").append(trait.getLocalizedName())
                            .withStyle(ChatFormatting.BLUE));
                }
            }
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}