package arcaneresearch.init;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.fluids.LiquidAspectFluid;
import arcaneresearch.common.items.ItemFluxGooBucket;
import arcaneresearch.common.items.ItemLiquidAspectBucket;
import arcaneresearch.common.lib.liquid.LiquidAspectRules;
public class ModFluids {


    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, Arcaneresearch.MODID);
    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path));
    }
    public static final Fluid.Properties LIQUID_DEATH_PROPERTIES = Fluid.Properties.of()
            .bucketItem(itemKey("bucket_death"))
            .rarity(Rarity.RARE)
            .canDrown(false)
            .fallDistanceMultiplier(1.0F)
            .soundEvent(SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_DEATH = FLUIDS.register("liquid_death",
            () -> new BaseFlowingFluid(LIQUID_DEATH_PROPERTIES,
                    () -> (LiquidBlock) ModBlocks.LIQUID_DEATH.get()) {
                @Override
                protected int getSlopeFindDistance(LevelReader level) {
                    return 2;
                }
                @Override
                protected int getDropOff(LevelReader level) {
                    return 2;
                }
                @Override
                public int getTickDelay(LevelReader level) {
                    return 7;
                }
            });


    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_DEATH_FLOWING = LIQUID_DEATH;
    public static final RegistryObject<Item> LIQUID_DEATH_BUCKET = RegistryObject.of(RegistrationId.register(ModItems.ITEMS, "bucket_death",
            () -> new BucketItem(ModFluids.LIQUID_DEATH.get(),
                    RegistrationId.item(new Item.Properties()).craftRemainder(Items.BUCKET).stacksTo(1))));
    public static final Fluid.Properties PURIFYING_FLUID_PROPERTIES = Fluid.Properties.of()
            .bucketItem(itemKey("bucket_pure"))
            .rarity(Rarity.RARE)
            .lightEmission(5)
            .canDrown(false)
            .fallDistanceMultiplier(1.0F)
            .soundEvent(SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
    public static final DeferredHolder<Fluid, FlowingFluid> PURIFYING_FLUID = FLUIDS.register("purifying_fluid",
            () -> new BaseFlowingFluid(PURIFYING_FLUID_PROPERTIES,
                    () -> (LiquidBlock) ModBlocks.PURIFYING_FLUID.get()));
    public static final DeferredHolder<Fluid, FlowingFluid> PURIFYING_FLUID_FLOWING = PURIFYING_FLUID;
    public static final RegistryObject<Item> PURIFYING_FLUID_BUCKET = RegistryObject.of(RegistrationId.register(ModItems.ITEMS, "bucket_pure",
            () -> new BucketItem(ModFluids.PURIFYING_FLUID.get(),
                    RegistrationId.item(new Item.Properties()).craftRemainder(Items.BUCKET).stacksTo(1))));
    public static final Fluid.Properties FLUX_GOO_PROPERTIES = Fluid.Properties.of()
            .bucketItem(itemKey("bucket_flux_goo"))
            .canPushEntity(false)
            .canDrown(false)
            .fallDistanceMultiplier(1.0F);
    public static final DeferredHolder<Fluid, FlowingFluid> FLUX_GOO = FLUIDS.register("flux_goo",
            () -> new BaseFlowingFluid(FLUX_GOO_PROPERTIES, null) {
                 
                @Override
                protected void spread(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
                }
                @Override
                public void tick(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
                }
                @Override
                protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                                                    FluidState other, Direction direction) {
                    return false;
                }
            });
    public static final DeferredHolder<Fluid, FlowingFluid> FLUX_GOO_FLOWING = FLUX_GOO;
    public static final RegistryObject<Item> FLUX_GOO_BUCKET = RegistryObject.of(RegistrationId.register(ModItems.ITEMS, "bucket_flux_goo",
            ItemFluxGooBucket::new));
    public static final Fluid.Properties LIQUID_ASPECT_PROPERTIES = Fluid.Properties.of()
            .bucketItem(itemKey("bucket_liquid_aspect"))
            .rarity(Rarity.RARE)



            .canDrown(true)
            .canExtinguish(true)
            .supportsBoating(true)
            .canHydrate(true)
            .fallDistanceMultiplier(0.0F)
            .soundEvent(SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_ASPECT = FLUIDS.register("liquid_aspect",
            () -> new BaseFlowingFluid(LIQUID_ASPECT_PROPERTIES, null) {
                @Override
                protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
                    super.createFluidStateDefinition(builder);
                    builder.add(LiquidAspectFluid.AMOUNT);
                }
                @Override
                protected FluidState makeDefaultState(FluidState state) {
                    return super.makeDefaultState(state)
                            .setValue(LiquidAspectFluid.AMOUNT, LiquidAspectRules.BLOCK_CAPACITY);
                }
                @Override
                public int getAmount(FluidState state) {
                    return state.getValue(LiquidAspectFluid.AMOUNT);
                }
                @Override
                public float getOwnHeight(FluidState state) {
                    return getAmount(state) / (float) LiquidAspectRules.BLOCK_CAPACITY;
                }
                 
                @Override
                protected void spread(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
                }
                @Override
                public void tick(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
                }
                @Override
                protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                                                    FluidState other, Direction direction) {
                    return false;
                }
            });
    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_ASPECT_FLOWING = LIQUID_ASPECT;
    public static final RegistryObject<Item> LIQUID_ASPECT_BUCKET = RegistryObject.of(RegistrationId.register(ModItems.ITEMS, "bucket_liquid_aspect",
            ItemLiquidAspectBucket::new));



}
