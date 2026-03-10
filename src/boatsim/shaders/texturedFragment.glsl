#version 410

in vec2 v_texCoord;  // UV coordinates from vertex shader

uniform sampler2D u_texture;  // Texture sampler

layout(location = 0) out vec4 o_colour;

void main() {
    // Sample the texture at the given UV coordinates
    vec4 textureColor = texture(u_texture, v_texCoord);
    
    // Output the texture color
    o_colour = textureColor;
}