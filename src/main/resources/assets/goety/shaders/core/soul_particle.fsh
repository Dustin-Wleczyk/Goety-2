#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec2 texCoord0;
layout(location = 3) in vec4 vertexColor;
layout(location = 4) flat in int mode;

layout(location = 0) out vec4 fragColor;

const float TAIL_OPACITY = 12.0;

void main() {
    float a;
    if (mode == 0) {
        a = texture(Sampler0, texCoord0).a;
    } else if (mode == 1) {
        float band = texture(Sampler1, texCoord0).r;
        a = clamp(band * (1.0 - texCoord0.x) * TAIL_OPACITY, 0.0, 1.0);
    } else {
        a = 1.0;
    }
    a *= vertexColor.a * (1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd));
    if (a < 0.004) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb, a) * ColorModulator;
}
