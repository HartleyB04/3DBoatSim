#version 410

in vec3 v_worldNormal;  // Normal in world coordinates from vertex shader

layout(location = 0) out vec4 o_colour;

void main() {
    // Convert normal from [-1,1] range to [0,1] range for RGB display
    // (r,g,b) = (n_x, n_y, n_z) mapped to [0,1]
    vec3 normalColor = (v_worldNormal + 1.0) * 0.5;
    
    o_colour = vec4(normalColor, 1.0);
}