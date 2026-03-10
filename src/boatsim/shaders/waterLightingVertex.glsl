#version 410

in vec4 a_position;	// vertex position as a homogeneous 3D point (x,y,z,1) in model space 

uniform mat4 u_mvpMatrix;     // MODEL -> NDC
uniform mat4 u_modelMatrix;   // MODEL -> WORLD
uniform mat4 u_normalMatrix;  // MODEL -> WORLD (for normals)

out vec4 v_worldPosition;     // World position for lighting and ripple calculation
out vec4 v_normal;            // Normal in WORLD space for lighting
out vec2 v_surfaceCoord;      // Surface coordinates (X,Z) for ripple sampling
out float v_time;             // Time for animation

uniform float u_time;         // Current time in seconds

void main() {
    gl_Position = u_mvpMatrix * a_position;
    
    // Transform position to world space for lighting
    v_worldPosition = u_modelMatrix * a_position;
    
    // For water, the base normal is always (0,1,0) pointing up
    // We'll calculate ripple normals in the fragment shader
    vec4 baseNormal = vec4(0.0, 1.0, 0.0, 0.0);
    v_normal = u_normalMatrix * baseNormal;
    
    // Use X,Z coordinates as surface coordinates for ripple calculation
    v_surfaceCoord = a_position.xz;
    
    // Pass time to fragment shader for animation
    v_time = u_time;
}