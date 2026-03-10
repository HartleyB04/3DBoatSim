#version 410

in vec4 v_worldPosition;
in vec4 v_normal;
in vec2 v_surfaceCoord;
in float v_time;

// Lighting uniforms
uniform vec3 u_lightIntensity;        // source intensity (RGB)
uniform vec3 u_ambientIntensity;      // ambient intensity (RGB)
uniform vec4 u_lightDirection;        // light direction OR position (WORLD)
uniform vec4 u_viewDirection;         // view direction OR camera position (WORLD)

// Water material properties
uniform vec4 u_colour;                // Base water color
uniform vec3 u_specularMaterial;      // Specular material coefficients (RGB)
uniform float u_specularity;          // Specularity constant

layout(location = 0) out vec4 o_colour;

// Ripple parameters
const float RIPPLE_FREQUENCY = 5.0;
const float RIPPLE_SPEED = 10.0;
const float NORMAL_STRENGTH = 0.05;

// Fresnel effect parameters
const float MIN_ALPHA = 0.30;
const float MAX_ALPHA = 0.99;

vec3 calculateRippleNormal() {
    // Use surface coordinates for ripple calculation
    vec2 pos = v_surfaceCoord * RIPPLE_FREQUENCY;
    
    // Create multiple ripple waves
    float time = v_time * RIPPLE_SPEED;
    
    // Primary ripple wave
    float wave1 = sin(pos.x + pos.y + time);
    float wave2 = sin(pos.x - pos.y * 0.7 + time * 1.3);
    float wave3 = cos(pos.x * 1.1 + pos.y * 0.9 + time * 0.8);
    
    // Combine waves
    float height = wave1 + wave2 * 0.5 + wave3 * 0.3;
    
    // Calculate gradient using finite differences
    float epsilon = 0.01;
    
    // Sample neighboring points
    float heightX = sin((pos.x + epsilon) + pos.y + time) + 
                   sin((pos.x + epsilon) - pos.y * 0.7 + time * 1.3) * 0.5 + 
                   cos((pos.x + epsilon) * 1.1 + pos.y * 0.9 + time * 0.8) * 0.3;
                   
    float heightY = sin(pos.x + (pos.y + epsilon) + time) + 
                   sin(pos.x - (pos.y + epsilon) * 0.7 + time * 1.3) * 0.5 + 
                   cos(pos.x * 1.1 + (pos.y + epsilon) * 0.9 + time * 0.8) * 0.3;
    
    // Calculate partial derivatives
    float dhdx = (heightX - height) / epsilon;
    float dhdy = (heightY - height) / epsilon;
    
    // Create perturbed normal
    vec3 normal = normalize(vec3(-dhdx * NORMAL_STRENGTH, 1.0, -dhdy * NORMAL_STRENGTH));
    
    return normal;
}

float calculateFresnelEffect(vec3 viewDir, vec3 normal) {
    // Calculate the dot product between view direction and normal
    float vDotN = dot(normalize(viewDir), normalize(normal));
    
    // Apply the Fresnel equation
    float fresnel = max(0.0, 1.0 - abs(vDotN));
    fresnel = pow(fresnel, 0.5); // Enhance the effect
    
    // Interpolate between min and max alpha values
    return mix(MIN_ALPHA, MAX_ALPHA, fresnel);
}

void main() {
    // Calculate ripple normal
    vec3 rippleNormal = calculateRippleNormal();
    vec4 n = vec4(rippleNormal, 0.0);
    
    // === LIGHTING CALCULATIONS ===
    
    vec4 s, v;
    
    // Handle both point and directional lights
    if (u_lightDirection.w > 0.5) {
        // Point light: calculate source vector from fragment to light
        s = normalize(u_lightDirection - v_worldPosition);
    } else {
        // Directional light: use light direction directly
        s = normalize(u_lightDirection);
    }
    
    // Handle both perspective and orthographic cameras
    if (u_viewDirection.w > 0.5) {
        // Perspective camera: calculate view vector from fragment to camera
        v = normalize(u_viewDirection - v_worldPosition);
    } else {
        // Orthographic camera: use view direction directly
        v = normalize(u_viewDirection);
    }
    
    // Base water material (diffuse)
    vec3 diffuseMaterial = u_colour.rgb;
    
    // Calculate lighting components
    vec3 ambient = u_ambientIntensity * diffuseMaterial;
    vec3 diffuse = u_lightIntensity * diffuseMaterial * max(0.0, dot(s, n));
    
    // Calculate specular lighting
    vec3 specular = vec3(0.0);
    if (dot(s, n) > 0.0) {
        vec4 r = reflect(-s, n);
        specular = u_lightIntensity * u_specularMaterial * pow(max(0.0, dot(r, v)), u_specularity);
    }
    
    // Combine all lighting components
    vec3 litColor = ambient + diffuse + specular;
    
    // Calculate Fresnel effect for transparency
    vec3 viewDir = v.xyz;
    float fresnelAlpha = calculateFresnelEffect(viewDir, rippleNormal);
    
    // Output with Fresnel-based transparency
    o_colour = vec4(litColor, fresnelAlpha);
}