#version 410

in vec2 v_texCoord;      // UV coordinates from vertex shader
in float v_worldHeight;  // World height from vertex shader
in vec4 v_normal;        // Normal in WORLD space
in vec4 v_position;      // Position in WORLD space

// Texture uniforms
uniform sampler2D u_sandTexture;  // Sand texture (below water)
uniform sampler2D u_grassTexture; // Grass texture (above water)
uniform float u_waterLevel;       // Water level height (20.0)
uniform float u_blendRange;       // Range over which to blend textures

// Lighting uniforms
uniform vec3 u_lightIntensity;        // Light source intensity (RGB)
uniform vec3 u_ambientIntensity;      // Ambient light intensity (RGB)
uniform vec4 u_lightDirection;        // Light direction OR position (WORLD)
uniform vec4 u_viewDirection;         // View direction OR camera position (WORLD)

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
    
    // Blend the two textures to get base diffuse material
    vec3 diffuseMaterial = mix(sandColor.rgb, grassColor.rgb, blendFactor);
    
    // === LIGHTING CALCULATIONS ===
    
    // Normalize the normal vector
    vec4 n = normalize(v_normal);
    
    vec4 s, v;
    
    // Handle both point and directional lights
    if (u_lightDirection.w > 0.5) {
        // Point light: calculate source vector from fragment to light
        s = normalize(u_lightDirection - v_position);
    } else {
        // Directional light: use light direction directly
        s = normalize(u_lightDirection);
    }
    
    // Handle both perspective and orthographic cameras
    if (u_viewDirection.w > 0.5) {
        // Perspective camera: calculate view vector from fragment to camera
        v = normalize(u_viewDirection - v_position);
    } else {
        // Orthographic camera: use view direction directly
        v = normalize(u_viewDirection);
    }
    
    // Calculate lighting components
    vec3 ambient = u_ambientIntensity * diffuseMaterial;
    vec3 diffuse = u_lightIntensity * diffuseMaterial * max(0.0, dot(s, n));
    
    // Combine ambient and diffuse (no specular for terrain)
    vec3 finalColor = ambient + diffuse;
    
    // Output the final lit color
    o_colour = vec4(finalColor, 1.0);
}