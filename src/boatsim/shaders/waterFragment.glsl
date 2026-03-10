#version 410

in vec4 v_worldPosition;
in vec2 v_surfaceCoord;
in float v_time;

uniform vec4 u_colour;
uniform vec3 u_cameraPosition;    // Camera position for view direction calculation

layout(location = 0) out vec4 o_colour;

// Ripple parameters - made more visible
const float RIPPLE_FREQUENCY = 5.0;    // Lower frequency = larger ripples
const float RIPPLE_SPEED = 10.0;       // Speed of animation
const float NORMAL_STRENGTH = 0.05;    // Stronger normal perturbation

// Fresnel effect parameters - made more extreme for testing
const float MIN_ALPHA = 0.30;   // Very transparent when looking straight down
const float MAX_ALPHA = 0.95;   // Nearly opaque when looking along surface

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
    
    // Apply the Fresnel equation: t = max(0, 1 - |v·n|)
    // abs() ensures we get the angle regardless of direction
    float fresnel = max(0.0, 1.0 - abs(vDotN));
    
    // Debug: Make the effect more pronounced but keeping it so its noticable
    fresnel = pow(fresnel, 0.5); // Enhance the effect
    
    // Interpolate between min and max alpha values
    return mix(MIN_ALPHA, MAX_ALPHA, fresnel);
}

void main() {
    // Calculate ripple normal
    vec3 rippleNormal = calculateRippleNormal();
    
    // Calculate view direction from fragment to camera
    vec3 viewDir = normalize(u_cameraPosition - v_worldPosition.xyz);
    
    // Calculate Fresnel effect
    float fresnelAlpha = calculateFresnelEffect(viewDir, rippleNormal);
    
    // Debug: Visualize the fresnel effect as color for testing
    // Uncomment the next line to see fresnel as red intensity blood moon effect
    // o_colour = vec4(fresnelAlpha, 0.0, 0.0, 1.0); return;
    
    // Light direction (from above and slightly angled)
    vec3 lightDir = normalize(vec3(0.5, 1.0, 0.3));
    
    // Calculate diffuse lighting
    float diffuse = max(0.1, dot(rippleNormal, lightDir));
    
    // Add specular highlight for water shimmer
    vec3 reflectDir = reflect(-lightDir, rippleNormal);
    float specular = pow(max(0.0, dot(viewDir, reflectDir)), 32.0);
    
    // Combine lighting
    vec3 baseColor = u_colour.rgb;
    vec3 finalColor = baseColor * diffuse + vec3(1.0, 1.0, 1.0) * specular * 0.3;
    
    // Output with Fresnel-based transparency
    o_colour = vec4(finalColor, fresnelAlpha);
}