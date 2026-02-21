package org.example

import kotlin.math.*

class Camera(var transform: Transform, width: Int, height: Int) {
    private var basisVectors: Mat3
    val fov: Float
    val top: Float
    val bottom: Float
    val left: Float
    val right: Float

    init {
        val lookAtVec = transform.rotation
        val k = (-lookAtVec).norm()
        val i = (UP_VEC3 x k).norm()
        val j = (k x i).norm()
        basisVectors = Mat3(i, j, k)

        val filmApertureWidth = 0.98f
        val filmApertureHeight = 0.735f
        val nearClippingPlane = 1f
        val focalLength = 20f

        val inchToMm = 25.4f;
        val filmAspectRatio = filmApertureWidth / filmApertureHeight
        val deviceAspectRatio = width / height.toFloat()
        val tmp_top = ((filmApertureHeight * inchToMm / 2) / focalLength) * nearClippingPlane;
        val tmp_right = ((filmApertureWidth * inchToMm / 2) / focalLength) * nearClippingPlane;

        // field of view (horizontal)
        fov = 2f * 180f / Math.PI.toFloat() * atan((filmApertureWidth * inchToMm / 2) / focalLength);
        var xscale = 1f
        var yscale = 1f
        if (filmAspectRatio > deviceAspectRatio)
            xscale = deviceAspectRatio / filmAspectRatio
        else
            yscale = filmAspectRatio / deviceAspectRatio
        right = tmp_right * xscale
        top = tmp_top * yscale
        bottom = -top
        left = -right
    }

    fun getBasisVectors(): Mat3 {
        return basisVectors
    }

    fun move(t: Transform) {
        transform.offset += t.offset
        transform.rotation = t.rotation
        transform.updateRot()
        basisVectors =
            rotateBasisAroundAxis(basisVectors, t.rotation.x, basisVectors.i) // rotate around camera's local x-axis
        basisVectors =
            rotateBasisAroundAxis(basisVectors, t.rotation.y, UP_VEC3)// rotate around world space/global y-axis
    }

    fun changeLookAtVec(lookAtVec: vec3) {
        val k = (-lookAtVec).norm()
        val i = (UP_VEC3 x k).norm()
        val j = (k x i).norm()
        basisVectors = Mat3(i, j, k)
    }

}
