package boatsim.scenceobjects;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import boatsim.cameras.PerspectiveCamera;
import comp3170.GLBuffers;
import comp3170.SceneObject;
import comp3170.Shader;
import comp3170.ShaderLibrary;

public class Water extends SceneObject {

	// Water parameters
	private static final float WATER_LEVEL = 20.0f;   // Exactly at water level
	private static final float TERRAIN_SIZE = 100.0f; // 100m x 100m to cover entire terrain
	
	// OpenGL buffers
	private int vertexBuffer;
	private int indexBuffer;
	private int normalBuffer;
	private int uvBuffer;
	private int indexCount;
	
	// Shaders
	private Shader shader;
	private Shader rippleShader;
	private Shader normalDebugShader;
	private Shader uvDebugShader;
	private Shader waterLightingShader;
	
	// animation 
	private float animationTime = 0.0f;
	
	// Camera reference for Fresnel effect
	private PerspectiveCamera camera;
	
	// Debug mode flags
	private boolean wireframeMode = false;
	private boolean normalDebugMode = false;
	private boolean uvDebugMode = false;
	
	// Water color - cyan (blue-green) with base transparency
	// Note: Alpha will be dynamically adjusted by Fresnel effect
	private Vector4f waterColor = new Vector4f(0.0f, 0.7f, 0.8f, 1.0f); // base colour doesn't need alpha value here
	private Vector3f specularMaterial = new Vector3f(1.0f, 1.0f, 1.0f);   // White specular highlights
	private float specularity = 64.0f; // High specularity for shiny water surface

	public Water() {
		// Generate the water mesh (single quad)
		generateWaterMesh();
		
		// Load shaders
		shader = ShaderLibrary.instance.compileShader("simpleVertex.glsl", "simpleFragment.glsl");
		rippleShader = ShaderLibrary.instance.compileShader("waterVertex.glsl", "waterFragment.glsl");
		normalDebugShader = ShaderLibrary.instance.compileShader("normalDebugVertex.glsl", "normalDebugFragment.glsl");
		uvDebugShader = ShaderLibrary.instance.compileShader("uvDebugVertex.glsl", "uvDebugFragment.glsl");
		waterLightingShader = ShaderLibrary.instance.compileShader("waterLightingVertex.glsl", "waterLightingFragment.glsl");
		
		System.out.println("Water mesh created:");
		System.out.println("  Size: " + TERRAIN_SIZE + "m x " + TERRAIN_SIZE + "m");
		System.out.println("  Height: " + WATER_LEVEL + "m");
		System.out.println("  Color: Semi-transparent cyan (0.0, 0.7, 0.8, variable)");
		System.out.println("  Fresnel Effect: Transparent when viewed from above, opaque at oblique angles");
		System.out.println("  Ripples: Animated normal-based ripple effect");
		System.out.println("  Vertices: 4, Triangles: 2");
	}
	
	public void update(float deltaTime) {
		animationTime += deltaTime;
	}
	
	// Set the camera reference for Fresnel effect calculations
	public void setCamera(PerspectiveCamera camera) {
		this.camera = camera;
	}
	
	private void generateWaterMesh() {
		// Create a single quad covering the entire terrain
		// Vertices in counter-clockwise order when viewed from ABOVE for correct front-facing triangles
		
		float halfSize = TERRAIN_SIZE / 2.0f; // 50m from center
		
		// Quad vertices: Bottom-left, Bottom-right, Top-right, Top-left
		Vector4f[] vertices = {
			new Vector4f(-halfSize, WATER_LEVEL, -halfSize, 1.0f), // Bottom-left  (0)
			new Vector4f( halfSize, WATER_LEVEL, -halfSize, 1.0f), // Bottom-right (1)
			new Vector4f( halfSize, WATER_LEVEL,  halfSize, 1.0f), // Top-right    (2)
			new Vector4f(-halfSize, WATER_LEVEL,  halfSize, 1.0f)  // Top-left     (3)
		};
		
		// Normal vectors - all pointing up (Y-axis) since water surface is flat
		Vector4f[] normals = {
			new Vector4f(0.0f, 1.0f, 0.0f, 0.0f), // Up normal
			new Vector4f(0.0f, 1.0f, 0.0f, 0.0f), // Up normal
			new Vector4f(0.0f, 1.0f, 0.0f, 0.0f), // Up normal
			new Vector4f(0.0f, 1.0f, 0.0f, 0.0f)  // Up normal
		};
		
		// UV coordinates for the quad (optional, for future water texturing)
		Vector2f[] uvs = {
			new Vector2f(0.0f, 0.0f), // Bottom-left
			new Vector2f(1.0f, 0.0f), // Bottom-right
			new Vector2f(1.0f, 1.0f), // Top-right
			new Vector2f(0.0f, 1.0f)  // Top-left
		};
		
		// Indices for two triangles forming the quad
		// Changed winding order to be counter-clockwise when viewed from ABOVE
		// Triangle 1: 0-2-1 (bottom-left, top-right, bottom-right)
		// Triangle 2: 0-3-2 (bottom-left, top-left, top-right)
		int[] indices = {
			0, 2, 1,  // First triangle (CCW from above)
			0, 3, 2   // Second triangle (CCW from above)
		};
		
		indexCount = indices.length;
		
		// Create OpenGL buffers
		vertexBuffer = GLBuffers.createBuffer(vertices);
		normalBuffer = GLBuffers.createBuffer(normals);
		uvBuffer = GLBuffers.createBuffer(uvs);
		indexBuffer = GLBuffers.createIndexBuffer(indices);
	}
	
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
		if (shader == null) {
			System.err.println("Water shader is null!");
			return;
		}
		
		// Create model matrix (water stays at origin, so it's identity)
		Matrix4f modelMatrix = new Matrix4f(); // Identity matrix
		
		// Use the camera's MVP matrix directly (parentMatrix contains Projection * View)
		Matrix4f mvp = new Matrix4f(parentMatrix).mul(modelMatrix);
		
		// Create normal matrix (since model matrix is identity, normal matrix is also identity)
		Matrix4f normalMatrix = new Matrix4f(); // Identity matrix
		
		// Choose shader based on debug mode
		Shader currentShader;
		if (normalDebugMode) {
			currentShader = normalDebugShader;
		} else if (uvDebugMode) {
			currentShader = uvDebugShader;
		} else {
			currentShader = waterLightingShader; // Use lighting shader for normal rendering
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
			
			// Set water material properties
			currentShader.setUniform("u_colour", waterColor);
			currentShader.setUniform("u_specularMaterial", specularMaterial);
			currentShader.setUniform("u_specularity", specularity);
			
			// Set time uniform for ripple animation
			currentShader.setUniform("u_time", animationTime);
		}
		
		// Enable proper transparency rendering
		// Based on Week 8 Workshop: For correct transparency blending:
		// 1. Render all opaque objects first (terrain, boat)
		// 2. Disable depth writing for transparent objects
		// 3. Keep depth testing to ensure water doesn't render behind opaque objects
		glDepthMask(false);  // Don't write to depth buffer, but still test against it
		
		// Set wireframe mode if enabled
		if (wireframeMode) {
			glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
		} else {
			glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
		}
		
		// Set vertex attributes
		currentShader.setAttribute("a_position", vertexBuffer);
		
		if (normalDebugMode) {
			currentShader.setAttribute("a_normal", normalBuffer);
		} else if (uvDebugMode) {
			currentShader.setAttribute("a_texCoord", uvBuffer);
		}
		// Note: For lighting mode, we don't need to set a_normal because the shader
		// calculates ripple normals procedurally in the fragment shader
		
		// Draw the water quad
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
		glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
		
		// Re-enable depth writing for subsequent objects
		glDepthMask(true);
		
		// Reset polygon mode to fill (in case wireframe was set)
		glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
	}
	
	// Setter methods for debug modes
	public void setWireframeMode(boolean wireframe) {
		this.wireframeMode = wireframe;
	}
	
	public void setNormalDebugMode(boolean normalDebug) {
		this.normalDebugMode = normalDebug;
	}
	
	public void setUVDebugMode(boolean uvDebug) {
		this.uvDebugMode = uvDebug;
	}
	
	// Getter methods for water properties
	public float getWaterLevel() { 
		return WATER_LEVEL; 
	}
	
	public Vector4f getWaterColor() { 
		return new Vector4f(waterColor); 
	}
	
	public void setWaterColor(Vector4f color) {
		this.waterColor.set(color);
	}
	
	// Method to set water color with RGB values
	public void setWaterColor(float r, float g, float b, float a) {
		this.waterColor.set(r, g, b, a);
	}
}