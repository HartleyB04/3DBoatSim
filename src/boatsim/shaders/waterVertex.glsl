#version 410

in vec4 a_position;	// vertex position as a homogeneous 3D point (x,y,z,1) in model space 

uniform mat4 u_mvpMatrix;     // MODEL -> NDC

out vec4 v_worldPosition;     // World position for ripple calculation
out vec2 v_surfaceCoord;      // Surface coordinates (X,Z) for ripple sampling
out float v_time;             // Time for animation

uniform float u_time;         // Current time in seconds

void main() {
    gl_Position = u_mvpMatrix * a_position;
    
    // Pass world position to fragment shader
    v_worldPosition = a_position;
    
    // Use X,Z coordinates as surface coordinates for ripple calculation
    v_surfaceCoord = a_position.xz;
    
    // Pass time to fragment shader for animation
    v_time = u_time;
}