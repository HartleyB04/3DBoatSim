package boatsim;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import boatsim.cameras.PerspectiveCamera;
import boatsim.light.DirectionalLight;
import boatsim.scenceobjects.Boat;
import boatsim.scenceobjects.HeightMap;
import boatsim.scenceobjects.Water;
import comp3170.InputManager;
import comp3170.SceneObject;

import static org.lwjgl.opengl.GL11.*;

public class Scene extends SceneObject {

	private Boat boat;
	private HeightMap map;
	private Water water;
	private PerspectiveCamera camera;
	
	// Lighting
	private DirectionalLight sunLight;
	
	// Matrices for rendering
	private Matrix4f viewMatrix = new Matrix4f();
	private Matrix4f projectionMatrix = new Matrix4f();
	private Matrix4f mvpMatrix = new Matrix4f();
	
	// Debug mode flags
	private boolean wireframeMode = false;
	private boolean normalDebugMode = false;
	private boolean uvDebugMode = false;
	private boolean dayTime = true;
	
	// Sky colors for day/night
	private Vector3f daySkyColor = new Vector3f(0.5f, 0.8f, 1.0f);   // Light blue
	private Vector3f nightSkyColor = new Vector3f(0.0f, 0.0f, 0.0f); // Black

	public Scene() {
		boat = new Boat();
		boat.setParent(this);
		
		map = new HeightMap();
		map.setParent(this);
		
		water = new Water();
		water.setParent(this);
		
		// Create camera that follows the boat
		camera = new PerspectiveCamera(boat);
		camera.setParent(this);
		
		// Set camera reference in water for Fresnel effect
		water.setCamera(camera);
		
		// Create directional light (sun) for day mode
		sunLight = new DirectionalLight();
		sunLight.setParent(this);
		
		// Set initial sky color to day
		updateSkyColour();
		
		System.out.println("Scene initialized with perspective camera following boat");
		System.out.println("Scene objects: Boat, HeightMap, Water (with Fresnel effect)");
		System.out.println("Lighting: DirectionalLight (Sun) for day mode");
	}
	
	public void update(float deltaTime, InputManager input) {
		// Update boat (this will animate the fan and handle boat movement)
		boat.update(deltaTime);
		
		// Update camera (handles camera controls)
		camera.update(input, deltaTime);
		
		// update water 
		water.update(deltaTime);
		
		// Update lighting based on current mode
		if (dayTime) {
			// Update sun light (handles [ and ] key input for sun rotation)
			sunLight.update(input, deltaTime);
		}
		// TODO: Add point light update for night mode 
	}
	
	/**
	 * Update the camera's aspect ratio when the window is resized.
	 */
	public void resize(int width, int height) {
		if (height > 0) {
			float aspectRatio = (float)width / (float)height;
			camera.setAspectRatio(aspectRatio);
			System.out.println("Camera aspect ratio updated: " + aspectRatio);
		}
	}
	
	public void toggleWireframeMode() {
		wireframeMode = !wireframeMode;
		System.out.println("Wireframe mode: " + (wireframeMode ? "ON" : "OFF"));
	}
	
	public void enableNormalDebugMode() {
		normalDebugMode = true;
		uvDebugMode = false;
		wireframeMode = false;
		System.out.println("Normal debug mode: ON (normals as RGB colors)");
	}
	
	public void enableUVDebugMode() {
		uvDebugMode = true;
		normalDebugMode = false;
		wireframeMode = false;
		System.out.println("UV debug mode: ON (UVs as red/green colors)");
	}
	
	public void disableNormalDebugMode() {
		normalDebugMode = false;
		uvDebugMode = false;
		System.out.println("Debug modes: OFF (normal rendering with Fresnel effect)");
	}
	
	// Boat movement methods
	public void moveBoatForward(float deltaTime) {
		boat.moveForward(deltaTime);
	}
	
	public void moveBoatBackward(float deltaTime) {
		boat.moveBackward(deltaTime);
	}
	
	public void turnBoatLeft(float deltaTime) {
		boat.turnLeft(deltaTime);
	}
	
	public void turnBoatRight(float deltaTime) {
		boat.turnRight(deltaTime);
	}
	
	public void switchTime() {
		if (dayTime == true) {
			dayTime = false;
			System.out.println("It is now Night Time");
		} else {
			dayTime = true;
			System.out.println("It is now Day Time");
		}
		updateSkyColour();
	}
	
	public void updateSkyColour() {
		if (dayTime) {
			glClearColor(daySkyColor.x, daySkyColor.y, daySkyColor.z, 1.0f);
		} else {
			glClearColor(nightSkyColor.x, nightSkyColor.y, nightSkyColor.z, 1.0f);
		}
	}
	
	@Override
	public void draw(Matrix4f parentMatrix) {
		// Get camera matrices
		camera.getViewMatrix(viewMatrix);
		camera.getProjectionMatrix(projectionMatrix);
		
		// Create MVP matrix: Projection * View * Model
		// Note: parentMatrix should be identity from Assignment3.draw()
		mvpMatrix.set(projectionMatrix).mul(viewMatrix).mul(parentMatrix);
		
		// Prepare lighting data for objects
		Vector4f lightDirection = new Vector4f();
		Vector4f viewDirection = new Vector4f();
		Vector3f lightIntensity = new Vector3f();
		Vector3f ambientIntensity = new Vector3f();

		if (dayTime) {
			// Day mode: Use directional light (sun)
			sunLight.getSourceVector(lightDirection);
			sunLight.getIntensity(lightIntensity);
			sunLight.getAmbient(ambientIntensity);
			
			// For directional light, view direction is camera direction (not position)
			camera.getViewVector(viewDirection); // This gives camera position, in world space
		} else {
			// Night mode: Use point light (boat lamp)
			// TODO: Implement point light for night mode
			lightDirection.set(0, -1, 0, 1); // Placeholder: point light at origin
			lightIntensity.set(1, 1, 0);     // Yellow light
			ambientIntensity.set(0.1f, 0.1f, 0.1f); // Very low ambient
			camera.getViewVector(viewDirection); // Camera position for point light
		}

		// Draw terrain first (back-to-front for transparency)
		map.setWireframeMode(wireframeMode);
		map.setNormalDebugMode(normalDebugMode);
		map.setUVDebugMode(uvDebugMode);
		// Pass lighting data to terrain
		map.drawWithLighting(mvpMatrix, lightDirection, viewDirection, lightIntensity, ambientIntensity);
		
		// Draw boat second (on top)
		boat.setWireframeMode(wireframeMode);
		boat.setNormalDebugMode(normalDebugMode);
		boat.setUVDebugMode(uvDebugMode);
		// Pass lighting data to boat
		boat.drawWithLighting(mvpMatrix, lightDirection, viewDirection, lightIntensity, ambientIntensity);
		
		// Draw water last (semi-transparent with Fresnel effect)
		water.setWireframeMode(wireframeMode);
		water.setNormalDebugMode(normalDebugMode);
		water.setUVDebugMode(uvDebugMode);
		// Pass lighting data to water (this will add specular lighting)
		water.drawWithLighting(mvpMatrix, lightDirection, viewDirection, lightIntensity, ambientIntensity);
				
	}
	
	// Getters for debugging
	public boolean isWireframeMode() {
		return wireframeMode;
	}
	
	public PerspectiveCamera getCamera() {
		return camera;
	}
	
	public Boat getBoat() {
		return boat;
	}
	
	public boolean isDayTime() {
		return dayTime;
	}
	
	public DirectionalLight getSunlight() {
		return sunLight;
	}
}