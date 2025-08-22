package com.jayas.dm_assistant.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

// ADDED: An interface to communicate taps back to the Fragment
interface OnTileTappedListener {
    fun onTileTapped(tile: MapTile)
}

class MapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var map: Array<Array<MapTile>>? = null

    // ADDED: A variable to hold our listener
    private var tileTappedListener: OnTileTappedListener? = null

    // --- (All your Paint objects remain the same) ---
    private val wallPaint = Paint().apply { color = Color.rgb(50, 50, 50) }
    private val floorPaint = Paint().apply { color = Color.rgb(150, 150, 150) }
    private val borderPaint =
        Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 1f }
    private val playerPaint = Paint().apply { color = Color.BLUE }
    private val monsterPaint = Paint().apply { color = Color.RED }
    private val itemPaint = Paint().apply { color = Color.YELLOW }
    private val textPaint =
        Paint().apply { color = Color.WHITE; textSize = 20f; textAlign = Paint.Align.CENTER }

    fun setMap(map: Array<Array<MapTile>>) {
        this.map = map
        invalidate() // Redraw the view
    }

    // ADDED: A function for the Fragment to set itself as the listener
    fun setOnTileTappedListener(listener: OnTileTappedListener) {
        this.tileTappedListener = listener
    }

    // ADDED: onTouchEvent to handle user taps
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            map?.let { currentMap ->
                if (currentMap.isEmpty() || currentMap[0].isEmpty()) return true

                val tileWidth = width.toFloat() / currentMap.size
                val tileHeight = height.toFloat() / currentMap[0].size

                // Calculate which grid cell was tapped
                val tappedX = (event.x / tileWidth).toInt()
                val tappedY = (event.y / tileHeight).toInt()

                // Check if the tap is within the map bounds
                if (tappedX in currentMap.indices && tappedY in currentMap[0].indices) {
                    val tappedTile = currentMap[tappedX][tappedY]
                    // Notify the listener that a tile was tapped
                    tileTappedListener?.onTileTapped(tappedTile)
                }
            }
        }
        return true // We've handled the touch event
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        map?.let { currentMap ->
            if (currentMap.isEmpty() || currentMap[0].isEmpty()) return

            // Calculate a single, consistent tile size to maintain square tiles.
            // We use the smaller of the two dimensions to ensure the entire map fits.
            val tileSize = minOf(
                width.toFloat() / currentMap.size,
                height.toFloat() / currentMap[0].size
            )

            // Adjust text size based on the new tile size
            textPaint.textSize = tileSize * 0.6f

            for (x in currentMap.indices) {
                for (y in currentMap[x].indices) {
                    val tile = currentMap[x][y]
                    val left = (x * tileSize) + 2 // Add a 1-pixel offset
                    val top = (y * tileSize) + 2 // Add a 1-pixel offset
                    val right = left + tileSize
                    val bottom = top + tileSize

                    val tilePaint = when (tile.type) {
                        TileType.WALL -> wallPaint
                        TileType.FLOOR -> floorPaint
                    }
                    canvas.drawRect(left, top, right, bottom, tilePaint)
                    canvas.drawRect(left, top, right, bottom, borderPaint)

                    tile.entity?.let { entity ->
                        val centerX = left + tileSize / 2
                        val centerY = top + tileSize / 2
                        val radius = tileSize / 2.2f

                        val (entityPaint, text) = when (entity) {
                            is MapEntity.Player -> playerPaint to "P"
                            is MapEntity.MonsterEntity -> {
                                val count = entity.monsters.size
                                val monsterName = entity.monsters.firstOrNull()?.name ?: "M"
                                val abbreviatedName = monsterName.substring(0, 1)
                                val displayText =
                                    if (count > 1) "$abbreviatedName x$count" else abbreviatedName
                                monsterPaint to displayText
                            }

                            is MapEntity.ItemEntity -> itemPaint to "I"
                        }

                        canvas.drawCircle(centerX, centerY, radius, entityPaint)
                        val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2
                        canvas.drawText(text, centerX, textY, textPaint)
                    }
                }
            }
        }
    }
}