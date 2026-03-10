#version 410

uniform vec3 u_lightIntensity;        // source intensity (RGB)
uniform vec3 u_ambientIntensity;      // ambient intensity (RGB)

uniform vec4 u_lightDirection;        // light direction OR position (WORLD)
uniform vec4 u_viewDirection;         // view direction OR camera position (WORLD)

uniform sampler2D u_texture;         // diffuse texture

in vec4 v_normal;                     // interpolated surface normal (WORLD)
in vec4 v_position;                   // interpolated fragment position (WORLD)
in vec2 v_texCoord;                   // interpolated texture coordinates

layout(location = 0) out vec4 o_colour;

void main() {
    // normalize the vectors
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
    
    // Sample the diffuse texture
    vec3 diffuseMaterial = texture(u_texture, v_texCoord).rgb;
    
    // Calculate lighting components
    vec3 ambient = u_ambientIntensity * diffuseMaterial;
    vec3 diffuse = u_lightIntensity * diffuseMaterial * max(0.0, dot(s, n));
    
    // Combine ambient and diffuse (no specular for boat)
    vec3 finalColor = ambient + diffuse;
    
    o_colour = vec4(finalColor, 1.0);
}