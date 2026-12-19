package arcaneresearch.invscan.mixin;

import arcaneresearch.client.lib.events.TooltipText;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorTooltipMixin {

    @Shadow
    private ItemStack tooltipStack;

    @Shadow
    private void setTooltipForNextFrameInternal(Font font, List<ClientTooltipComponent> lines, int xo, int yo,
            ClientTooltipPositioner positioner, Identifier style, boolean replaceExisting, int linesBeforeExtraSpace) {
        throw new AssertionError();
    }

    @Inject(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void ar$gatherTooltipComponents(Font font, List<FormattedCharSequence> tooltip,
            Optional<TooltipComponent> component, ClientTooltipPositioner positioner, int xo, int yo,
            boolean replaceExisting, Identifier style, int linesBeforeExtraSpace, CallbackInfo ci) {
        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) (Object) this;
        List<Either<FormattedText, TooltipComponent>> elements = new ArrayList<>(tooltip.size() + 1);
        for (FormattedCharSequence line : tooltip) {
            elements.add(Either.left(TooltipText.of(line)));
        }
        if (component.isPresent()) {
            elements.add(elements.isEmpty() ? 0 : Math.clamp(linesBeforeExtraSpace, 1, elements.size()),
                    Either.right(component.get()));
        }
        List<ClientTooltipComponent> components = ClientHooks.gatherTooltipComponentsFromElements(
                this.tooltipStack, elements, xo, graphics.guiWidth(), graphics.guiHeight(), font);
        this.setTooltipForNextFrameInternal(font, components, xo, yo, positioner, style, replaceExisting,
                linesBeforeExtraSpace);
        ci.cancel();
    }
}
