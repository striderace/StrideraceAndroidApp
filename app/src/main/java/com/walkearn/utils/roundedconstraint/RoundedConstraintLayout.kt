package com.walkearn.utils.roundedconstraint

import android.annotation.TargetApi
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import androidx.annotation.ColorInt
import androidx.constraintlayout.widget.ConstraintLayout
import com.walkearn.R


/*
class RoundedConstraintLayout : ConstraintLayout {

    var path: Path? = null

    */
/** corner radius *//*

    var cornerLeftTop: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var cornerRightTop: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var cornerLeftBottom: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var cornerRightBottom: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }


    */
/** side option means top and bottom corner *//*


    */
/**
     * if left side value existed,
     * leftTop and leftBottom value is equal to leftSide value.
     * this is made in consideration of the custom attribute of motion layout.
     * because Constraint only has maximum two custom attribute. (2.0.0-beta2)
     *//*

    var cornerLeftSide: Float = 0F
        set(value) {
            field = value

            if (field != 0F) {
                cornerLeftTop = field
                cornerLeftBottom = field
            }

            postInvalidate()
        }

    var cornerRightSide: Float = 0F
        set(value) {
            field = value

            if (field != 0F) {
                cornerRightTop = field
                cornerRightBottom = field
            }

            postInvalidate()
        }


    var cornerAll: Float = 0F
        set(value) {
            field = value

            if (field != 0F) {
                cornerLeftSide = field
                cornerRightSide = field
            }

            postInvalidate()
        }

    */
/** background color *//*

    var backgroundColor: Int? = null
        set(@ColorInt value) {
            field = value
            postInvalidate()
        }

    override fun setBackgroundColor(color: Int) {
        backgroundColor = color
    }

    */
/** stroke & dash options *//*

    var strokeLineWidth: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var strokeLineColor = 0XFFFFFFFF.toInt()
        set(@ColorInt value) {
            field = value
            postInvalidate()
        }

    var dashLineGap: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var dashLineWidth: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    */
/** Gradient stroke options *//*

    var useGradientStroke: Boolean = false
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeColors: IntArray = intArrayOf(Color.BLACK, Color.WHITE)
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeOrientation: GradientDrawable.Orientation = GradientDrawable.Orientation.LEFT_RIGHT
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeType: Int = GradientDrawable.LINEAR_GRADIENT
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeCenterX: Float = 0.5f
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeCenterY: Float = 0.5f
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeRadius: Float = 0.5f
        set(value) {
            field = value
            postInvalidate()
        }

    private var paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var strokePaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var gradientShader: Shader? = null

    constructor(
        context: Context,
        attrs: AttributeSet,
        defStyleAttr: Int,
    ) : super(
        context, attrs, defStyleAttr
    ) {
        render(attrs)
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        render(attrs)
    }

    constructor(context: Context) : super(context) {
        render(null)
    }

    private fun render(attrs: AttributeSet?) {
        attrs?.let {
            */
/** set corner radii *//*

            with(
                context.obtainStyledAttributes(
                    it, R.styleable.RoundedConstraintLayout
                )
            ) {
                cornerLeftTop = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerLeftTop, 0
                ).toFloat()
                cornerRightTop = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerRightTop, 0
                ).toFloat()

                cornerLeftBottom = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerLeftBottom, 0
                ).toFloat()

                cornerRightBottom = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerRightBottom, 0
                ).toFloat()

                backgroundColor = getColor(
                    R.styleable.RoundedConstraintLayout_backgroundColor, Color.WHITE
                )
                strokeLineWidth = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_strokeLineWidth, 0
                ).toFloat()
                strokeLineColor = getColor(
                    R.styleable.RoundedConstraintLayout_strokeLineColor, Color.BLACK
                )
                dashLineWidth = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_dashLineWidth, 0
                ).toFloat()
                dashLineGap = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_dashLineGap, 0
                ).toFloat()
                cornerLeftSide = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerLeftSide, 0
                ).toFloat()
                cornerRightSide = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerRightSide, 0
                ).toFloat()
                cornerAll = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerAll, 0
                ).toFloat()

                // Get gradient stroke attributes
                useGradientStroke = getBoolean(
                    R.styleable.RoundedConstraintLayout_useGradientStroke, false
                )

                // Use getResourceId for gradient colors array
                val colorsArrayId = getResourceId(
                    R.styleable.RoundedConstraintLayout_gradientStrokeColors, 0
                )
                if (colorsArrayId != 0) {
                    gradientStrokeColors = resources.getIntArray(colorsArrayId)
                }

                val orientationValue = getInt(
                    R.styleable.RoundedConstraintLayout_gradientStrokeOrientation, 0
                )
                gradientStrokeOrientation = when (orientationValue) {
                    0 -> GradientDrawable.Orientation.LEFT_RIGHT
                    1 -> GradientDrawable.Orientation.TOP_BOTTOM
                    2 -> GradientDrawable.Orientation.RIGHT_LEFT
                    3 -> GradientDrawable.Orientation.BOTTOM_TOP
                    4 -> GradientDrawable.Orientation.BL_TR
                    5 -> GradientDrawable.Orientation.BR_TL
                    6 -> GradientDrawable.Orientation.TL_BR
                    7 -> GradientDrawable.Orientation.TR_BL
                    else -> GradientDrawable.Orientation.LEFT_RIGHT
                }

                gradientStrokeType = getInt(
                    R.styleable.RoundedConstraintLayout_gradientStrokeType,
                    GradientDrawable.LINEAR_GRADIENT
                )

                gradientStrokeCenterX = getFloat(
                    R.styleable.RoundedConstraintLayout_gradientStrokeCenterX, 0.5f
                )

                gradientStrokeCenterY = getFloat(
                    R.styleable.RoundedConstraintLayout_gradientStrokeCenterY, 0.5f
                )

                gradientStrokeRadius = getDimension(
                    R.styleable.RoundedConstraintLayout_gradientStrokeRadius, 0.5f
                )

                recycle()
            }
        }

        // Initialize paints
        paint.style = Paint.Style.FILL
        strokePaint.style = Paint.Style.STROKE
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateGradientShader(w, h)
    }

    private fun updateGradientShader(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return

        gradientShader = when (gradientStrokeType) {
            GradientDrawable.LINEAR_GRADIENT -> {
                val x0: Float
                val y0: Float
                val x1: Float
                val y1: Float

                when (gradientStrokeOrientation) {
                    GradientDrawable.Orientation.LEFT_RIGHT -> {
                        x0 = 0f; y0 = 0f; x1 = width.toFloat(); y1 = 0f
                    }
                    GradientDrawable.Orientation.RIGHT_LEFT -> {
                        x0 = width.toFloat(); y0 = 0f; x1 = 0f; y1 = 0f
                    }
                    GradientDrawable.Orientation.TOP_BOTTOM -> {
                        x0 = 0f; y0 = 0f; x1 = 0f; y1 = height.toFloat()
                    }
                    GradientDrawable.Orientation.BOTTOM_TOP -> {
                        x0 = 0f; y0 = height.toFloat(); x1 = 0f; y1 = 0f
                    }
                    GradientDrawable.Orientation.BL_TR -> {
                        x0 = 0f; y0 = height.toFloat(); x1 = width.toFloat(); y1 = 0f
                    }
                    GradientDrawable.Orientation.BR_TL -> {
                        x0 = width.toFloat(); y0 = height.toFloat(); x1 = 0f; y1 = 0f
                    }
                    GradientDrawable.Orientation.TL_BR -> {
                        x0 = 0f; y0 = 0f; x1 = width.toFloat(); y1 = height.toFloat()
                    }
                    GradientDrawable.Orientation.TR_BL -> {
                        x0 = width.toFloat(); y0 = 0f; x1 = 0f; y1 = height.toFloat()
                    }
                    else -> {
                        x0 = 0f; y0 = 0f; x1 = width.toFloat(); y1 = 0f
                    }
                }

                LinearGradient(x0, y0, x1, y1, gradientStrokeColors, null, Shader.TileMode.CLAMP)
            }
            GradientDrawable.RADIAL_GRADIENT -> {
                RadialGradient(
                    width * gradientStrokeCenterX,
                    height * gradientStrokeCenterY,
                    width.coerceAtLeast(height) * gradientStrokeRadius,
                    gradientStrokeColors,
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            GradientDrawable.SWEEP_GRADIENT -> {
                SweepGradient(
                    width * gradientStrokeCenterX,
                    height * gradientStrokeCenterY,
                    gradientStrokeColors,
                    null
                )
            }
            else -> {
                LinearGradient(
                    0f, 0f, width.toFloat(), 0f,
                    gradientStrokeColors, null, Shader.TileMode.CLAMP
                )
            }
        }
    }

    override fun dispatchDraw(canvas: Canvas) {
        */
/** for outline remake whenenver draw *//*

        path = null

        if (path == null) {
            path = Path()
        }

        val radii = floatArrayOf(
            cornerLeftTop,
            cornerLeftTop,
            cornerRightTop,
            cornerRightTop,
            cornerRightBottom,
            cornerRightBottom,
            cornerLeftBottom,
            cornerLeftBottom
        )

        clipPathCanvas(canvas, radii)

        // Draw background
        paint.color = backgroundColor ?: Color.WHITE
        canvas.drawPath(path!!, paint)

        // Draw stroke
        if (strokeLineWidth > 0) {
            if (useGradientStroke && gradientShader != null) {
                // Use gradient stroke
                strokePaint.shader = gradientShader
                strokePaint.strokeWidth = strokeLineWidth

                if (dashLineWidth > 0 && dashLineGap > 0) {
                    // Apply dash effect
                    strokePaint.pathEffect = DashPathEffect(
                        floatArrayOf(dashLineWidth, dashLineGap), 0f
                    )
                } else {
                    strokePaint.pathEffect = null
                }

                canvas.drawPath(path!!, strokePaint)
            } else {
                // Use solid color stroke
                with(GradientDrawable()) {
                    cornerRadii = radii

                    if (dashLineWidth > 0 && dashLineGap > 0) {
                        setStroke(
                            strokeLineWidth.toInt(), strokeLineColor, dashLineWidth, dashLineGap
                        )
                    } else {
                        setStroke(strokeLineWidth.toInt(), strokeLineColor)
                    }

                    setColor(Color.TRANSPARENT)
                    bounds = Rect(0, 0, canvas.width, canvas.height)
                    draw(canvas)
                }
            }
        }

        outlineProvider = outlineProvider

        clipChildren = false

        super.dispatchDraw(canvas)
    }

    private fun clipPathCanvas(canvas: Canvas, floatArray: FloatArray) {
        path?.let {
            it.reset()
            it.addRoundRect(
                RectF(0F, 0F, canvas.width.toFloat(), canvas.height.toFloat()),
                floatArray,
                Path.Direction.CW
            )
            canvas.clipPath(it)
        }
    }

    */
/** For not showing red underline *//*

    override fun setOutlineProvider(provider: ViewOutlineProvider?) {
        super.setOutlineProvider(provider)
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    override fun getOutlineProvider(): ViewOutlineProvider {
        return object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                path?.let {
                    outline.setConvexPath(it)
                } ?: throw Exception()
            }
        }
    }
}*/
class RoundedConstraintLayout : ConstraintLayout {

    private var path: Path? = null
    private var rectF: RectF = RectF()

    /** corner radius */
    var cornerLeftTop: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var cornerRightTop: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var cornerLeftBottom: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var cornerRightBottom: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    /** side option means top and bottom corner */
    var cornerLeftSide: Float = 0F
        set(value) {
            field = value

            if (field != 0F) {
                cornerLeftTop = field
                cornerLeftBottom = field
            }

            postInvalidate()
        }

    var cornerRightSide: Float = 0F
        set(value) {
            field = value

            if (field != 0F) {
                cornerRightTop = field
                cornerRightBottom = field
            }

            postInvalidate()
        }

    var cornerAll: Float = 0F
        set(value) {
            field = value

            if (field != 0F) {
                cornerLeftSide = field
                cornerRightSide = field
            }

            postInvalidate()
        }

    /** background color */
    var backgroundColor: Int? = null
        set(@ColorInt value) {
            field = value
            postInvalidate()
        }

    override fun setBackgroundColor(color: Int) {
        backgroundColor = color
    }

    /** stroke & dash options */
    var strokeLineWidth: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var strokeLineColor = 0XFFFFFFFF.toInt()
        set(@ColorInt value) {
            field = value
            postInvalidate()
        }

    var dashLineGap: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    var dashLineWidth: Float = 0F
        set(value) {
            field = value
            postInvalidate()
        }

    /** Gradient stroke options */
    var useGradientStroke: Boolean = false
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeColors: IntArray = intArrayOf(Color.BLACK, Color.WHITE)
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeOrientation: GradientDrawable.Orientation = GradientDrawable.Orientation.LEFT_RIGHT
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeType: Int = GradientDrawable.LINEAR_GRADIENT
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeCenterX: Float = 0.5f
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeCenterY: Float = 0.5f
        set(value) {
            field = value
            postInvalidate()
        }

    var gradientStrokeRadius: Float = 0.5f
        set(value) {
            field = value
            postInvalidate()
        }

    private var paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var strokePaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var gradientShader: Shader? = null

    // Used to cache the radii array
    private val radii = FloatArray(8)

    constructor(
        context: Context,
        attrs: AttributeSet,
        defStyleAttr: Int,
    ) : super(
        context, attrs, defStyleAttr
    ) {
        init()
        render(attrs)
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init()
        render(attrs)
    }

    constructor(context: Context) : super(context) {
        init()
        render(null)
    }

    private fun init() {
        // Set layer type to hardware to improve performance and prevent clipping issues
        setLayerType(LAYER_TYPE_HARDWARE, null)

        // Don't clip children - this is important for proper scrolling
        clipChildren = false

        // Initialize paints
        paint.style = Paint.Style.FILL
        strokePaint.style = Paint.Style.STROKE

        // Make sure we're not intercepting touch events when we shouldn't
        setWillNotDraw(false)
    }

    private fun render(attrs: AttributeSet?) {
        attrs?.let {
            /** set corner radii */
            with(
                context.obtainStyledAttributes(
                    it, R.styleable.RoundedConstraintLayout
                )
            ) {
                cornerLeftTop = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerLeftTop, 0
                ).toFloat()
                cornerRightTop = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerRightTop, 0
                ).toFloat()

                cornerLeftBottom = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerLeftBottom, 0
                ).toFloat()

                cornerRightBottom = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerRightBottom, 0
                ).toFloat()

                backgroundColor = getColor(
                    R.styleable.RoundedConstraintLayout_backgroundColor, Color.WHITE
                )
                strokeLineWidth = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_strokeLineWidth, 0
                ).toFloat()
                strokeLineColor = getColor(
                    R.styleable.RoundedConstraintLayout_strokeLineColor, Color.BLACK
                )
                dashLineWidth = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_dashLineWidth, 0
                ).toFloat()
                dashLineGap = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_dashLineGap, 0
                ).toFloat()
                cornerLeftSide = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerLeftSide, 0
                ).toFloat()
                cornerRightSide = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerRightSide, 0
                ).toFloat()
                cornerAll = getDimensionPixelSize(
                    R.styleable.RoundedConstraintLayout_cornerAll, 0
                ).toFloat()

                // Get gradient stroke attributes
                useGradientStroke = getBoolean(
                    R.styleable.RoundedConstraintLayout_useGradientStroke, false
                )

                // Use getResourceId for gradient colors array
                val colorsArrayId = getResourceId(
                    R.styleable.RoundedConstraintLayout_gradientStrokeColors, 0
                )
                if (colorsArrayId != 0) {
                    gradientStrokeColors = resources.getIntArray(colorsArrayId)
                }

                val orientationValue = getInt(
                    R.styleable.RoundedConstraintLayout_gradientStrokeOrientation, 0
                )
                gradientStrokeOrientation = when (orientationValue) {
                    0 -> GradientDrawable.Orientation.LEFT_RIGHT
                    1 -> GradientDrawable.Orientation.TOP_BOTTOM
                    2 -> GradientDrawable.Orientation.RIGHT_LEFT
                    3 -> GradientDrawable.Orientation.BOTTOM_TOP
                    4 -> GradientDrawable.Orientation.BL_TR
                    5 -> GradientDrawable.Orientation.BR_TL
                    6 -> GradientDrawable.Orientation.TL_BR
                    7 -> GradientDrawable.Orientation.TR_BL
                    else -> GradientDrawable.Orientation.LEFT_RIGHT
                }

                gradientStrokeType = getInt(
                    R.styleable.RoundedConstraintLayout_gradientStrokeType,
                    GradientDrawable.LINEAR_GRADIENT
                )

                gradientStrokeCenterX = getFloat(
                    R.styleable.RoundedConstraintLayout_gradientStrokeCenterX, 0.5f
                )

                gradientStrokeCenterY = getFloat(
                    R.styleable.RoundedConstraintLayout_gradientStrokeCenterY, 0.5f
                )

                gradientStrokeRadius = getDimension(
                    R.styleable.RoundedConstraintLayout_gradientStrokeRadius, 0.5f
                )

                recycle()
            }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateGradientShader(w, h)

        // Update the RectF dimensions when size changes
        rectF.set(0f, 0f, w.toFloat(), h.toFloat())

        // Update the path
        updatePath()
    }

    private fun updatePath() {
        if (path == null) {
            path = Path()
        } else {
            path?.reset()
        }

        // Update radii array
        radii[0] = cornerLeftTop
        radii[1] = cornerLeftTop
        radii[2] = cornerRightTop
        radii[3] = cornerRightTop
        radii[4] = cornerRightBottom
        radii[5] = cornerRightBottom
        radii[6] = cornerLeftBottom
        radii[7] = cornerLeftBottom

        // Create rounded rectangle path
        path?.addRoundRect(rectF, radii, Path.Direction.CW)
    }

    private fun updateGradientShader(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return

        gradientShader = when (gradientStrokeType) {
            GradientDrawable.LINEAR_GRADIENT -> {
                val x0: Float
                val y0: Float
                val x1: Float
                val y1: Float

                when (gradientStrokeOrientation) {
                    GradientDrawable.Orientation.LEFT_RIGHT -> {
                        x0 = 0f; y0 = 0f; x1 = width.toFloat(); y1 = 0f
                    }
                    GradientDrawable.Orientation.RIGHT_LEFT -> {
                        x0 = width.toFloat(); y0 = 0f; x1 = 0f; y1 = 0f
                    }
                    GradientDrawable.Orientation.TOP_BOTTOM -> {
                        x0 = 0f; y0 = 0f; x1 = 0f; y1 = height.toFloat()
                    }
                    GradientDrawable.Orientation.BOTTOM_TOP -> {
                        x0 = 0f; y0 = height.toFloat(); x1 = 0f; y1 = 0f
                    }
                    GradientDrawable.Orientation.BL_TR -> {
                        x0 = 0f; y0 = height.toFloat(); x1 = width.toFloat(); y1 = 0f
                    }
                    GradientDrawable.Orientation.BR_TL -> {
                        x0 = width.toFloat(); y0 = height.toFloat(); x1 = 0f; y1 = 0f
                    }
                    GradientDrawable.Orientation.TL_BR -> {
                        x0 = 0f; y0 = 0f; x1 = width.toFloat(); y1 = height.toFloat()
                    }
                    GradientDrawable.Orientation.TR_BL -> {
                        x0 = width.toFloat(); y0 = 0f; x1 = 0f; y1 = height.toFloat()
                    }
                    else -> {
                        x0 = 0f; y0 = 0f; x1 = width.toFloat(); y1 = 0f
                    }
                }

                LinearGradient(x0, y0, x1, y1, gradientStrokeColors, null, Shader.TileMode.CLAMP)
            }
            GradientDrawable.RADIAL_GRADIENT -> {
                RadialGradient(
                    width * gradientStrokeCenterX,
                    height * gradientStrokeCenterY,
                    width.coerceAtLeast(height) * gradientStrokeRadius,
                    gradientStrokeColors,
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            GradientDrawable.SWEEP_GRADIENT -> {
                SweepGradient(
                    width * gradientStrokeCenterX,
                    height * gradientStrokeCenterY,
                    gradientStrokeColors,
                    null
                )
            }
            else -> {
                LinearGradient(
                    0f, 0f, width.toFloat(), 0f,
                    gradientStrokeColors, null, Shader.TileMode.CLAMP
                )
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        // Make sure the path is up to date
        if (path == null) {
            updatePath()
        }

        path?.let { p ->
            // Save canvas state before any transformations
            val saveCount = canvas.save()

            // Draw background
            paint.color = backgroundColor ?: Color.WHITE
            canvas.drawPath(p, paint)

            // Draw stroke
            if (strokeLineWidth > 0) {
                if (useGradientStroke && gradientShader != null) {
                    // Use gradient stroke
                    strokePaint.shader = gradientShader
                    strokePaint.strokeWidth = strokeLineWidth

                    if (dashLineWidth > 0 && dashLineGap > 0) {
                        // Apply dash effect
                        strokePaint.pathEffect = DashPathEffect(
                            floatArrayOf(dashLineWidth, dashLineGap), 0f
                        )
                    } else {
                        strokePaint.pathEffect = null
                    }

                    canvas.drawPath(p, strokePaint)
                } else {
                    // Use solid color stroke
                    with(GradientDrawable()) {
                        cornerRadii = radii

                        if (dashLineWidth > 0 && dashLineGap > 0) {
                            setStroke(
                                strokeLineWidth.toInt(), strokeLineColor, dashLineWidth, dashLineGap
                            )
                        } else {
                            setStroke(strokeLineWidth.toInt(), strokeLineColor)
                        }

                        setColor(Color.TRANSPARENT)
                        bounds = Rect(0, 0, width, height)
                        draw(canvas)
                    }
                }
            }

            // Restore canvas to original state
            canvas.restoreToCount(saveCount)
        }

        // Always call super.onDraw() last to ensure child views are drawn properly
        super.onDraw(canvas)
    }

    override fun dispatchDraw(canvas: Canvas) {
        // We don't need to clip the canvas here as that can cause scrolling issues
        // Just draw children normally
        super.dispatchDraw(canvas)
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    override fun getOutlineProvider(): ViewOutlineProvider {
        return object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                if (path != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // Use more efficient API on Android 11+
                    outline.setPath(path!!)
                } else {
                    // Fall back to approximation for older Android versions
                    outline.setRoundRect(
                        0, 0, view.width, view.height,
                        cornerAll.coerceAtLeast(
                            cornerLeftTop.coerceAtLeast(
                                cornerRightTop.coerceAtLeast(
                                    cornerLeftBottom.coerceAtLeast(cornerRightBottom)
                                )
                            )
                        )
                    )
                }
            }
        }
    }

    // Make sure we're not intercepting touch events when we shouldn't
    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        return super.onInterceptTouchEvent(ev)
    }
}