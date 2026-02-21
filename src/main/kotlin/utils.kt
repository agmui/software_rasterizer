package org.example

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class vec2(var x: Float, var y: Float) {
    constructor(x: Double, y: Double) : this(x.toFloat(), y.toFloat())
    constructor(f: Float) : this(f, f)
    constructor(i: Int) : this(i.toFloat(), i.toFloat())

    inline operator fun minus(v2: vec2): vec2 {
        return vec2(x - v2.x, y - v2.y)
    }

    inline operator fun plus(v2: vec2): vec2 {
        return vec2(x + v2.x, y + v2.y)
    }

    inline operator fun times(v2: vec2): Float {
        return x * v2.x + y * v2.y
    }

    operator fun times(s: Int): vec2 {
        return vec2(x * s, y * s)
    }

    inline operator fun times(s: Float): vec2 {
        return vec2(x * s, y * s)
    }


    // rotates vector 90 deg ccw
    inline fun perpendicular(): vec2 {
        return vec2(y, -x)
    }

    fun length(): Float {
        return sqrt(x * x + y * y)
    }

    fun norm(): vec2 {
        val len = length()
        return vec2(x / len, y / len)
    }

    operator fun div(n: Float): vec2 {
        return vec2(x / n, y / n)
    }
}

operator fun Float.times(i: vec2): vec2 {
    return i * this
}

data class vec3(var x: Float, var y: Float, var z: Float) {
    constructor(f: Float) : this(f, f, f)
    constructor(i: Int) : this(i.toFloat())
    constructor(x: Double, y: Double, z: Double) : this(x.toFloat(), y.toFloat(), z.toFloat())
    constructor(x: Int, y: Int, z: Int) : this(x.toFloat(), y.toFloat(), z.toFloat())
    constructor(v: vec2, f: Float) : this(v.x, v.y, f)

    fun xy(): vec2 {
        return vec2(x, y)
    }

    operator fun unaryMinus(): vec3 {
        return vec3(-x, -y, -z)
    }

    operator fun minus(v2: vec2): vec2 {
        return vec2(x - v2.x, y - v2.y)
    }

    inline operator fun plus(v2: vec3): vec3 {
        return vec3(x + v2.x, y + v2.y, z + v2.z)
    }

    operator fun plus(f: Float): vec3 {
        return vec3(x + f, y + f, z + f)
    }

    operator fun plus(i: Int): vec3 {
        return vec3(x + i, y + i, z + i)
    }

    operator fun minus(v2: vec3): vec3 {
        return vec3(x - v2.x, y - v2.y, z - v2.z)
    }

    inline operator fun times(s: Float): vec3 {
        return vec3(x * s, y * s, z * s)
    }

    operator fun times(v: vec3): Float {
        return x * v.x + y * v.y + z * v.z
    }

    infix fun x(v: vec3): vec3 {
        return vec3(
            y * v.z - z * v.y,
            z * v.x - x * v.z,
            x * v.y - y * v.x
        )
    }

    operator fun div(d: Float): vec3 {
        return vec3(x / d, y / d, z / d)
    }

    fun length(): Float {
        return sqrt(x * x + y * y + z * z)
    }

    fun norm(): vec3 {
        val len = length()
        return vec3(x / len, y / len, z / len)
    }

    fun sum(): Float {
        return x + y + z
    }
}

inline operator fun Float.times(i: vec3): vec3 {
    return i * this
}

operator fun Float.div(i: vec3): vec3 {
    return vec3(this / i.x, this / i.y, this / i.z)

}

data class Mat2(var i: vec2, var j: vec2) {
    operator fun times(v: vec2): vec2 {
        return v.x * i + v.y * j
    }
}

data class Mat3(var i: vec3 = vec3(1, 0, 0), var j: vec3 = vec3(0, 1, 0), var k: vec3 = vec3(0, 0, 1)) {
    operator fun times(v: vec3): vec3 {
        return v.x * i + v.y * j + v.z * k
    }

    operator fun times(m: Mat3): Mat3 {
        return Mat3(this * m.i, this * m.j, this * m.k)
    }

    fun transpose(): Mat3 {
        return Mat3(
            vec3(i.x, j.x, k.x),
            vec3(i.y, j.y, k.y),
            vec3(i.z, j.z, k.z),
        )
    }
}

/*
data class Mat3(
    var a: Float, var b: Float, var c: Float,
    var d: Float, var e: Float, var f: Float,
    var g: Float, var h: Float, var i: Float
) {
    operator fun times(v: vec3): vec3 {
        return vec3(
            v.x * a + v.y * b + v.z * c,
            v.x * d + v.y * e + v.z * f,
            v.x * g + v.y * h + v.z * i
        )
    }
}
*/

object Color {
    val red = vec3(1f, 0f, 0f)
    val green = vec3(0f, 1f, 0f)
    val blue = vec3(0f, 0f, 1f)
    val skyBlue = vec3(0.529f, 0.808f, 0.98f)
    val yellow = vec3(1f, 1f, 0f)
    val orange = vec3(235 / 255f, 119 / 255f, 0f)
    val turquoise = vec3(0f, 1f, 1f)
    val purple = vec3(1f, 0f, 1f)
    val pink = vec3(1f, 0.2f, 0.9f)
    val white = vec3(1f, 1f, 1f)
    val black = vec3(0f, 0f, 0f)
    val gray = vec3(0.5f, 0.5f, 0.5f)
}

val ZERO_VEC2 = vec2(0f, 0f)
val ZERO_VEC3 = vec3(0f, 0f, 0f)
val UP_VEC3 = vec3(0f, 1f, 0f)

fun Rot_x(theta: Float): Mat3 {
    return Mat3(
        vec3(1f, 0f, 0f),
        vec3(0f, cos(theta), -sin(theta)),
        vec3(0f, sin(theta), cos(theta))
    )
}

fun Rot_y(theta: Float): Mat3 {
    return Mat3(
        vec3(cos(theta), 0f, sin(theta)),
        vec3(0f, 1f, 0f),
        vec3(-sin(theta), 0f, cos(theta))
    )
}

fun Rot_z(theta: Float): Mat3 {
    return Mat3(
        vec3(cos(theta), -sin(theta), 0f),
        vec3(sin(theta), cos(theta), 0f),
        vec3(0f, 0f, 1f)
    )
}

val Rot_x90 = Rot_x(Math.toRadians(90.0).toFloat())
val Rot_y90 = Rot_y(Math.toRadians(90.0).toFloat())
val Rot_x1 = Rot_x(Math.toRadians(1.0).toFloat())
val Rot_y1 = Rot_y(Math.toRadians(1.0).toFloat())
val Rot_x1y1 = Rot_x1 * Rot_y1
val Rot_x45 = Rot_x(Math.toRadians(45.0).toFloat())
val Rot_y45 = Rot_y(Math.toRadians(45.0).toFloat())
val Rot_z45 = Rot_z(Math.toRadians(45.0).toFloat())
val Rot_x45y45 = Rot_x45 * Rot_y45
val Rot_x45y45z45 = Rot_x45 * Rot_y45 * Rot_z45

//https://en.wikipedia.org/w/index.php?title=Euler%E2%80%93Rodrigues_formula
fun rotateAroundAxis(v: vec3, angle: Float, axis: vec3): vec3 {
    val axisNorm = axis.norm()
    val phi = angle / 2f
    val a = cos(phi)
    val tmp = sin(phi)
    val b = axisNorm.x * tmp
    val c = axisNorm.y * tmp
    val d = axisNorm.z * tmp

    val w = vec3(b, c, d)

    val wv = (w x v)
    return v + 2f * a * wv + 2f * (w x wv)
}

fun rotateBasisAroundAxis(m: Mat3, angle: Float, axis: vec3): Mat3 {
    val axisNorm = axis.norm()
    val phi = angle / 2f
    val a = cos(phi)
    val tmp = sin(phi)
    val b = axisNorm.x * tmp
    val c = axisNorm.y * tmp
    val d = axisNorm.z * tmp

    val w = vec3(b, c, d)

    val wx = (w x m.i)
    val wy = (w x m.j)
    val wz = (w x m.k)
    return Mat3(
        m.i + 2f * a * wx + 2f * (w x wx),
        m.j + 2f * a * wy + 2f * (w x wy),
        m.k + 2f * a * wz + 2f * (w x wz)
    )
}

data class Transform(var offset: vec3 = vec3(0), var rotation: vec3 = vec3(0), var scale: Float = 1f) {
    var m: Mat3 = Rot_x(rotation.x) * Rot_y(rotation.y) * Rot_z(rotation.z)

    // rotation input is in deg stored as rad
    init {
        rotation = vec3(
            Math.toRadians(rotation.x.toDouble()).toFloat(),
            Math.toRadians(rotation.y.toDouble()).toFloat(),
            Math.toRadians(rotation.z.toDouble()).toFloat()
        )
        updateRot()
    }

    fun updateRot() {

        m = Rot_x(rotation.x) * Rot_y(rotation.y) * Rot_z(rotation.z)
        updateScale()
    }

    fun updateScale() {
        m.i *= scale
        m.j *= scale
        m.k *= scale
    }

    operator fun invoke(v: vec3): vec3 {
        return m * v + offset
    }

}

fun lerp(from: Float, to: Float, progress: Float): Float {
    return to - (to - from) * progress
}

fun lerp(from: vec2, to: vec2, progress: Float): vec2 {
    return to - (to - from) * progress
}

fun lerp(from: vec3, to: vec3, progress: Float): vec3 {
    return to - (to - from) * progress
}

val boxColors = arrayOf(
    Color.red, Color.red,
    Color.green, Color.green,
    Color.blue, Color.blue,
    Color.white, Color.white,
    Color.yellow, Color.yellow,
    Color.purple, Color.purple,
)

val INF = Float.POSITIVE_INFINITY

fun Boolean.toInt() = if (this) 1 else 0
