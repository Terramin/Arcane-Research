package arcaneresearch.init;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.fluids.FluxGooFluid;
import arcaneresearch.common.fluids.LiquidAspectFluid;
import arcaneresearch.common.items.ItemFluxGooBucket;
import arcaneresearch.common.items.ItemLiquidAspectBucket;
import arcaneresearch.common.lib.liquid.LiquidAspectState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector3f;
import java.util.function.Consumer;
public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Arcaneresearch.MODID);
    public static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, Arcaneresearch.MODID);
    public static final RegistryObject<FluidType> LIQUID_DEATH_TYPE = FLUID_TYPES.register("liquid_death",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1000)
                    .viscosity(1500)
                    .temperature(295)
                    .rarity(Rarity.RARE)
                    .canSwim(false)
                    .canDrown(false)
                    .fallDistanceModifier(1.0F)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                    .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)) {
                private static final ResourceLocation STILL =
                        ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "block/animatedglow");
                @Override
                @OnlyIn(Dist.CLIENT)
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }
                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return STILL;
                        }
                        @Override
                        public int getTintColor() {
                            return -263978855;
                        }
                        @Override
                        public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                      int renderDistance, float darkenWorldAmount,
                                                      Vector3f fluidFogColor) {
                            return fluidColor(-263978855);
                        }
                    });
                }
            });
    public static final RegistryObject<FlowingFluid> LIQUID_DEATH = FLUIDS.register("liquid_death",
            () -> new ForgeFlowingFluid.Source(ModFluids.LIQUID_DEATH_PROPERTIES));
    public static final RegistryObject<FlowingFluid> LIQUID_DEATH_FLOWING = FLUIDS.register("liquid_death_flowing",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.LIQUID_DEATH_PROPERTIES));
    public static final RegistryObject<Item> LIQUID_DEATH_BUCKET = ModItems.ITEMS.register("bucket_death",
            () -> new BucketItem(ModFluids.LIQUID_DEATH,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final ForgeFlowingFluid.Properties LIQUID_DEATH_PROPERTIES =
            new ForgeFlowingFluid.Properties(ModFluids.LIQUID_DEATH_TYPE,
                    ModFluids.LIQUID_DEATH, ModFluids.LIQUID_DEATH_FLOWING)
                    .block(() -> (LiquidBlock) ModBlocks.LIQUID_DEATH.get())
                    .bucket(() -> (BucketItem) ModFluids.LIQUID_DEATH_BUCKET.get())
                    .slopeFindDistance(2)
                    .levelDecreasePerBlock(2)
                    .tickRate(7);
    public static final RegistryObject<FluidType> PURIFYING_FLUID_TYPE = FLUID_TYPES.register("purifying_fluid",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1000)
                    .viscosity(1000)
                    .temperature(295)
                    .rarity(Rarity.RARE)
                    .lightLevel(5)
                    .canSwim(false)
                    .canDrown(false)
                    .fallDistanceModifier(1.0F)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                    .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)) {
                private static final ResourceLocation STILL =
                        ResourceLocation.fromNamespaceAndPath("minecraft", "block/water_still");
                private static final ResourceLocation FLOWING =
                        ResourceLocation.fromNamespaceAndPath("minecraft", "block/water_flow");
                @Override
                @OnlyIn(Dist.CLIENT)
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }
                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return FLOWING;
                        }
                        @Override
                        public int getTintColor() {
                            return 2013252778;
                        }
                        @Override
                        public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                      int renderDistance, float darkenWorldAmount,
                                                      Vector3f fluidFogColor) {
                            return fluidColor(2013252778);
                        }
                    });
                }
            });
    public static final RegistryObject<FlowingFluid> PURIFYING_FLUID = FLUIDS.register("purifying_fluid",
            () -> new ForgeFlowingFluid.Source(ModFluids.PURIFYING_FLUID_PROPERTIES));
    public static final RegistryObject<FlowingFluid> PURIFYING_FLUID_FLOWING = FLUIDS.register("purifying_fluid_flowing",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.PURIFYING_FLUID_PROPERTIES));
    public static final RegistryObject<Item> PURIFYING_FLUID_BUCKET = ModItems.ITEMS.register("bucket_pure",
            () -> new BucketItem(ModFluids.PURIFYING_FLUID,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final ForgeFlowingFluid.Properties PURIFYING_FLUID_PROPERTIES =
            new ForgeFlowingFluid.Properties(ModFluids.PURIFYING_FLUID_TYPE,
                    ModFluids.PURIFYING_FLUID, ModFluids.PURIFYING_FLUID_FLOWING)
                    .block(() -> (LiquidBlock) ModBlocks.PURIFYING_FLUID.get())
                    .bucket(() -> (BucketItem) ModFluids.PURIFYING_FLUID_BUCKET.get())
                    .slopeFindDistance(4)
                    .levelDecreasePerBlock(1)
                    .tickRate(5);
    public static final RegistryObject<FluidType> FLUX_GOO_TYPE = FLUID_TYPES.register("flux_goo",
            () -> new FluidType(FluidType.Properties.create()
                    .density(8)
                    .viscosity(6000)
                    .temperature(295)
                    .canSwim(false)
                    .canDrown(false)
                    .canPushEntity(false)
                    .fallDistanceModifier(1.0F)) {
                private static final ResourceLocation STILL =
                        ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "block/flux_goo");
                @Override
                @OnlyIn(Dist.CLIENT)
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }
                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return STILL;
                        }
                    });
                }
            });
    public static final RegistryObject<FlowingFluid> FLUX_GOO = FLUIDS.register("flux_goo",
            FluxGooFluid.Source::new);
    public static final RegistryObject<FlowingFluid> FLUX_GOO_FLOWING = FLUIDS.register("flux_goo_flowing",
            FluxGooFluid.Flowing::new);
    public static final RegistryObject<Item> FLUX_GOO_BUCKET = ModItems.ITEMS.register("bucket_flux_goo",
            ItemFluxGooBucket::new);
    public static final RegistryObject<FluidType> LIQUID_ASPECT_TYPE = FLUID_TYPES.register("liquid_aspect",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1000)
                    .viscosity(1000)
                    .temperature(295)
                    .rarity(Rarity.RARE)
                    // Water-like physical properties: swimming, drowning,
                    // extinguishing fire, boats, farmland hydration and no
                    // fall damage.
                    .canSwim(true)
                    .canDrown(true)
                    .canExtinguish(true)
                    .supportsBoating(true)
                    .canHydrate(true)
                    .fallDistanceModifier(0.0F)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                    .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)) {
                private static final ResourceLocation STILL =
                        ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "block/liquid_aspect_still");
                private static final ResourceLocation FLOWING =
                        ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "block/liquid_aspect_flow");
                @Override
                @OnlyIn(Dist.CLIENT)
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }
                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return FLOWING;
                        }
                        @Override
                        public int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
                            // 0xCC alpha: translucent, but less transparent
                            // than water (whose texture alpha is 180/255).
                            Aspect aspect = LiquidAspectState.getAspect(getter.getBlockState(pos));
                            return aspect == null ? 0xCCFFFFFF : 0xCC000000 | aspect.getColor();
                        }
                        @Override
                        public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                      int renderDistance, float darkenWorldAmount,
                                                      Vector3f fluidFogColor) {
                            return fluidColor(0x3F76E4);
                        }
                    });
                }
            });
    public static final RegistryObject<FlowingFluid> LIQUID_ASPECT = FLUIDS.register("liquid_aspect",
            LiquidAspectFluid.Source::new);
    public static final RegistryObject<FlowingFluid> LIQUID_ASPECT_FLOWING = FLUIDS.register("liquid_aspect_flowing",
            LiquidAspectFluid.Flowing::new);
    public static final RegistryObject<Item> LIQUID_ASPECT_BUCKET = ModItems.ITEMS.register("bucket_liquid_aspect",
            ItemLiquidAspectBucket::new);
    @OnlyIn(Dist.CLIENT)
    private static Vector3f fluidColor(int tint) {
        return new Vector3f(
                (tint >> 16 & 0xFF) / 255.0f,
                (tint >> 8 & 0xFF) / 255.0f,
                (tint & 0xFF) / 255.0f);
    }
}
