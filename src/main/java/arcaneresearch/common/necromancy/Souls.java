package arcaneresearch.common.necromancy;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.client.ClientFx;
import arcaneresearch.common.tiles.crafting.TilePedestal;
import arcaneresearch.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

 
public final class Souls {
    public static final Identifier TABLET = id("necromancy_tablet");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    public static final List<Aspect> ASPECTS = List.of(
            Aspect.WATER, Aspect.MAN, Aspect.AIR, Aspect.FLIGHT, Aspect.FIRE, Aspect.MAGIC,
            Aspect.UNDEAD, Aspect.LIFE, Aspect.BEAST, Aspect.FLUX, Aspect.EARTH,
            Aspect.ELDRITCH, Aspect.MOTION, Aspect.METAL, Aspect.COLD, Aspect.DARKNESS, Aspect.PLANT);

    private static final String[] BASE_IDS = {
            "aqua_soul_aspect", "humanus_soul_aspect", "aer_soul_aspect",
            "volatus_soul_aspect", "ignis_soul_aspect", "praecantatio_soul_aspect",
            "exanimis_soul_aspect", "victus_soul_aspect", "bestia_soul_aspect",
            "vitium_soul_aspect", "terra_soul_aspect", "alienis_soul_aspect",
            "motus_soul_aspect", "metallum_soul_aspect", "gelum_soul_aspect",
            "tenebrae_soul_aspect", "herba_soul_aspect"
    };
    private static final String[] CONDENSED_IDS = {
            "condensed_aqua_soul_aspect", "condensed_humanus_soul_aspect", "condensed_aer_soul_aspect",
            "condensed_volatus_soul_aspect", "condensed_ignis_soul_aspect", "condensed_praecantatio_soul_aspect",
            "condensed_exanimis_soul_aspect", "condensed_victus_soul_aspect", "condensed_bestia_soul_aspect",
            "condensed_vitium_soul_aspect", "condensed_terra_soul_aspect", "condensed_alienis_soul_aspect",
            "condensed_motus_soul_aspect", "condensed_metallum_soul_aspect", "condensed_gelum_soul_aspect",
            "condensed_tenebrae_soul_aspect", "condensed_herba_soul_aspect"
    };
    private static final String[] INFUSED_IDS = {
            "infused_aqua_soul_aspect", "infused_humanus_soul_aspect", "infused_aer_soul_aspect",
            "infused_volatus_soul_aspect", "infused_ignis_soul_aspect", "infused_praecantatio_soul_aspect",
            "infused_exanimis_soul_aspect", "infused_victus_soul_aspect", "infused_bestia_soul_aspect",
            "infused_vitium_soul_aspect", "infused_terra_soul_aspect", "infused_alienis_soul_aspect",
            "infused_motus_soul_aspect", "infused_metallum_soul_aspect", "infused_gelum_soul_aspect",
            "infused_tenebrae_soul_aspect", "infused_herba_soul_aspect"
    };

    public static final SoulAspectItem[] BASE = new SoulAspectItem[ASPECTS.size()];
    public static final SoulAspectItem[] CONDENSED = new SoulAspectItem[ASPECTS.size()];
    public static final SoulAspectItem[] INFUSED = new SoulAspectItem[ASPECTS.size()];

    private static BlockEntityType<TabletBlockEntity> tabletEntity;
    private static Block tabletBlock;

    private Souls() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void registerItems(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        for (int i = 0; i < ASPECTS.size(); i++) {
            final int index = i;
            RegistrationId.register(items, BASE_IDS[index], () -> {
                BASE[index] = new SoulAspectItem(ASPECTS.get(index), SoulAspectItem.Form.BASE);
                return BASE[index];
            });
            RegistrationId.register(items, CONDENSED_IDS[index], () -> {
                CONDENSED[index] = new SoulAspectItem(ASPECTS.get(index), SoulAspectItem.Form.CONDENSED);
                return CONDENSED[index];
            });
            RegistrationId.register(items, INFUSED_IDS[index], () -> {
                INFUSED[index] = new SoulAspectItem(ASPECTS.get(index), SoulAspectItem.Form.INFUSED);
                return INFUSED[index];
            });
        }
    }

    public static void registerBlock(net.neoforged.neoforge.registries.DeferredRegister<Block> blocks) {
        RegistrationId.register(blocks, TABLET.getPath(), () -> {
            tabletBlock = new TabletBlock(RegistrationId.block(BlockBehaviour.Properties.of())
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 50.0F)
                    .sound(BlockSoundSets.METAL)
                    .noOcclusion());
            return tabletBlock;
        });
    }

    public static void registerBlockItem(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, TABLET.getPath(), () -> new BlockItem(tabletBlock, RegistrationId.item(new Item.Properties())));
    }

    public static void registerBlockEntity(net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> entities) {
        entities.register(TABLET.getPath(), () -> {
            tabletEntity = new BlockEntityType<>(TabletBlockEntity::new, java.util.Set.of(tabletBlock));
            return tabletEntity;
        });
    }

    public static void registerAspects() {
        for (int i = 0; i < ASPECTS.size(); i++) {
            ArcaneresearchApi.registerObjectTag(new ItemStack(BASE[i]),
                    new AspectList().add(ASPECTS.get(i), 8));
        }
    }

    public static ItemStack soulStack(Aspect aspect) {
        int index = ASPECTS.indexOf(aspect);
        return index < 0 ? ItemStack.EMPTY : new ItemStack(BASE[index]);
    }

    public static final class SoulAspectItem extends Item {
        public enum Form {BASE, CONDENSED, INFUSED}

        private static final String TABLET_TAG = "arcaneresearch:tablet";
        private final Aspect aspect;
        private final Form form;

        public SoulAspectItem(Aspect aspect, Form form) {
            super(RegistrationId.item(new Item.Properties()).stacksTo(16));
            this.aspect = aspect;
            this.form = form;
        }

        public Aspect getAspect() {
            return aspect;
        }

        public static boolean isSoul(ItemStack stack) {
            return stack.getItem() instanceof SoulAspectItem;
        }

        public static boolean isInfused(ItemStack stack) {
            return stack.getItem() instanceof SoulAspectItem item && item.form == Form.INFUSED;
        }

        public static Aspect aspectOf(ItemStack stack) {
            return ((SoulAspectItem) stack.getItem()).getAspect();
        }

        @Nullable
        public static BlockPos getLastTablet(ItemStack stack) {
            CompoundTag data = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
            if (!data.contains(TABLET_TAG)) {
                return null;
            }
            CompoundTag tag = data.getCompoundOrEmpty(TABLET_TAG);
            return tag.contains("Y") ? new BlockPos(tag.getIntOr("X", 0), tag.getIntOr("Y", 0), tag.getIntOr("Z", 0)) : null;
        }

        public static void setLastTablet(ItemStack stack, @Nullable BlockPos pos) {
            net.minecraft.world.item.component.CustomData.update(
                    net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack, data -> {
                        data.remove(TABLET_TAG);
                        if (pos != null) {
                            CompoundTag tag = new CompoundTag();
                            tag.putInt("X", pos.getX());
                            tag.putInt("Y", pos.getY());
                            tag.putInt("Z", pos.getZ());
                            data.put(TABLET_TAG, tag);
                        }
                    });
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context,
                                    net.minecraft.world.item.component.TooltipDisplay display,
                                    java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            tooltip.accept(Component.translatable("arcaneresearch.aspect." + aspect.getTag())
                    .withStyle(style -> style.withColor(0xFF000000 | aspect.getColor())));
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return form == Form.INFUSED || super.isFoil(stack);
        }
    }

    public record MobAspect(String name, Class<? extends Entity> type, Supplier<EntityType<?>> entityType,
                            List<Aspect> aspects) {
        public static final List<MobAspect> ALL = List.of(
                entry("SnowMan", SnowGolem.class, () -> EntityTypes.SNOW_GOLEM, Aspect.WATER, Aspect.WATER, Aspect.MAN),
                entry("Bat", Bat.class, () -> EntityTypes.BAT, Aspect.AIR, Aspect.AIR, Aspect.FLIGHT),
                entry("Blaze", Blaze.class, () -> EntityTypes.BLAZE, Aspect.FIRE, Aspect.FIRE, Aspect.FIRE),
                entry("BrainyZombie", arcaneresearch.common.entities.monster.EntityBrainyZombie.class,
                        ModEntities.BRAINY_ZOMBIE::get, Aspect.MAGIC, Aspect.UNDEAD, Aspect.LIFE),
                entry("Firebat", arcaneresearch.common.entities.monster.EntityFireBat.class,
                        ModEntities.FIRE_BAT::get, Aspect.FLIGHT, Aspect.FIRE, Aspect.MAGIC),
                entry("CaveSpider", CaveSpider.class, () -> EntityTypes.CAVE_SPIDER, Aspect.BEAST, Aspect.FLUX, Aspect.FLUX),
                entry("Chicken", Chicken.class, () -> EntityTypes.CHICKEN, Aspect.PLANT, Aspect.FLIGHT, Aspect.BEAST),
                entry("Cow", Cow.class, () -> EntityTypes.COW, Aspect.BEAST, Aspect.EARTH, Aspect.BEAST),
                entry("Creeper", Creeper.class, () -> EntityTypes.CREEPER, Aspect.MAGIC, Aspect.BEAST, Aspect.ELDRITCH),
                entry("Enderman", Enderman.class, () -> EntityTypes.ENDERMAN, Aspect.ELDRITCH, Aspect.ELDRITCH, Aspect.MAN),
                entry("Ghast", Ghast.class, () -> EntityTypes.GHAST, Aspect.FIRE, Aspect.FLIGHT, Aspect.FLIGHT),
                entry("EntityHorse", AbstractHorse.class, () -> EntityTypes.HORSE, Aspect.BEAST, Aspect.BEAST, Aspect.MOTION),
                entry("VillagerGolem", IronGolem.class, () -> EntityTypes.IRON_GOLEM, Aspect.METAL, Aspect.METAL, Aspect.MAN),
                entry("LavaSlime", MagmaCube.class, () -> EntityTypes.MAGMA_CUBE, Aspect.FIRE, Aspect.COLD, Aspect.COLD),
                entry("MushroomCow", MushroomCow.class, () -> EntityTypes.MOOSHROOM, Aspect.BEAST, Aspect.EARTH, Aspect.PLANT),
                entry("Ozelot", Ocelot.class, () -> EntityTypes.OCELOT, Aspect.BEAST, Aspect.EARTH, Aspect.ELDRITCH),
                entry("Pig", Pig.class, () -> EntityTypes.PIG, Aspect.BEAST, Aspect.EARTH, Aspect.MOTION),
                entry("PigZombie", ZombifiedPiglin.class, () -> EntityTypes.ZOMBIFIED_PIGLIN, Aspect.UNDEAD, Aspect.LIFE, Aspect.FIRE),
                entry("Sheep", Sheep.class, () -> EntityTypes.SHEEP, Aspect.EARTH, Aspect.DARKNESS, Aspect.BEAST),
                entry("Silverfish", Silverfish.class, () -> EntityTypes.SILVERFISH, Aspect.METAL, Aspect.METAL, Aspect.EARTH),
                entry("Skeleton", AbstractSkeleton.class, () -> EntityTypes.SKELETON, Aspect.UNDEAD, Aspect.MAN, Aspect.UNDEAD),
                entry("Slime", Slime.class, () -> EntityTypes.SLIME, Aspect.COLD, Aspect.COLD, Aspect.BEAST),
                entry("Spider", Spider.class, () -> EntityTypes.SPIDER, Aspect.BEAST, Aspect.UNDEAD, Aspect.UNDEAD),
                entry("Squid", Squid.class, () -> EntityTypes.SQUID, Aspect.WATER, Aspect.WATER, Aspect.WATER),
                entry("Villager", Villager.class, () -> EntityTypes.VILLAGER, Aspect.MAN, Aspect.MAN, Aspect.MAN),
                entry("Wisp", arcaneresearch.common.entities.monster.EntityWisp.class,
                        ModEntities.WISP::get, Aspect.AIR, Aspect.MAGIC, Aspect.MAGIC),
                entry("Witch", Witch.class, () -> EntityTypes.WITCH, Aspect.MAGIC, Aspect.UNDEAD, Aspect.ELDRITCH),
                entry("Wolf", Wolf.class, () -> EntityTypes.WOLF, Aspect.BEAST, Aspect.BEAST, Aspect.BEAST),
                entry("Zombie", Zombie.class, () -> EntityTypes.ZOMBIE, Aspect.LIFE, Aspect.LIFE, Aspect.UNDEAD)
        );

        private static MobAspect entry(String name, Class<? extends Entity> type,
                                       Supplier<EntityType<?>> entityType, Aspect... aspects) {
            return new MobAspect(name, type, entityType, List.of(aspects));
        }

        public static @Nullable MobAspect forEntity(Entity entity) {
            for (MobAspect mob : ALL) {
                if (mob.type().isInstance(entity)) {
                    return mob;
                }
            }
            return null;
        }

        public static @Nullable MobAspect forAspects(List<Aspect> aspects) {
            for (MobAspect mob : ALL) {
                if (mob.aspects().containsAll(aspects) && aspects.containsAll(mob.aspects())) {
                    return mob;
                }
            }
            return null;
        }
    }

    public static final class TabletBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
        private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);

        public TabletBlock(Properties properties) {
            super(properties);
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new TabletBlockEntity(pos, state);
        }

        @Override
        public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
            BlockEntity entity = level.getBlockEntity(pos);
            return entity != null && entity.triggerEvent(id, param);
        }

        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                     BlockEntityType<T> type) {
            if (level.isClientSide() || type != tabletEntity) {
                return null;
            }
            return (tickLevel, tickPos, tickState, entity) ->
                    TabletBlockEntity.tick(tickLevel, tickPos, tickState, (TabletBlockEntity) entity);
        }

        @Override
        public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                                   BlockPos pos, CollisionContext context) {
            return SHAPE;
        }
    }

    public static final class TabletBlockEntity extends BlockEntity {
        private static final int INTERVAL = 300;
        private static final int INFUSED_INTERVAL = 1200;

        public TabletBlockEntity(BlockPos pos, BlockState state) {
            super(tabletEntity, pos, state);
        }

        public static void tick(Level level, BlockPos pos, BlockState state, TabletBlockEntity tablet) {
            if (level instanceof ServerLevel serverLevel && serverLevel.getGameTime() % INTERVAL == 0) {
                tablet.attempt(serverLevel, serverLevel.getGameTime());
            }
        }

        private boolean attempt(ServerLevel level, long time) {
            if (level.hasNeighborSignal(worldPosition)) {
                return false;
            }
            for (int radius = 1; radius < 6; radius++) {
                List<TilePedestal> pedestals = new ArrayList<>();
                for (int x = worldPosition.getX() - radius; x < worldPosition.getX() + radius; x++) {
                    for (int z = worldPosition.getZ() - radius; z < worldPosition.getZ() + radius; z++) {
                        BlockPos pos = new BlockPos(x, worldPosition.getY(), z);
                        if (level.getBlockEntity(pos) instanceof TilePedestal pedestal
                                && !pedestal.isEmpty() && SoulAspectItem.isSoul(pedestal.getItem(0))) {
                            pedestals.add(pedestal);
                        }
                    }
                }
                for (TilePedestal first : pedestals) {
                    for (TilePedestal second : pedestals) {
                        for (TilePedestal third : pedestals) {
                            if (first == second || second == third || first == third) {
                                continue;
                            }
                            List<Aspect> aspects = List.of(
                                    SoulAspectItem.aspectOf(first.getItem(0)),
                                    SoulAspectItem.aspectOf(second.getItem(0)),
                                    SoulAspectItem.aspectOf(third.getItem(0)));
                            MobAspect recipe = MobAspect.forAspects(aspects);
                            if (recipe == null) {
                                continue;
                            }
                            List<TilePedestal> used = List.of(first, second, third);
                            boolean infused = SoulAspectItem.isInfused(first.getItem(0))
                                    && SoulAspectItem.isInfused(second.getItem(0))
                                    && SoulAspectItem.isInfused(third.getItem(0));
                            if (infused && time % INFUSED_INTERVAL != 0) {
                                return false;
                            }
                            if (!infused) {
                                effects(level, used, aspects);
                                for (TilePedestal pedestal : used) {
                                    pedestal.removeItem(0, 1);
                                }
                                spawn(level, recipe);
                            } else {
                                if (matches(first.getItem(0)) && matches(second.getItem(0))
                                        && matches(third.getItem(0))) {
                                    effects(level, used, aspects);
                                    spawn(level, recipe);
                                }
                                for (TilePedestal pedestal : used) {
                                    ItemStack marked = pedestal.getItem(0).copy();
                                    SoulAspectItem.setLastTablet(marked, worldPosition);
                                    pedestal.setItem(0, marked);
                                }
                            }
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        private boolean matches(ItemStack stack) {
            BlockPos last = SoulAspectItem.getLastTablet(stack);
            return last == null || last.equals(worldPosition);
        }

        private void spawn(ServerLevel level, MobAspect recipe) {
            EntityType<?> type = recipe.entityType().get();
            if (type == EntityTypes.SKELETON && level.dimension() == Level.NETHER) {
                type = EntityTypes.WITHER_SKELETON;
            }
            Entity entity = type.create(level, EntitySpawnReason.MOB_SUMMONED);
            if (entity == null) {
                return;
            }
            entity.snapTo(worldPosition.getX() + 0.5D, worldPosition.getY() + 1.0D,
                    worldPosition.getZ() + 0.5D, 0.0F, 0.0F);
            if (entity instanceof Mob mob) {
                DifficultyInstance difficulty = level.getCurrentDifficultyAt(worldPosition);
                mob.finalizeSpawn(level, difficulty, EntitySpawnReason.MOB_SUMMONED, null);
            }
            level.addFreshEntity(entity);
            if (entity instanceof Mob mob) {
                mob.playAmbientSound();
            }
        }

        private void effects(ServerLevel level, List<TilePedestal> pedestals, List<Aspect> aspectList) {
            for (int index = 0; index < pedestals.size(); index++) {
                BlockPos offset = pedestals.get(index).getBlockPos().subtract(worldPosition);
                int aspectIndex = ASPECTS.indexOf(aspectList.get(index));
                level.blockEvent(worldPosition, getBlockState().getBlock(), aspectIndex,
                        ((offset.getX() + 8) << 4) | (offset.getZ() + 8));
            }
        }

        @Override
        public boolean triggerEvent(int id, int type) {
            if (id >= 0 && id < ASPECTS.size()) {
                if (level != null && level.isClientSide()) {
                    BlockPos from = worldPosition.offset((type >> 4) - 8, 0, (type & 15) - 8);
                    ClientFx.get().essentiaTrail(from, worldPosition, 20,
                            ASPECTS.get(id).getColor(), 1.0F, 0);
                }
                return true;
            }
            return super.triggerEvent(id, type);
        }

        @Override
        public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
            return saveCustomOnly(registries);
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }
}
