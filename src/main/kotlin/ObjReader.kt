package org.example

import java.io.File
import java.io.BufferedReader

interface ModelReader {
    fun read(): Model
}

data class ObjModel(
    val path: String,
    val texturePath: String,
    val transform: Transform,
    val childModels: ArrayList<Model> = arrayListOf()
) : ModelReader {
    private var color: vec3 = Color.pink

    constructor(path: String, color: vec3, transform: Transform, childModels: ArrayList<Model> = arrayListOf()) : this(
        path,
        "",
        transform,
        childModels
    ) {
        this.color = color
    }

    override fun read(): Model {
        val bufferedReader: BufferedReader = File(path).bufferedReader()
        val inputString = bufferedReader.use { it.readText() }

        val vertices = ArrayList<vec3>()
        val normals = ArrayList<vec3>()
        val uv = ArrayList<vec2>()
        val vertexData = ArrayList<VertexData>()

        data class Face(val v: Int, val vt: Int, val vn: Int) {
            override fun toString(): String {
                return "$v/$vt/$vn"
            }
        }

        for (line in inputString.lines()) {
            if (line.isEmpty()) {
                continue
            }
            when (line[0]) {
                '#' -> continue
                'o' -> println("found obj: ${line.substring(2)}")
                'g' -> println("found group: ${line.substring(2)}")
//                    's' ->
                'v' -> when (line[1]) {
                    ' ' -> {
                        val values = line.split(" ")
                        val v = vec3(values[1].toFloat(), values[2].toFloat(), values[3].toFloat())
                        vertices.add(v)
                    }

                    'n' -> {
                        val values = line.split(" ").filter { s -> s != "" }
                        val v = vec3(values[1].toFloat(), values[2].toFloat(), values[3].toFloat())
                        normals.add(v)
                    }

                    't' -> {
                        val values = line.split(" ").filter { s -> s != "" }
                        val v = vec2(values[1].toFloat(), values[2].toFloat())
                        uv.add(v)
                    }
                }

                'f' -> {
                    val values = line.split(" ")
                    val face_start_index = vertexData.size
                    for (i in 1..<values.size) {
                        if (values[i].contains("/")) {
                            val (v, vt, vn) = values[i].split("/")
                            if (i > 3) {
                                vertexData.add(vertexData[face_start_index])
                                vertexData.add(vertexData[vertexData.size - 2])
                            }
                            val vertIndex = if (v.toInt() < 0) vertices.size + v.toInt() else v.toInt() - 1
                            val vert = vertices[vertIndex]
                            val uvMap = if (vt == "") vec2(0) else uv[vt.toInt() - 1]
                            val vnIndex = if (vn.toInt() < 0) normals.size + vn.toInt() else vn.toInt() - 1
                            val normal = normals[vnIndex]
                            vertexData.add(VertexData(vert, uvMap, normal))
                        } else {// TODO: merge with top
                            val v = values[i]
                            if (i > 3) {
                                vertexData.add(vertexData[0])
                                vertexData.add(vertexData[vertexData.size - 2])
                            }
                            val vert = vertices[v.toInt() - 1]
                            vertexData.add(VertexData(vert, vec2(1), vec3(1)))
                        }
                    }
                }
            }
        }

        val randColor =
            Array(vertexData.size) { vec3(randomGen.nextFloat(), randomGen.nextFloat(), randomGen.nextFloat()) }
        return Model(
            path,
            vertexData.toTypedArray(),
            if (texturePath == "") Texture(color) else Texture(texturePath),
            transform,
            childModels
        )
    }
}
