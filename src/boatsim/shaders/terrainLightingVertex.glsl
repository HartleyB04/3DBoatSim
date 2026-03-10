#version 410

in vec4 a_position;	// vertex position as a homogeneous 3D point (x,y,z,1) in model space 
in vec4 a_normal;   // normal vector in 3D homogeneous coordinates (x,y,z,0) in model space
in vec2 a_texCoord; // texture coordinates (u,v)

uniform mat4 u_mvpMatrix;     // MODEL -> NDC
uniform mat4 u_modelMatrix;   // MODEL -> WORLD
uniform mat4 u_normalMatrix;  // MODEL -> WORLD (for normals, without scaling)

out vec2 v_texCoord;          // UV coordinates to pass to fragment shader
out float v_worldHeight;      // World height (Y coordinate) for texture blending
out vec4 v_normal;            // Normal in WORLD space for lighting
out vec4 v_position;          // Position in WORLD space for lighting

void main() {
    gl_Position = u_mvpMatrix * a_position;
    
    // Pass texture coordinates and world height for blending
    v_texCoord = a_texCoord;
    v_worldHeight = a_position.y;  // Assuming terrain has no model transform, so model Y = world Y
    
    // Transform normal and position to world space for lighting calculations
    v_normal = u_normalMatrix * a_normal;
    v_position = u_modelMatrix * a_position;
}