package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.parts.GolemAddon;
import arcaneresearch.api.golems.parts.GolemArm;
import arcaneresearch.api.golems.parts.GolemHead;
import arcaneresearch.api.golems.parts.GolemLeg;
import arcaneresearch.api.golems.parts.GolemMaterial;
import arcaneresearch.api.golems.parts.PartModel;
import arcaneresearch.proxies.Proxies;
import arcaneresearch.common.golems.parts.GolemArmDart;
import arcaneresearch.common.golems.parts.GolemLegLevitator;
import arcaneresearch.common.golems.parts.GolemLegWheels;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Registers the built-in golem materials, heads, arms, legs and addons.
 */
public final class GolemDefaults {

    private static boolean registered;

    private GolemDefaults() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }

        GolemMaterial.register(new GolemMaterial("WOOD",
                new String[]{"MATSTUDWOOD"},
                location("textures/entity/golems/mat_wood.png"),
                5059370, 6, 2, 1,
                new ItemStack(ModBlocks.GREATWOOD_PLANKS.get()),
                new ItemStack(ModItems.MECHANISM_SIMPLE.get()),
                new EnumGolemTrait[]{EnumGolemTrait.LIGHT}));
        GolemMaterial.register(new GolemMaterial("IRON",
                new String[]{"MATSTUDIRON"},
                location("textures/entity/golems/mat_iron.png"),
                0xFFFFFF, 20, 8, 3,
                new ItemStack(ModItems.PLATE_IRON.get()),
                new ItemStack(ModItems.MECHANISM_SIMPLE.get()),
                new EnumGolemTrait[]{EnumGolemTrait.HEAVY, EnumGolemTrait.FIREPROOF, EnumGolemTrait.BLASTPROOF}));
        GolemMaterial.register(new GolemMaterial("CLAY",
                new String[]{"MATSTUDCLAY"},
                location("textures/entity/golems/mat_clay.png"),
                13071447, 10, 4, 2,
                new ItemStack(Blocks.TERRACOTTA),
                new ItemStack(ModItems.MECHANISM_SIMPLE.get()),
                new EnumGolemTrait[]{EnumGolemTrait.FIREPROOF}));
        GolemMaterial.register(new GolemMaterial("BRASS",
                new String[]{"MATSTUDBRASS"},
                location("textures/entity/golems/mat_brass.png"),
                15638812, 16, 6, 3,
                new ItemStack(ModItems.PLATE_BRASS.get()),
                new ItemStack(ModItems.MECHANISM_SIMPLE.get()),
                new EnumGolemTrait[]{EnumGolemTrait.LIGHT}));
        GolemMaterial.register(new GolemMaterial("THAUMIUM",
                new String[]{"MATSTUDTHAUMIUM"},
                location("textures/entity/golems/mat_thaumium.png"),
                5257074, 24, 10, 4,
                new ItemStack(ModItems.PLATE_THAUMIUM.get()),
                new ItemStack(ModItems.MECHANISM_SIMPLE.get()),
                new EnumGolemTrait[]{EnumGolemTrait.HEAVY, EnumGolemTrait.FIREPROOF, EnumGolemTrait.BLASTPROOF}));
        GolemMaterial.register(new GolemMaterial("VOID",
                new String[]{"MATSTUDVOID"},
                location("textures/entity/golems/mat_void.png"),
                1445161, 20, 6, 4,
                new ItemStack(ModItems.PLATE_VOID.get()),
                new ItemStack(ModItems.MECHANISM_SIMPLE.get()),
                new EnumGolemTrait[]{EnumGolemTrait.REPAIR}));

        GolemHead.register(new GolemHead("BASIC",
                new String[]{"MINDCLOCKWORK"},
                location("textures/misc/golem/head_basic.png"),
                new PartModel(location("models/obj/golem_head_basic.obj"), null, PartModel.EnumAttachPoint.HEAD),
                new Object[]{new ItemStack(ModItems.BRAIN_CLOCKWORK.get())},
                new EnumGolemTrait[]{}));
        GolemHead.register(new GolemHead("SMART",
                new String[]{"MINDBIOTHAUMIC"},
                location("textures/misc/golem/head_smart.png"),
                new PartModel(location("models/obj/golem_head_smart.obj"),
                        location("textures/entity/golems/golem_head_other.png"), PartModel.EnumAttachPoint.HEAD),
                new Object[]{new ItemStack(ModItems.BRAIN_CURIOUS.get())},
                new EnumGolemTrait[]{EnumGolemTrait.SMART, EnumGolemTrait.FRAGILE}));
        GolemHead.register(new GolemHead("SMART_ARMORED",
                new String[]{"MINDBIOTHAUMIC", "GOLEMCOMBATADV"},
                location("textures/misc/golem/head_smartarmor.png"),
                new PartModel(location("models/obj/golem_head_smart_armor.obj"), null, PartModel.EnumAttachPoint.HEAD),
                new Object[]{new ItemStack(ModItems.BRAIN_CURIOUS.get()),
                        new ItemStack(ModItems.PLATE_BRASS.get()), "base",
                        new ItemStack(Blocks.WHITE_WOOL)},
                new EnumGolemTrait[]{EnumGolemTrait.SMART}));
        GolemHead.register(new GolemHead("SCOUT",
                new String[]{"GOLEMVISION"},
                location("textures/misc/golem/head_scout.png"),
                new PartModel(location("models/obj/golem_head_scout.obj"),
                        location("textures/entity/golems/golem_head_other.png"), PartModel.EnumAttachPoint.HEAD),
                new Object[]{new ItemStack(ModItems.BRAIN_CLOCKWORK.get()),
                        new ItemStack(ModItems.GOLEM_MODULE_VISION.get())},
                new EnumGolemTrait[]{EnumGolemTrait.SCOUT, EnumGolemTrait.FRAGILE}));
        GolemHead.register(new GolemHead("SMART_SCOUT",
                new String[]{"GOLEMVISION", "MINDBIOTHAUMIC"},
                location("textures/misc/golem/head_smartscout.png"),
                new PartModel(location("models/obj/golem_head_scout_smart.obj"),
                        location("textures/entity/golems/golem_head_other.png"), PartModel.EnumAttachPoint.HEAD),
                new Object[]{new ItemStack(ModItems.BRAIN_CURIOUS.get()),
                        new ItemStack(ModItems.GOLEM_MODULE_VISION.get())},
                new EnumGolemTrait[]{EnumGolemTrait.SCOUT, EnumGolemTrait.SMART, EnumGolemTrait.FRAGILE}));

        GolemArm.register(new GolemArm("BASIC",
                new String[]{"MINDCLOCKWORK"},
                location("textures/misc/golem/arms_basic.png"),
                new PartModel(location("models/obj/golem_arms_basic.obj"), null, PartModel.EnumAttachPoint.ARMS),
                new Object[]{},
                new EnumGolemTrait[]{}));
        GolemArm.register(new GolemArm("FINE",
                new String[]{"MATSTUDBRASS"},
                location("textures/misc/golem/arms_fine.png"),
                new PartModel(location("models/obj/golem_arms_fine.obj"), null, PartModel.EnumAttachPoint.ARMS),
                new Object[]{new ItemStack(ModItems.MECHANISM_SIMPLE.get()), "base"},
                new EnumGolemTrait[]{EnumGolemTrait.DEFT, EnumGolemTrait.FRAGILE}));
        GolemArm.register(new GolemArm("CLAWS",
                new String[]{"GOLEMCOMBATADV"},
                location("textures/misc/golem/arms_claws.png"),
                Proxies.get().createGolemPartModel("CLAWS",
                        location("models/obj/golem_arms_claws.obj"),
                        location("textures/entity/golems/golem_arms_claws.png"),
                        PartModel.EnumAttachPoint.ARMS),
                new Object[]{new ItemStack(ModItems.GOLEM_MODULE_AGGRESSION.get()),
                        new ItemStack(Items.SHEARS, 2), "base"},
                new EnumGolemTrait[]{EnumGolemTrait.FIGHTER, EnumGolemTrait.CLUMSY, EnumGolemTrait.BRUTAL}));
        GolemArm.register(new GolemArm("BREAKERS",
                new String[]{"GOLEMBREAKER"},
                location("textures/misc/golem/arms_breakers.png"),
                Proxies.get().createGolemPartModel("BREAKERS",
                        location("models/obj/golem_arms_breakers.obj"),
                        location("textures/entity/golems/golem_arms_breakers.png"),
                        PartModel.EnumAttachPoint.ARMS),
                new Object[]{new ItemStack(Items.DIAMOND, 2), "base", new ItemStack(Blocks.PISTON, 2)},
                new EnumGolemTrait[]{EnumGolemTrait.BREAKER, EnumGolemTrait.CLUMSY, EnumGolemTrait.BRUTAL}));
        GolemArm.register(new GolemArm("DARTS",
                new String[]{"GOLEMCOMBATADV"},
                location("textures/misc/golem/arms_darts.png"),
                Proxies.get().createGolemPartModel("DARTS",
                        location("models/obj/golem_arms_darter.obj"),
                        location("textures/entity/golems/golem_arms_darter.png"),
                        PartModel.EnumAttachPoint.ARMS),
                new Object[]{new ItemStack(ModItems.GOLEM_MODULE_AGGRESSION.get()),
                        new ItemStack(Blocks.DISPENSER, 2), new ItemStack(Items.ARROW, 32), "mech"},
                new GolemArmDart(),
                new EnumGolemTrait[]{EnumGolemTrait.FIGHTER, EnumGolemTrait.CLUMSY,
                        EnumGolemTrait.RANGED, EnumGolemTrait.FRAGILE}));

        GolemLeg.register(new GolemLeg("WALKER",
                new String[]{"MINDCLOCKWORK"},
                location("textures/misc/golem/legs_walker.png"),
                new PartModel(location("models/obj/golem_legs_walker.obj"), null, PartModel.EnumAttachPoint.LEGS),
                new Object[]{"base", "mech"},
                new EnumGolemTrait[]{}));
        GolemLeg.register(new GolemLeg("ROLLER",
                new String[]{"MINDCLOCKWORK"},
                location("textures/misc/golem/legs_roller.png"),
                Proxies.get().createGolemPartModel("WHEEL",
                        location("models/obj/golem_legs_wheel.obj"),
                        location("textures/entity/golems/golem_legs_wheel.png"),
                        PartModel.EnumAttachPoint.BODY),
                new Object[]{new ItemStack(Items.BOWL, 2), new ItemStack(Items.LEATHER), "mech"},
                new GolemLegWheels(),
                new EnumGolemTrait[]{EnumGolemTrait.WHEELED}));
        GolemLeg.register(new GolemLeg("CLIMBER",
                new String[]{"GOLEMCLIMBER"},
                location("textures/misc/golem/legs_climber.png"),
                new PartModel(location("models/obj/golem_legs_climber.obj"),
                        location("textures/block/base_metal.png"), PartModel.EnumAttachPoint.LEGS),
                new Object[]{new ItemStack(Items.FLINT, 4), "base", "mech", "mech"},
                new EnumGolemTrait[]{EnumGolemTrait.CLIMBER}));
        GolemLeg.register(new GolemLeg("FLYER",
                new String[]{"GOLEMFLYER"},
                location("textures/misc/golem/legs_flyer.png"),
                new PartModel(location("models/obj/golem_legs_floater.obj"),
                        location("textures/entity/golems/golem_legs_floater.png"), PartModel.EnumAttachPoint.BODY),
                new Object[]{new ItemStack(ModBlocks.LEVITATOR.get()),
                        new ItemStack(ModItems.PLATE_BRASS.get(), 4),
                        new ItemStack(Items.SLIME_BALL), "mech"},
                new GolemLegLevitator(),
                new EnumGolemTrait[]{EnumGolemTrait.FLYER, EnumGolemTrait.FRAGILE}));

        GolemAddon.register(new GolemAddon("NONE",
                new String[]{"MINDCLOCKWORK"},
                location("textures/block/empty.png"),
                null,
                new Object[]{},
                new EnumGolemTrait[]{}));
        GolemAddon.register(new GolemAddon("ARMORED",
                new String[]{"GOLEMCOMBATADV"},
                location("textures/misc/golem/addon_armored.png"),
                new PartModel(location("models/obj/golem_armor.obj"), null, PartModel.EnumAttachPoint.BODY),
                new Object[]{"base", "base", "base", "base"},
                new EnumGolemTrait[]{EnumGolemTrait.ARMORED, EnumGolemTrait.HEAVY}));
        GolemAddon.register(new GolemAddon("FIGHTER",
                new String[]{"SEALGUARD"},
                location("textures/misc/golem/addon_fighter.png"),
                null,
                new Object[]{new ItemStack(ModItems.GOLEM_MODULE_AGGRESSION.get()), "mech"},
                new EnumGolemTrait[]{EnumGolemTrait.FIGHTER}));
        GolemAddon.register(new GolemAddon("HAULER",
                new String[]{"MINDCLOCKWORK"},
                location("textures/misc/golem/addon_hauler.png"),
                Proxies.get().createGolemPartModel("HAULER",
                        location("models/obj/golem_hauler.obj"),
                        location("textures/entity/golems/golem_hauler.png"),
                        PartModel.EnumAttachPoint.BODY),
                new Object[]{new ItemStack(Items.LEATHER), new ItemStack(Blocks.CHEST)},
                new EnumGolemTrait[]{EnumGolemTrait.HAULER}));
        registered = true;
    }

    private static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath("arcaneresearch", path);
    }
}
