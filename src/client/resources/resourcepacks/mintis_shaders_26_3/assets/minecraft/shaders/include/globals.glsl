#ifndef MINECRAFT_GLOBALS_GLSL
#define MINECRAFT_GLOBALS_GLSL

// Vanilla's Globals block (26.3 member order) plus Mintis Shaders' data (MintisShadersGlobalsMixin appends it every frame).
layout(std140) uniform Globals {
    ivec3 CameraBlockPos;
    float GlintAlpha;
    vec3 CameraOffset;
    float GameTime;
    vec2 ScreenSize;
    int MenuBlurRadius;
    int UseRgss;
    vec4 MintisSun;    // xyz: direction to the sun (world), w: daylight 0-1
    vec4 MintisCam;    // xyz: camera position (x/z mod 2048), w: seconds
    vec4 MintisSky;    // rgb: vanilla sky colour, a: rain 0-1
    uvec4 MintisPack;  // terrain settings, 8 bits each (see mintis_lib.glsl)
    uvec4 MintisPack2; // sky + post settings
    uvec4 MintisPack3; // colours: zenith, horizon, sunset, post tint (rgb + amount)
    uvec4 MintisPack4; // x: milky way, shooting stars, shader clouds
    mat4 MintisProj;      // world projection (this frame)
    mat4 MintisInvProj;
    mat4 MintisView;      // world -> view rotation
    mat4 MintisInvView;
    mat4 MintisShadowMat; // camera-relative world -> sun shadow map clip space
    vec4 MintisLightInfo;  // x: light count, y: ray-traced shadows, z: ambient occlusion, w: coloured light strength
    vec4 MintisLightInfo2; // x: 1 = depth range 0..1 (Vulkan), y: debug view, z: god rays, w: volumetric fog
    vec4 MintisLightInfo3; // x: sunlight & shade colours, y: shader cloud coverage, z: camera in 1 water / 2 lava / 3 powder snow, w: entity near map drawn
    vec4 MintisShadowInfo; // x: shadow map in use, y: its half-size (blocks), z: its size (texels), w: shadow capsule count
    vec4 MintisLights[64]; // per light: (camera-relative position, radius), (rgb, intensity)
    vec4 MintisEntities[32]; // per entity shadow capsule: (camera-relative feet, radius), (height, 0, 0, 0)
    mat4 MintisShadowNearMat; // camera-relative world -> entity near shadow map clip space
};

#endif
