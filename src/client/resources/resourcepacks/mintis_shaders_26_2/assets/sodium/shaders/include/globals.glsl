// Sodium's globals plus Mintis Shaders' data in the slot's spare tail (MintisShadersSodiumMixin, offset 192).
layout(std140) uniform u_Globals {
    mat4 u_ProjectionMatrix;
    mat4 u_ModelViewMatrix;

    vec4 u_FogColor;
    vec2 u_EnvironmentFog;
    vec2 u_RenderFog;

    vec2 u_TexelSize;
    vec2 u_TexCoordShrink;

    float u_FadePeriodInv;
    bool u_UseRGSS;

    vec4 MintisSun;   // xyz: direction to the sun (world), w: daylight 0-1
    vec4 MintisCam;   // xyz: camera position (x/z mod 2048), w: seconds
    vec4 MintisSky;   // rgb: vanilla sky colour, a: rain 0-1
    uvec4 MintisPack; // terrain settings, 8 bits each (see minecraft:mintis_lib.glsl)
};
