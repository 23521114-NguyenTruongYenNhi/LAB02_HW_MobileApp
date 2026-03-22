package com.example.myapplication

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.random.Random

class GameView(context: Context) : View(context) {

    private val skyColor = Color.parseColor("#71D6E8")
    private val cloudColor = Color.parseColor("#F8F4E8")
    private val cityColor = Color.parseColor("#DDE9DD")
    private val groundColor = Color.parseColor("#63DB63")
    private val grassLineColor = Color.parseColor("#86C83D")
    private val pipeColor = Color.parseColor("#6FD44C")
    private val pipeHighlightColor = Color.parseColor("#8AF06A")
    private val pipeShadowColor = Color.parseColor("#46A936")
    private val pipeBorderColor = Color.parseColor("#2F7E24")
    private val boardColor = Color.parseColor("#F4E7BF")
    private val boardBorderColor = Color.parseColor("#8C5D2B")
    private val boardAccentColor = Color.parseColor("#D8A046")
    private val boardShadowColor = Color.argb(90, 51, 31, 10)
    private val labelColor = Color.parseColor("#8A5B2B")
    private val valueColor = Color.parseColor("#F39C12")

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val pipePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pipeColor
        style = Paint.Style.FILL
    }

    private val pipeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pipeHighlightColor
        style = Paint.Style.FILL
    }

    private val pipeShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pipeShadowColor
        style = Paint.Style.FILL
    }

    private val pipeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pipeBorderColor
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val scoreOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6A3E15")
        textSize = 80f
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        style = Paint.Style.STROKE
        strokeWidth = 10f
        strokeJoin = Paint.Join.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 80f
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 42f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val overPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF8C9")
        textSize = 48f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF7CF")
        textSize = 36f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(42, 0, 0, 0)
    }

    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = boardColor
        style = Paint.Style.FILL
    }

    private val boardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = boardBorderColor
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }

    private val boardShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = boardShadowColor
        style = Paint.Style.FILL
    }

    private val boardAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = boardAccentColor
        style = Paint.Style.FILL
    }

    private val boardLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = labelColor
        textSize = 28f
        textAlign = Paint.Align.LEFT
        typeface = Typeface.DEFAULT_BOLD
    }

    private val boardValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = valueColor
        textSize = 38f
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.DEFAULT_BOLD
    }

    private val bannerShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B86A1B")
        textSize = 48f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val medalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F6C746")
        style = Paint.Style.FILL
    }

    private val medalInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD97A")
        style = Paint.Style.FILL
    }

    private val medalBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = boardBorderColor
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private lateinit var birdDrawable: Drawable

    private var screenW = 0
    private var screenH = 0

    private var birdX = 0f
    private var birdY = 0f
    private var birdSize = 90f
    private var velocity = 0f

    private val gravity = 0.9f
    private val jumpForce = -12f

    private var groundTop = 0f
    private var score = 0
    private var bestScore = 0
    private var gameOver = false
    private var started = false

    private data class Pipe(
        var x: Float,
        var gapTop: Float,
        var gapHeight: Float,
        var counted: Boolean = false
    )

    private val pipes = mutableListOf<Pipe>()
    private val pipeWidth = 110f
    private val pipeSpacing = 420f
    private val minGapHeight = 300f

    init {
        isFocusable = true
        birdDrawable = context.getDrawable(R.drawable.ic_bird_preview)!!
    }

    private fun setupGame() {
        birdX = screenW * 0.28f
        birdY = screenH * 0.40f
        velocity = 0f
        score = 0
        gameOver = false
        started = false

        pipes.clear()

        var startX = screenW + 250f
        repeat(3) {
            pipes.add(createPipe(startX))
            startX += pipeSpacing
        }
    }

    private fun createPipe(x: Float): Pipe {
        val topMin = 140f
        val topMax = max(topMin + 50f, groundTop - minGapHeight - 140f)
        val gapTop = Random.nextFloat() * (topMax - topMin) + topMin
        return Pipe(x, gapTop, minGapHeight)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        screenW = w
        screenH = h
        birdSize = w * 0.14f
        groundTop = screenH - 132f
        setupGame()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (screenW == 0 || screenH == 0) return

        drawBackground(canvas)

        if (started && !gameOver) {
            updateGame()
        }

        drawPipes(canvas)
        drawBird(canvas)
        drawScore(canvas)

        if (!started && !gameOver) {
            drawStartHint(canvas)
        }

        if (gameOver) {
            drawGameOver(canvas)
        }

        postInvalidateOnAnimation()
    }

    private fun updateGame() {
        velocity += gravity
        birdY += velocity

        val speed = 6f

        for (pipe in pipes) {
            pipe.x -= speed

            if (!pipe.counted && pipe.x + pipeWidth < birdX - birdSize / 2) {
                pipe.counted = true
                score++
            }
        }

        val first = pipes.firstOrNull()
        if (first != null && first.x + pipeWidth < 0) {
            pipes.removeAt(0)
            val lastX = pipes.last().x
            pipes.add(createPipe(lastX + pipeSpacing))
        }

        checkCollision()
    }

    private fun checkCollision() {
        val half = birdSize / 2f
        val padding = birdSize * 0.2f
        val capHeight = pipeWidth * 0.18f
        val capOverhang = pipeWidth * 0.16f

        if (birdY - half <= 0) {
            endGame()
            return
        }

        if (birdY + half >= groundTop) {
            endGame()
            return
        }

        val birdRect = RectF(
            birdX - half + padding,
            birdY - half + padding,
            birdX + half - padding,
            birdY + half - padding
        )

        for (pipe in pipes) {
            val topBodyRect = RectF(pipe.x, 0f, pipe.x + pipeWidth, pipe.gapTop)
            val topCapRect = RectF(
                pipe.x - capOverhang,
                pipe.gapTop - capHeight,
                pipe.x + pipeWidth + capOverhang,
                pipe.gapTop
            )
            val bottomBodyRect = RectF(
                pipe.x,
                pipe.gapTop + pipe.gapHeight,
                pipe.x + pipeWidth,
                groundTop
            )
            val bottomCapRect = RectF(
                pipe.x - capOverhang,
                pipe.gapTop + pipe.gapHeight,
                pipe.x + pipeWidth + capOverhang,
                pipe.gapTop + pipe.gapHeight + capHeight
            )

            if (RectF.intersects(birdRect, topBodyRect) ||
                RectF.intersects(birdRect, topCapRect) ||
                RectF.intersects(birdRect, bottomBodyRect) ||
                RectF.intersects(birdRect, bottomCapRect)
            ) {
                endGame()
                return
            }
        }
    }

    private fun endGame() {
        if (!gameOver) {
            gameOver = true
            bestScore = max(bestScore, score)
        }
    }

    private fun drawBackground(canvas: Canvas) {
        canvas.drawColor(skyColor)

        val cloudTop = screenH - 240f
        val cityTop = screenH - 198f

        paint.color = cloudColor
        canvas.drawRect(0f, cloudTop, screenW.toFloat(), cityTop, paint)

        for (i in 0..8) {
            val cx = i * (screenW / 8f)
            canvas.drawCircle(cx.toFloat(), cloudTop + 12f, 28f, paint)
            canvas.drawCircle(cx + 22f, cloudTop + 4f, 22f, paint)
        }

        paint.color = cityColor
        canvas.drawRect(0f, cityTop, screenW.toFloat(), groundTop, paint)

        paint.color = Color.parseColor("#BFCFC3")
        var x = 8f
        while (x < screenW) {
            val bw = 16f
            val bh = 22f + (x.toInt() % 26)
            canvas.drawRect(x, groundTop - bh, x + bw, groundTop, paint)
            x += 22f
        }

        paint.color = grassLineColor
        canvas.drawRect(0f, groundTop, screenW.toFloat(), groundTop + 6f, paint)

        paint.color = groundColor
        canvas.drawRect(0f, groundTop + 6f, screenW.toFloat(), screenH.toFloat(), paint)
    }

    private fun drawBird(canvas: Canvas) {
        val angle = (velocity * 3).coerceIn(-30f, 60f)

        canvas.save()
        canvas.rotate(angle, birdX, birdY)

        val left = (birdX - birdSize / 2f).toInt()
        val top = (birdY - birdSize / 2f).toInt()
        val right = (birdX + birdSize / 2f).toInt()
        val bottom = (birdY + birdSize / 2f).toInt()

        birdDrawable.setBounds(left, top, right, bottom)
        birdDrawable.draw(canvas)

        canvas.restore()
    }

    private fun drawPipes(canvas: Canvas) {
        for (pipe in pipes) {
            drawPipeSegment(
                canvas = canvas,
                left = pipe.x,
                top = 0f,
                right = pipe.x + pipeWidth,
                bottom = pipe.gapTop,
                capAtBottom = true
            )

            drawPipeSegment(
                canvas = canvas,
                left = pipe.x,
                top = pipe.gapTop + pipe.gapHeight,
                right = pipe.x + pipeWidth,
                bottom = groundTop,
                capAtBottom = false
            )
        }
    }

    private fun drawPipeSegment(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        capAtBottom: Boolean
    ) {
        if (bottom <= top) return

        val capHeight = pipeWidth * 0.18f
        val capOverhang = pipeWidth * 0.16f
        val bodyRect = RectF(left, top, right, bottom)
        val capRect = if (capAtBottom) {
            RectF(left - capOverhang, bottom - capHeight, right + capOverhang, bottom)
        } else {
            RectF(left - capOverhang, top, right + capOverhang, top + capHeight)
        }

        canvas.drawRect(bodyRect, pipePaint)
        canvas.drawRect(capRect, pipePaint)

        val highlightWidth = pipeWidth * 0.18f
        val shadowWidth = pipeWidth * 0.13f

        canvas.drawRect(
            RectF(left + 10f, top + 10f, left + 10f + highlightWidth, bottom - 10f),
            pipeHighlightPaint
        )
        canvas.drawRect(
            RectF(right - 10f - shadowWidth, top + 10f, right - 10f, bottom - 10f),
            pipeShadowPaint
        )

        canvas.drawRect(
            RectF(
                capRect.left + 12f,
                capRect.top + 6f,
                capRect.left + 12f + highlightWidth,
                capRect.bottom - 6f
            ),
            pipeHighlightPaint
        )
        canvas.drawRect(
            RectF(
                capRect.right - 12f - shadowWidth,
                capRect.top + 6f,
                capRect.right - 12f,
                capRect.bottom - 6f
            ),
            pipeShadowPaint
        )

        canvas.drawRect(bodyRect, pipeBorderPaint)
        canvas.drawRect(capRect, pipeBorderPaint)

        val seamY = if (capAtBottom) capRect.top else capRect.bottom
        canvas.drawLine(capRect.left + 4f, seamY, capRect.right - 4f, seamY, pipeBorderPaint)
    }

    private fun drawScore(canvas: Canvas) {
        canvas.drawText(score.toString(), screenW / 2f, 120f, scoreOutlinePaint)
        canvas.drawText(score.toString(), screenW / 2f, 120f, textPaint)
    }

    private fun drawStartHint(canvas: Canvas) {
        canvas.drawText("Tap to Start", screenW / 2f, screenH * 0.24f, hintPaint)
    }

    private fun drawGameOver(canvas: Canvas) {
        canvas.drawRect(0f, 0f, screenW.toFloat(), screenH.toFloat(), overlayPaint)

        val bannerCenterY = screenH * 0.23f
        val bannerTextSize = screenW * 0.16f
        overPaint.textSize = bannerTextSize
        bannerShadowPaint.textSize = bannerTextSize
        canvas.drawText("GAME OVER", screenW / 2f, bannerCenterY + 5f, bannerShadowPaint)
        canvas.drawText("GAME OVER", screenW / 2f, bannerCenterY, overPaint)

        val left = screenW * 0.14f
        val top = screenH * 0.31f
        val right = screenW * 0.86f
        val bottom = screenH * 0.56f
        val boardRect = RectF(left, top, right, bottom)
        val radius = 18f
        val boardWidth = boardRect.width()
        val boardHeight = boardRect.height()

        canvas.drawRoundRect(
            RectF(left + 8f, top + 10f, right + 8f, bottom + 10f),
            radius,
            radius,
            boardShadowPaint
        )
        canvas.drawRoundRect(boardRect, radius, radius, boardPaint)
        canvas.drawRoundRect(boardRect, radius, radius, boardBorderPaint)

        val accentRect = RectF(left + 10f, top + 10f, right - 10f, top + 26f)
        canvas.drawRoundRect(accentRect, 12f, 12f, boardAccentPaint)

        val medalRadius = boardWidth * 0.14f
        val medalCenterX = left + boardWidth * 0.22f
        val medalCenterY = top + boardHeight * 0.58f
        canvas.drawCircle(medalCenterX, medalCenterY, medalRadius, medalPaint)
        canvas.drawCircle(medalCenterX, medalCenterY, medalRadius * 0.56f, medalInnerPaint)
        canvas.drawCircle(medalCenterX, medalCenterY, medalRadius, medalBorderPaint)

        paint.color = Color.parseColor("#D97E00")
        canvas.drawRect(
            medalCenterX - medalRadius * 0.28f,
            medalCenterY - medalRadius * 1.65f,
            medalCenterX - medalRadius * 0.06f,
            medalCenterY - medalRadius * 0.45f,
            paint
        )
        canvas.drawRect(
            medalCenterX + medalRadius * 0.06f,
            medalCenterY - medalRadius * 1.65f,
            medalCenterX + medalRadius * 0.28f,
            medalCenterY - medalRadius * 0.45f,
            paint
        )

        boardLabelPaint.textSize = boardWidth * 0.11f
        boardValuePaint.textSize = boardWidth * 0.145f
        val labelX = left + boardWidth * 0.42f
        val valueX = right - boardWidth * 0.08f
        val scoreRowY = top + boardHeight * 0.43f
        val bestRowY = top + boardHeight * 0.70f
        canvas.drawText("SCORE", labelX, scoreRowY, boardLabelPaint)
        canvas.drawText(score.toString(), valueX, scoreRowY, boardValuePaint)
        canvas.drawText("BEST", labelX, bestRowY, boardLabelPaint)
        canvas.drawText(bestScore.toString(), valueX, bestRowY, boardValuePaint)

        smallPaint.textSize = screenW * 0.08f
        canvas.drawText("Tap to restart", screenW / 2f, bottom + 72f, smallPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (gameOver) {
                setupGame()
                return true
            }

            started = true
            velocity = jumpForce
            return true
        }
        return super.onTouchEvent(event)
    }
}
