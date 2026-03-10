package boatsim.light;

import static org.lwjgl.glfw.GLFW.*;

import org.joml.Vector3f;
import org.joml.Vector4f;

import comp3170.InputManager;
import comp3170.SceneObject;
import static comp3170.Math.TAU;

 // Directional Light for simulating sunlight in day mode.
 // '[' and ']' keys rotate the sun from east to west
 
public class DirectionalLight extends SceneObject {
    
    // Light properties
    private Vector4f direction = new Vector4f(0.707f, -0.707f, 0.0f, 0.0f); // 45° down, facing south initially
    private Vector3f intensity = new Vector3f(1.0f, 1.0f, 1.0f); // White sunlight
    private Vector3f ambient = new Vector3f(0.5f, 0.5f, 0.5f);   // Moderate ambient for day
    
    // Sun rotation parameters
    private float sunAngle = 0.0f; // Rotation around Y-axis (east-west movement)
    private static final float ROTATION_SPEED = TAU / 8; // 45 degrees per second
    private static final float SUN_ELEVATION = (float)(TAU / 8); // 45 degrees elevation
    
    public DirectionalLight() {
        updateDirection();
        
        System.out.println("DirectionalLight (Sun) created:");
        System.out.println("  Initial direction: " + direction.x + ", " + direction.y + ", " + direction.z);
        System.out.println("  Intensity: White (" + intensity.x + ", " + intensity.y + ", " + intensity.z + ")");
        System.out.println("  Ambient: " + ambient.x + ", " + ambient.y + ", " + ambient.z);
        System.out.println("  Controls: '[' and ']' keys to rotate sun east-west");
    }
    
    /**
     * Update the light based on input (sun rotation)
     */
    public void update(InputManager input, float deltaTime) {
        boolean changed = false;
        
        // Rotate sun east-west with [ and ] keys
        if (input.isKeyDown(GLFW_KEY_LEFT_BRACKET)) {
            sunAngle -= ROTATION_SPEED * deltaTime;
            changed = true;
        }
        if (input.isKeyDown(GLFW_KEY_RIGHT_BRACKET)) {
            sunAngle += ROTATION_SPEED * deltaTime;
            changed = true;
        }
        
        // Keep angle in [0, 2π] range
        while (sunAngle < 0) sunAngle += TAU;
        while (sunAngle >= TAU) sunAngle -= TAU;
        
        if (changed) {
            updateDirection();
        }
    }
    
    // Update the light direction based on current sun angle
    private void updateDirection() {
        // Calculate direction vector from sun angle
        // Sun moves in a horizontal circle at fixed elevation
        float cosAngle = (float)Math.cos(sunAngle);
        float sinAngle = (float)Math.sin(sunAngle);
        float cosElevation = (float)Math.cos(SUN_ELEVATION);
        float sinElevation = (float)Math.sin(SUN_ELEVATION);
        
        // Direction FROM sun TO surface (downward and angled)
        direction.x = cosElevation * sinAngle;  // East-west component
        direction.y = -sinElevation;            // Downward component (negative Y)
        direction.z = cosElevation * cosAngle;  // North-south component
        direction.w = 0.0f;                     // Direction vector (not position)
        
        direction.normalize();
    }
    
    /**
     * Get the light source vector for shader uniforms.
     * For directional lights, this is the direction FROM the light TO the surface.
     * W component = 0 indicates this is a direction vector, not a position.
     */
    public Vector4f getSourceVector(Vector4f dest) {
        return dest.set(direction);
    }
    
    // Get the light intensity (color) for shader uniforms.
    public Vector3f getIntensity(Vector3f dest) {
        return dest.set(intensity);
    }
    
    // Get the ambient light intensity for shader uniforms.
    public Vector3f getAmbient(Vector3f dest) {
        return dest.set(ambient);
    }
    
    // Set the light intensity (useful for day/night transitions)
    public void setIntensity(float r, float g, float b) {
        intensity.set(r, g, b);
    }
    
    // Set the ambient light intensity (useful for day/night transitions)
    public void setAmbient(float r, float g, float b) {
        ambient.set(r, g, b);
    }
    
    // Get current sun angle in degrees (for debugging)
    public float getSunAngleDegrees() {
        return (float)Math.toDegrees(sunAngle);
    }
    
    // Set sun angle directly (useful for initialization)
    public void setSunAngle(float angleRadians) {
        this.sunAngle = angleRadians;
        updateDirection();
    }
    
    @Override
    public void draw(org.joml.Matrix4f parentMatrix) {
    }
}