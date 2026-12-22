package arcaneresearch.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Locks the 1.20.1 reference behaviour that the 26.4 port must keep:
 * ghost items use lightning blending, the notification icon keeps its shader
 * alpha, workbench crystals are additive, bore item particles take the item
 * colour and recipe groups come from the recipe source.
 */
@DisplayName("Legacy FX parity: blend and tint wiring")
class LegacyFxParityTest {

    @Test
    @DisplayName("ghost items swap the transparency state for lightning")
    void ghostItemUsesLightningTransparency() {
        String ghost = GuiSources.source("arcaneresearch/client/lib/GhostItem.java");
        assertTrue(ghost.contains("RenderType.lightning()"),
                "the ghost layer must take the lightning transparency shard");
        assertTrue(ghost.contains("TransparencyStateShard"));
    }

    @Test
    @DisplayName("the Thaumonomicon notification icon fades with the shader alpha")
    void notificationIconUsesMainAlpha() {
        String notify = GuiSources.source("arcaneresearch/client/lib/NotifyHandler.java");
        assertTrue(notify.contains("RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, mainAlpha)"));
        assertTrue(notify.contains("NotificationAlpha.at(t)"),
                "the aspect alpha must come from the shared fade curve");
    }

    @Test
    @DisplayName("workbench crystal glow is additive (SRC_ALPHA, ONE)")
    void workbenchCrystalsAreAdditive() {
        String screen = GuiSources.source("arcaneresearch/client/gui/screens/ArcaneWorkbenchScreen.java");
        assertTrue(screen.contains("GlStateManager.DestFactor.ONE)"));
    }

    @Test
    @DisplayName("bore item particles multiply the item colour")
    void boreItemParticlesUseItemColour() {
        String particles = GuiSources.source("arcaneresearch/client/fx/particles/FXBoreParticles.java");
        assertTrue(particles.contains("getItemColors().getColor(this.itemStack, 0)"));
        assertTrue(particles.contains("ParticleTint.red("));
        assertTrue(particles.contains("ParticleTint.green("));
        assertTrue(particles.contains("ParticleTint.blue("));
    }

    @Test
    @DisplayName("recipe groups iterate the recipe source")
    void recipeGroupsIterateRecipes() {
        String groups = GuiSources.source("arcaneresearch/client/gui/RecipeGroups.java");
        assertTrue(groups.contains("manager.getRecipes()"));
        assertTrue(groups.contains("recipe.getGroup()"));
        assertTrue(groups.contains("RecipeGroupRules.add("));
    }
}
