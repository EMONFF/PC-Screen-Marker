package com.example.pcscreenmarker

import android.app.Service
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MarkerService : Service() {
    private lateinit var wm: WindowManager
    private var toolbar: View? = null
    private var drawView: DrawView? = null
    private var pointerView: TextView? = null
    private var currentColor = Color.RED
    private var currentTool = Tool.PEN

    private enum class Tool { PEN, PENCIL, LINE, ARROW, RECT, CIRCLE, ERASER, POINTER }

    override fun onBind(intent: Intent?): IBinder? = null
    private fun type() = if (android.os.Build.VERSION.SDK_INT >= 26)
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (toolbar == null) buildToolbar()
        return START_STICKY
    }

    private fun lp(w: Int, h: Int, flags: Int, gravity: Int = Gravity.TOP or Gravity.START) =
        WindowManager.LayoutParams(w, h, type(), flags, PixelFormat.TRANSLUCENT).apply {
            this.gravity = gravity
        }

    private fun buildToolbar() {
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 4, 5, 4)
            background = GradientDrawable().apply {
                setColor(Color.rgb(238, 238, 232))
                setStroke(2, Color.DKGRAY)
                cornerRadius = 3f
            }
            elevation = 12f
        }
        val top = row()
        val bottom = row()
        fun add(parent: LinearLayout, label: String, tip: String, action: () -> Unit) {
            val b = TextView(this).apply {
                text = label
                textSize = 19f
                gravity = Gravity.CENTER
                setTextColor(Color.BLACK)
                setPadding(5, 3, 5, 3)
                contentDescription = tip
                background = GradientDrawable().apply {
                    setColor(Color.TRANSPARENT)
                    cornerRadius = 3f
                }
                setOnClickListener { action() }
            }
            parent.addView(b, LinearLayout.LayoutParams(38, 34))
        }
        add(top, "✎", "Pen") { choose(Tool.PEN) }
        add(top, "▱", "Pencil") { choose(Tool.PENCIL) }
        add(top, "／", "Line") { choose(Tool.LINE) }
        add(top, "➤", "Arrow") { choose(Tool.ARROW) }
        add(top, "□", "Rectangle") { choose(Tool.RECT) }
        add(top, "◯", "Circle") { choose(Tool.CIRCLE) }
        add(top, "ABC", "Text placeholder") {
            Toast.makeText(this, "Text tool will be added in a later version", Toast.LENGTH_SHORT).show()
        }
        add(top, "●", "Pointer") { choose(Tool.POINTER) }

        add(bottom, "↶", "Undo") { drawView?.undo() }
        add(bottom, "⌫", "Eraser") { choose(Tool.ERASER) }
        add(bottom, "▤", "Clear") { drawView?.clear() }
        add(bottom, "🔴", "Red") { currentColor = Color.RED; choose(currentTool) }
        add(bottom, "🟢", "Green") { currentColor = Color.GREEN; choose(currentTool) }
        add(bottom, "🔵", "Blue") { currentColor = Color.BLUE; choose(currentTool) }
        add(bottom, "⚙", "Settings / close") {
            Toast.makeText(this, "Toolbar সরাতে MOVE ধরে টানুন। বন্ধ করতে X চাপুন।", Toast.LENGTH_SHORT).show()
        }
        add(bottom, "X", "Close") { stopSelf() }

        // A dedicated draggable title strip prevents toolbar dragging from blocking tool buttons.
        val title = TextView(this).apply {
            text = "Screen Marker  •  MOVE"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(4, 2, 4, 2)
            background = GradientDrawable().apply {
                setColor(0xFF292929.toInt()); cornerRadius = 2f
            }
        }
        shell.addView(title, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 22))
        shell.addView(top)
        shell.addView(bottom)

        val params = lp(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, Gravity.TOP or Gravity.START).apply {
            x = 24; y = 90
        }
        toolbar = shell
        wm.addView(shell, params)
        title.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (e.rawX - downX).toInt()
                        params.y = startY + (e.rawY - downY).toInt()
                        wm.updateViewLayout(shell, params); return true
                    }
                }
                return true
            }
        })
        choose(Tool.PEN)
    }

    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

    private fun choose(tool: Tool) {
        currentTool = tool
        if (tool == Tool.POINTER) {
            removeDrawing()
            showPointer()
        } else {
            removePointer()
            showDrawing()
            drawView?.tool = tool
            drawView?.paintColor = currentColor
        }
    }

    private fun showDrawing() {
        if (drawView != null) return
        val v = DrawView()
        v.tool = currentTool
        v.paintColor = currentColor
        drawView = v
        val p = lp(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
        wm.addView(v, p)
    }

    private fun removeDrawing() {
        drawView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        drawView = null
    }

    private fun showPointer() {
        if (pointerView != null) return
        val cursor = TextView(this).apply {
            text = "➤"
            textSize = 38f
            setTextColor(Color.WHITE)
            setShadowLayer(4f, 2f, 2f, Color.BLACK)
        }
        val p = lp(70, 70, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)
        p.x = 140; p.y = 260
        pointerView = cursor
        wm.addView(cursor, p)
        cursor.setOnTouchListener(object : View.OnTouchListener {
            var dx = 0f; var dy = 0f
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { dx = e.rawX - p.x; dy = e.rawY - p.y; return true }
                    MotionEvent.ACTION_MOVE -> {
                        p.x = (e.rawX - dx).toInt(); p.y = (e.rawY - dy).toInt()
                        wm.updateViewLayout(cursor, p); return true
                    }
                }
                return true
            }
        })
    }

    private fun removePointer() {
        pointerView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        pointerView = null
    }

    inner class DrawView : View(this) {
        var tool = Tool.PEN
        var paintColor = Color.RED
        private data class Stroke(val path: Path, val paint: Paint)
        private val strokes = mutableListOf<Stroke>()
        private var activePath: Path? = null
        private var startX = 0f
        private var startY = 0f
        private var endX = 0f
        private var endY = 0f
        private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            strokes.forEach { canvas.drawPath(it.path, it.paint) }
            activePath?.let { canvas.drawPath(it, p) }
            if (activePath == null && tool in listOf(Tool.LINE, Tool.ARROW, Tool.RECT, Tool.CIRCLE)) {
                // no preview until the user starts a shape
            }
        }

        override fun onTouchEvent(e: MotionEvent): Boolean {
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = e.x; startY = e.y; endX = e.x; endY = e.y
                    p.color = if (tool == Tool.ERASER) Color.TRANSPARENT else paintColor
                    p.strokeWidth = if (tool == Tool.PENCIL) 3f else if (tool == Tool.ERASER) 28f else 7f
                    p.xfermode = if (tool == Tool.ERASER) PorterDuffXfermode(PorterDuff.Mode.CLEAR) else null
                    activePath = Path().apply { moveTo(e.x, e.y) }
                    invalidate(); return true
                }
                MotionEvent.ACTION_MOVE -> {
                    endX = e.x; endY = e.y
                    when (tool) {
                        Tool.PEN, Tool.PENCIL, Tool.ERASER -> activePath?.lineTo(e.x, e.y)
                        else -> { activePath = shapePath(startX, startY, endX, endY, tool) }
                    }
                    invalidate(); return true
                }
                MotionEvent.ACTION_UP -> {
                    endX = e.x; endY = e.y
                    if (tool !in listOf(Tool.PEN, Tool.PENCIL, Tool.ERASER))
                        activePath = shapePath(startX, startY, endX, endY, tool)
                    activePath?.let { strokes.add(Stroke(Path(it), Paint(p))) }
                    activePath = null
                    p.xfermode = null
                    invalidate(); return true
                }
            }
            return true
        }

        private fun shapePath(x1: Float, y1: Float, x2: Float, y2: Float, t: Tool): Path {
            val path = Path()
            when (t) {
                Tool.LINE -> { path.moveTo(x1, y1); path.lineTo(x2, y2) }
                Tool.ARROW -> {
                    path.moveTo(x1, y1); path.lineTo(x2, y2)
                    val angle = Math.atan2((y2-y1).toDouble(), (x2-x1).toDouble())
                    val len = 24.0
                    path.moveTo(x2, y2)
                    path.lineTo((x2-len*Math.cos(angle-0.55)).toFloat(), (y2-len*Math.sin(angle-0.55)).toFloat())
                    path.moveTo(x2, y2)
                    path.lineTo((x2-len*Math.cos(angle+0.55)).toFloat(), (y2-len*Math.sin(angle+0.55)).toFloat())
                }
                Tool.RECT -> path.addRect(minOf(x1,x2), minOf(y1,y2), maxOf(x1,x2), maxOf(y1,y2), Path.Direction.CW)
                Tool.CIRCLE -> {
                    val r = Math.hypot((x2-x1).toDouble(), (y2-y1).toDouble()).toFloat()
                    path.addCircle(x1, y1, r, Path.Direction.CW)
                }
                else -> { path.moveTo(x1,y1); path.lineTo(x2,y2) }
            }
            return path
        }

        fun undo() { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex); invalidate() }
        fun clear() { strokes.clear(); invalidate() }
    }

    override fun onDestroy() {
        removeDrawing()
        removePointer()
        toolbar?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        toolbar = null
        super.onDestroy()
    }
}
