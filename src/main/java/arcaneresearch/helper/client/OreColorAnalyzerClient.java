package arcaneresearch.helper.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;

import javax.annotation.Nullable;







public final class OreColorAnalyzerClient {

    private static final int BUCKETS = 16 * 16 * 16;
    private static final int MIN_ALPHA = 128;
    private static final float MIN_FRACTION = 0.02f;
    private static final int MIN_PIXELS_ABS = 2;

    private OreColorAnalyzerClient() {
    }

    public static int getGeneratedOreColor(BlockState state, Level level, BlockPos pos) {
        return computeColor(state);
    }

    private static int computeColor(BlockState state) {
        TextureAtlasSprite sprite = getSprite(state);
        if (sprite == null) return fallbackColor(state);

        NativeImage image = getNativeImage(sprite);
        if (image == null) return fallbackColor(state);

        return findInclusionColor(image);
    }

    @Nullable
    private static TextureAtlasSprite getSprite(BlockState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;

        Material.Baked material = mc.getModelManager().getBlockStateModelSet().getParticleMaterial(state);
        if (material == null) return null;
        TextureAtlasSprite sprite = material.sprite();
        if (sprite == null) return null;

        SpriteContents contents = sprite.contents();
        if (contents != null && contents.name().getPath().contains("missingno")) return null;
        return sprite;
    }

    @Nullable
    private static NativeImage getNativeImage(TextureAtlasSprite sprite) {
        try {
            SpriteContents contents = sprite.contents();
            if (contents == null) return null;
            return contents.getOriginalImage();
        } catch (Throwable t) {
            return null;
        }
    }

    private static int findInclusionColor(NativeImage image) {
        int w = image.getWidth();
        int h = image.getHeight();
        if (w <= 0 || h <= 0) return 0xFFFFFF;

        int[] pixels = new int[w * h];
        int count = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int abgr = image.getPixel(x, y);
                int rgba = ((abgr >>> 24) & 0xFF) << 24
                        | (abgr & 0xFF) << 16
                        | ((abgr >>> 8) & 0xFF) << 8
                        | ((abgr >>> 16) & 0xFF);
                int a = (rgba >>> 24) & 0xFF;
                if (a < MIN_ALPHA) continue;
                pixels[count++] = rgba & 0xFFFFFF;
            }
        }
        if (count == 0) return 0xFFFFFF;

        int[] bucketCount = new int[BUCKETS];
        long[] bucketSumR = new long[BUCKETS];
        long[] bucketSumG = new long[BUCKETS];
        long[] bucketSumB = new long[BUCKETS];

        for (int i = 0; i < count; i++) {
            int p = pixels[i];
            int r = (p >>> 16) & 0xFF;
            int g = (p >>> 8) & 0xFF;
            int b = p & 0xFF;
            int key = ((r >> 4) << 8) | ((g >> 4) << 4) | (b >> 4);
            bucketCount[key]++;
            bucketSumR[key] += r;
            bucketSumG[key] += g;
            bucketSumB[key] += b;
        }

        int domKey = -1;
        int domCount = 0;
        for (int k = 0; k < BUCKETS; k++) {
            if (bucketCount[k] > domCount) {
                domCount = bucketCount[k];
                domKey = k;
            }
        }
        if (domKey < 0 || domCount == 0) return 0xFFFFFF;

        int domR = (int) (bucketSumR[domKey] / domCount);
        int domG = (int) (bucketSumG[domKey] / domCount);
        int domB = (int) (bucketSumB[domKey] / domCount);

        int minCount = Math.max(MIN_PIXELS_ABS, (int) (count * MIN_FRACTION));
        double bestScore = -1.0;
        int bestKey = -1;

        for (int k = 0; k < BUCKETS; k++) {
            int c = bucketCount[k];
            if (c < minCount) continue;
            if (k == domKey) continue;

            int r = (int) (bucketSumR[k] / c);
            int g = (int) (bucketSumG[k] / c);
            int b = (int) (bucketSumB[k] / c);

            double dist = redmeanDistance(r, g, b, domR, domG, domB);
            double score = dist * Math.sqrt((double) c / count);

            if (score > bestScore) {
                bestScore = score;
                bestKey = k;
            }
        }

        if (bestKey < 0) {
            return (domR << 16) | (domG << 8) | domB;
        }
        int c = bucketCount[bestKey];
        int r = (int) (bucketSumR[bestKey] / c);
        int g = (int) (bucketSumG[bestKey] / c);
        int b = (int) (bucketSumB[bestKey] / c);
        return (r << 16) | (g << 8) | b;
    }

    private static double redmeanDistance(int r1, int g1, int b1, int r2, int g2, int b2) {
        double rmean = (r1 + r2) / 2.0;
        double dr = r1 - r2;
        double dg = g1 - g2;
        double db = b1 - b2;
        return Math.sqrt(
                (2.0 + rmean / 256.0) * dr * dr
                        + 4.0 * dg * dg
                        + (2.0 + (255.0 - rmean) / 256.0) * db * db
        );
    }

    private static int fallbackColor(BlockState state) {
        int hash = state.getBlock().getDescriptionId().hashCode();
        int r = (hash) & 0xFF;
        int g = (hash >>> 8) & 0xFF;
        int b = (hash >>> 16) & 0xFF;
        r = (r + 128) / 2;
        g = (g + 128) / 2;
        b = (b + 128) / 2;
        return (r << 16) | (g << 8) | b;
    }
}
