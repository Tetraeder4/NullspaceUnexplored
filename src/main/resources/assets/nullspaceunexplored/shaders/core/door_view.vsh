#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;

out vec3 roomOrigin;
out vec3 roomRay;
out float opacity;

void main() {
    mat4 worldToClip = ProjMat * ModelViewMat;
    mat4 clipToWorld = inverse(worldToClip);
    vec2 forward = round(Color.rg * 2.0 - 1.0);
    vec2 left = vec2(forward.y, -forward.x);
    opacity = Color.a;

    // Minecraft applies the walking translation inside ProjMat. The eye projects to
    // clip x = y = w = 0, so unprojecting that point recovers the bobbed eye.
    vec4 eye = clipToWorld[2];
    vec3 eyeOffset = eye.xyz / eye.w;
#ifdef DOOR_CROSSING
    // Keep looking through the same room from inside it, even when the door
    // plane is behind the camera. Position now carries the camera's offset.
    gl_Position = vec4(UV0, 0.0, 1.0);
    vec4 point = clipToWorld * gl_Position;
    vec3 ray = point.xyz / point.w - eyeOffset;
    vec3 origin = Position + eyeOffset;
    roomOrigin = vec3(dot(origin.xz, left), origin.y, dot(origin.xz, forward));
#else
    gl_Position = worldToClip * vec4(Position, 1.0);
    vec3 ray = Position - eyeOffset;
    roomOrigin = vec3(UV0, 0.0);
#endif
    roomRay = vec3(dot(ray.xz, left), ray.y, dot(ray.xz, forward));
}
