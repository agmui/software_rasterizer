package org.example

import com.raylib.Raylib.*
import com.raylib.Colors.*
import org.bytedeco.javacpp.Pointer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Paths
import kotlin.random.Random

//const val WIDTH = 1920
//const val HEIGHT = 1080

//const val WIDTH = 1280
//const val HEIGHT = 1024

const val WIDTH = 640
const val HEIGHT = 480
const val MOUSE_SENSITIVITY = 0.5f
const val FAR_CLIPPING_PLANE = 100f

val PROJECT_ROOT = Paths.get("").toAbsolutePath().toString()

val randomGen = Random(System.currentTimeMillis())

interface Light {
    fun getModel(): Model
    fun getPos(): vec3
    fun move(t: Transform)
}

data class PointLight(private var pos: vec3, var brightness: Float, private val model: Model) : Light {
    init {
        model.transform.offset = pos
    }

    override fun getModel(): Model {
        return model
    }

    override fun getPos(): vec3 {
        return pos
    }

    override fun move(t: Transform) {
        pos += t.offset
        model.transform.offset += t.offset
    }
}
//data class DirectionalLight : Light
//data class AreaLight : Light
//data class SpotLight : Light

class Texture(val path: String) {
    private var color: vec3 = Color.pink
    val data: Array<Array<vec3>>
    val width: Int
    val height: Int

    constructor(color: vec3) : this("") {
        this.color = color
        data[0][0] = color
    }

    init {
        if (path == "") {
            width = 1
            height = 1
            data = Array(height) { Array(width) { color } }
        } else {
            val img = LoadImage(path)
            //TODO: check if img exist
            width = img.width()
            height = img.height()
            data = Array(height) { Array(width) { vec3(0) } }
            for (y in 0..<height) {
                for (x in 0..<width) {
                    val c = GetImageColor(img, x, y)
                    val b = ColorNormalize(c)
                    data[height - y - 1][x] = vec3(b.x(), b.y(), b.z())
                }
            }
            UnloadImage(img)
        }
    }

    inline operator fun get(y: Int, x: Int): vec3 {
        return data[y][x]
    }
}

data class VertexData(var vertex: vec3, var uv: vec2, var normal: vec3)

interface Shader {
    fun vertexShader(vertex: vec3, uv: vec2, normal: vec3): vec3
    fun fragmentShader(textureCords: vec2): vec3
}

class BasicShader(val texture: Texture) : Shader {
    fun setLightParam() {
        TODO("Not yet implemented")
    }

    fun updateInput() {

    }

    override fun vertexShader(vertex: vec3, uv: vec2, normal: vec3): vec3 {
        TODO("Not yet implemented")
    }

    override fun fragmentShader(textureCords: vec2): vec3 {
        TODO("Not yet implemented")
    }

}

//class NormalMapShader : Shader{
//
//}
//class DepthMapShader : Shader{
//
//}

class Model(
    val name: String,
    var vertexDataArr: Array<VertexData>,//TODO: debug, switch back to val when done
    val texture: Texture,
//    val shader: Shader = BasicShader(),
    val transform: Transform = Transform(ZERO_VEC3.copy(), ZERO_VEC3.copy()),
    val childModels: ArrayList<Model> = arrayListOf(),
    var rasterPoints: ArrayList<Rasterizer.RasterPoint> = ArrayList()
) {
    init {
        childModels.map {
            val parentToChild = it.transform.offset
            it.transform.offset = (transform.m * parentToChild) + transform.offset
            it.transform.rotation += transform.rotation
            it.transform.updateRot()
        }
    }

    fun update(t: Transform, dt: Float) {
        t.rotation *= dt
        t.updateRot()
        transform.offset += t.offset * dt
        transform.rotation += t.rotation
        transform.updateRot()
        childModels.map {
            it.transform.offset += t.offset * dt
            val parentToChild = it.transform.offset - transform.offset
            it.transform.offset = (t.m * parentToChild) + transform.offset
            it.transform.rotation += t.rotation
            it.transform.updateRot()
        }
    }

    fun clone(): Model {
        val newModel = Model(name, vertexDataArr.copyOf(), texture, transform.copy(), childModels)
        return newModel

    }
}

class FastBuffer(val width: Int, val height: Int) {
    val buf = FloatArray(width * height * 3)

    //    val buf = FloatBuffer.allocate(width * height * 3)
    inline operator fun set(i: Int, j: Int, v: vec3) {
        buf[(i * width + j) * 3] = v.x
        buf[(i * width + j) * 3 + 1] = v.y
        buf[(i * width + j) * 3 + 2] = v.z
//        buf.put((i * width + j)*3 , v.x)
//        buf.put((i * width + j)*3 +1, v.y)
//        buf.put((i * width + j)*3 +2, v.z)
    }

    inline operator fun set(offset: Int, v: vec3) {
        buf[offset * 3] = v.x
        buf[offset * 3 + 1] = v.y
        buf[offset * 3 + 2] = v.z
    }

    inline fun reset() {
        buf.fill(0f)
    }


    inline operator fun get(i: Int): vec3 {
        val offset = i * 3
        return vec3(buf[offset], buf[offset + 1], buf[offset + 2])
    }

    inline operator fun get(i: Int, j: Int): vec3 {
        val offset = (i * width + j) * 3
        return vec3(buf[offset], buf[offset + 1], buf[offset + 2])
    }

}

class RenderTarget(val width: Int, val height: Int) {
    val colorBuffer = FastBuffer(width, height)
    val depthBuffer = FloatArray(width * height)

    inline fun drawBackground() {
        depthBuffer.fill(FAR_CLIPPING_PLANE) // TODO: pass this iN
        colorBuffer.reset()
    }
}

class SceneData(val models: ArrayList<Model>, val lights: ArrayList<Light>, val cam: Camera) {}

interface Scene {
    fun data(): SceneData
    fun update(target: RenderTarget, dt: Float) {}
}

const val ff = 0xFF.toByte()
inline fun vec3toBytes(target: RenderTarget, byteBuff: ByteBuffer) {
    for (y in 0..<target.height) {
        for (x in 0..<target.width) {

            val offset = y * target.width + x
//            val p = target.colorBuffer[y, x]
            val p = target.colorBuffer[offset]
            val r = (p.x * 255).toInt().toByte()
            val g = (p.y * 255).toInt().toByte()
            val b = (p.z * 255).toInt().toByte()


            val byteBuffOffset = offset * 4
            byteBuff.put(byteBuffOffset, r)
            byteBuff.put(byteBuffOffset + 1, g)
            byteBuff.put(byteBuffOffset + 2, b)
            byteBuff.put(byteBuffOffset + 3, ff)
        }
    }
}

fun main() {
//    SetTraceLogLevel(LOG_ERROR);

    val target = RenderTarget(WIDTH, HEIGHT)
    val scene = PlaneScene()
//    val scene = BunnyScene()

    val byteBuff = ByteBuffer.allocateDirect(target.width * target.height * 4)
    byteBuff.order(ByteOrder.nativeOrder())
    byteBuff.clear()
    val buff = Pointer(byteBuff)
    InitWindow(target.width, target.height, "Software Rasterizer")
    SetTargetFPS(60)
    val texture = LoadTextureFromImage(GenImageColor(target.width, target.height, BLACK))
    DisableCursor()

    while (!WindowShouldClose()) {
        target.drawBackground()

        scene.update(target, GetFrameTime())
        Rasterizer.render(target, scene.data())

        vec3toBytes(target, byteBuff)
        UpdateTexture(texture, buff)
        BeginDrawing()
        DrawTexture(texture, 0, 0, WHITE)
        DrawFPS(20, 20)
        EndDrawing()
    }
    UnloadTexture(texture)
    CloseWindow()
}