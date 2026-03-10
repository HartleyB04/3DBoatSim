#version 410

in vec2 v_texCoord;  // UV coordinates from vertex shader

layout(location = 0) out vec4 o_colour;

void main() {
    // Wrap UV coordinates using mod operator for values outside [0,1]
    vec2 wrappedUV = mod(v_texCoord, 1.0);
    
    // Map UV coordinates to RGB: (r,g,b) = (u,v,0)
    o_colour = vec4(wrappedUV.x, wrappedUV.y, 0.0, 1.0);
}