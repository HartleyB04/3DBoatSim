package boatsim.scenceobjects;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import boatsim.TextureManager;
import comp3170.GLBuffers;
import comp3170.SceneObject;
import comp3170.Shader;
import comp3170.ShaderLibrary;
import comp3170.TextureLibrary;

public class HeightMap extends SceneObject {

	private static final File HEIGHT_MAP = new File("src/boatsim/maps/islands.png");
	private static final String TERRAIN_GRASS_TEXTURE = "terrain-grass.png";
	private static final String TERRAIN_SAND_TEXTURE = "terrain-sand.png";
	private static final float WATER_LEVEL = 20.0f;
	private static final float BLEND_RANGE = 4.0f; // 4 meter transition zone
	
	// Height map parameters
	private int width;
	private int depth;
	private float[][] heights;
	
	// Mesh scaling constants
	private static final float TERRAIN_SIZE = 100.0f; // 100m x 100m terrain
	private static final float MAX_HEIGHT = 50.0f;   // Height value 1.0 = 50m
	
	// OpenGL buffers
	private int vertexBuffer;
	private int indexBuffer;
	private int normalBuffer;
	private int uvBuffer;
	private int indexCount;
	
	// Shaders
	private Shader shader;
	private Shader blendedShader;
	private Shader terrainLightingShader; // Lighting shader
	private Shader normalDebugShader;
	private Shader uvDebugShader;
	
	// Textures
	private int grassTexture;
	private int sandTexture;
	
	// Debug mode flags
	private boolean wireframeMode = false;
	private boolean normalDebugMode = false;
	private boolean uvDebugMode = false;

	public HeightMap() {
		// Load the vertex heights from the image
		loadHeights(HEIGHT_MAP);

		// Generate the height map mesh
		generateMesh();
		
		// Load shaders
		shader = ShaderLibrary.instance.compileShader("simpleVertex.glsl", "simpleFragment.glsl");
		blendedShader = ShaderLibrary.instance.compileShader("blendedTerrainVertex.glsl", "blendedTerrainFragment.glsl");
		terrainLightingShader = ShaderLibrary.instance.compileShader("terrainLightingVertex.glsl", "terrainLightingFragment.glsl");
		normalDebugShader = ShaderLibrary.instance.compileShader("normalDebugVertex.glsl", "normalDebugFragment.glsl");
		uvDebugShader = ShaderLibrary.instance.compileShader("uvDebugVertex.glsl", "uvDebugFragment.glsl");
		
		// Load terrain textures
		try {
			grassTexture = TextureLibrary.instance.loadTexture(TERRAIN_GRASS_TEXTURE);
			TextureManager.configureTilingTexture(grassTexture);
			
			sandTexture = TextureLibrary.instance.loadTexture(TERRAIN_SAND_TEXTURE);
			TextureManager.configureTilingTexture(sandTexture);
		} catch (Exception e) {
			System.err.println("Could not load terrain textures");
			e.printStackTrace();
		}
		
		System.out.println("HeightMap loaded: " + width + "x" + depth + " vertices, " + indexCount + " indices");
		System.out.println("Terrain textures loaded: " + TERRAIN_GRASS_TEXTURE + " and " + TERRAIN_SAND_TEXTURE);
		System.out.println("Terrain lighting shader loaded: terrainLightingVertex.glsl + terrainLightingFragment.glsl");
		System.out.println("UV mapping: 1 texture unit = 1 meter world space");
		System.out.println("Water level: " + WATER_LEVEL + "m, Blend range: " + BLEND_RANGE + "m");
		System.out.println("Texture blending: Sand below " + (WATER_LEVEL - BLEND_RANGE/2) + "m, Grass above " + (WATER_LEVEL + BLEND_RANGE/2) + "m");
	}

	/**
	 * Load the height data. This sets the values of the fields:
	 *
	 *    (width, depth) are set to the (x,y) image size, 
	 *    which should equal the number of vertices in each direction
	 *    
	 *    heights[i][j] is set to the value of the pixel at coordinates (i,j).
	 *    This is a float between 0 and 1, corresponding to the minimum and maximum height values. 
	 * 
	 * @param imageFile
	 */
	private void loadHeights(File imageFile) {
		BufferedImage mapImage;
		try {
			mapImage = ImageIO.read(imageFile);

			width = mapImage.getWidth();
			depth = mapImage.getHeight();

			heights = new float[width][depth];

			for (int x = 0; x < width; x++) {
				for (int z = 0; z < depth; z++) {
					int rgb = mapImage.getRGB(x, z);
					int r = (rgb & 0xff0000) >> 16;
					int g = (rgb & 0xff00) >> 8;
					int b = rgb & 0xff;

					// Scale to [0...1]
					heights[x][z] = (r + g + b) / 255f / 3;
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
			// Initialize with default values if loading fails
			width = 100;
			depth = 100;
			heights = new float[width][depth];
			for (int x = 0; x < width; x++) {
				for (int z = 0; z < depth; z++) {
					heights[x][z] = 0.0f;
				}
			}
		}
	}
	
	private void generateMesh() {
		// Create vertices
		List<Vector4f> vertices = new ArrayList<>();
		List<Vector3f> normals = new ArrayList<>();
		List<Vector2f> uvs = new ArrayList<>();
		List<Integer> indices = new ArrayList<>();
		
		// Generate vertices and UVs
		for (int z = 0; z < depth; z++) {
			for (int x = 0; x < width; x++) {
				// Calculate world position
				float worldX = (x / (float)(width - 1)) * TERRAIN_SIZE - TERRAIN_SIZE/2;  // -50 to +50
				float worldZ = (z / (float)(depth - 1)) * TERRAIN_SIZE - TERRAIN_SIZE/2;  // -50 to +50
				float worldY = heights[x][z] * MAX_HEIGHT;  // 0 to 50m
				
				// Add vertex
				vertices.add(new Vector4f(worldX, worldY, worldZ, 1.0f));
				
				// Add UV coordinates (1 texture unit = 1 meter world space)
				// Map world coordinates directly to texture coordinates
				// Since terrain is 100m x 100m, we want texture to tile across this space
				float u = worldX / TERRAIN_SIZE + 0.5f;  // Map [-50,50] to [0,1]
				float v = worldZ / TERRAIN_SIZE + 0.5f;  // Map [-50,50] to [0,1]
				
				// Scale UV coordinates so 1 texture unit = 1 meter
				// For a 100m terrain, we want 100 texture repeats
				u *= 100.0f;  // This will give us texture coordinates from 0 to 100
				v *= 100.0f;  // The shader will use mod() to wrap these
				
				uvs.add(new Vector2f(u, v));
			}
		}
		
		// Generate indices for triangles
		for (int z = 0; z < depth - 1; z++) {
			for (int x = 0; x < width - 1; x++) {
				int topLeft = z * width + x;
				int topRight = z * width + (x + 1);
				int bottomLeft = (z + 1) * width + x;
				int bottomRight = (z + 1) * width + (x + 1);
				
				// First triangle (top-left, bottom-left, top-right)
				indices.add(topLeft);
				indices.add(bottomLeft);
				indices.add(topRight);
				
				// Second triangle (top-right, bottom-left, bottom-right)
				indices.add(topRight);
				indices.add(bottomLeft);
				indices.add(bottomRight);
			}
		}
		
		// Calculate normals and convert to Vector4f
		List<Vector3f> normalsList = calculateNormals(vertices, indices);
		List<Vector4f> normalsVector4f = new ArrayList<>();
		for (Vector3f normal : normalsList) {
			normalsVector4f.add(new Vector4f(normal.x, normal.y, normal.z, 0.0f));
		}
		
		// Create OpenGL buffers
		vertexBuffer = GLBuffers.createBuffer(vertices.toArray(new Vector4f[0]));
		normalBuffer = GLBuffers.createBuffer(normalsVector4f.toArray(new Vector4f[0]));
		uvBuffer = GLBuffers.createBuffer(uvs.toArray(new Vector2f[0]));
		indexBuffer = GLBuffers.createIndexBuffer(indices.stream().mapToInt(i -> i).toArray());
		indexCount = indices.size();
	}
	
	private List<Vector3f> calculateNormals(List<Vector4f> vertices, List<Integer> indices) {
		List<Vector3f> normals = new ArrayList<>();
		
		// Initialize all normals to zero
		for (int i = 0; i < vertices.size(); i++) {
			normals.add(new Vector3f(0, 0, 0));
		}
		
		// Calculate face normals and accumulate to vertex normals
		for (int i = 0; i < indices.size(); i += 3) {
			int i0 = indices.get(i);
			int i1 = indices.get(i + 1);
			int i2 = indices.get(i + 2);
			
			Vector4f v0 = vertices.get(i0);
			Vector4f v1 = vertices.get(i1);
			Vector4f v2 = vertices.get(i2);
			
			// Calculate face normal using cross product
			Vector3f edge1 = new Vector3f(v1.x - v0.x, v1.y - v0.y, v1.z - v0.z);
			Vector3f edge2 = new Vector3f(v2.x - v0.x, v2.y - v0.y, v2.z - v0.z);
			Vector3f faceNormal = new Vector3f();
			edge1.cross(edge2, faceNormal);
			faceNormal.normalize();
			
			// Add to vertex normals
			normals.get(i0).add(faceNormal);
			normals.get(i1).add(faceNormal);
			normals.get(i2).add(faceNormal);
		}
		
		// Normalize all vertex normals
		for (Vector3f normal : normals) {
			normal.normalize();
		}
		
		return normals;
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
		if (shader == null) return;
		
		// Create model matrix (terrain stays at origin, so it's identity)
		Matrix4f modelMatrix = new Matrix4f(); // Identity matrix
		
		// Create MVP matrix: Projection * View * Model
		Matrix4f mvp = new Matrix4f(parentMatrix).mul(modelMatrix);
		
		// Create normal matrix (inverse transpose of model matrix)
		// Since model matrix is identity, normal matrix is also identity
		Matrix4f normalMatrix = new Matrix4f(); // Identity matrix
		
		// Choose shader based on debug mode
		Shader currentShader;
		if (normalDebugMode) {
			currentShader = normalDebugShader;
		} else if (uvDebugMode) {
			currentShader = uvDebugShader;
		} else {
			currentShader = terrainLightingShader;  // Use lighting shader for normal rendering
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
			
			// Set texture blending uniforms
			currentShader.setUniform("u_waterLevel", WATER_LEVEL);
			currentShader.setUniform("u_blendRange", BLEND_RANGE);
			
			// Bind both textures
			glActiveTexture(GL_TEXTURE0);
			glBindTexture(GL_TEXTURE_2D, sandTexture);
			currentShader.setUniform("u_sandTexture", 0);
			
			glActiveTexture(GL_TEXTURE1);
			glBindTexture(GL_TEXTURE_2D, grassTexture);
			currentShader.setUniform("u_grassTexture", 1);
		}
		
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
		} else {
			// Lighting mode - set all attributes
			currentShader.setAttribute("a_normal", normalBuffer);
			currentShader.setAttribute("a_texCoord", uvBuffer);
		}
		
		// Draw the terrain
		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
		glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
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
	
	// Getter methods for height data (useful for other systems)
	public int getWidth() { return width; }
	public int getDepth() { return depth; }
	public float getHeight(int x, int z) {
		if (x >= 0 && x < width && z >= 0 && z < depth) {
			return heights[x][z];
		}
		return 0.0f;
	}
}