# OpenGL Graphics Engine and Boat Simulation

A **real-time 3D graphics engine built in Java using OpenGL (LWJGL)**.\
The project demonstrates core computer graphics concepts including
terrain generation, shader-based lighting, hierarchical transformations,
and interactive camera controls.

The engine renders a procedurally generated island environment with
animated water and a controllable boat using a third-person camera.

------------------------------------------------------------------------

## Demo

![Boat Scene](images/demo.png)

The scene contains:

-   procedurally generated terrain
-   animated water surface
-   lighting and shading using GLSL shaders
-   an interactive boat that can be navigated around the environment

------------------------------------------------------------------------

## Features

### Procedural Terrain Generation

The terrain mesh is generated from a **heightmap**, converting grayscale
values into vertex heights.\
Surface normals are computed to support realistic lighting.

Key concepts used:

-   mesh generation
-   vertex normal calculation
-   texture coordinates

------------------------------------------------------------------------

### Water Rendering

The water surface is rendered using **custom GLSL shaders** with
animated wave effects.

Features include:

-   animated water ripples
-   shader-based lighting
-   reflection-style shading effects

------------------------------------------------------------------------

### Scene Graph Architecture

The engine uses a **hierarchical scene graph** for object
transformations.

This allows objects to inherit transformations from parent nodes.

Example hierarchy:

    World
     └── Boat
          ├── Hull
          └── Wheel

Benefits:

-   reusable transformation logic
-   easier animation of grouped objects
-   simplified scene management

------------------------------------------------------------------------

### Interactive Camera System

The project implements a **third-person camera** that follows the boat
as it moves around the environment.

Camera features include:

-   dynamic position updates
-   smooth movement relative to the boat
-   perspective projection

------------------------------------------------------------------------

### Boat Navigation

The boat can be controlled using keyboard input to navigate the terrain
and water environment.

Movement features include:

-   directional movement
-   camera-follow behaviour
-   real-time scene updates

------------------------------------------------------------------------

## Graphics Techniques Demonstrated

The engine implements several fundamental graphics techniques:

-   OpenGL rendering pipeline
-   vertex and fragment shaders
-   Phong-style lighting
-   mesh generation from heightmaps
-   hierarchical scene graph transformations
-   interactive camera control

------------------------------------------------------------------------

## Technologies Used

-   **Java**
-   **OpenGL**
-   **LWJGL**
-   **GLSL shaders**

------------------------------------------------------------------------

## Running the Project

Requirements:

-   Java 17+
-   LWJGL

------------------------------------------------------------------------

## Note on Dependencies

This project was originally built using a **university-provided LWJGL
wrapper library** used in the course environment.

The wrapper library is **not included in this repository**, but the
project structure and rendering code demonstrate the core graphics
techniques implemented.

------------------------------------------------------------------------

## Future Improvements

Possible extensions include:

-   improved terrain texturingp
-   dynamic lighting and shadows
-   collision detection for the boat
-   particle effects for water interactions
-	lighting model for boat lamp

------------------------------------------------------------------------

## Controls

Movement:
- Use the WASD Keys for boat movement
- Use 'P' key to switch between day and night
- Use the '[' ']' keys to rotate direction of the sun
- Use the arrow keys to control the yaw and pitch of the camera
- Use 'Page up' and 'Page down' keys to dolly the camera forwards and back
- Use the ',' (comma) and '.' (period) keys to zoom the camera in and out

Debug:
- Pressing ‘B’ to toggle between a filled view and wireframe view
- Pressing ‘N’ turns on a view with all objects shaded to display their normals in world coordinates (using a normal matrix), where the RGB colour values are equal to the normal coordinates (r,g,b) = (n_x,n_y,n_z).
- Pressing ‘M’ turns on a debug mode in which all objects are shaded to display their UVs, where the RGB colour values are equal to the UV coordinates (r,g,b) = (u,v,0).
- Pressing 'V' returns to the usual non-debug mode.

------------------------------------------------------------------------

## Screenshot

![Boat on Water](images/boatOnWater.png)
![Night Time](images/nightTime.png)
![WireFrame View](images/wireframe.png)
![normals View](images/normals.png)
![UV Mode View](images/UVmode.png)



------------------------------------------------------------------------

## Author

Hartley Bergan
