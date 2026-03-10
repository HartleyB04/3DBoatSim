package boatsim;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;

public class TextureManager {
    
    /**
     * Set up default texture parameters for mipmaps and trilinear filtering
     * Call this after binding any texture that should use standard settings
     */
    public static void configureMipmaps(int textureId) {
        // Bind the texture
        glBindTexture(GL_TEXTURE_2D, textureId);
        
        // Generate mipmaps
        glGenerateMipmap(GL_TEXTURE_2D);
        
        // Set trilinear filtering
        // MIN_FILTER: Linear interpolation between mipmaps + linear within each mipmap
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        // MAG_FILTER: Linear interpolation when magnifying
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        
        // Set texture wrapping to repeat (good for tiling textures)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
        
        // Unbind texture
        glBindTexture(GL_TEXTURE_2D, 0);
    }
    
    /**
     * Configure texture for tiling (like terrain textures)
     * Uses GL_REPEAT wrapping for seamless tiling
     */
    public static void configureTilingTexture(int textureId) {
        glBindTexture(GL_TEXTURE_2D, textureId);
        
        // Generate mipmaps
        glGenerateMipmap(GL_TEXTURE_2D);
        
        // Set trilinear filtering
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        
        // Set texture wrapping to repeat for tiling
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
        
        glBindTexture(GL_TEXTURE_2D, 0);
    }
    
    /**
     * Configure texture for non-tiling (like model textures)
     * Uses GL_CLAMP_TO_EDGE to prevent edge artifacts
     */
    public static void configureClampTexture(int textureId) {
        glBindTexture(GL_TEXTURE_2D, textureId);
        
        // Generate mipmaps
        glGenerateMipmap(GL_TEXTURE_2D);
        
        // Set trilinear filtering
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        
        // Set texture wrapping to clamp to edge
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        
        glBindTexture(GL_TEXTURE_2D, 0);
    }
    
    /**
     * Set up default OpenGL texture parameters for all future textures
     */
    public static void setupDefaultTextureParameters() {
        // This will be called during initialization
        // Individual textures will need to call the appropriate configure method when they're loaded
        System.out.println("Texture system initialized:");
        System.out.println("- Mipmaps: Enabled with trilinear filtering");
        System.out.println("- Terrain textures: GL_REPEAT wrapping for tiling");
        System.out.println("- Model textures: GL_CLAMP_TO_EDGE wrapping");
        System.out.println("- Filtering: GL_LINEAR_MIPMAP_LINEAR (trilinear)");
    }
}