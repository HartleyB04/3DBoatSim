package boatsim;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.GL_MULTISAMPLE;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_SRGB;
import static org.lwjgl.glfw.GLFW.*;

import java.io.File;

import org.joml.Matrix4f;

import comp3170.IWindowListener;
import comp3170.InputManager;
import comp3170.OpenGLException;
import comp3170.ShaderLibrary;
import comp3170.TextureLibrary;
import comp3170.Window;

// Final Submit Version Number 1.0.1743275982375290710703702.2
public class BoatSimApp implements IWindowListener {

	public static BoatSimApp theWindow;
	private static final File SHADER_DIR = new File("src/boatsim/shaders");
	private static final File TEXTURE_DIR = new File("src/boatsim/textures");

	private Window window;
	private int screenWidth = 800;
	private int screenHeight = 800;
	private Scene scene;

	private InputManager input;
	private long oldTime;

	public BoatSimApp() throws OpenGLException {
		window = new Window("3D Graphics Boat Sim", screenWidth, screenHeight, this);
		window.setResizable(true);
		window.run();		
	}

	@Override
	public void init() {
		// Set clear color to sky blue (day mode default)
		glClearColor(0.5f, 0.8f, 1.0f, 1.0f);
		
		// Set clear depth to 1.0 (far plane)
		glClearDepth(1.0);
		
		// Enable depth testing with LEQUAL function
		glEnable(GL_DEPTH_TEST);
		glDepthFunc(GL_LEQUAL);
		
		// Enable backface culling
		glEnable(GL_CULL_FACE);
		glCullFace(GL_BACK);
		glFrontFace(GL_CCW); // Counter-clockwise winding for front faces
		
		// Enable blending for transparency
		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		
		// Enable multisampling (4x anti-aliasing)
		// Note: The actual multisampling context needs to be set during window creation
		// This enables the multisampling that should already be configured in the context
		glEnable(GL_MULTISAMPLE);
		
		// Enable gamma correction (sRGB framebuffer)
		// This automatically applies gamma correction with gamma = 2.2
		glEnable(GL_FRAMEBUFFER_SRGB);

		// Initialize shader and texture libraries
		new ShaderLibrary(SHADER_DIR);
		new TextureLibrary(TEXTURE_DIR);
		
		// Set up texture system for mipmaps and trilinear filtering
		TextureManager.setupDefaultTextureParameters();
		
		// Create scene
		scene = new Scene();
		
		// Initialize camera aspect ratio
		scene.resize(screenWidth, screenHeight);
		
		// Initialize input manager and timing
		input = new InputManager(window);
		oldTime = System.currentTimeMillis();
		
		System.out.println("BoatSim initialized:");
		System.out.println("  Screen size: " + screenWidth + "x" + screenHeight);
		System.out.println("  Camera controls:");
		System.out.println("    Arrow Keys: Rotate camera around boat");
		System.out.println("    Page Up/Down: Move camera closer/farther");
		System.out.println("    Comma/Period: Zoom in/out (change FOV)");
		System.out.println("  Boat controls:");
		System.out.println("    WASD: Move boat forward/back, turn left/right");
		System.out.println("  Debug controls:");
		System.out.println("    B: Toggle wireframe mode");
		System.out.println("    N: Enable normal debug mode");
		System.out.println("    M: Enable UV debug mode");
		System.out.println("    V: Disable debug modes");
		System.out.println("  It is now Day Time");
	}

	private void update() {
		long time = System.currentTimeMillis();
		float deltaTime = (time - oldTime) / 1000f;
		oldTime = time;
		
		// Handle wireframe toggle (B key)
		if (input.wasKeyPressed(GLFW_KEY_B)) {
			scene.toggleWireframeMode();
		}
		
		// Handle normal debug mode (N Key)
		if (input.wasKeyPressed(GLFW_KEY_N)) {
			scene.enableNormalDebugMode();
		}
		
		// Handle UV debug mode (M key)
		if (input.wasKeyPressed(GLFW_KEY_M)) {
			scene.enableUVDebugMode();
		}
		
		// Handle return to normal mode (V key)
		if (input.wasKeyPressed(GLFW_KEY_V)) {
			scene.disableNormalDebugMode();
		}
		
		// Handle boat movement (WASD keys)
		if (input.isKeyDown(GLFW_KEY_W)) {
			scene.moveBoatForward(deltaTime);
		}
		if (input.isKeyDown(GLFW_KEY_S)) {
			scene.moveBoatBackward(deltaTime);
		}
		if (input.isKeyDown(GLFW_KEY_D)) {
			scene.turnBoatLeft(deltaTime);
		}
		if (input.isKeyDown(GLFW_KEY_A)) {
			scene.turnBoatRight(deltaTime);
		}
		
		// Handle day and night mode
		if (input.wasKeyPressed(GLFW_KEY_P)) {
			scene.switchTime();
		}
		
		// Update the scene (this will update boat, camera, and handle all input)
		scene.update(deltaTime, input);
		
		// Clear the input at the end of each update
		input.clear();
	}

	@Override
	public void draw() {		
		update();
		
		// Clear both color and depth buffers
		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
		
		// Draw the scene with identity matrix
		// The scene will handle camera transformations internally
		scene.draw(new Matrix4f());
	}

	@Override
	public void resize(int width, int height) {
		screenWidth = width;
		screenHeight = height;
		
		// Update viewport
		glViewport(0, 0, width, height);
		
		// Calculate new aspect ratio
		float newAspectRatio = (float)width / (float)height;
		
		// Update camera aspect ratio
		if (scene != null) {
			scene.resize(width, height);
		}
		
		System.out.println("Window resized to: " + width + "x" + height + 
		                  " (aspect ratio: " + ((float)width / (float)height) + ")");
	}

	@Override
	public void close() {
		// Cleanup resources if needed
	}

	public static void main(String[] args) throws OpenGLException {
		new BoatSimApp();
	}
}