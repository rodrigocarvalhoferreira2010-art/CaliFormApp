package com.example.caliform.ui.components

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

class Exercise3DGlRenderer(
    initialExerciseId: String,
    initialVisualType: String,
    initialIsDarkTheme: Boolean,
    private val onFirstFrameRendered: () -> Unit = {}
) : GLSurfaceView.Renderer {

    @Volatile
    var exerciseId: String = initialExerciseId
    @Volatile
    var visualType: String = initialVisualType
    @Volatile
    var isDarkTheme: Boolean = initialIsDarkTheme
    @Volatile
    var isPlaying: Boolean = true
    @Volatile
    var speedMultiplier: Float = 1.0f
    @Volatile
    var yawDegrees: Float = 38f
    @Volatile
    var pitchDegrees: Float = 16f
    @Volatile
    var zoomFactor: Float = 1.0f

    private var firstFrameDispatched = false
    private var lastFrameNanos = 0L
    private var cyclePhase = 0.25f

    private var program = 0
    private var aPositionLoc = 0
    private var aNormalLoc = 0
    private var uMvpMatrixLoc = 0
    private var uModelMatrixLoc = 0
    private var uColorLoc = 0
    private var uLightDirLoc = 0

    private var sphereMesh: MeshBuffers? = null
    private var cylinderMesh: MeshBuffers? = null
    private var gridBuffer: FloatBuffer? = null
    private var gridVertexCount = 0

    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var viewportAspect = 1.5f

    private data class MeshBuffers(
        val vertexBuffer: FloatBuffer,
        val indexBuffer: ShortBuffer,
        val indexCount: Int
    )

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        program = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPositionLoc = GLES20.glGetAttribLocation(program, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(program, "aNormal")
        uMvpMatrixLoc = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(program, "uModelMatrix")
        uColorLoc = GLES20.glGetUniformLocation(program, "uColor")
        uLightDirLoc = GLES20.glGetUniformLocation(program, "uLightDir")

        sphereMesh = createUnitSphere(14, 20)
        cylinderMesh = createTaperedUnitCylinder(18)
        buildFloorGrid()
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val safeW = width.coerceAtLeast(1)
        val safeH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, safeW, safeH)
        viewportAspect = safeW.toFloat() / safeH.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 42f, viewportAspect, 0.1f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNanos = System.nanoTime()
        val dtSec = ((nowNanos - lastFrameNanos).coerceIn(0L, 100_000_000L)) / 1_000_000_000f
        lastFrameNanos = nowNanos

        if (isPlaying) {
            // Ciclo completo de subida + descida ~2.8 segundos a 1x
            cyclePhase = (cyclePhase + (dtSec * speedMultiplier) / 2.8f) % 1.0f
        }

        val progress = Exercise3DKinematics.pingPongProgress(cyclePhase)
        val pose = Exercise3DKinematics.computePose(exerciseId, visualType, progress)

        if (isDarkTheme) {
            GLES20.glClearColor(0.078f, 0.086f, 0.106f, 1.0f) // #14161B
        } else {
            GLES20.glClearColor(0.92f, 0.935f, 0.955f, 1.0f)
        }
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        if (program == 0) return
        GLES20.glUseProgram(program)

        val clampedPitch = pitchDegrees.coerceIn(-25f, 70f)
        val yawRad = Math.toRadians(yawDegrees.toDouble())
        val pitchRad = Math.toRadians(clampedPitch.toDouble())
        val baseDist = when (pose.apparatus) {
            ApparatusType.HIGH_BAR_225 -> 3.15f
            ApparatusType.PARALLEL_BARS_100 -> 2.65f
            ApparatusType.LOW_BAR_175 -> 2.55f
            ApparatusType.AB_BENCH -> 2.45f
            ApparatusType.FLOOR -> 2.35f
        }
        val camDist = (baseDist / zoomFactor.coerceIn(0.6f, 2.2f))
        val target = pose.focusCenter
        val eyeX = target.x + (camDist * cos(pitchRad) * sin(yawRad)).toFloat()
        val eyeY = target.y + (camDist * sin(pitchRad)).toFloat()
        val eyeZ = target.z + (camDist * cos(pitchRad) * cos(yawRad)).toFloat()

        Matrix.setLookAtM(
            viewMatrix, 0,
            eyeX, eyeY, eyeZ,
            target.x, target.y, target.z,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glUniform3f(uLightDirLoc, 0.45f, 0.85f, 0.55f)

        drawFloorGrid()
        drawParkApparatus(pose)
        drawMaleAthlete(pose)

        if (!firstFrameDispatched) {
            firstFrameDispatched = true
            onFirstFrameRendered()
        }
    }

    fun resetCamera() {
        yawDegrees = 38f
        pitchDegrees = 16f
        zoomFactor = 1.0f
    }

    fun release() {
        if (program != 0) {
            GLES20.glDeleteProgram(program)
            program = 0
        }
        sphereMesh = null
        cylinderMesh = null
        gridBuffer = null
    }

    private fun drawFloorGrid() {
        val buf = gridBuffer ?: return
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)

        if (isDarkTheme) {
            GLES20.glUniform4f(uColorLoc, 0.24f, 0.28f, 0.34f, 1.0f)
        } else {
            GLES20.glUniform4f(uColorLoc, 0.68f, 0.72f, 0.78f, 1.0f)
        }

        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 24, buf)
        buf.position(3)
        GLES20.glEnableVertexAttribArray(aNormalLoc)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 24, buf)

        GLES20.glDrawArrays(GLES20.GL_LINES, 0, gridVertexCount)
    }

    private fun drawParkApparatus(pose: Exercise3DPose) {
        val steelColor = if (isDarkTheme) floatArrayOf(0.55f, 0.60f, 0.68f, 1f) else floatArrayOf(0.32f, 0.36f, 0.44f, 1f)
        val darkSteel = floatArrayOf(0.24f, 0.27f, 0.32f, 1f)
        val accentRed = floatArrayOf(1.0f, 0.02f, 0.02f, 1f)   // #FF0505
        val accentOrange = floatArrayOf(1.0f, 0.478f, 0f, 1f)  // #FF7A00

        when (pose.apparatus) {
            ApparatusType.LOW_BAR_175 -> {
                val barY = if (pose.barHeightY > 0.2f) pose.barHeightY else 1.00f
                val barZ = if (exerciseId == "remada_barra_175") 0.25f else 0.35f
                drawSegment(Vec3(-0.75f, 0f, barZ), Vec3(-0.75f, barY + 0.04f, barZ), 0.035f, 0.035f, darkSteel)
                drawSegment(Vec3(0.75f, 0f, barZ), Vec3(0.75f, barY + 0.04f, barZ), 0.035f, 0.035f, darkSteel)
                drawSegment(Vec3(-0.78f, barY, barZ), Vec3(0.78f, barY, barZ), 0.024f, 0.024f, steelColor)
                drawSphere(Vec3(-0.78f, barY, barZ), 0.032f, accentOrange)
                drawSphere(Vec3(0.78f, barY, barZ), 0.032f, accentOrange)
            }
            ApparatusType.HIGH_BAR_225 -> {
                val barY = if (pose.barHeightY > 0.2f) pose.barHeightY else 2.25f
                drawSegment(Vec3(-0.82f, 0f, 0f), Vec3(-0.82f, barY + 0.06f, 0f), 0.04f, 0.04f, darkSteel)
                drawSegment(Vec3(0.82f, 0f, 0f), Vec3(0.82f, barY + 0.06f, 0f), 0.04f, 0.04f, darkSteel)
                drawSegment(Vec3(-0.84f, barY, 0f), Vec3(0.84f, barY, 0f), 0.024f, 0.024f, steelColor)
                drawSphere(Vec3(-0.84f, barY, 0f), 0.036f, accentRed)
                drawSphere(Vec3(0.84f, barY, 0f), 0.036f, accentRed)
            }
            ApparatusType.PARALLEL_BARS_100 -> {
                val barY = 1.00f
                val halfW = 0.27f
                // 4 postes
                drawSegment(Vec3(-halfW, 0f, -0.58f), Vec3(-halfW, barY, -0.58f), 0.032f, 0.032f, darkSteel)
                drawSegment(Vec3(-halfW, 0f, 0.58f), Vec3(-halfW, barY, 0.58f), 0.032f, 0.032f, darkSteel)
                drawSegment(Vec3(halfW, 0f, -0.58f), Vec3(halfW, barY, -0.58f), 0.032f, 0.032f, darkSteel)
                drawSegment(Vec3(halfW, 0f, 0.58f), Vec3(halfW, barY, 0.58f), 0.032f, 0.032f, darkSteel)
                // 2 barras paralelas
                drawSegment(Vec3(-halfW, barY, -0.62f), Vec3(-halfW, barY, 0.62f), 0.024f, 0.024f, steelColor)
                drawSegment(Vec3(halfW, barY, -0.62f), Vec3(halfW, barY, 0.62f), 0.024f, 0.024f, steelColor)
                drawSphere(Vec3(-halfW, barY, 0.62f), 0.028f, accentOrange)
                drawSphere(Vec3(halfW, barY, 0.62f), 0.028f, accentOrange)
            }
            ApparatusType.AB_BENCH -> {
                // Banco inclinado + apoio de pes + pega superior
                val benchLow = Vec3(0f, 0.34f, -0.45f)
                val benchHigh = Vec3(0f, 0.54f, 0.45f)
                drawSegment(Vec3(0f, 0f, -0.35f), Vec3(0f, 0.34f, -0.35f), 0.035f, 0.035f, darkSteel)
                drawSegment(Vec3(0f, 0f, 0.40f), Vec3(0f, 0.54f, 0.40f), 0.035f, 0.035f, darkSteel)
                // Prancha acolchoada representada por 2 cilindros largos paralelos
                drawSegment(benchLow + Vec3(-0.08f, 0f, 0f), benchHigh + Vec3(-0.08f, 0f, 0f), 0.085f, 0.085f, darkSteel)
                drawSegment(benchLow + Vec3(0.08f, 0f, 0f), benchHigh + Vec3(0.08f, 0f, 0f), 0.085f, 0.085f, darkSteel)
                // Barra superior de pega
                drawSegment(Vec3(-0.22f, 0.64f, 0.58f), Vec3(0.22f, 0.64f, 0.58f), 0.02f, 0.02f, steelColor)
                // Rolos de apoio para os pes
                drawSegment(Vec3(-0.20f, 0.58f, 0.48f), Vec3(0.20f, 0.58f, 0.48f), 0.032f, 0.032f, accentOrange)
            }
            ApparatusType.FLOOR -> {
                // Tapete/zona de treino sutil
                val matColor = if (isDarkTheme) floatArrayOf(0.16f, 0.18f, 0.22f, 1f) else floatArrayOf(0.76f, 0.79f, 0.84f, 1f)
                drawSegment(Vec3(-0.42f, 0.008f, -0.95f), Vec3(-0.42f, 0.008f, 0.85f), 0.012f, 0.012f, matColor)
                drawSegment(Vec3(0.42f, 0.008f, -0.95f), Vec3(0.42f, 0.008f, 0.85f), 0.012f, 0.012f, matColor)
                drawSegment(Vec3(-0.42f, 0.008f, 0.85f), Vec3(0.42f, 0.008f, 0.85f), 0.012f, 0.012f, accentOrange)
            }
        }
    }

    private fun drawMaleAthlete(pose: Exercise3DPose) {
        val skinLight = if (isDarkTheme) floatArrayOf(0.88f, 0.90f, 0.93f, 1f) else floatArrayOf(0.24f, 0.28f, 0.35f, 1f)
        val shortsColor = if (isDarkTheme) floatArrayOf(0.17f, 0.19f, 0.24f, 1f) else floatArrayOf(0.12f, 0.14f, 0.18f, 1f)
        val activeOrange = floatArrayOf(1.0f, 0.478f, 0.0f, 1f) // #FF7A00
        val tensionRed = floatArrayOf(1.0f, 0.02f, 0.02f, 1f)    // #FF0505

        val torsoColor = when (pose.activeZone) {
            ActiveMuscleZone.CORE -> activeOrange
            ActiveMuscleZone.CHEST_ARMS, ActiveMuscleZone.BACK_ARMS -> floatArrayOf(0.95f, 0.62f, 0.34f, 1f)
            ActiveMuscleZone.FULL_BODY -> activeOrange
            ActiveMuscleZone.LEGS -> skinLight
        }
        val armColor = when (pose.activeZone) {
            ActiveMuscleZone.CHEST_ARMS, ActiveMuscleZone.BACK_ARMS, ActiveMuscleZone.FULL_BODY -> activeOrange
            else -> skinLight
        }
        val legColor = when (pose.activeZone) {
            ActiveMuscleZone.LEGS, ActiveMuscleZone.FULL_BODY -> activeOrange
            ActiveMuscleZone.CORE -> floatArrayOf(0.88f, 0.58f, 0.32f, 1f)
            else -> skinLight
        }

        // 1. Cabeca masculina atletica + pescoco
        drawSphere(pose.head, 0.105f, skinLight)
        drawSegment(pose.neck, pose.head, 0.056f, 0.052f, skinLight)

        // 2. Tronco masculino em V (ombros largos -> cintura atletica)
        drawSegment(pose.pelvis, pose.chest, 0.115f, 0.165f, torsoColor)
        drawSegment(pose.chest, pose.neck, 0.155f, 0.068f, torsoColor)
        // Clavicula / ombros largos
        drawSegment(pose.leftShoulder, pose.rightShoulder, 0.068f, 0.068f, armColor)

        // 3. Bacia & Calcoes de treino
        drawSphere(pose.pelvis, 0.125f, shortsColor)
        drawSegment(pose.leftHip, pose.rightHip, 0.095f, 0.095f, shortsColor)

        // 4. Bracos masculinos (deltoide -> biceps/triceps -> antebraco -> mao)
        drawSphere(pose.leftShoulder, 0.072f, armColor)
        drawSphere(pose.rightShoulder, 0.072f, armColor)
        drawSegment(pose.leftShoulder, pose.leftElbow, 0.058f, 0.048f, armColor)
        drawSegment(pose.rightShoulder, pose.rightElbow, 0.058f, 0.048f, armColor)
        drawSphere(pose.leftElbow, 0.048f, tensionRed)
        drawSphere(pose.rightElbow, 0.048f, tensionRed)
        drawSegment(pose.leftElbow, pose.leftHand, 0.046f, 0.034f, armColor)
        drawSegment(pose.rightElbow, pose.rightHand, 0.046f, 0.034f, armColor)
        drawSphere(pose.leftHand, 0.042f, tensionRed)
        drawSphere(pose.rightHand, 0.042f, tensionRed)

        // 5. Pernas masculinas (quadriceps com calcoes superiores -> joelho -> gemeo -> sapatilha)
        val lShortMid = Vec3(
            pose.leftHip.x + (pose.leftKnee.x - pose.leftHip.x) * 0.42f,
            pose.leftHip.y + (pose.leftKnee.y - pose.leftHip.y) * 0.42f,
            pose.leftHip.z + (pose.leftKnee.z - pose.leftHip.z) * 0.42f
        )
        val rShortMid = Vec3(
            pose.rightHip.x + (pose.rightKnee.x - pose.rightHip.x) * 0.42f,
            pose.rightHip.y + (pose.rightKnee.y - pose.rightHip.y) * 0.42f,
            pose.rightHip.z + (pose.rightKnee.z - pose.rightHip.z) * 0.42f
        )
        drawSegment(pose.leftHip, lShortMid, 0.082f, 0.074f, shortsColor)
        drawSegment(pose.rightHip, rShortMid, 0.082f, 0.074f, shortsColor)
        drawSegment(lShortMid, pose.leftKnee, 0.070f, 0.054f, legColor)
        drawSegment(rShortMid, pose.rightKnee, 0.070f, 0.054f, legColor)

        drawSphere(pose.leftKnee, 0.054f, if (pose.activeZone == ActiveMuscleZone.LEGS) tensionRed else legColor)
        drawSphere(pose.rightKnee, 0.054f, if (pose.activeZone == ActiveMuscleZone.LEGS) tensionRed else legColor)

        drawSegment(pose.leftKnee, pose.leftFoot, 0.052f, 0.036f, legColor)
        drawSegment(pose.rightKnee, pose.rightFoot, 0.052f, 0.036f, legColor)

        // Sapatilhas
        drawSphere(pose.leftFoot, 0.052f, activeOrange)
        drawSphere(pose.rightFoot, 0.052f, activeOrange)
    }

    private fun drawSphere(center: Vec3, radius: Float, color: FloatArray) {
        val mesh = sphereMesh ?: return
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, center.x, center.y, center.z)
        Matrix.scaleM(modelMatrix, 0, radius, radius, radius)
        drawMesh(mesh, color)
    }

    private fun drawSegment(
        start: Vec3,
        end: Vec3,
        radiusBottom: Float,
        radiusTop: Float,
        color: FloatArray
    ) {
        val mesh = cylinderMesh ?: return
        val delta = end - start
        val len = delta.length()
        if (len < 1e-4f) return

        val dir = delta.normalized()
        val up = Vec3(0f, 1f, 0f)
        val dot = dir.dot(up).coerceIn(-1f, 1f)
        val axis = up.cross(dir)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, start.x, start.y, start.z)
        if (axis.length() > 1e-4f) {
            val angleDeg = Math.toDegrees(acos(dot.toDouble())).toFloat()
            Matrix.rotateM(modelMatrix, 0, angleDeg, axis.x, axis.y, axis.z)
        } else if (dot < 0f) {
            Matrix.rotateM(modelMatrix, 0, 180f, 1f, 0f, 0f)
        }
        val avgRadius = (radiusBottom + radiusTop) * 0.5f
        Matrix.scaleM(modelMatrix, 0, avgRadius, len, avgRadius)
        drawMesh(mesh, color)
    }

    private fun drawMesh(mesh: MeshBuffers, color: FloatArray) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniform4f(uColorLoc, color[0], color[1], color[2], color[3])

        mesh.vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 24, mesh.vertexBuffer)

        mesh.vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(aNormalLoc)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 24, mesh.vertexBuffer)

        mesh.indexBuffer.position(0)
        GLES20.glDrawElements(
            GLES20.GL_TRIANGLES,
            mesh.indexCount,
            GLES20.GL_UNSIGNED_SHORT,
            mesh.indexBuffer
        )
    }

    private fun buildFloorGrid() {
        val lines = mutableListOf<Float>()
        val size = 1.6f
        val step = 0.4f
        var v = -size
        while (v <= size + 0.001f) {
            // Linha paralela a Z
            lines.addAll(listOf(v, 0f, -size, 0f, 1f, 0f))
            lines.addAll(listOf(v, 0f, size, 0f, 1f, 0f))
            // Linha paralela a X
            lines.addAll(listOf(-size, 0f, v, 0f, 1f, 0f))
            lines.addAll(listOf(size, 0f, v, 0f, 1f, 0f))
            v += step
        }
        gridVertexCount = lines.size / 6
        gridBuffer = ByteBuffer.allocateDirect(lines.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(lines.toFloatArray())
                position(0)
            }
    }

    private fun createUnitSphere(stacks: Int, slices: Int): MeshBuffers {
        val verts = mutableListOf<Float>()
        val indices = mutableListOf<Short>()

        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = v * PI.toFloat()
            val y = cos(phi)
            val r = sin(phi)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val x = r * cos(theta)
                val z = r * sin(theta)
                verts.addAll(listOf(x, y, z, x, y, z))
            }
        }
        val stride = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val p1 = (i * stride + j).toShort()
                val p2 = ((i + 1) * stride + j).toShort()
                val p3 = ((i + 1) * stride + (j + 1)).toShort()
                val p4 = (i * stride + (j + 1)).toShort()
                indices.addAll(listOf(p1, p2, p4, p4, p2, p3))
            }
        }
        return toMeshBuffers(verts, indices)
    }

    private fun createTaperedUnitCylinder(slices: Int): MeshBuffers {
        val verts = mutableListOf<Float>()
        val indices = mutableListOf<Short>()

        // Lado: y de 0 a 1, raio 1.0
        for (ring in 0..1) {
            val y = ring.toFloat()
            for (j in 0..slices) {
                val theta = (j.toFloat() / slices) * 2f * PI.toFloat()
                val x = cos(theta)
                val z = sin(theta)
                verts.addAll(listOf(x, y, z, x, 0f, z))
            }
        }
        val stride = slices + 1
        for (j in 0 until slices) {
            val b1 = j.toShort()
            val t1 = (stride + j).toShort()
            val b2 = (j + 1).toShort()
            val t2 = (stride + j + 1).toShort()
            indices.addAll(listOf(b1, t1, b2, b2, t1, t2))
        }

        // Tampa inferior (y=0)
        val bottomCenterIdx = (verts.size / 6).toShort()
        verts.addAll(listOf(0f, 0f, 0f, 0f, -1f, 0f))
        val bottomRingStart = (verts.size / 6)
        for (j in 0..slices) {
            val theta = (j.toFloat() / slices) * 2f * PI.toFloat()
            verts.addAll(listOf(cos(theta), 0f, sin(theta), 0f, -1f, 0f))
        }
        for (j in 0 until slices) {
            indices.addAll(listOf(bottomCenterIdx, (bottomRingStart + j).toShort(), (bottomRingStart + j + 1).toShort()))
        }

        // Tampa superior (y=1)
        val topCenterIdx = (verts.size / 6).toShort()
        verts.addAll(listOf(0f, 1f, 0f, 0f, 1f, 0f))
        val topRingStart = (verts.size / 6)
        for (j in 0..slices) {
            val theta = (j.toFloat() / slices) * 2f * PI.toFloat()
            verts.addAll(listOf(cos(theta), 1f, sin(theta), 0f, 1f, 0f))
        }
        for (j in 0 until slices) {
            indices.addAll(listOf(topCenterIdx, (topRingStart + j + 1).toShort(), (topRingStart + j).toShort()))
        }

        return toMeshBuffers(verts, indices)
    }

    private fun toMeshBuffers(verts: List<Float>, indices: List<Short>): MeshBuffers {
        val vb = ByteBuffer.allocateDirect(verts.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(verts.toFloatArray())
                position(0)
            }
        val ib = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply {
                put(indices.toShortArray())
                position(0)
            }
        return MeshBuffers(vb, ib, indices.size)
    }

    private fun buildProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec4 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldNormal;
            void main() {
                vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
                gl_Position = uMvpMatrix * aPosition;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            varying vec3 vWorldNormal;
            void main() {
                vec3 n = normalize(vWorldNormal);
                vec3 l = normalize(uLightDir);
                float diff = max(dot(n, l), 0.0);
                float fill = max(dot(n, normalize(vec3(-0.6, 0.3, -0.5))), 0.0) * 0.25;
                float lighting = 0.38 + diff * 0.56 + fill;
                gl_FragColor = vec4(uColor.rgb * min(lighting, 1.15), uColor.a);
            }
        """
    }
}
