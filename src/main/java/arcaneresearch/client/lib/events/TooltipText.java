package arcaneresearch.client.lib.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public final class TooltipText {

    private TooltipText() {
    }

    public static FormattedText of(FormattedCharSequence sequence) {
        List<Style> styles = new ArrayList<>();
        List<String> runs = new ArrayList<>();
        StringBuilder run = new StringBuilder();
        Style[] currentStyle = {Style.EMPTY};
        sequence.accept((position, style, codepoint) -> {
            if (run.length() > 0 && !style.equals(currentStyle[0])) {
                styles.add(currentStyle[0]);
                runs.add(run.toString());
                run.setLength(0);
            }
            currentStyle[0] = style;
            run.appendCodePoint(codepoint);
            return true;
        });
        if (run.length() > 0) {
            styles.add(currentStyle[0]);
            runs.add(run.toString());
        }
        return new FormattedText() {
            @Override
            public <T> Optional<T> visitUnbounded(ContentConsumer<T> output) {
                StringBuilder text = new StringBuilder();
                for (String part : runs) {
                    text.append(part);
                }
                return output.accept(text.toString());
            }

            @Override
            public <T> Optional<T> visitUnbounded(StyledContentConsumer<T> output, Style parentStyle) {
                for (int i = 0; i < runs.size(); i++) {
                    Optional<T> result = output.accept(styles.get(i).applyTo(parentStyle), runs.get(i));
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }
        };
    }
}
