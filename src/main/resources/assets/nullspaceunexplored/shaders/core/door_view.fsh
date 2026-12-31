#version 330

uniform sampler2D Blocks;
uniform sampler2D WallTile;
uniform sampler2D CarpetTile;
uniform sampler2D CeilingTile;
uniform sampler2D LightTile;
uniform sampler2D Sampler2;

in vec3 roomOrigin;
in vec3 roomRay;
in float opacity;
out vec4 fragColor;

// Sample Minecraft's block-light row with zero sky light, as in the Backrooms.
// The lightmap already accounts for brightness settings, tint and night vision.
vec3 blockLight(float light) {
    return textureLod(Sampler2, vec2(light + 8.0, 8.0) / 256.0, 0.0).rgb;
}

vec3 lighting(ivec3 air, int axis, vec2 uv) {
    const int rows = ROOM_HEIGHT * ROOM_DEPTH;
    ivec2 pixel = ivec2(air.x, air.y + air.z * ROOM_HEIGHT + (axis + 1) * rows);
    vec4 lights = texelFetch(Blocks, pixel, 0) * 255.0;
    vec4 ao = texelFetch(Blocks, pixel + ivec2(0, 3 * rows), 0);
    vec3 low = mix(blockLight(lights.r) * ao.r, blockLight(lights.g) * ao.g, uv.x);
    vec3 high = mix(blockLight(lights.b) * ao.b, blockLight(lights.a) * ao.a, uv.x);
    return mix(low, high, uv.y);
}

vec3 surface(int material, vec3 hit, ivec3 cell, int axis, int stepDir) {
    vec3 local = clamp(hit - vec3(cell), 0.0, 1.0);
    vec2 uv = axis == 0 ? local.zy : axis == 1 ? local.xz : local.xy;
    ivec3 air = cell;
    air[axis] -= stepDir;

    // The panels' downward faces use different regions of the two model textures.
    // Clamp to texel centres at the edges to keep neighbouring UV islands out.
    if (axis == 1 && stepDir > 0 && (material == LIGHT_ID || material == CEILING_ID)) {
        vec2 panel = clamp(1.0 - uv, 0.5 / 32.0, 31.5 / 32.0);
        if (material == LIGHT_ID) {
            vec3 lamp = textureLod(LightTile, (panel + vec2(0.0, 1.0)) * 0.25, 0.0).rgb;
            return lamp * blockLight(240.0) * 0.5;
        }
        vec3 tile = textureLod(CeilingTile, (panel + vec2(0.0, 1.0)) * 0.5, 0.0).rgb;
        return tile * lighting(air, axis, uv) * 0.5;
    }

    vec3 light = lighting(air, axis, uv);
    if (material == CARPET_ID) return textureLod(CarpetTile, uv, 0.0).rgb * light;

    // Vanilla cube models mirror the north and east faces.
    vec2 wall = vec2((axis == 2 ? stepDir > 0 : stepDir < 0) ? 1.0 - uv.x : uv.x, 1.0 - uv.y);
    return textureLod(WallTile, wall, 0.0).rgb * light * (axis == 0 ? 0.6 : 0.8);
}

void main() {
    // One ray per visible screen pixel. The snapshot stores each Z slice below the last.
    ivec2 size = textureSize(Blocks, 0);
    ivec3 bounds = ivec3(size.x, ROOM_HEIGHT, ROOM_DEPTH);
    vec3 origin = roomOrigin + vec3(float(size.x) * 0.5, 1.0, float(ROOM_BEHIND));
    vec3 ray = normalize(roomRay);
    ivec3 cell = ivec3(floor(origin));
    ivec3 stride = ivec3(sign(ray));
    vec3 interval = 1.0 / max(abs(ray), vec3(0.000001));
    vec3 nextPlane = (step(vec3(0.0), ray) - fract(origin)) * sign(ray) * interval;
    nextPlane = mix(nextPlane, vec3(1e20), equal(stride, ivec3(0)));

    float depth = 0.0;
    int axis = 2;
    fragColor = vec4(0.047, 0.043, 0.027, opacity);
    for (int i = 0; i < bounds.x + bounds.y + bounds.z; ++i) {
        if (any(lessThan(cell, ivec3(0))) || any(greaterThanEqual(cell, bounds))) break;
        ivec2 pixel = ivec2(cell.x, cell.y + cell.z * ROOM_HEIGHT);
        int material = int(round(texelFetch(Blocks, pixel, 0).r * 255.0));
        if (material != 0) {
            vec3 hit = origin + depth * ray;
            if (i > 0) fragColor = vec4(surface(material, hit, cell, axis, stride[axis]), opacity);
            return;
        }

        axis = nextPlane.x < nextPlane.y ? 0 : 1;
        if (nextPlane.z < nextPlane[axis]) axis = 2;
        depth = nextPlane[axis];
        nextPlane[axis] += interval[axis];
        cell[axis] += stride[axis];
    }
}
