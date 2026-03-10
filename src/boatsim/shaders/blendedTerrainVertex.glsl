#version 410

in vec4 a_position;	// vertex position as a homogeneous 3D point (x,y,z,1) in model space 
in vec2 a_texCoord; // texture coordinates (u,v)

uniform mat4 u_mvpMatrix;     // MODEL -> NDC

out vec2 v_texCoord;          // UV coordinates to pass to fragment shader
out float v_worldHeight;      // World height (Y coordinate) for blending

void main() {
    gl_Position = u_mvpMatrix * a_position;
    v_texCoord = a_texCoord;
    v_worldHeight = a_position.y;  // Pass world height to fragment shader
}