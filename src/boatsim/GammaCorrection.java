package boatsim;

import org.joml.Vector3f;
import org.joml.Vector4f;

public class GammaCorrection {
    
    public static final float DEFAULT_GAMMA = 2.2f;
    
    /**
     * Apply gamma correction to a color value
     * @param color Linear color value (0.0 to 1.0)
     * @param gamma Gamma value (default 2.2)
     * @return Gamma-corrected color value
     */
    public static float applyGamma(float color, float gamma) {
        return (float) Math.pow(color, 1.0f / gamma);
    }
    
    /**
     * Apply gamma correction to a color value using default gamma
     */
    public static float applyGamma(float color) {
        return applyGamma(color, DEFAULT_GAMMA);
    }
    
    /**
     * Apply gamma correction to RGB color
     */
    public static Vector3f applyGamma(Vector3f color, float gamma) {
        return new Vector3f(
            applyGamma(color.x, gamma),
            applyGamma(color.y, gamma),
            applyGamma(color.z, gamma)
        );
    }
    
    /**
     * Apply gamma correction to RGB color using default gamma
     */
    public static Vector3f applyGamma(Vector3f color) {
        return applyGamma(color, DEFAULT_GAMMA);
    }
    
    /**
     * Apply gamma correction to RGBA color
     */
    public static Vector4f applyGamma(Vector4f color, float gamma) {
        return new Vector4f(
            applyGamma(color.x, gamma),
            applyGamma(color.y, gamma),
            applyGamma(color.z, gamma),
            color.w  // Alpha is not gamma corrected
        );
    }
    
    /**
     * Apply gamma correction to RGBA color using default gamma
     */
    public static Vector4f applyGamma(Vector4f color) {
        return applyGamma(color, DEFAULT_GAMMA);
    }
    
    /**
     * Convert from gamma space to linear space (for textures)
     */
    public static float toLinear(float gammaColor, float gamma) {
        return (float) Math.pow(gammaColor, gamma);
    }
    
    /**
     * Convert from gamma space to linear space using default gamma
     */
    public static float toLinear(float gammaColor) {
        return toLinear(gammaColor, DEFAULT_GAMMA);
    }
}