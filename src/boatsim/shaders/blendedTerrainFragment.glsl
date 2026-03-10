#version 410

in vec2 v_texCoord;      // UV coordinates from vertex shader
in float v_worldHeight;  // World height from vertex shader

uniform sampler2D u_sandTexture;  // Sand texture (below water)
uniform sampler2D u_grassTexture; // Grass texture (above water)
uniform float u_waterLevel;       // Water level height (20.0)
uniform float u_blendRange;       // Range over which to blend textures

layout(location = 0) out vec4 o_colour;

void main() {
    // Use mod to wrap UV coordinates for tiling
    vec2 tiledUV = mod(v_texCoord, 1.0);
    
    // Sample both textures
    vec4 sandColor = texture(u_sandTexture, tiledUV);
    vec4 grassColor = texture(u_grassTexture, tiledUV);
    
    // Calculate blend factor based on height relative to water level
    // blendFactor = 0.0 means pure sand (below water)
    // blendFactor = 1.0 means pure grass (above water)
    float heightDiff = v_worldHeight - u_waterLevel;
    float blendFactor = clamp((heightDiff + u_blendRange * 0.5) / u_blendRange, 0.0, 1.0);
    
    // Smooth the blend factor using smoothstep for more natural transition
    blendFactor = smoothstep(0.0, 1.0, blendFactor);
    
    // Blend the two textures
    vec4 blendedColor = mix(sandColor, grassColor, blendFactor);
    
    // Output the blended color
    o_colour = blendedColor;
}