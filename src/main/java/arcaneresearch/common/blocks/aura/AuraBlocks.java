package arcaneresearch.common.blocks.aura;
import arcaneresearch.common.lib.utils.RegistrationId;
import arcaneresearch.common.items.aura.EldritchPortalItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.items.aura.ItemAuraNode;
import arcaneresearch.common.items.aura.ItemJarNode;
public class AuraBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(BuiltInRegistries.BLOCK, Arcaneresearch.MODID);
    public static final DeferredRegister<Item> BLOCK_ITEMS =
            DeferredRegister.create(BuiltInRegistries.ITEM, Arcaneresearch.MODID);
    public static final RegistryObject<Block> AURA_NODE = RegistryObject.of(RegistrationId.register(BLOCKS, "aura_node", BlockAuraNode::new));
    public static final RegistryObject<Block> JAR_NODE = RegistryObject.of(RegistrationId.register(BLOCKS, "jar_node", BlockJarNode::new));
    public static final RegistryObject<Block> STABILIZER = RegistryObject.of(RegistrationId.register(BLOCKS, "node_stabilizer",
            () -> new BlockStabilizer(false)));
    public static final RegistryObject<Block> STABILIZER_ADVANCED =
            RegistryObject.of(RegistrationId.register(BLOCKS, "node_stabilizer_advanced", () -> new BlockStabilizer(true)));
    public static final RegistryObject<Block> TRANSDUCER = RegistryObject.of(RegistrationId.register(BLOCKS, "node_transducer",
            BlockTransducer::new));
    public static final RegistryObject<Block> ENERGIZED_NODE = RegistryObject.of(RegistrationId.register(BLOCKS, "energized_node",
            BlockEnergizedNode::new));
    public static final RegistryObject<Block> AURA_TOTEM = RegistryObject.of(RegistrationId.register(BLOCKS, "aura_totem",
            arcaneresearch.common.blocks.aura.AuraTotemBlock::new));
    public static final RegistryObject<Block> OBSIDIAN_TOTEM = RegistryObject.of(RegistrationId.register(BLOCKS, "obsidian_totem",
            BlockObsidianTotem::new));
    public static final RegistryObject<Block> AIRY = RegistryObject.of(RegistrationId.register(BLOCKS, "airy",
            BlockAiry::new));
    public static final RegistryObject<Block> ELDRITCH_ALTAR = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_altar",
            arcaneresearch.common.blocks.aura.EldritchAltarBlock::new));
    public static final RegistryObject<Block> NODE_CONVERTER = RegistryObject.of(RegistrationId.register(BLOCKS, "node_converter",
            arcaneresearch.common.blocks.aura.NodeConverterBlock::new));
    public static final RegistryObject<Block> VIS_RELAY = RegistryObject.of(RegistrationId.register(BLOCKS, "vis_relay",
            BlockVisRelay::new));
    public static final RegistryObject<Block> ELDRITCH_PORTAL = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_portal",
            arcaneresearch.common.blocks.aura.EldritchPortalBlock::new));
    public static final RegistryObject<Block> ELDRITCH_STAIRS = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_stairs",
            () -> new arcaneresearch.common.blocks.aura.EldritchStairsBlock(
                    () -> arcaneresearch.init.ModBlocks.ELDRITCH_STONE_TILE.get().defaultBlockState())));
    public static final RegistryObject<Block> ELDRITCH_TRAP = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_trap",
            arcaneresearch.common.blocks.aura.EldritchTrapBlock::new));
    public static final RegistryObject<Block> ELDRITCH_CRAB = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_crab",
            arcaneresearch.common.blocks.aura.EldritchCrabBlock::new));
    public static final RegistryObject<Block> ELDRITCH_OBELISK = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_obelisk",
            arcaneresearch.common.blocks.aura.EldritchObeliskBlock::new));
    public static final RegistryObject<Block> ELDRITCH_OBELISK_BODY = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_obelisk_body",
            arcaneresearch.common.blocks.aura.EldritchObeliskBodyBlock::new));
    public static final RegistryObject<Block> ELDRITCH_CAP = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_cap",
            arcaneresearch.common.blocks.aura.EldritchCapBlock::new));
    public static final RegistryObject<Block> ELDRITCH_LOCK = RegistryObject.of(RegistrationId.register(BLOCKS, "eldritch_lock",
            arcaneresearch.common.blocks.aura.EldritchLockBlock::new));
    public static final RegistryObject<Item> JAR_NODE_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "jar_node",
            () -> new ItemJarNode(JAR_NODE.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> AURA_NODE_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "aura_node",
            () -> new ItemAuraNode(AURA_NODE.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> STABILIZER_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "node_stabilizer",
            () -> new arcaneresearch.common.items.aura.ItemNodeDevice(STABILIZER.get(), RegistrationId.item(new Item.Properties()),
                    arcaneresearch.common.items.aura.ItemNodeDevice.Kind.STABILIZER)));
    public static final RegistryObject<Item> STABILIZER_ADVANCED_ITEM =
            RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "node_stabilizer_advanced",
                    () -> new arcaneresearch.common.items.aura.ItemNodeDevice(STABILIZER_ADVANCED.get(),
                            RegistrationId.item(new Item.Properties()),
                            arcaneresearch.common.items.aura.ItemNodeDevice.Kind.ADVANCED)));
    public static final RegistryObject<Item> TRANSDUCER_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "node_transducer",
            () -> new arcaneresearch.common.items.aura.ItemNodeDevice(TRANSDUCER.get(), RegistrationId.item(new Item.Properties()),
                    arcaneresearch.common.items.aura.ItemNodeDevice.Kind.TRANSDUCER)));
    public static final RegistryObject<Item> AURA_TOTEM_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "aura_totem",
            () -> new BlockItem(AURA_TOTEM.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> OBSIDIAN_TOTEM_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "obsidian_totem",
            () -> new BlockItem(OBSIDIAN_TOTEM.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> ELDRITCH_ALTAR_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "eldritch_altar",
            () -> new BlockItem(ELDRITCH_ALTAR.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> NODE_CONVERTER_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "node_converter",
            () -> new arcaneresearch.common.items.aura.ItemNodeDevice(NODE_CONVERTER.get(), RegistrationId.item(new Item.Properties()),
                    arcaneresearch.common.items.aura.ItemNodeDevice.Kind.CONVERTER)));
    public static final RegistryObject<Item> VIS_RELAY_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "vis_relay",
            () -> new arcaneresearch.common.items.aura.ItemNodeDevice(VIS_RELAY.get(), RegistrationId.item(new Item.Properties()),
                    arcaneresearch.common.items.aura.ItemNodeDevice.Kind.RELAY)));
    public static final RegistryObject<Item> ELDRITCH_PORTAL_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "eldritch_portal",
            () -> new arcaneresearch.common.items.aura.EldritchPortalItem(ELDRITCH_PORTAL.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> ELDRITCH_STAIRS_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "eldritch_stairs",
            () -> new BlockItem(ELDRITCH_STAIRS.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> ELDRITCH_TRAP_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "eldritch_trap",
            () -> new BlockItem(ELDRITCH_TRAP.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> ELDRITCH_CRAB_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "eldritch_crab",
            () -> new BlockItem(ELDRITCH_CRAB.get(), RegistrationId.item(new Item.Properties()))));
    public static final RegistryObject<Item> ELDRITCH_CAP_ITEM = RegistryObject.of(RegistrationId.register(BLOCK_ITEMS, "eldritch_cap",
            () -> new BlockItem(ELDRITCH_CAP.get(), RegistrationId.item(new Item.Properties()))));
    private AuraBlocks() {
    }
}
