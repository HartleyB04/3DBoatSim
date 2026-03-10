package boatsim.cameras;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import boatsim.scenceobjects.Boat;
import comp3170.InputManager;
import comp3170.SceneObject;

import static org.lwjgl.glfw.GLFW.*;
import static comp3170.Math.TAU;

/**
 * Third-person perspective camera that follows a boat.
 * 
 * Camera Position Calculation:
 * The camera maintains a spherical coordinate system around the boat:
 * - Yaw (θ): horizontal rotation around the boat (0° = behind boat, 90° = right side)
 * - Pitch (φ): vertical angle (-90° = directly below, +90° = directly above)
 * - Distance (r): radial distance from boat center
 * 
 * World position is calculated as:
 * x = boat.x + r * cos(φ) * sin(θ)
 * y = boat.y + r * sin(φ)
 * z = boat.z + r * cos(φ) * cos(θ)
 */
public class PerspectiveCamera extends SceneObject {
    
    // Camera control parameters
    private static final float YAW_SPEED = TAU / 4;        // 90 degrees per second
    private static final float PITCH_SPEED = TAU / 4;      // 90 degrees per second
    private static final float DOLLY_SPEED = 10.0f;        // 10 meters per second
    private static final float ZOOM_SPEED = TAU / 8;       // 45 degrees per second
    
    // Camera limits - FIXED: More reasonable pitch limits
    private static final float MIN_DISTANCE = 3.0f;        // Minimum distance from boat
    private static final float MAX_DISTANCE = 50.0f;       // Maximum distance from boat
    private static final float MIN_PITCH = -(float)(TAU / 4) + 0.1f; // -89 degrees (almost straight down)
    private static final float MAX_PITCH = (float)(TAU / 4) - 0.1f;  // +89 degrees (almost straight up)
    private static final float MIN_FOV = (float)(TAU / 12);   // 30 degrees
    private static final float MAX_FOV = (float)(TAU / 3);    // 120 degrees
    
    // Initial camera settings
    private static final float INITIAL_DISTANCE = 8.0f;    // Start 8 meters from boat
    private static final float INITIAL_PITCH = 0.2f;       // Slightly above boat level
    private static final float INITIAL_YAW = 0.0f;         // Start behind the boat
    private static final float INITIAL_FOV = (float)(TAU / 6); // 60 degrees
    
    // Projection parameters
    private static final float NEAR_PLANE = 0.1f;          // 10cm near plane
    private static final float FAR_PLANE = 200.0f;         // 200m far plane
    
    // Camera state
    private float yaw = INITIAL_YAW;           // Horizontal rotation around boat (radians)
    private float pitch = INITIAL_PITCH;       // Vertical angle (radians)
    private float distance = INITIAL_DISTANCE; // Distance from boat center
    private float fieldOfView = INITIAL_FOV;   // Field of view angle (radians)
    private float aspectRatio = 1.0f;          // Window aspect ratio
    
    // Reference to the boat we're following
    private Boat boat;
    
    // Matrices for rendering
    private Matrix4f viewMatrix = new Matrix4f();
    private Matrix4f projectionMatrix = new Matrix4f();
    private Vector3f cameraPosition = new Vector3f();
    private Vector3f boatPosition = new Vector3f();
    
    public PerspectiveCamera(Boat boat) {
        this.boat = boat;
        System.out.println("PerspectiveCamera initialized:");
        System.out.println("  Initial distance: " + distance + "m");
        System.out.println("  Initial pitch: " + Math.toDegrees(pitch) + "°");
        System.out.println("  Initial yaw: " + Math.toDegrees(yaw) + "°");
        System.out.println("  Initial FOV: " + Math.toDegrees(fieldOfView) + "°");
        System.out.println("  Pitch range: " + Math.toDegrees(MIN_PITCH) + "° to " + Math.toDegrees(MAX_PITCH) + "°");
        System.out.println("Controls:");
        System.out.println("  Arrow Keys: Yaw/Pitch camera");
        System.out.println("  Page Up/Down: Dolly in/out");
        System.out.println("  Comma/Period: Zoom in/out (FOV)");
    }
    
    public void update(InputManager input, float deltaTime) {
        // Handle yaw (left/right rotation around boat)
        if (input.isKeyDown(GLFW_KEY_LEFT)) {
            yaw -= YAW_SPEED * deltaTime;
        }
        if (input.isKeyDown(GLFW_KEY_RIGHT)) {
            yaw += YAW_SPEED * deltaTime;
        }
        
        // Handle pitch (up/down rotation)
        if (input.isKeyDown(GLFW_KEY_UP)) {
            pitch += PITCH_SPEED * deltaTime;
        }
        if (input.isKeyDown(GLFW_KEY_DOWN)) {
            pitch -= PITCH_SPEED * deltaTime;
        }
        
        // Clamp pitch to valid range - this prevents the camera flip bug
        pitch = Math.max(MIN_PITCH, Math.min(MAX_PITCH, pitch));
        
        // Handle distance (dolly in/out)
        if (input.isKeyDown(GLFW_KEY_PAGE_UP)) {
            distance -= DOLLY_SPEED * deltaTime;
        }
        if (input.isKeyDown(GLFW_KEY_PAGE_DOWN)) {
            distance += DOLLY_SPEED * deltaTime;
        }
        
        // Clamp distance to valid range
        distance = Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, distance));
        
        // Handle field of view (zoom in/out)
        if (input.isKeyDown(GLFW_KEY_COMMA)) {
            fieldOfView -= ZOOM_SPEED * deltaTime;
        }
        if (input.isKeyDown(GLFW_KEY_PERIOD)) {
            fieldOfView += ZOOM_SPEED * deltaTime;
        }
        
        // Clamp field of view to valid range
        fieldOfView = Math.max(MIN_FOV, Math.min(MAX_FOV, fieldOfView));
        
        // Keep yaw in [0, 2π] range for consistency
        while (yaw < 0) yaw += TAU;
        while (yaw >= TAU) yaw -= TAU;
    }
    
    
    // Calculate the camera's world position based on spherical coordinates
    private void calculateCameraPosition() {
        // Get boat's current position
        boatPosition.set(boat.getX(), boat.getY(), boat.getZ());
        
        // Calculate camera position using spherical coordinates
        // Proper spherical coordinate conversion
        // Standard spherical coordinates: (r, θ, φ) where θ is azimuth, φ is elevation
        float cosP = (float)Math.cos(pitch);
        float sinP = (float)Math.sin(pitch);
        float cosY = (float)Math.cos(yaw);
        float sinY = (float)Math.sin(yaw);
        
        // Position relative to boat
        float x = distance * cosP * sinY;   // X increases to the right
        float y = distance * sinP;          // Y increases upward
        float z = distance * cosP * cosY;   // Z increases backward (behind boat when yaw=0)
        
        // Add boat's position to get world coordinates
        cameraPosition.set(boatPosition.x + x, boatPosition.y + y, boatPosition.z + z);
    }
    
    // Get the view matrix for this camera.
    public Matrix4f getViewMatrix(Matrix4f dest) {
        calculateCameraPosition();
        
        // Create view matrix: camera looks at boat position
        dest.setLookAt(
            cameraPosition.x, cameraPosition.y, cameraPosition.z,  // Camera position
            boatPosition.x, boatPosition.y, boatPosition.z,        // Look at boat
            0.0f, 1.0f, 0.0f                                       // Up vector (Y is up)
        );
        
        return dest;
    }
    
    // Get the projection matrix for this camera.
    public Matrix4f getProjectionMatrix(Matrix4f dest) {
        dest.setPerspective(fieldOfView, aspectRatio, NEAR_PLANE, FAR_PLANE);
        return dest;
    }
    
    // Get the camera's world position (useful for lighting calculations).
    public Vector4f getViewVector(Vector4f dest) {
        calculateCameraPosition();
        return dest.set(cameraPosition.x, cameraPosition.y, cameraPosition.z, 1.0f);
    }
    
    // Update the camera's aspect ratio when the window is resized.
    public void setAspectRatio(float aspectRatio) {
        this.aspectRatio = aspectRatio;
    }
    
    // Get the current camera position in world space.
    public Vector3f getCameraPosition() {
        calculateCameraPosition();
        return new Vector3f(cameraPosition);
    }
    
    // Get the boat position that the camera is following.
    public Vector3f getTargetPosition() {
        return new Vector3f(boatPosition.set(boat.getX(), boat.getY(), boat.getZ()));
    }
    
    // Getters for debugging and UI
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public float getDistance() { return distance; }
    public float getFieldOfView() { return fieldOfView; }
    public float getYawDegrees() { return (float)Math.toDegrees(yaw); }
    public float getPitchDegrees() { return (float)Math.toDegrees(pitch); }
    public float getFieldOfViewDegrees() { return (float)Math.toDegrees(fieldOfView); }
}