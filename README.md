# Kotlin Software Rasterizer

> followed [Sebastian Lague's video](https://www.youtube.com/watch?v=yyJ-hdISgnw)

![mountain](./pics/2026-02-21_03-27_1.png)
![overhead](./pics/2026-02-21_03-27.png)
![overhead](./pics/2026-02-21_03-53.png)

## running

```bash
java -cp software_rasterizer.jar org.example.MainKt  
```

## assets used:

* [Low poly mountains](https://skfb.ly/6UzTU) by Bartosz2005T
* [3D-cube](https://github.com/garykac/3d-cubes/blob/master/cube-tex.obj)
* [Dave](https://github.com/SebLague/Software-Rasterizer/tree/main/Resources/Models) by Sebastian Lague
* [plain](https://github.com/SebLague/Software-Rasterizer/tree/main/Resources/Models) by Sebastian Lague
* [prop](https://github.com/SebLague/Software-Rasterizer/tree/main/Resources/Models) by Sebastian Lague
* [cloud](https://github.com/SebLague/Software-Rasterizer/tree/main/Resources/Models) by Sebastian Lague

Linux command to convert .byte files form Sebastian's repo:
> Note: you have to open a hex editor to see what the first 4 bytes are to get the resolution

```bash
tail -c+5 daveTex.bytes | convert -flip -depth 8 -size 1024x1024 rgb:- output.png
```

## Helpful links

* https://www.scratchapixel.com/lessons/mathematics-physics-for-computer-graphics/lookat-function/framing-lookat-function.html
* https://www.scratchapixel.com/lessons/3d-basic-rendering/rasterization-practical-implementation/overview-rasterization-algorithm.html
* https://github.com/scratchapixel/scratchapixel-code/tree/main/rasterization-practical-implementation
* https://lisyarus.github.io/blog/posts/implementing-a-tiny-cpu-rasterizer-part-5.html
* https://fgiesen.wordpress.com/2013/02/06/the-barycentric-conspirac/
* https://learnopengl.com/Getting-started/Coordinate-Systems
* https://carmencincotti.com/2022-05-02/homogeneous-coordinates-clip-space-ndc/
* https://github.com/OpenGLInsights/OpenGLInsightsCode/tree/master/Chapter%2026%20Indexing%20Multiple%20Vertex%20Arrays/article
* https://kixor.net/csse490/Camera/
* https://www.rose-hulman.edu/class/cs/csse351-old/m3/Perspective%20projection/
* https://github.com/alecjacobson/common-3d-test-models/tree/master
* https://casual-effects.com/data/

## If I were to do this project again

1. use ppm as output at first
2. use include trick for loading in model's vertex before obj loader
3. for each section have hand calculated examples to cross-check values along with output img
4. use [cube.obj](https://github.com/garykac/3d-cubes/blob/master/cube-tex.obj) because it has good visualizations in the comments
5. make sure to properly test obj loader for all possible cases (ex: f 1 1 1, f -1//-1 -1//-1 -1//-1 ...)
6. create gpu like interface when first setting up classes for easier transition from pure software rendering to OpenGL
7. model software rasterizer after openGL pipeline, i.e. have a vertex and index buffers as input
8. use visualization of space transforms for each matrix mul from below links
9. use Raylib for when ready for realtime rendering
10. first do exercise with https://ncannasse.github.io/picogpu/Start.html before OpenGL
11. refactor everything to use OpenGL

