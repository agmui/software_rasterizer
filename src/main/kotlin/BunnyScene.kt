package org.example

import com.raylib.Raylib.*

class BunnyScene : Scene {
    val floor =
        ObjModel(
            PROJECT_ROOT + "/models/floor.obj",
            Color.gray,
            Transform(vec3(0), vec3(0), 1f)
        ).read()

    val bunny =
        ObjModel(
            PROJECT_ROOT + "/models/bunny.obj",
            Color.white,
            Transform(vec3(0f, -0.63f, 0f), vec3(-90, 0, 0), 1f)
        ).read()

    val pointLight1 = PointLight(
        vec3(0, 20, 0), 5f,
        ObjModel(
            PROJECT_ROOT + "/models/octahedron.obj",
            Color.white,
            Transform()
        ).read()
    )

    val models = arrayListOf(
        floor,
        bunny,
    )

    val lights = arrayListOf<Light>(
        pointLight1
    )

    init {
        // get smooth normals
        for (m in models) {
            val smoothNormMap = HashMap<vec3, vec3>()
            val vertexArr = m.vertexDataArr
            for ((v, vt, vn) in vertexArr)
                smoothNormMap[v] = vn + smoothNormMap.getOrDefault(v, vec3(0))
            for (i in vertexArr.indices)
                vertexArr[i].normal = smoothNormMap[vertexArr[i].vertex]!!.norm()
        }
    }

    private val cam = Camera(Transform(vec3(-.5f, 2.5f, 3f), vec3(0f, -0.5f, -1f), 1f), WIDTH, HEIGHT)

    private val data = SceneData(models, lights, cam)
    private var camSpeed = 2f

    override fun data(): SceneData {
        return data
    }

    override fun update(target: RenderTarget, dt: Float) {
        val move = vec2(0)
        var moveVert = 0f
        if (IsKeyDown(KEY_LEFT_CONTROL)) camSpeed = 8f
        if (IsKeyUp(KEY_LEFT_CONTROL)) camSpeed = 3f
        if (IsKeyDown(KEY_UP)) move.y -= camSpeed * dt
        if (IsKeyDown(KEY_DOWN)) move.y += camSpeed * dt
        if (IsKeyDown(KEY_RIGHT)) move.x += camSpeed * dt
        if (IsKeyDown(KEY_LEFT)) move.x -= camSpeed * dt
        if (IsKeyDown(KEY_W)) move.y -= camSpeed * dt
        if (IsKeyDown(KEY_A)) move.x -= camSpeed * dt
        if (IsKeyDown(KEY_S)) move.y += camSpeed * dt
        if (IsKeyDown(KEY_D)) move.x += camSpeed * dt
        if (IsKeyDown(KEY_Q)) moveVert += camSpeed * dt
        if (IsKeyDown(KEY_E)) moveVert -= camSpeed * dt
        if (IsKeyDown(KEY_SPACE)) moveVert += camSpeed * dt
        if (IsKeyDown(KEY_LEFT_SHIFT)) moveVert -= camSpeed * dt

        // minecraft like camera movement
        // forces forwards, backwards, up, and down movement to be on xz plan
        val m = cam.getBasisVectors()
        val m2D = Mat2(
            vec2(m.i.x, m.i.z).norm(),
            vec2(m.k.x, m.k.z).norm()
        )
        val translate_xz = m2D * move

        val mouseDelta = GetMouseDelta()
        val t = Transform(
            vec3(translate_xz.x, moveVert, translate_xz.y),
            vec3(
                -mouseDelta.y() * MOUSE_SENSITIVITY,
                -mouseDelta.x() * MOUSE_SENSITIVITY,
                0f
            )
        )
        cam.move(t)
    }

}
