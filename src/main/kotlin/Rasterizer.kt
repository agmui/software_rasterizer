package org.example

import kotlinx.coroutines.*
import java.lang.Math.clamp
import kotlin.math.*

object Rasterizer {

    data class RasterPoint(val v: vec3, val uv: vec2, val n: vec3) {
        constructor(vertexData: VertexData) : this(vertexData.vertex, vertexData.uv, vertexData.normal)
    }

    private fun vertexToCamSpace(vertex: vec3, transform: Transform, cam: Camera): vec3 {
        val transformToWorld = transform(vertex) // model to world space
        // Note: for orthonormal basis vectors its inverse is equal to its transpose
        val camCoordinateFrame = cam.getBasisVectors().transpose()
        val transformToCamSpace = camCoordinateFrame * (transformToWorld - cam.transform.offset)
        transformToCamSpace.z =
            -transformToCamSpace.z // flips z basis vec to point in the same dir as look at vec (makes cam a left-handed system)
        return transformToCamSpace
    }

    val nearClippingPlane = 0.1f
    private fun genRasterPoints(model: Model, cam: Camera): ArrayList<RasterPoint> {
        val vertexArr = ArrayList<RasterPoint>(model.vertexDataArr.size)
        for (i in 0 until model.vertexDataArr.size step 3) {
            val vertData0 = model.vertexDataArr[i + 0].copy()
            val vertData1 = model.vertexDataArr[i + 1].copy()
            val vertData2 = model.vertexDataArr[i + 2].copy()
            val newV0 = vertexToCamSpace(vertData0.vertex, model.transform, cam)
            val newV1 = vertexToCamSpace(vertData1.vertex, model.transform, cam)
            val newV2 = vertexToCamSpace(vertData2.vertex, model.transform, cam)
            vertData0.normal = model.transform.m * vertData0.normal // update normal vectors
            vertData1.normal = model.transform.m * vertData1.normal
            vertData2.normal = model.transform.m * vertData2.normal


            //TODO: dont use NDC's value? it causes extra computation
            // cuz we can still render tri fine without needing to split triangle
            // with nearClippingPlane being 0.01f???

            val aRes = newV0.z <= nearClippingPlane
            val bRes = newV1.z <= nearClippingPlane
            val cRes = newV2.z <= nearClippingPlane
            val numPointsBehind = aRes.toInt() + bRes.toInt() + cRes.toInt()

            vertData0.vertex = newV0
            vertData1.vertex = newV1
            vertData2.vertex = newV2


            when (numPointsBehind) {
                0 -> {
                    vertexArr.add(RasterPoint(vertData0))
                    vertexArr.add(RasterPoint(vertData1))
                    vertexArr.add(RasterPoint(vertData2))
                }

                1 -> {
                    val arr = arrayOf(vertData0, vertData1, vertData2)
                    val indexOfPointBehind = if (aRes) 0 else if (bRes) 1 else 2
                    val pointBehindData = arr[indexOfPointBehind]
                    val pointAData = arr[(indexOfPointBehind + 1) % 3]
                    val pointBData = arr[(indexOfPointBehind + 2) % 3]
                    val pointBehind = pointBehindData.vertex
                    val pointA = pointAData.vertex
                    val pointB = pointBData.vertex

                    val ratioA = (nearClippingPlane - pointBehind.z) / (pointA.z - pointBehind.z)
                    val ratioB = (nearClippingPlane - pointBehind.z) / (pointB.z - pointBehind.z)

                    val newPointAData = pointBehindData.copy()
                    val newPointBData = pointBehindData.copy()

                    newPointAData.vertex = lerp(pointA, pointBehind, ratioA)
                    newPointAData.uv = lerp(pointAData.uv, pointBehindData.uv, ratioA)
                    newPointAData.normal = lerp(pointAData.normal, pointBehindData.normal, ratioA).norm()
                    //TODO: check if we need to call norm()

                    newPointBData.vertex = lerp(pointB, pointBehind, ratioB)
                    newPointBData.uv = lerp(pointBData.uv, pointBehindData.uv, ratioB)
                    newPointBData.normal = lerp(pointBData.normal, pointBehindData.normal, ratioB).norm()

                    vertexArr.add(RasterPoint(pointAData))
                    vertexArr.add(RasterPoint(pointBData))
                    vertexArr.add(RasterPoint(newPointAData))

                    vertexArr.add(RasterPoint(pointBData))
                    vertexArr.add(RasterPoint(newPointBData))
                    vertexArr.add(RasterPoint(newPointAData))
                }

                2 -> {
                    val arr = arrayOf(vertData0, vertData1, vertData2)
                    val indexOfPointInFront = if (!aRes) 0 else if (!bRes) 1 else 2
                    val pointInFrontData = arr[indexOfPointInFront]
                    val pointAData = arr[(indexOfPointInFront + 1) % 3]
                    val pointBData = arr[(indexOfPointInFront + 2) % 3]
                    val pointInFront = pointInFrontData.vertex
                    val pointA = pointAData.vertex
                    val pointB = pointBData.vertex

                    val ratioA = (nearClippingPlane - pointInFront.z) / (pointA.z - pointInFront.z)
                    val ratioB = (nearClippingPlane - pointInFront.z) / (pointB.z - pointInFront.z)

                    pointAData.vertex = lerp(pointA, pointInFront, ratioA)
                    pointAData.uv = lerp(pointAData.uv, pointInFrontData.uv, ratioA)
                    pointAData.normal = lerp(pointAData.normal, pointInFrontData.normal, ratioA)//.norm()

                    pointBData.vertex = lerp(pointB, pointInFront, ratioB)
                    pointBData.uv = lerp(pointBData.uv, pointInFrontData.uv, ratioB)
                    pointBData.normal = lerp(pointBData.normal, pointInFrontData.normal, ratioB)//.norm()

                    vertexArr.add(RasterPoint(pointInFrontData))
                    vertexArr.add(RasterPoint(pointAData))
                    vertexArr.add(RasterPoint(pointBData))
                }

                3 -> continue
            }
        }
        return vertexArr
    }

    private fun vertexToScreenSpace(
        target: RenderTarget,
        transformToCamSpace: vec3,
        cam: Camera
    ): vec3 {
        /*
                val transformToWorld = transform(vertex) // model to world space
                // Note: for orthonormal basis vectors its inverse is equal to its transpose
                val camCoordinateFrame = cam.getBasisVectors().transpose()
                // TODO: determine if this needs to be here
        //        camCoordinateFrame.i *= transform.scale
        //        camCoordinateFrame.j *= transform.scale
        //        camCoordinateFrame.k *= transform.scale
                val transformToCamSpace = camCoordinateFrame * (transformToWorld - cam.transform.offset)
        //        if (transformToCamSpace.z > 0) return vec3(0) // exit early if points are behind cam
                transformToCamSpace.z =
                    -transformToCamSpace.z // flips z basis vec to point in the same dir as look at vec (makes cam a left-handed system)
        */

//        val screenHeight_world = tan(cam.fov / 2) * 2
//        val pixelsPerWorldUnit = (target.height / screenHeight_world / transformToCamSpace.z)
//        val pixel_cord = vec2(transformToCamSpace.x, transformToCamSpace.y) * pixelsPerWorldUnit
//        pixel_cord.y = -pixel_cord.y
//        pixel_cord.x += target.width / 2f
//        pixel_cord.y += target.height / 2f
//
//        return Pair(pixel_cord, transformToCamSpace.z)


        val pixelsPerWorldUnit = (1f / transformToCamSpace.z)
        val vertexScreen = vec2(transformToCamSpace.x, transformToCamSpace.y) * pixelsPerWorldUnit

        val t = cam.top
        val b = cam.bottom
        val l = cam.left
        val r = cam.right

        val rl = r - l
        val tb = t - b

//        val NDC = vec2(0)
//        NDC.x = 2 * vertexScreen.x / (r - l) - (r + l) / (r - l)
//        NDC.y = 2 * vertexScreen.y / (t - b) - (t + b) / (t - b)

        val NDC = vec2(
            2 * vertexScreen.x / rl - (r + l) / rl,
            2 * vertexScreen.y / tb - (t + b) / tb
        )

        val output = vec3(
            (NDC.x + 1f) * 0.5f * target.width,
            (1f - NDC.y) * 0.5f * target.height,
            transformToCamSpace.z
        )
        return output
    }


    val totalLighting = vec3(0f, 1f, 0f).norm() // sun
    fun render(target: RenderTarget, data: SceneData) {
        runBlocking {
            withContext(Dispatchers.Default) {

                val jobs = arrayListOf<Job>()
                for (model in data.models) {
                    jobs.add(
                        this.launch {
                            model.rasterPoints = genRasterPoints(model, data.cam)
                        }
                    )
                }
                jobs.forEach { it.join() }

//        for (model in data.models) {
//                model.rasterPoints = genRasterPoints(model, data.cam)
//        }

                for (model in data.models) {
                    for (i in 0 until model.rasterPoints.size step 3) {

                        val (v0, uv0, n0) = model.rasterPoints[i]
                        val (v1, uv1, n1) = model.rasterPoints[i + 1]
                        val (v2, uv2, n2) = model.rasterPoints[i + 2]
                        val pointA = vertexToScreenSpace(target, v0, data.cam)
                        val pointB = vertexToScreenSpace(target, v1, data.cam)
                        val pointC = vertexToScreenSpace(target, v2, data.cam)
                        val a = pointA.xy()
                        val b = pointB.xy()
                        val c = pointC.xy()

                        /*
                        //TODO: dont use NDC's value? it causes extra computation
                        // cuz we can still render tri fine without needing to split triangle
                        // with nearClippingPlane being 0.01f???
                        val nearClippingPlane = 1f

                        val aRes = a_depth <= nearClippingPlane
                        val bRes = b_depth <= nearClippingPlane
                        val cRes = c_depth <= nearClippingPlane
                        val numPointsBehind = aRes.toInt() + bRes.toInt() + cRes.toInt()
                        */

                        // TODO: properly implement light
                        /*
                        var totalLighting = vec3(0)
                        for (light in data.lights) {
                            val dirToLight = (light.getPos() - v0)
                            totalLighting += dirToLight / dirToLight.length()
                            //TODO: check that it is unobstructed to light
                        }
                        */

                        val ab = (b - a).perpendicular()
                        val bc = (c - b).perpendicular()
                        val ca = (a - c).perpendicular()

                        val min_x = clamp(min(a.x, min(b.x, c.x)).toLong(), 0, target.width - 1)
                        val min_y = clamp(min(a.y, min(b.y, c.y)).toLong(), 0, target.height - 1)
                        val max_x = clamp(max(a.x, max(b.x, c.x)).toLong(), 0, target.width - 1)
                        val max_y = clamp(max(a.y, max(b.y, c.y)).toLong(), 0, target.height - 1)

                        val invDepths = vec3(1f / pointA.z, 1f / pointB.z, 1f / pointC.z)

                        val totalArea = -((b.x - a.x) * (c.y - a.y) - (c.x - a.x) * (b.y - a.y))
                        val inverseSum = 1f / totalArea

                        val p = vec2(0)
                        for (y in min_y..max_y) {


                            for (x in min_x..max_x) {
                                p.x = x.toFloat()
                                p.y = y.toFloat()

                                val ap = p - a
                                val bp = p - b
                                val cp = p - c

                                val w1 = bp * bc
                                val w2 = cp * ca
                                val w3 = ap * ab

                                if (w1 >= 0 && w2 >= 0 && w3 >= 0 && totalArea > 0) {
                                    val weight = vec3(w1, w2, w3) * inverseSum
                                    var weightOverDepth =
                                        vec3(invDepths.x * weight.x, invDepths.y * weight.y, invDepths.z * weight.z)
                                    val depth = 1f / weightOverDepth.sum()
                                    val offset = y * target.width + x


                                    if (depth >= target.depthBuffer[offset]) continue
                                    weightOverDepth *= depth

//                            var cord = vec2(0)//(tx * weight.x + ty * weight.y + tz * weight.z) * depth
//                            val cord =
//                                (uv0 * weight.x / a_depth + uv1 * weight.y / b_depth + uv2 * weight.z / c_depth) * depth
                                    val textureCord =
                                        (uv0 * weightOverDepth.x + uv1 * weightOverDepth.y + uv2 * weightOverDepth.z)// * depth
                                    textureCord.x = clamp(textureCord.x, 0f, 0.999f) // This is a hack
                                    textureCord.y = clamp(textureCord.y, 0f, 0.999f)

                                    //TODO: should be in shader
                                    val pxCord_x = (textureCord.x * model.texture.width).toInt()
                                    val pxCord_y = (textureCord.y * model.texture.height).toInt()

//                            target.colorBuffer[y, x] = model.texture[pxCord_y, pxCord_x]


                                    val interpNormal =
//                                (n0 * weight.x + n1 * weight.y + n2 * weight.z) //* depth
                                        (n0 * weightOverDepth.x + n1 * weightOverDepth.y + n2 * weightOverDepth.z)// * depth

                                    //TODO: move into shader
//                            val flatShadedNormals = (((n0 + n1 + n2) / 3f).norm() + 1f) * .5f

//                            val scale = (interpNormal.norm() + 1f) * .5f

                                    val lightingIntensity = ((interpNormal.norm() * totalLighting) + 1f) * .5f
//                            target.colorBuffer[y, x] =
                                    target.colorBuffer[offset] =
//                                vec3(1/depth)
//                                    vec3(lightingIntensity)
                                        lightingIntensity * model.texture[pxCord_y, pxCord_x]
//                                flatShadedNormals
                                    target.depthBuffer[offset] = depth
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}
