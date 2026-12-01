#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

#include <minecraft:fog.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler3;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 texCoord0;
layout(location = 4) in vec2 texCoord1;

layout(location = 0) out vec4 fragColor;

void main() {
    if (texture(Sampler3, texCoord1).a < 0.1) {
        discard;
    }
    vec4 swirl = texture(Sampler0, texCoord0);
    if (swirl.a < 0.004) {
        discard;
    }
    vec4 color = swirl * vertexColor * ColorModulator;
    fragColor = color * (1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance,
            FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd));
}
