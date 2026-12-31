package net.tetraeder4.nullspaceunexplored.client;

import com.mojang.blaze3d.platform.NativeImage;

import static net.tetraeder4.nullspaceunexplored.portal.DoorView.*;

final class DoorLighting {
    // Layer zero holds material IDs. Each axis has a layer for smooth block light and
    // one for ambient occlusion, with the four corners in RGBA order (00, 10, 01, 11).
    private static final int ROWS = HEIGHT * DEPTH;
    static final int TEXTURE_HEIGHT = ROWS * 7;

    static void bake(NativeImage pixels, byte[] blocks, boolean smooth) {
        for (int z = 0; z < DEPTH; z++) {
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    byte voxel = blocks[index(x, y, z)];
                    int row = y + HEIGHT * z;
                    pixels.setPixel(x, row, 0xff000000 | materialId(voxel) << 16);
                    if (materialId(voxel) != AIR) continue;

                    for (int axis = 0; axis < 3; axis++) {
                        int lightRow = row + ROWS * (axis + 1);
                        int center = lightLevel(voxel);
                        if (smooth) {
                            bakeCorners(pixels, blocks, x, y, z, axis, center, lightRow);
                        } else {
                            pixels.setPixelABGR(x, lightRow, center * 16 * 0x01010101);
                            pixels.setPixelABGR(x, lightRow + ROWS * 3, 0xffffffff);
                        }
                    }
                }
            }
        }
    }

    // Sample in the plane just outside a surface. Opposite faces share the same
    // plane, with ZY, XZ and XY coordinates matching the shader's three axes.
    private static void bakeCorners(NativeImage pixels, byte[] blocks, int x, int y, int z,
                                    int axis, int center, int row) {
        int lights = 0;
        int shades = 0;
        for (int corner = 0; corner < 4; corner++) {
            int u = (corner & 1) == 0 ? -1 : 1;
            int v = (corner & 2) == 0 ? -1 : 1;
            int ux = axis == 0 ? 0 : u;
            int uz = axis == 0 ? u : 0;
            int vy = axis == 1 ? 0 : v;
            int vz = axis == 1 ? v : 0;
            byte a = sample(blocks, x + ux, y, z + uz);
            byte b = sample(blocks, x, y + vy, z + vz);
            byte diagonal = sample(blocks, x + ux, y + vy, z + uz + vz);

            // Average four levels and scale to Minecraft's 0..240 light coordinates.
            int light = (center + neighbor(a, center) + neighbor(b, center) + neighbor(diagonal, center)) * 4;
            // A full block shades its sample by 80%, or 20% of the four-way average.
            int shade = 255 - 51 * (solid(a) + solid(b) + solid(diagonal));
            lights |= light << (corner * 8);
            shades |= shade << (corner * 8);
        }
        pixels.setPixelABGR(x, row, lights);
        pixels.setPixelABGR(x, row + ROWS * 3, shades);
    }

    private static byte sample(byte[] blocks, int x, int y, int z) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || z < 0 || z >= DEPTH) return AIR;
        return blocks[index(x, y, z)];
    }

    private static int neighbor(byte voxel, int center) {
        int value = lightLevel(voxel);
        return value == 0 && center > 2 ? center : value;
    }

    private static int solid(byte voxel) {
        return materialId(voxel) == WALL || materialId(voxel) == CARPET ? 1 : 0;
    }
}
