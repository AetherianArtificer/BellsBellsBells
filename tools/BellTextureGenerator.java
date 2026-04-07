import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates per-material bell textures by tinting the base gold bell_body.png.
 *
 * Usage: java BellTextureGenerator [baseDir]
 *   baseDir defaults to ../src/main/resources/assets/bellsbellsbells/textures
 *
 * For each material, the base texture is converted to grayscale (luminance),
 * then multiplied by the material's color to produce a tinted variant.
 */
public class BellTextureGenerator {

    record MaterialTint(String name, int r, int g, int b, boolean useBase) {}

    private static final MaterialTint[] MATERIALS = {
        new MaterialTint("wood",      139,  90,  43, false),
        new MaterialTint("stone",     136, 136, 136, false),
        new MaterialTint("copper",    184, 115,  81, false),
        new MaterialTint("iron",      200, 200, 200, false),
        new MaterialTint("diamond",    99, 224, 220, false),
        new MaterialTint("netherite",  68,  58,  59, false),
    };

    public static void main(String[] args) throws IOException {
        String baseDir = args.length > 0 ? args[0]
            : "../src/main/resources/assets/bellsbellsbells/textures";

        File entityDir = new File(baseDir, "entity/bell");
        File itemDir = new File(baseDir, "item");

        // Generate entity textures (bell body atlas)
        File baseBellBody = new File(entityDir, "bell_body.png");
        if (baseBellBody.exists()) {
            BufferedImage base = ImageIO.read(baseBellBody);
            BufferedImage grayscale = toGrayscale(base);

            for (MaterialTint mat : MATERIALS) {
                BufferedImage result = mat.useBase ? base : tint(grayscale, mat.r, mat.g, mat.b);
                File out = new File(entityDir, mat.name + "_bell_body.png");
                ImageIO.write(result, "PNG", out);
                System.out.println("Generated entity: " + out.getName() + (mat.useBase ? " (base copy)" : ""));
            }
        } else {
            System.err.println("Base texture not found: " + baseBellBody.getAbsolutePath());
        }

        // Generate item textures (inventory icon) using mask
        File baseItem = new File(itemDir, "bell.png");
        File maskFile = new File(itemDir, "bell_mask.png");
        if (baseItem.exists()) {
            BufferedImage base = ImageIO.read(baseItem);
            BufferedImage mask = maskFile.exists() ? ImageIO.read(maskFile) : null;
            BufferedImage grayscale = toGrayscale(base);

            if (mask != null) {
                System.out.println("Using bell_mask.png for item textures");
            }

            for (MaterialTint mat : MATERIALS) {
                BufferedImage result;
                if (mat.useBase) {
                    result = base;
                } else if (mask != null) {
                    result = tintMasked(base, grayscale, mask, mat.r, mat.g, mat.b);
                } else {
                    result = tint(grayscale, mat.r, mat.g, mat.b);
                }
                File out = new File(itemDir, mat.name + "_bell.png");
                ImageIO.write(result, "PNG", out);
                System.out.println("Generated item:   " + out.getName() + (mat.useBase ? " (base copy)" : ""));
            }
        } else {
            System.err.println("Base item texture not found: " + baseItem.getAbsolutePath());
        }

        System.out.println("Done.");
    }

    /** Convert an image to grayscale, preserving alpha. */
    private static BufferedImage toGrayscale(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >>  8) & 0xFF;
                int b =  argb        & 0xFF;
                // Luminance formula
                int lum = (int)(0.299 * r + 0.587 * g + 0.114 * b);
                out.setRGB(x, y, (a << 24) | (lum << 16) | (lum << 8) | lum);
            }
        }
        return out;
    }

    /** Tint only masked pixels (white in mask), keep original pixels where mask is black. */
    private static BufferedImage tintMasked(BufferedImage original, BufferedImage grayscale,
                                             BufferedImage mask, int tr, int tg, int tb) {
        BufferedImage out = new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < original.getHeight(); y++) {
            for (int x = 0; x < original.getWidth(); x++) {
                int maskPixel = (x < mask.getWidth() && y < mask.getHeight())
                        ? mask.getRGB(x, y) : 0;
                int maskLum = (maskPixel >> 16) & 0xFF; // red channel as mask strength

                if (maskLum > 128) {
                    // White in mask: tint this pixel
                    int argb = grayscale.getRGB(x, y);
                    int a = (argb >> 24) & 0xFF;
                    int lum = (argb >> 16) & 0xFF;
                    int r = clamp((lum * tr) / 255);
                    int g = clamp((lum * tg) / 255);
                    int b = clamp((lum * tb) / 255);
                    out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                } else {
                    // Black in mask: keep original pixel
                    out.setRGB(x, y, original.getRGB(x, y));
                }
            }
        }
        return out;
    }

    /** Multiply a grayscale image by a color, preserving alpha. */
    private static BufferedImage tint(BufferedImage grayscale, int tr, int tg, int tb) {
        BufferedImage out = new BufferedImage(grayscale.getWidth(), grayscale.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < grayscale.getHeight(); y++) {
            for (int x = 0; x < grayscale.getWidth(); x++) {
                int argb = grayscale.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                int lum = (argb >> 16) & 0xFF; // R=G=B in grayscale
                // Multiply: scale the tint color by the luminance (0-255 → 0.0-1.0)
                int r = clamp((lum * tr) / 255);
                int g = clamp((lum * tg) / 255);
                int b = clamp((lum * tb) / 255);
                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return out;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
