#version 410

in vec2 v_texCoord;  // UV coordinates from vertex shader

uniform sampler2D u_texture;  // Texture sampler

layout(location = 0) out vec4 o_colour;

void main() {
    // Use mod to wrap UV coordinates for tiling
    // This allows UV coordinates > 1.0 to tile the texture
    vec2 tiledUV = mod(v_texCoord, 1.0);
    
    // Sample the texture at the tiled UV coordinates
    vec4 textureColor = texture(u_texture, tiledUV);
    
    // Output the texture color
    o_colour = textureColor;
}