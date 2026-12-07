#version 460 core

#include <sodium:globals.glsl>
#include <sodium:fog.glsl>
#include <sodium:chunk_material.glsl>
#include <minecraft:oit.glsl>
#include <minecraft:mintis_lib.glsl>

layout(location = 0) in vec4 v_Color; // The interpolated vertex color
layout(location = 1) in vec2 v_TexCoord; // The interpolated block texture coordinates
layout(location = 2) in vec2 v_FragDistance; // The fragment's distance from the camera (cylindrical and spherical)
layout(location = 3) in float fadeFactor;
layout(location = 4) in vec3 v_MintisPos;
layout(location = 5) in vec2 v_MintisLight;
layout(location = 6) in float v_MintisWater;
layout(location = 7) in vec4 v_MintisTint;
layout(location = 8) in float v_MintisLava;
layout(location = 9) in float v_MintisEmissive;
layout(location = 10) in vec2 v_MintisFlow;

uniform sampler2D u_BlockTex; // The block texture

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor; // The output fragment for the color framebuffer
#endif

vec4 calculateFinalColor(vec4 color) {
    #ifdef OIT_ACCUMULATE
        color = sampleColorForAccumulation(color);
        vec4 fogColor = vec4(u_FogColor.rgb * color.a, u_FogColor.a);
    #else
        vec4 fogColor = u_FogColor;
    #endif

    #ifdef OIT_ALPHA_ONLY
    float factor = 1.0;
    #else
    float factor = fadeFactor;
    #endif

    return _linearFog(color, v_FragDistance, fogColor, u_EnvironmentFog, u_RenderFog, factor);
}

vec4 sampleNearest(sampler2D source, vec2 uv, vec2 pixelSize, vec2 du, vec2 dv, vec2 texelScreenSize) {
    // Convert our UV back up to texel coordinates and find out how far over we are from the center of each pixel
    vec2 uvTexelCoords = uv / pixelSize;
    vec2 texelCenter = round(uvTexelCoords) - 0.5f;
    vec2 texelOffset = uvTexelCoords - texelCenter;

    // Move our offset closer to the texel center based on texel size on screen
    texelOffset = (texelOffset - 0.5f) * pixelSize / texelScreenSize + 0.5f;
    texelOffset = clamp(texelOffset, 0.0f, 1.0f);

    uv = (texelCenter + texelOffset) * pixelSize;
    return textureGrad(source, uv, du, dv);
}

vec4 sampleNearest(sampler2D source, vec2 uv, vec2 pixelSize) {
    vec2 du = dFdx(uv);
    vec2 dv = dFdy(uv);
    vec2 texelScreenSize = sqrt(du * du + dv * dv);
    return sampleNearest(source, uv, pixelSize, du, dv, texelScreenSize);
}

// Rotated Grid Super-Sampling
vec4 sampleRGSS(sampler2D source, vec2 uv, vec2 pixelSize) {
    vec2 du = dFdx(uv);
    vec2 dv = dFdy(uv);

    vec2 texelScreenSize = sqrt(du * du + dv * dv);
    float maxTexelSize = max(texelScreenSize.x, texelScreenSize.y);

    float minPixelSize = min(pixelSize.x, pixelSize.y);

    float transitionStart = minPixelSize * 1.0;
    float transitionEnd = minPixelSize * 2.0;
    float blendFactor = smoothstep(transitionStart, transitionEnd, maxTexelSize);

    float duLength = length(du);
    float dvLength = length(dv);
    float minDerivative = min(duLength, dvLength);
    float maxDerivative = max(duLength, dvLength);

    float effectiveDerivative = sqrt(minDerivative * maxDerivative);

    float mipLevelExact = max(0.0, log2(effectiveDerivative / minPixelSize));

    const vec2 offsets[4] = vec2[](
    vec2(0.125, 0.375),
    vec2(-0.125, -0.375),
    vec2(0.375, -0.125),
    vec2(-0.375, 0.125)
    );

    vec4 rgssColor = vec4(0.0);
    for (int i = 0; i < 4; ++i) {
        vec2 sampleUV = uv + offsets[i] * pixelSize;
        rgssColor += textureLod(source, sampleUV, mipLevelExact);
    }
    rgssColor *= 0.25;

    vec4 nearestColor = sampleNearest(source, uv, pixelSize, du, dv, texelScreenSize);

    return mix(nearestColor, rgssColor, blendFactor);
}

void main() {
    vec4 texel = u_UseRGSS ? sampleRGSS(u_BlockTex, v_TexCoord, u_TexelSize) : sampleNearest(u_BlockTex, v_TexCoord, u_TexelSize);
    vec4 color = texel * v_Color; // Apply per-vertex color modulator

    bool mintisPassTranslucent = false;
#ifdef ALPHA_CUTOUT
    mintisPassTranslucent = ALPHA_CUTOUT < 0.3;
#endif
#if defined(OIT_ACCUMULATE) || defined(OIT_ALPHA_ONLY)
    mintisPassTranslucent = true;
#endif
    // Glass (Sodium marks it): thinner streaks for more see-through, and in the translucent pass the clear part
    // stays (it carries the reflection) instead of being cut away.
    bool mintisGlass = mintis_on() && v_MintisEmissive > 2.5;
    float mintisGlassFrame = 1.0;
    if (mintisGlass) {
        vec2 local = mintis_glass_local(v_MintisPos);
        mintisGlassFrame = mintis_glass_frame(local);
        float clarity = mintis_glass_clarity() * (1.0 - mintisGlassFrame);
        if (mintisPassTranslucent) {
            color.a *= 1.0 - clarity * 0.8;
        } else if (mintis_hash12(floor(local * 16.0) + 0.5) < clarity) {
            discard;
        }
    }

#ifdef ALPHA_CUTOUT
    if (color.a < ALPHA_CUTOUT && !(mintisGlass && mintisPassTranslucent)) {
        discard;
    }
#endif

#ifndef OIT_ALPHA_ONLY
    if (((MintisPack.w >> 24u) & 16u) != 0u) {
        fragColor = color; // Mintis Shaders' sun shadow pass: only the depth matters
        return;
    }
#endif

    float sunShare = -1.0;
    if (mintis_on()) {
        vec3 faceNormal = mintis_face_normal(v_MintisPos);
        // Mintis's own light model on the albedo (texture x biome tint x vanilla face shade/AO)
        vec4 shaded = mintis_shade(texel.rgb * v_MintisTint.rgb, v_MintisLight, dot(faceNormal, mintis_light_dir()));
        float strength = mintis_lighting();
        vec3 lit = mix(color.rgb, shaded.rgb, min(strength, 1.0)) * (1.0 + max(strength - 1.0, 0.0) * 0.25);
        if (v_MintisWater > 0.5) {
            vec3 lightColor = mintis_shade(vec3(1.0), v_MintisLight, dot(faceNormal, mintis_light_dir())).rgb;
            color = mintis_water(color.a, lightColor, v_MintisPos, faceNormal, v_MintisLight, u_FogColor.rgb, v_MintisFlow);
        } else if (v_MintisLava > 0.5) {
            color.rgb = mintis_lava(v_MintisPos, faceNormal);
            sunShare = 0.0; // it glows by itself: shadows don't darken it
        } else {
            // only real light sources glow (Sodium marks them) - not everything next to a torch
            if (v_MintisEmissive > 2.5) {
                color = mintis_glass(vec4(lit, color.a), v_MintisPos, faceNormal, v_MintisLight, u_FogColor.rgb, mintisPassTranslucent);
            } else if (v_MintisEmissive > 1.5) {
                color.rgb = mintis_redstone(lit, texel.rgb * v_MintisTint.rgb);
                sunShare = shaded.a * 0.5;
            } else {
                color.rgb = v_MintisEmissive > 0.5 ? mintis_emissive(lit, texel.rgb, vec2(1.0)) : lit;
            }
            color.rgb = mintis_wet(color.rgb, v_MintisPos, faceNormal, v_MintisLight, u_FogColor.rgb);
            if (sunShare < 0.0) {
                sunShare = shaded.a;
            }
        }
        color.rgb = mintis_fog(color.rgb, v_MintisPos, u_FogColor.rgb, v_MintisLight.y);
    }

#ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
#else
    fragColor = calculateFinalColor(color);
    bool mintis_translucent = false;
#ifdef ALPHA_CUTOUT
    mintis_translucent = ALPHA_CUTOUT < 0.3;
#endif
#ifdef OIT_ACCUMULATE
    mintis_translucent = true;
#endif
    if (sunShare >= 0.0 && !mintis_translucent) {
        fragColor.a = 0.02 + sunShare * 0.9; // for the light pass: how much of this is sunlight
    }
#endif
}
