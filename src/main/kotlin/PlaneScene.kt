package org.example

import kotlin.random.Random
import com.raylib.Raylib.*
import java.lang.Math.clamp
import kotlin.math.*

class PlaneScene : Scene {
    val box =
        ObjModel(
            PROJECT_ROOT + "/models/cube.obj",
            PROJECT_ROOT + "/models/texture.png",
            Transform(vec3(0f, 2.5f, -2f), vec3(0, 0, 0)),
        ).read()

    val suzanne =
        ObjModel(
            PROJECT_ROOT + "/models/suzanne.obj",
            Color.orange,
            Transform(vec3(-7f, 2.8f, -1f), vec3(45, 45, 45)),
        ).read()

    val dragon =
        ObjModel(
            PROJECT_ROOT + "/models/dragon.obj",
            PROJECT_ROOT + "/models/texture.png",
            Transform(vec3(6f, 1f, -10f), vec3(0), 3 / 4f)
        ).read()
    val teapot =
        ObjModel(
            PROJECT_ROOT + "/models/teapot.obj",
            Color.gray,
            Transform(vec3(2f, 2.5f, 2f), vec3(0), 1 / 4f)
        ).read()
//    val tri =
//        ObjModel(
//            PROJECT_ROOT + "/models/tri.obj",
//            PROJECT_ROOT + "/models/texture.png",
//            Transform(vec3(0f), vec3(0), 1f)
//        ).read()

    val dave =
        ObjModel(
            PROJECT_ROOT + "/models/Sebastian_Lague_models/dave.obj",
            PROJECT_ROOT + "/models/Sebastian_Lague_models/daveTex.png",
            Transform(vec3(0f, -0.1f, -0.15f), vec3(0), 1 / 8f)
        ).read()
    val propeller =
        ObjModel(
            PROJECT_ROOT + "/models/Sebastian_Lague_models/propeller.obj",
            Color.black,//PROJECT_ROOT + "/models/texture.png",
            Transform(vec3(0f, 0f, 0f), vec3(0), 1 / 2f)
        ).read()
    val plane =
        ObjModel(
            PROJECT_ROOT + "/models/Sebastian_Lague_models/biplane.obj",
            PROJECT_ROOT + "/models/Sebastian_Lague_models/colMap.png",
            Transform(vec3(0f, 5f, 0f), vec3(0), 1 / 2f),
            arrayListOf(dave, propeller)
        ).read()

    val cloud =
        ObjModel(
            PROJECT_ROOT + "/models/Sebastian_Lague_models/cloud.obj",
            Color.white,
            Transform(vec3(0f, 20f, 0f), vec3(0))
        ).read()

    val sky =
        ObjModel(
            PROJECT_ROOT + "/models/sphere.obj",
            Color.skyBlue,
            Transform(vec3(0), vec3(0), 100f),
        ).read()


    val mountains =
        ObjModel(
            PROJECT_ROOT + "/models/mountains.obj",
            PROJECT_ROOT + "/models/mountains.png",
            Transform(vec3(0), vec3(90f, 0f, 0f), 4f)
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
        box,
        suzanne,
        dragon,
        teapot,
//        tri,
        dave,
        plane,
        propeller,
        sky,
        mountains,
    )

    val lights = arrayListOf<Light>(
        pointLight1
    )

    init {
        // add model for each light so we can see where the light is
//        for (light in lights)
//            models.add(light.getModel())

        val numClouds = 25
        for (i in 0..<numClouds) {
            val randCloud = cloud.clone()
            val randPos = vec3(Random.nextInt(-30, 30), Random.nextInt(1, 16), Random.nextInt(-30, 30))
            val randAngle = vec3(Random.nextInt(-2, 2), Random.nextInt(0, 360), Random.nextInt(-2, 2))
            randCloud.update(Transform(randPos, randAngle, Random.nextInt(1, 10).toFloat()), 1f)
            models.add(randCloud)
        }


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

    private val camOffset = vec3(0f, 1.5f, -5f)
    private val cam =
        Camera(Transform(plane.transform.offset + camOffset, vec3(0, 0, 1)), WIDTH, HEIGHT)//TODO: pass target idk

    //        Camera(Transform(vec3(3.5f,0f,1.7f), vec3(1.030701, -0.010322, 1.025639)-vec3(0,0,2)), WIDTH, HEIGHT)//TODO: pass target idk
    private val data = SceneData(models, lights, cam)
    private var speed = 0.4f

    override fun data(): SceneData {
        return data
    }

    private var acc = 0f
    private var tmp = Mat3()
    private var move = vec2(0)
    private val epsilon = 0.2f
    override fun update(target: RenderTarget, dt: Float) {

        plane.transform.m = tmp.copy()

        val heading = plane.transform.m * vec3(0f, 0f, 2f)
//        val heading = plane.transform.m * vec3(0f, 0f, 0.0f)

        if (IsKeyDown(KEY_LEFT_CONTROL)) speed = 1.0f
        if (IsKeyUp(KEY_LEFT_CONTROL)) speed = 0.4f
        if (IsKeyDown(KEY_UP) || IsKeyDown(KEY_W)) move.y += speed
        if (IsKeyDown(KEY_DOWN) || IsKeyDown(KEY_S)) move.y -= speed
        if (IsKeyDown(KEY_RIGHT) || IsKeyDown(KEY_D)) move.x -= speed
        if (IsKeyDown(KEY_LEFT) || IsKeyDown(KEY_A)) move.x += speed

        //this is a hack
        move.x = clamp(move.x, -4f, 4f)
        move.y = clamp(move.y, -4f, 4f)
        // decay
        if (move.x * sign(move.x) < epsilon) move.x = 0f
        else if (move.x != 0f) move.x -= sign(move.x) * 0.2f
        if (move.y * sign(move.y) < epsilon) move.y = 0f
        else if (move.y != 0f) move.y -= sign(move.y) * 0.2f

        val mov_len = move.length()
        val initial = vec2(0f, 1f)
        val angle_x = if (move.x != 0f || move.y != 0f) {
            sign(move.x) * 30 * acos((initial * move) / mov_len)
        } else 0f
        val inital_y = vec2(1f, 0f)
        val angle_y = if (move.x != 0f || move.y != 0f) {
            sign(move.y) * 10 * acos((inital_y * move) / mov_len)
        } else 0f

        propeller.update(Transform(vec3(0f), vec3(0f, 0f, 720f)), dt)
        plane.update(Transform(heading * speed * 5f, vec3(angle_y, 0f, 0f)), dt)

        // everything below this is a hack
        acc += angle_x * dt
        plane.transform.m =
            rotateBasisAroundAxis(plane.transform.m, acc / 100, UP_VEC3)// rotate around world space/global y-axis
        plane.childModels.map {
            it.transform.m =
                rotateBasisAroundAxis(it.transform.m, acc / 100, UP_VEC3)// rotate around world space/global y-axis
            val parentToChild = it.transform.offset - plane.transform.offset
            it.transform.offset = (it.transform.m * parentToChild) + plane.transform.offset
        }

        cam.transform.offset = plane.transform.offset + plane.transform.m * camOffset
        cam.changeLookAtVec(plane.transform.offset - cam.transform.offset)

        //everything past here is only visual

        val localXAxis = plane.transform.m * vec3(1, 0, 0)
        val pitch = -move.y * 0.1f
        plane.transform.m =
            rotateBasisAroundAxis(plane.transform.m, pitch, localXAxis)// rotate around local x axis
        plane.childModels.map {
            it.transform.m =
                rotateBasisAroundAxis(
                    it.transform.m, pitch, localXAxis
                )// rotate around world space/global y-axis
            val parentToChild = it.transform.offset - plane.transform.offset
            it.transform.offset = (it.transform.m * parentToChild) + plane.transform.offset
        }

        val localZAxis = plane.transform.m * vec3(0, 0, 1)
        val angleSideways = -move.x * 0.25f
        tmp = plane.transform.m.copy()
        plane.transform.m =
            rotateBasisAroundAxis(plane.transform.m, angleSideways, localZAxis)// rotate around local z axis
        plane.childModels.map {
            it.transform.m =
                rotateBasisAroundAxis(
                    it.transform.m, angleSideways, localZAxis
                )// rotate around world space/global y-axis
            val parentToChild = it.transform.offset - plane.transform.offset
            it.transform.offset = (it.transform.m * parentToChild) + plane.transform.offset
        }
    }

}
