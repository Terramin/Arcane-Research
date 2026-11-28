package thaumicenergistics.client;

import java.util.List;

import appeng.api.client.AEKeyRenderHandler;
import arcaneresearch.client.lib.AspectRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import thaumicenergistics.integration.appeng.AEEssentiaKey;

/** EN: Draws essentia keys in AE2 GUIs using Arcane Research's aspect renderer. RU: Рисует ключи эссенции в GUI AE2. */
@OnlyIn(Dist.CLIENT)
public final class EssentiaKeyRenderHandler implements AEKeyRenderHandler<AEEssentiaKey> {
    public static final EssentiaKeyRenderHandler INSTANCE = new EssentiaKeyRenderHandler();

    private EssentiaKeyRenderHandler() {
    }

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphics graphics, int x, int y, AEEssentiaKey stack) {
        AspectRenderer.drawAspect(graphics, x, y, stack.getAspect());
    }

    @Override
    public void drawOnBlockFace(PoseStack poseStack, MultiBufferSource buffers, AEEssentiaKey what,
            float scale, int combinedLight, Level level) {
        // EN: Our parts render their own state models; AE2 storage monitors use drawInGui.
        // RU: Наши части рисуют свои модели; мониторы AE2 используют drawInGui.
    }

    @Override
    public Component getDisplayName(AEEssentiaKey stack) {
        return Component.translatable("tc.aspect." + stack.getAspect().getTag());
    }

    @Override
    public List<Component> getTooltip(AEEssentiaKey stack) {
        return AspectRenderer.getAspectTooltip(stack.getAspect(), 0);
    }
}
