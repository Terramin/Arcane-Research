package arcaneresearch.api.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.client.gui.BlueprintBlockAccess;
import arcaneresearch.common.lib.aura.NodeModifier;
import arcaneresearch.common.lib.aura.NodeStackData;
import arcaneresearch.common.lib.aura.NodeType;
import arcaneresearch.testutil.TestGame;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Чертёж: данные aura-узла в Part и NBT предмета")
class PartNodeStackTest {

    private static final Path CONFIG_MULTIBLOCKS = javaSource(
            "arcaneresearch/common/config/ConfigMultiblocks.java");

    private static Path javaSource(String relativePath) {
        Path resources = Path.of(System.getProperty("arcaneresearch.resources.dir",
                Path.of("src", "main", "resources").toString()));
        return resources.getParent().resolve("java").resolve(relativePath);
    }

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
        // Item components are normally bound while a server datapack loads; bind
        // an empty map for the plain item used to hold node NBT.
        Items.STONE.builtInRegistryHolder().bindComponents(
                net.minecraft.core.component.DataComponentMap.EMPTY);
    }

    private static ItemStack nodeStack(NodeType type, NodeModifier modifier, AspectList aspects) {
        return NodeStackData.create(Items.STONE, type, modifier, aspects);
    }

    private static CompoundTag customTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static NodeType blueprintNodeType(Part part) throws ReflectiveOperationException {
        Method method = BlueprintBlockAccess.class.getDeclaredMethod("nodeTypeStatic", Part.class);
        method.setAccessible(true);
        return (NodeType) method.invoke(null, part);
    }

    @Test
    @DisplayName("у нового Part нет стека узла")
    void newPartHasNoNodeStack() {
        Part part = new Part("source", "target").setNodeType(NodeType.DARK);

        assertTrue(part.getNodeStack().isEmpty());
        assertEquals(NodeType.DARK, part.getNodeType());
    }

    @Test
    @DisplayName("setNodeStack(null) нормализуется в пустой стек")
    void nullNodeStackBecomesEmpty() {
        Part part = new Part("source", "target");

        assertSame(part, part.setNodeStack(null));
        assertTrue(part.getNodeStack().isEmpty());
    }

    @Test
    @DisplayName("Part хранит переданный стек узла")
    void partKeepsTheNodeStack() {
        Part part = new Part("source", "target");
        ItemStack stack = nodeStack(NodeType.HUNGRY, NodeModifier.BRIGHT,
                new AspectList().add(Aspect.FIRE, 9));

        assertSame(part, part.setNodeStack(stack));
        assertSame(stack, part.getNodeStack());
    }

    @Test
    @DisplayName("без стека тип узла берётся из enum Part")
    void nodeTypeFallsBackToEnum() throws ReflectiveOperationException {
        Part part = new Part("source", "target").setNodeType(NodeType.TAINTED);

        assertEquals(NodeType.TAINTED, blueprintNodeType(part));
    }

    @Test
    @DisplayName("стек узла важнее enum Part")
    void nodeTypePrefersStack() throws ReflectiveOperationException {
        Part part = new Part("source", "target")
                .setNodeType(NodeType.DARK)
                .setNodeStack(nodeStack(NodeType.PURE, null, new AspectList().add(Aspect.AIR, 4)));

        assertEquals(NodeType.PURE, blueprintNodeType(part));
    }

    @Test
    @DisplayName("NBT узла переживает запись и чтение: тип, модификатор, аспекты")
    void nodeStackDataRoundTrips() {
        AspectList aspects = new AspectList().add(Aspect.FIRE, 10).add(Aspect.WATER, 3);
        ItemStack stack = nodeStack(NodeType.UNSTABLE, NodeModifier.FADING, aspects);

        assertFalse(stack.isEmpty());
        assertEquals(NodeType.UNSTABLE, NodeStackData.readType(stack));
        assertEquals(NodeModifier.FADING, NodeStackData.readModifier(customTag(stack)));

        AspectList read = NodeStackData.readAspects(stack);
        assertEquals(10, read.getAmount(Aspect.FIRE));
        assertEquals(3, read.getAmount(Aspect.WATER));
        assertEquals(aspects.size(), read.size());
    }

    @Test
    @DisplayName("неизвестные значения NBT откатываются к NORMAL/null")
    void unknownTagValuesFallBack() {
        CompoundTag tag = new CompoundTag();
        tag.putByte("nodetype", (byte) 99);
        tag.putByte("nodemod", (byte) 99);

        assertEquals(NodeType.NORMAL, NodeStackData.readType(tag));
        assertNull(NodeStackData.readModifier(tag));
        assertEquals(NodeType.NORMAL, NodeStackData.readType(new CompoundTag()));
        assertNull(NodeStackData.readModifier(new CompoundTag()));
    }

    @Test
    @DisplayName("NORMAL и DARK узлы мультиблоков несут стек, совпадающий с их типом")
    void configMultiblocksAttachMatchingNodeStacks() throws IOException {
        String source = Files.readString(CONFIG_MULTIBLOCKS, StandardCharsets.UTF_8)
                .replaceAll("\\s+", "");

        assertTrue(source.contains("PartNODE=newPart(AuraBlocks.AURA_NODE.get(),ItemStack.EMPTY)"
                        + ".setNodeType(NodeType.NORMAL)"
                        + ".setNodeStack(ItemAuraNode.createStack(NodeType.NORMAL,null,primalDisplayAspects()));"),
                "the node jar blueprint must expose a NORMAL node stack");
        assertTrue(source.contains("PartNODE=newPart(AuraBlocks.AURA_NODE.get(),ItemStack.EMPTY)"
                        + ".setNodeType(NodeType.DARK)"
                        + ".setNodeStack(ItemAuraNode.createStack(NodeType.DARK,null,primalDisplayAspects()));"),
                "the eldritch portal blueprint must expose a DARK node stack");
    }
}
