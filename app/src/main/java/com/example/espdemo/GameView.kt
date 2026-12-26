package com.example.espdemo

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

// Coordinate system: left-handed, +X right, +Y up, +Z forward.
// cam = [x, y, z, yaw, pitch, fovY]; yaw around +Y, pitch around +X (positive = up).
// Screen: origin top-left, pixels. Identical formulas to the Windows demo (tested).
object Math3d {
    const val NEAR = 0.1f
    const val ENTITY_HW = 0.35f
    const val ENTITY_H = 1.8f

    fun worldToCam(cam: FloatArray, px: Float, py: Float, pz: Float, out: FloatArray) {
        val dx = px - cam[0]; val dy = py - cam[1]; val dz = pz - cam[2]
        val sy = sin(cam[3]); val cy = cos(cam[3])
        val sp = sin(cam[4]); val cp = cos(cam[4])
        val x1 = dx * cy - dz * sy
        val z1 = dx * sy + dz * cy
        out[0] = x1
        out[1] = dy * cp - z1 * sp
        out[2] = dy * sp + z1 * cp
    }

    fun project(cam: FloatArray, w: Int, h: Int, v: FloatArray, out: FloatArray): Boolean {
        if (v[2] <= NEAR) return false
        val f = (h * 0.5f) / tan(cam[5] * 0.5f)
        out[0] = w * 0.5f + f * v[0] / v[2]
        out[1] = h * 0.5f - f * v[1] / v[2]
        return out[0].isFinite() && out[1].isFinite()
    }

    fun w2s(cam: FloatArray, w: Int, h: Int, px: Float, py: Float, pz: Float, out: FloatArray): Boolean {
        val c = FloatArray(3)
        worldToCam(cam, px, py, pz, c)
        return project(cam, w, h, c, out)
    }

    // Projects the entity AABB (8 corners). Returns [l,t,r,b] or null if any corner
    // is behind the near plane (documented demo limitation: entity skipped).
    fun projectEntityBox(cam: FloatArray, w: Int, h: Int, x: Float, y: Float, z: Float): FloatArray? {
        var minX = 1e9f; var minY = 1e9f; var maxX = -1e9f; var maxY = -1e9f
        val s = FloatArray(2)
        for (ix in 0..1) for (iz in 0..1) for (iy in 0..1) {
            val px = x + if (ix == 1) ENTITY_HW else -ENTITY_HW
            val py = y + if (iy == 1) ENTITY_H else 0f
            val pz = z + if (iz == 1) ENTITY_HW else -ENTITY_HW
            if (!w2s(cam, w, h, px, py, pz, s)) return null
            if (s[0] < minX) minX = s[0]
            if (s[0] > maxX) maxX = s[0]
            if (s[1] < minY) minY = s[1]
            if (s[1] > maxY) maxY = s[1]
        }
        return floatArrayOf(minX, minY, maxX, maxY)
    }

    fun clipLineNear(a: FloatArray, b: FloatArray): Boolean {
        if (a[2] <= NEAR && b[2] <= NEAR) return false
        if (a[2] <= NEAR) {
            val t = (NEAR - a[2]) / (b[2] - a[2])
            a[0] += (b[0] - a[0]) * t; a[1] += (b[1] - a[1]) * t; a[2] = NEAR
        } else if (b[2] <= NEAR) {
            val t = (NEAR - b[2]) / (a[2] - b[2])
            b[0] += (a[0] - b[0]) * t; b[1] += (a[1] - b[1]) * t; b[2] = NEAR
        }
        return true
    }

    fun distance(cam: FloatArray, x: Float, y: Float, z: Float): Float {
        val dx = x - cam[0]; val dy = y - cam[1]; val dz = z - cam[2]
        return sqrt(dx * dx + dy * dy + dz * dz)
    }
}
