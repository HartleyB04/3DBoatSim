package boatsim.scenceobjects;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;

import java.io.FileNotFoundException;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import boatsim.TextureManager;
import boatsim.models.MeshData;
import boatsim.models.MeshData.Mesh;
import comp3170.GLBuffers;
import comp3170.SceneObject;
import comp3170.Shader;
import comp3170.ShaderLibrary;
import comp3170.TextureLibrary;

public class Boat extends SceneObject {

	private static final String OBJ_FILE = "src/boatsim/models/boat.obj";
	private static final String BOAT_TEXTURE = "boat.png";
	
	// Mesh data for the three submeshes
	private Mesh boatMesh;
	private Mesh fanMesh;
	private Mesh lanternMesh;
	
	// OpenGL buffers for boat submesh
	private int boatVertexBuffer;
	private int boatIndexBuffer;
	private int boatNormalBuffer;
	private int boatUVBuffer;
	
	// OpenGL buffers for fan submesh
	private int fanVertexBuffer;
	private int fanIndexBuffer;
	private int fanNormalBuffer;
	private int fanUVBuffer;
	
	// OpenGL buffers for lantern submesh
	private int lanternVertexBuffer;
	private int lanternIndexBuffer;
	private int lanternNormalBuffer;
	private int lanternUVBuffer;
	
	// Shaders
	private Shader shader;
	private Shader texturedShader;
	private Shader normalDebugShader;
	private Shader uvDebugShader;
	private Shader boatLightingShader;
	
	// Texture
	private int boatTexture;
	
	// Debug mode flags
	private boolean wireframeMode = false;
	private boolean normalDebugMode = false;
	private boolean uvDebugMode = false;
	
	// Boat position and orientation
	private float boatX = 0.0f;  // Center of map (X)
	private float boatY = 19.8f; // Slightly below water level so hull is partially submerged
	private float boatZ = 0.0f;  // Center of map (Z)
	private float boatRotationY = 0f; // Boat's heading (rotation around Y axis)
	
	// Movement parameters
	private static final float MOVE_SPEED = 10.0f; // meters per second
	private static final float TURN_SPEED = 90.0f; // degrees per second
	
	// Fan animation
	private float fanRotation = 0.0f; // Current rotation angle in degrees
	private static final float FAN_SPEED = 360.0f; // Degrees per second (1 full rotation/second)
	
	public Boat() {
		// Load the boat OBJ file
		MeshData data = null;
		
		try {
			data = new MeshData(OBJ_FILE);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} 

		// Access all three submeshes:
		boatMesh = data.getMesh("boat");
		fanMesh = data.getMesh("fan");
		lanternMesh = data.getMesh("lantern");
		
		// Create buffers for boat submesh
		boatVertexBuffer = GLBuffers.createBuffer(boatMesh.vertices);
		boatIndexBuffer = GLBuffers.createIndexBuffer(boatMesh.indices);
		boatNormalBuffer = GLBuffers.createBuffer(boatMesh.normals);
		boatUVBuffer = GLBuffers.createBuffer(boatMesh.uvs);
		
		// Create buffers for fan submesh
		fanVertexBuffer = GLBuffers.createBuffer(fanMesh.vertices);
		fanIndexBuffer = GLBuffers.createIndexBuffer(fanMesh.indices);
		fanNormalBuffer = GLBuffers.createBuffer(fanMesh.normals);
		fanUVBuffer = GLBuffers.createBuffer(fanMesh.uvs);
		
		// Create buffers for lantern submesh
		lanternVertexBuffer = GLBuffers.createBuffer(lanternMesh.vertices);
		lanternIndexBuffer = GLBuffers.createIndexBuffer(lanternMesh.indices);
		lanternNormalBuffer = GLBuffers.createBuffer(lanternMesh.normals);
		lanternUVBuffer = GLBuffers.createBuffer(lanternMesh.uvs);
		
		// Load shaders
		shader = ShaderLibrary.instance.compileShader("simpleVertex.glsl", "simpleFragment.glsl");
		texturedShader = ShaderLibrary.instance.compileShader("texturedVertex.glsl", "texturedFragment.glsl");
		normalDebugShader = ShaderLibrary.instance.compileShader("normalDebugVertex.glsl", "normalDebugFragment.glsl");
		uvDebugShader = ShaderLibrary.instance.compileShader("uvDebugVertex.glsl", "uvDebugFragment.glsl");
		boatLightingShader = ShaderLibrary.instance.compileShader("boatLightingVertex.glsl", "boatLightingFragment.glsl");
		
		// Load boat texture
		try {
			boatTexture = TextureLibrary.instance.loadTexture(BOAT_TEXTURE);
			// Configure for non-tiling (clamp to edge)
			TextureManager.configureClampTexture(boatTexture);
		} catch (Exception e) {
			System.err.println("Could not load boat texture: " + BOAT_TEXTURE);
			e.printStackTrace();
		}
		
		// Debug: Confirm world space setup
		System.out.println("Boat initialized at world position: (" + boatX + ", " + boatY + ", " + boatZ + ") meters");
		System.out.println("Boat texture loaded: " + BOAT_TEXTURE);
		System.out.println("Boat positioned at center of map(not at center because its inside a cliff), sitting on water (water level = 20m)");
		System.out.println("World space: Y-axis = UP, X-axis = RIGHT, Z-axis = FORWARD");
		System.out.println("1 world unit = 1 meter");
	}
	
	public void update(float deltaTime) {
		// Update fan rotation
		fanRotation += FAN_SPEED * deltaTime;
		
		// Keep rotation in [0, 360) range
		if (fanRotation >= 360.0f) {
			fanRotation -= 360.0f;
		}
	}
	
	// Movement methods for WASD controls
	public void moveForward(float deltaTime) {
		// Move in the direction the boat is facing
		float radians = (float) Math.toRadians(boatRotationY);
		boatX += MOVE_SPEED * deltaTime * Math.sin(radians);
		boatZ += MOVE_SPEED * deltaTime * Math.cos(radians);
		// System.out.println("Boat moved forward to: (" + boatX + ", " + boatY + ", " + boatZ + ")");
	}
	
	public void moveBackward(float deltaTime) {
		// Move opposite to the direction the boat is facing
		float radians = (float) Math.toRadians(boatRotationY);
		boatX -= MOVE_SPEED * deltaTime * Math.sin(radians);
		boatZ -= MOVE_SPEED * deltaTime * Math.cos(radians);
		// System.out.println("Boat moved backward to: (" + boatX + ", " + boatY + ", " + boatZ + ")");
	}
	
	public void turnLeft(float deltaTime) {
		boatRotationY -= TURN_SPEED * deltaTime;
		// Keep rotation in [0, 360) range
		if (boatRotationY < 0) {
			boatRotationY += 360.0f;
		}
		// System.out.println("Boat turned left, rotation: " + boatRotationY + " degrees");
	}
	
	public void turnRight(float deltaTime) {
		boatRotationY += TURN_SPEED * deltaTime;
		// Keep rotation in [0, 360) range
		if (boatRotationY >= 360.0f) {
			boatRotationY -= 360.0f;
		}
		// System.out.println("Boat turned right, rotation: " + boatRotationY + " degrees");
	}
	
	// Getters for boat position (useful for camera following)
	public float getX() { return boatX; }
	public float getY() { return boatY; }
	public float getZ() { return boatZ; }
	public float getRotationY() { return boatRotationY; }

	// Original draw method (for backward compatibility with debug modes)
	@Override
	public void draw(Matrix4f parentMatrix) {
		// Call the new draw method with default/placeholder lighting
		Vector4f defaultLight = new Vector4f(0, -1, 0, 0); // Light from above
		Vector4f defaultView = new Vector4f(0, 0, 1, 0);   // View towards +Z
		Vector3f defaultIntensity = new Vector3f(1, 1, 1); // White light
		Vector3f defaultAmbient = new Vector3f(0.2f, 0.2f, 0.2f); // Gray ambient
		
		drawWithLighting(parentMatrix, defaultLight, defaultView, defaultIntensity, defaultAmbient);
	}
	
	// Draw method that accepts lighting parameters
	public void drawWithLighting(Matrix4f parentMatrix, Vector4f lightDirection, Vector4f viewDirection,
	                           Vector3f lightIntensity, Vector3f ambientIntensity) {
		if (shader == null) return;
		
		// Create the model matrix with boat's position and rotation
		Matrix4f modelMatrix = new Matrix4f();
		modelMatrix.translate(boatX, boatY, boatZ);  // Apply boat position
		modelMatrix.rotateY((float)Math.toRadians(boatRotationY));  // Apply boat rotation
		
		// Combine with parent matrix (which includes camera view and projection)
		Matrix4f mvp = new Matrix4f(parentMatrix);
		mvp.mul(modelMatrix);
		
		// Create normal matrix (inverse transpose of model matrix)
		Matrix4f normalMatrix = new Matrix4f();
		modelMatrix.invert(normalMatrix).transpose();
		
		// Choose shader based on debug mode
		Shader currentShader;
		if (normalDebugMode) {
			currentShader = normalDebugShader;
		} else if (uvDebugMode) {
			currentShader = uvDebugShader;
		} else {
			currentShader = boatLightingShader;  // Use lighting shader for normal rendering
		}
		currentShader.enable();

		// Set basic uniforms
		currentShader.setUniform("u_mvpMatrix", mvp);
		
		if (normalDebugMode) {
			// Normal debug mode - only set uniforms that this shader expects
			currentShader.setUniform("u_normalMatrix", normalMatrix);
		} else if (uvDebugMode) {
			// UV debug mode - no extra uniforms needed
		} else {
			// Lighting mode - set all lighting uniforms
			currentShader.setUniform("u_modelMatrix", modelMatrix);
			currentShader.setUniform("u_normalMatrix", normalMatrix);
			
			// Set lighting uniforms
			currentShader.setUniform("u_lightIntensity", lightIntensity);
			currentShader.setUniform("u_ambientIntensity", ambientIntensity);
			currentShader.setUniform("u_lightDirection", lightDirection);
			currentShader.setUniform("u_viewDirection", viewDirection);
			
			// Bind boat texture
			glActiveTexture(GL_TEXTURE0);
			glBindTexture(GL_TEXTURE_2D, boatTexture);
			currentShader.setUniform("u_texture", 0);
		}
		
		// Set wireframe mode if enabled
		if (wireframeMode) {
			glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
		} else {
			// Explicitly ensure we're in fill mode
			glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
		}
		
		// Draw all three submeshes
		drawSubmesh(currentShader, mvp, modelMatrix, normalMatrix, boatVertexBuffer, boatIndexBuffer, boatNormalBuffer, boatUVBuffer, boatMesh.indices.length, "boat hull", false);
		drawSubmesh(currentShader, mvp, modelMatrix, normalMatrix, fanVertexBuffer, fanIndexBuffer, fanNormalBuffer, fanUVBuffer, fanMesh.indices.length, "fan", true);
		drawSubmesh(currentShader, mvp, modelMatrix, normalMatrix, lanternVertexBuffer, lanternIndexBuffer, lanternNormalBuffer, lanternUVBuffer, lanternMesh.indices.length, "lantern", false);
	}
	
	private void drawSubmesh(Shader shader, Matrix4f baseMvp, Matrix4f baseModelMatrix, Matrix4f baseNormalMatrix, int vertexBuffer, int indexBuffer, int normalBuffer, int uvBuffer, int indexCount, String name, boolean isFan) {
		Matrix4f mvp = new Matrix4f(baseMvp);
		Matrix4f modelMatrix = new Matrix4f(baseModelMatrix);
		Matrix4f normalMatrix = new Matrix4f(baseNormalMatrix);
		
		// Apply fan rotation if this is the fan submesh
		if (isFan) {
			// Fan center in model coordinates
			float fanCenterX = 0.0f;
			float fanCenterY = 1.252717393f;
			float fanCenterZ = -1.135f;
			
			// Create transformation matrix for fan rotation
			Matrix4f fanTransform = new Matrix4f();
			fanTransform.translate(fanCenterX, fanCenterY, fanCenterZ);  // Move to fan center
			fanTransform.rotateZ((float)Math.toRadians(fanRotation));    // Rotate around Z (forward) axis
			fanTransform.translate(-fanCenterX, -fanCenterY, -fanCenterZ); // Move back
			
			// Apply fan transformation to MVP and model matrices
			mvp.mul(fanTransform);
			modelMatrix.mul(fanTransform);
			
			// Update normal matrix for fan rotation
			modelMatrix.invert(normalMatrix).transpose();
		}
		
		// Set the (possibly modified) MVP matrix
		shader.setUniform("u_mvpMatrix", mvp);
		
		// Update matrices for lighting if not in debug mode
		if (!normalDebugMode && !uvDebugMode) {
			shader.setUniform("u_modelMatrix", modelMatrix);
			shader.setUniform("u_normalMatrix", normalMatrix);
		} else if (normalDebugMode) {
			shader.setUniform("u_normalMatrix", normalMatrix);
		}
		
		// Set vertex attributes based on current debug mode
		shader.setAttribute("a_position", vertexBuffer);
		
		if (normalDebugMode) {
			shader.setAttribute("a_normal", normalBuffer);
		} else if (uvDebugMode) {
			shader.setAttribute("a_texCoord", uvBuffer);
		} else {
			// Lighting rendering mode
			shader.setAttribute("a_normal", normalBuffer);
			shader.setAttribute("a_texCoord", uvBuffer);
		}
		
		// Draw the submesh
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
		glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
	}
	
	public void setWireframeMode(boolean wireframe) {
		this.wireframeMode = wireframe;
	}
	
	public void setNormalDebugMode(boolean normalDebug) {
		this.normalDebugMode = normalDebug;
	}
	
	public void setUVDebugMode(boolean uvDebug) {
		this.uvDebugMode = uvDebug;
	}
}