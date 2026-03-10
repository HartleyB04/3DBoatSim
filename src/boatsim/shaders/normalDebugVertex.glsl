#version 410

in vec4 a_position;	// vertex position as a homogeneous 3D point (x,y,z,1) in model space 
in vec4 a_normal;   // vertex normal as a homogeneous 3D vector (x,y,z,0) in model space

uniform mat4 u_mvpMatrix;     // MODEL -> NDC
uniform mat4 u_normalMatrix;  // Normal transformation matrix (inverse transpose of model matrix)

out vec3 v_worldNormal;       // Normal in world coordinates to pass to fragment shader

void main() {
    gl_Position = u_mvpMatrix * a_position;
    
    // Transform normal to world coordinates using normal matrix
    vec4 worldNormal4 = u_normalMatrix * a_normal;
    v_worldNormal = normalize(worldNormal4.xyz);
}