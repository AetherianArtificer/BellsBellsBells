import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/** Generates PBR maps for the vanilla gold bell, placed in minecraft namespace. */
public class GenerateVanillaBellPBR {
    public static void main(String[] args) throws IOException {
        String baseDir = args.length > 0 ? args[0]
            : "../src/main/resources";

        // Read vanilla bell body from our resources (or the base texture)
        File bellBody = new File(baseDir, "assets/bellsbellsbells/textures/entity/bell/bell_body.png");
        if (!bellBody.exists()) {
            System.err.println("Base bell_body.png not found");
            return;
        }

        BufferedImage base = ImageIO.read(bellBody);
        int w = base.getWidth(), h = base.getHeight();

        // Gold PBR: high smoothness, metallic
        int smoothness = 210, metalness = 230, emission = 0;

        // Specular map
        BufferedImage specular = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        BufferedImage normal = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        // Grayscale for normal generation
        float[][] lum = new float[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int argb = base.getRGB(x, y);
                int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
                lum[y][x] = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
            }

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (base.getRGB(x, y) >> 24) & 0xFF;
                if (alpha > 0) {
                    specular.setRGB(x, y, (255 << 24) | (smoothness << 16) | (metalness << 8) | emission);

                    float left  = lum[y][Math.max(0, x-1)];
                    float right = lum[y][Math.min(w-1, x+1)];
                    float up    = lum[Math.max(0, y-1)][x];
                    float down  = lum[Math.min(h-1, y+1)][x];
                    float dx = (right - left) * 2f;
                    float dy = (down - up) * 2f;
                    float len = (float) Math.sqrt(dx*dx + dy*dy + 1f);
                    int nr = clamp((int)((-dx/len * 0.5f + 0.5f) * 255));
                    int ng = clamp((int)((-dy/len * 0.5f + 0.5f) * 255));
                    int nb = clamp((int)((1f/len * 0.5f + 0.5f) * 255));
                    int nh = clamp((int)(lum[y][x] * 255));
                    normal.setRGB(x, y, (nh << 24) | (nr << 16) | (ng << 8) | nb);
                }
            }
        }

        File outDir = new File(baseDir, "assets/minecraft/textures/entity/bell");
        outDir.mkdirs();
        ImageIO.write(specular, "PNG", new File(outDir, "bell_body_s.png"));
        ImageIO.write(normal, "PNG", new File(outDir, "bell_body_n.png"));
        System.out.println("Generated vanilla bell PBR maps (gold metal)");
    }

    static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
