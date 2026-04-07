import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates per-material bell textures by tinting the base gold bell_body.png.
 * Also generates LabPBR specular (_s) and normal (_n) maps for shader support.
 *
 * Usage: java BellTextureGenerator [baseDir]
 *   baseDir defaults to ../src/main/resources/assets/bellsbellsbells/textures
 *
 * LabPBR specular map (_s.png):
 *   R = smoothness (0=rough, 255=mirror)
 *   G = metalness / f0 (230+ = metal, <230 = dielectric)
 *   B = emission (0=none, 255=full glow)
 *   A = porosity (255=default)
 *
 * LabPBR normal map (_n.png):
 *   RGB = normal direction (128,128,255 = flat surface facing up)
 *   A = height (for parallax, 0=low, 255=high)
 */
public class BellTextureGenerator {

    // category is used for PBR properties
    record MaterialTint(String name, String category, int r, int g, int b) {}

    private static final MaterialTint[] MATERIALS = {
        // Wood variants
        new MaterialTint("oak",           "wood", 180, 144,  90),
        new MaterialTint("spruce",        "wood", 114,  84,  48),
        new MaterialTint("birch",         "wood", 216, 199, 145),
        new MaterialTint("jungle",        "wood", 170, 122,  78),
        new MaterialTint("acacia",        "wood", 168,  90,  50),
        new MaterialTint("dark_oak",      "wood",  66,  43,  20),
        new MaterialTint("mangrove",      "wood", 117,  54,  48),
        new MaterialTint("cherry",        "wood", 227, 178, 163),
        new MaterialTint("bamboo",        "wood", 194, 175,  78),
        new MaterialTint("crimson",       "wood", 101,  48,  70),
        new MaterialTint("warped",        "wood",  22, 119, 121),

        // Stone variants
        new MaterialTint("stone",         "stone", 136, 136, 136),
        new MaterialTint("deepslate",     "stone",  80,  80,  84),
        new MaterialTint("granite",       "stone", 154, 106,  89),
        new MaterialTint("diorite",       "stone", 188, 188, 188),
        new MaterialTint("andesite",      "stone", 136, 136, 130),
        new MaterialTint("sandstone",     "stone", 216, 203, 155),
        new MaterialTint("red_sandstone", "stone", 186, 100,  35),
        new MaterialTint("blackstone",    "stone",  42,  35,  40),
        new MaterialTint("end_stone",     "stone", 219, 222, 158),
        new MaterialTint("prismarine",    "stone",  99, 171, 158),

        // Metals
        new MaterialTint("copper",        "metal", 184, 115,  81),
        new MaterialTint("iron",          "metal", 200, 200, 200),

        // Gems/Rare
        new MaterialTint("diamond",       "gem",    99, 224, 220),
        new MaterialTint("netherite",     "metal",  68,  58,  59),
    };

    // LabPBR properties per category: smoothness, metalness, emission
    record PbrProperties(int smoothness, int metalness, int emission) {}
    private static final Map<String, PbrProperties> PBR = Map.of(
        "wood",  new PbrProperties( 30,   0, 0),
        "stone", new PbrProperties( 50,   0, 0),
        "metal", new PbrProperties(200, 230, 0),
        "gem",   new PbrProperties(240, 200, 10)  // slight emission for diamond sparkle
    );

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
                // Base color texture
                BufferedImage result = tint(grayscale, mat.r, mat.g, mat.b);
                File out = new File(entityDir, mat.name + "_bell_body.png");
                ImageIO.write(result, "PNG", out);
                System.out.println("Generated entity: " + out.getName());

                // PBR specular map
                PbrProperties pbr = PBR.get(mat.category);
                BufferedImage specular = generateSpecular(base, pbr);
                File specOut = new File(entityDir, mat.name + "_bell_body_s.png");
                ImageIO.write(specular, "PNG", specOut);
                System.out.println("Generated PBR _s: " + specOut.getName());

                // PBR normal map (derived from base texture luminance for subtle detail)
                BufferedImage normal = generateNormal(grayscale);
                File normOut = new File(entityDir, mat.name + "_bell_body_n.png");
                ImageIO.write(normal, "PNG", normOut);
                System.out.println("Generated PBR _n: " + normOut.getName());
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
                if (mask != null) {
                    result = tintMasked(base, grayscale, mask, mat.r, mat.g, mat.b);
                } else {
                    result = tint(grayscale, mat.r, mat.g, mat.b);
                }
                File out = new File(itemDir, mat.name + "_bell.png");
                ImageIO.write(result, "PNG", out);
                System.out.println("Generated item:   " + out.getName());
            }
        } else {
            System.err.println("Base item texture not found: " + baseItem.getAbsolutePath());
        }

        System.out.println("Done. Generated " + MATERIALS.length + " material variants (with PBR maps).");
    }

    /**
     * Generate a LabPBR specular map.
     * Uses the base texture's alpha to only apply PBR to non-transparent pixels.
     */
    private static BufferedImage generateSpecular(BufferedImage base, PbrProperties pbr) {
        int w = base.getWidth(), h = base.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int baseAlpha = (base.getRGB(x, y) >> 24) & 0xFF;
                if (baseAlpha > 0) {
                    // R=smoothness, G=metalness, B=emission, A=porosity (255=default)
                    out.setRGB(x, y,
                        (255 << 24) |
                        (pbr.smoothness << 16) |
                        (pbr.metalness << 8) |
                        pbr.emission);
                } else {
                    out.setRGB(x, y, 0); // transparent
                }
            }
        }
        return out;
    }

    /**
     * Generate a LabPBR normal map from grayscale luminance.
     * Creates subtle surface normals using a Sobel-like height-to-normal conversion.
     * Flat areas get the default normal (128, 128, 255).
     */
    private static BufferedImage generateNormal(BufferedImage grayscale) {
        int w = grayscale.getWidth(), h = grayscale.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        float strength = 2.0f; // how pronounced the normals are

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (grayscale.getRGB(x, y) >> 24) & 0xFF;
                if (alpha == 0) {
                    out.setRGB(x, y, 0);
                    continue;
                }

                // Sample neighboring heights
                float center = getLum(grayscale, x, y);
                float left   = getLum(grayscale, x - 1, y);
                float right  = getLum(grayscale, x + 1, y);
                float up     = getLum(grayscale, x, y - 1);
                float down   = getLum(grayscale, x, y + 1);

                // Sobel-style gradient
                float dx = (right - left) * strength;
                float dy = (down - up) * strength;

                // Normal vector (normalized)
                float len = (float) Math.sqrt(dx * dx + dy * dy + 1.0f);
                float nx = (-dx / len) * 0.5f + 0.5f;
                float ny = (-dy / len) * 0.5f + 0.5f;
                float nz = (1.0f / len) * 0.5f + 0.5f;

                int r = clamp((int)(nx * 255));
                int g = clamp((int)(ny * 255));
                int b = clamp((int)(nz * 255));
                int heightAlpha = clamp((int) center); // height for parallax

                out.setRGB(x, y, (heightAlpha << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return out;
    }

    /** Get luminance of a pixel, clamping to edges. */
    private static float getLum(BufferedImage img, int x, int y) {
        x = Math.max(0, Math.min(img.getWidth() - 1, x));
        y = Math.max(0, Math.min(img.getHeight() - 1, y));
        return ((img.getRGB(x, y) >> 16) & 0xFF) / 255.0f;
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
                int maskLum = (maskPixel >> 16) & 0xFF;

                if (maskLum > 128) {
                    int argb = grayscale.getRGB(x, y);
                    int a = (argb >> 24) & 0xFF;
                    int lum = (argb >> 16) & 0xFF;
                    int r = clamp((lum * tr) / 255);
                    int g = clamp((lum * tg) / 255);
                    int b = clamp((lum * tb) / 255);
                    out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                } else {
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
                int lum = (argb >> 16) & 0xFF;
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
