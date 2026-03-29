package com.example.androidprograming_2026

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.div
import kotlin.times


class NoticeBoardView @JvmOverloads constructor(
    context: Context,
    attrs : AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    // 텍스트 초기값
    private var newsTitles: List<String> = listOf("뉴스 1", "뉴스 2", "뉴스 3", "뉴스 4", "뉴스 5", "뉴스 6")
    private var mainTitle: String = "Notice Board"

    // 텍스트 수정
    fun setNewsData(newsTitles: List<String>, mainTitle: String) {
        this.newsTitles = newsTitles
        this.mainTitle = mainTitle

        invalidate()
    }

    // 보드 배경용
    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C19A6B")
        style = Paint.Style.FILL
    }

    // 상단 타이틀 배경용
    private val titleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.YELLOW
        style = Paint.Style.FILL
    }

    // 타이틀 텍스트용
    private val titleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 40f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    // 컨텐츠 텍스트용
    private val contentsTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 30f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = false
    }

    // 뉴스 항목 배경용
    private val newsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private var viewW = 0f
    private var viewH = 0f
    private var cornerRadius = 0f;
    private var isLandscape = false

    private val boardRect = RectF()
    private val titleRect = RectF()
    private val newsRects = Array(6) { RectF() }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        viewW = w.toFloat()
        viewH = h.toFloat()
        isLandscape = viewW > viewH
        cornerRadius = viewH * 0.03f

        val paddingL = paddingLeft.toFloat()
        val paddingT = paddingTop.toFloat()
        val paddingR = paddingRight.toFloat()
        val paddingB = paddingBottom.toFloat()

        val useW = viewW - paddingL - paddingR
        val useH = viewH - paddingT - paddingB

        // 보드 좌표
        boardRect.set (
            paddingL + (useW * 0.05f),
            paddingT + (useH * 0.15f),
            paddingL + (useW * 0.95f),
            paddingT + (useH * 0.95f)
        )

        // 타이틀 좌표
        val titleW = if (isLandscape) useW * 0.3f else useW * 0.4f
        val titleH = useH * 0.07f
        val titleLeft = paddingL + (useW / 2) - (titleW / 2)
        val titleTop = paddingT + (useH * 0.05f)

        titleRect.set (
            titleLeft,
            titleTop,
            titleLeft + titleW,
            titleTop + titleH
        )

        // 뉴스 좌표
        val columnCount = if (isLandscape) 3 else 2

        repeat(newsTitles.size) { index ->
            val row = index / columnCount
            val col = index % columnCount

            val newsW = if (isLandscape) useW * 0.25f else useW * 0.4f
            val newsH = if (isLandscape) useH * 0.25f else useH * 0.18f

            val startX = paddingL + (if (isLandscape) useW * 0.08f else useW * 0.07f)
            val startY = paddingT + (if (isLandscape) useH * 0.25f else useH * 0.2f)

            val gapX = if (isLandscape) useW * 0.04f else useW * 0.06f
            val gapY = if (isLandscape) useH * 0.05f else useH * 0.06f

            val newsX = startX + (col * (newsW + gapX))
            val newsY = startY + (row * (newsH + gapY))

            newsRects[index].set(
                newsX,
                newsY,
                newsX + newsW,
                newsY + newsH
            )
        }

        titleTextPaint.textSize = useH * 0.03f
        contentsTextPaint.textSize = useH * 0.025f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.LTGRAY)      // 범위 표시용 회색 배경

        // 보드
        canvas.drawRoundRect(
            boardRect,
            cornerRadius,
            cornerRadius,
            boardPaint
        )

        // 타이틀
        canvas.drawRoundRect(
            titleRect,
            cornerRadius,
            cornerRadius,
            titleBgPaint
        )

        canvas.drawText(
            mainTitle,
            titleRect.centerX(),
            titleRect.top + (titleRect.height() * 0.65f),
            titleTextPaint
        )

        // 뉴스들
        repeat(newsTitles.size) { index ->
            val rect = newsRects[index]
            canvas.drawRect(rect, newsPaint)

            val textY = rect.centerY() + (contentsTextPaint.textSize / 3)
            canvas.drawText(
                newsTitles[index],
                rect.centerX(),
                textY,
                contentsTextPaint
            )
        }

    }

    interface OnNewsClickListener {
        fun onNewsClick(view: View, index: Int, title: String)
    }

    private var listener: OnNewsClickListener? = null

    fun setOnNewsClickListener(listener: OnNewsClickListener) {
        this.listener = listener
    }

    override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
        if (event.action == android.view.MotionEvent.ACTION_UP) {

            // 터치한 뉴스 검사
            repeat(newsTitles.size) { index ->
                if (newsRects[index].contains(event.x, event.y)) {
                    listener?.onNewsClick(this, index, newsTitles[index])
                    return true
                }
            }
        }
        return true
    }
}