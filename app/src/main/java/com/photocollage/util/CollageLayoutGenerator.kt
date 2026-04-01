package com.photocollage.util

import com.photocollage.model.CollageLayoutTemplate
import com.photocollage.model.FrameLayout
import kotlin.math.ceil
import kotlin.math.sqrt

object CollageLayoutGenerator {

    fun getLayouts(count: Int): List<CollageLayoutTemplate> = when (count) {
        2 -> layouts2()
        3 -> layouts3()
        4 -> layouts4()
        5 -> layouts5()
        6 -> layouts6()
        7 -> layouts7()
        8 -> layouts8()
        9 -> layouts9()
        10 -> layouts10()
        else -> genericLayouts(count)
    }

    private fun f(l: Float, t: Float, r: Float, b: Float) = FrameLayout(l, t, r, b)
    private fun t(id: Int, name: String, vararg frames: FrameLayout) =
        CollageLayoutTemplate(id, name, frames.toList(), frames.size)

    private fun gridTemplate(id: Int, cols: Int, rows: Int, count: Int = cols * rows): CollageLayoutTemplate {
        val frames = mutableListOf<FrameLayout>()
        val cW = 1f / cols; val rH = 1f / rows
        var n = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (n >= count) break
                frames.add(f(c * cW, r * rH, (c + 1) * cW, (r + 1) * rH))
                n++
            }
        }
        return CollageLayoutTemplate(id, "${cols}x${rows} Grid", frames, frames.size)
    }

    private fun layouts2() = listOf(
        t(1, "Side by Side",
            f(0f,0f,0.5f,1f), f(0.5f,0f,1f,1f)),
        t(2, "Top & Bottom",
            f(0f,0f,1f,0.5f), f(0f,0.5f,1f,1f)),
        t(3, "Wide + Narrow",
            f(0f,0f,0.65f,1f), f(0.65f,0f,1f,1f)),
        t(4, "Narrow + Wide",
            f(0f,0f,0.35f,1f), f(0.35f,0f,1f,1f)),
        t(5, "Landscape Split",
            f(0f,0f,1f,0.4f), f(0f,0.4f,1f,1f)),
        // shape-themed
        t(200, "Heart Duo",
            f(0.04f,0.08f,0.47f,0.84f), f(0.53f,0.08f,0.96f,0.84f)),
        t(201, "Arch Pair",
            f(0f,0.18f,0.47f,1f), f(0.53f,0.18f,1f,1f)),
        t(202, "Diamond Slice",
            f(0.1f,0f,0.9f,0.44f), f(0.1f,0.56f,0.9f,1f))
    )

    private fun layouts3() = listOf(
        t(10, "3 Columns",
            f(0f,0f,0.333f,1f), f(0.333f,0f,0.667f,1f), f(0.667f,0f,1f,1f)),
        t(11, "3 Rows",
            f(0f,0f,1f,0.333f), f(0f,0.333f,1f,0.667f), f(0f,0.667f,1f,1f)),
        t(12, "Big Top + 2",
            f(0f,0f,1f,0.55f), f(0f,0.55f,0.5f,1f), f(0.5f,0.55f,1f,1f)),
        t(13, "2 + Big Bottom",
            f(0f,0f,0.5f,0.45f), f(0.5f,0f,1f,0.45f), f(0f,0.45f,1f,1f)),
        t(14, "Big Left + 2",
            f(0f,0f,0.6f,1f), f(0.6f,0f,1f,0.5f), f(0.6f,0.5f,1f,1f)),
        t(15, "2 + Big Right",
            f(0f,0f,0.4f,0.5f), f(0f,0.5f,0.4f,1f), f(0.4f,0f,1f,1f)),
        // shape-themed
        t(210, "Triangle",
            f(0.2f,0f,0.8f,0.42f), f(0f,0.44f,0.5f,1f), f(0.5f,0.44f,1f,1f)),
        t(211, "Tree",
            f(0f,0f,1f,0.5f), f(0.32f,0.52f,0.5f,1f), f(0.5f,0.52f,0.68f,1f)),
        t(212, "Podium",
            f(0f,0.32f,0.333f,1f), f(0.333f,0f,0.667f,1f), f(0.667f,0.52f,1f,1f)),
        t(213, "Star Row",
            f(0.35f,0f,0.65f,1f), f(0f,0.26f,0.33f,0.74f), f(0.67f,0.26f,1f,0.74f)),
        t(214, "Fan",
            f(0f,0.32f,0.333f,1f), f(0.333f,0f,0.667f,1f), f(0.667f,0.32f,1f,1f))
    )

    private fun layouts4() = listOf(
        gridTemplate(20, 2, 2),
        t(21, "Left Feature",
            f(0f,0f,0.6f,1f),
            f(0.6f,0f,1f,0.333f), f(0.6f,0.333f,1f,0.667f), f(0.6f,0.667f,1f,1f)),
        t(22, "Right Feature",
            f(0f,0f,0.4f,0.333f), f(0f,0.333f,0.4f,0.667f), f(0f,0.667f,0.4f,1f),
            f(0.4f,0f,1f,1f)),
        t(23, "Top Feature",
            f(0f,0f,1f,0.55f),
            f(0f,0.55f,0.333f,1f), f(0.333f,0.55f,0.667f,1f), f(0.667f,0.55f,1f,1f)),
        t(24, "Bottom Feature",
            f(0f,0f,0.333f,0.45f), f(0.333f,0f,0.667f,0.45f), f(0.667f,0f,1f,0.45f),
            f(0f,0.45f,1f,1f)),
        t(25, "4 Rows",
            f(0f,0f,1f,0.25f), f(0f,0.25f,1f,0.5f),
            f(0f,0.5f,1f,0.75f), f(0f,0.75f,1f,1f)),
        // shape-themed
        t(220, "Diamond",
            f(0.25f,0f,0.75f,0.32f),
            f(0f,0.34f,0.48f,0.66f), f(0.52f,0.34f,1f,0.66f),
            f(0.25f,0.68f,0.75f,1f)),
        t(221, "Cross Plus",
            f(0.32f,0f,0.68f,0.3f),
            f(0f,0.32f,0.3f,0.68f), f(0.7f,0.32f,1f,0.68f),
            f(0.32f,0.7f,0.68f,1f)),
        t(222, "Square Frame",
            f(0f,0f,1f,0.22f),
            f(0f,0.22f,0.22f,0.78f), f(0.78f,0.22f,1f,0.78f),
            f(0f,0.78f,1f,1f)),
        t(223, "Z-Shape",
            f(0f,0f,1f,0.25f),
            f(0.5f,0.25f,1f,0.5f), f(0f,0.5f,0.5f,0.75f),
            f(0f,0.75f,1f,1f)),
        t(224, "Heart",
            f(0.04f,0.05f,0.47f,0.42f), f(0.53f,0.05f,0.96f,0.42f),
            f(0.08f,0.44f,0.5f,0.86f), f(0.5f,0.44f,0.92f,0.86f)),
        t(225, "Hourglass",
            f(0f,0f,0.5f,0.42f), f(0.5f,0f,1f,0.42f),
            f(0.15f,0.44f,0.5f,1f), f(0.5f,0.44f,0.85f,1f))
    )

    private fun layouts5() = listOf(
        t(30, "3 Top + 2 Bottom",
            f(0f,0f,0.333f,0.5f), f(0.333f,0f,0.667f,0.5f), f(0.667f,0f,1f,0.5f),
            f(0f,0.5f,0.5f,1f), f(0.5f,0.5f,1f,1f)),
        t(31, "2 Top + 3 Bottom",
            f(0f,0f,0.5f,0.5f), f(0.5f,0f,1f,0.5f),
            f(0f,0.5f,0.333f,1f), f(0.333f,0.5f,0.667f,1f), f(0.667f,0.5f,1f,1f)),
        t(32, "Feature + 4 Right",
            f(0f,0f,0.6f,1f),
            f(0.6f,0f,1f,0.25f), f(0.6f,0.25f,1f,0.5f),
            f(0.6f,0.5f,1f,0.75f), f(0.6f,0.75f,1f,1f)),
        t(33, "4 Left + Feature",
            f(0f,0f,0.4f,0.25f), f(0f,0.25f,0.4f,0.5f),
            f(0f,0.5f,0.4f,0.75f), f(0f,0.75f,0.4f,1f),
            f(0.4f,0f,1f,1f)),
        t(34, "Mosaic 5",
            f(0f,0f,0.5f,0.5f), f(0.5f,0f,1f,0.333f), f(0.5f,0.333f,1f,0.667f),
            f(0f,0.5f,0.333f,1f), f(0.333f,0.5f,1f,1f)),
        // shape-themed
        t(230, "Star Plus",
            f(0.32f,0f,0.68f,0.3f),
            f(0f,0.32f,0.3f,0.68f), f(0.32f,0.32f,0.68f,0.68f), f(0.7f,0.32f,1f,0.68f),
            f(0.32f,0.7f,0.68f,1f)),
        t(231, "Pentagon Ring",
            f(0.2f,0f,0.8f,0.26f),
            f(0f,0.28f,0.4f,0.66f), f(0.6f,0.28f,1f,0.66f),
            f(0.08f,0.68f,0.5f,1f), f(0.5f,0.68f,0.92f,1f)),
        t(232, "Tree 5",
            f(0f,0f,0.333f,0.5f), f(0.333f,0f,0.667f,0.5f), f(0.667f,0f,1f,0.5f),
            f(0.32f,0.52f,0.5f,1f), f(0.5f,0.52f,0.68f,1f)),
        t(233, "Arch 5",
            f(0f,0.32f,0.333f,1f), f(0.333f,0f,0.667f,1f), f(0.667f,0.32f,1f,1f),
            f(0f,0f,0.333f,0.3f), f(0.667f,0f,1f,0.3f)),
        t(234, "Flower 5",
            f(0.32f,0f,0.68f,0.28f),
            f(0f,0.32f,0.28f,0.68f), f(0.32f,0.32f,0.68f,0.68f), f(0.72f,0.32f,1f,0.68f),
            f(0.32f,0.72f,0.68f,1f)),
        t(235, "Diamond Ring",
            f(0.3f,0f,0.7f,0.28f),
            f(0f,0.34f,0.38f,0.66f), f(0.62f,0.34f,1f,0.66f),
            f(0.08f,0.72f,0.5f,1f), f(0.5f,0.72f,0.92f,1f))
    )

    private fun layouts6() = listOf(
        gridTemplate(40, 3, 2),
        gridTemplate(41, 2, 3),
        t(42, "Big + 5",
            f(0f,0f,0.6f,0.6f),
            f(0.6f,0f,1f,0.333f), f(0.6f,0.333f,1f,0.667f), f(0.6f,0.667f,1f,1f),
            f(0f,0.6f,0.333f,1f), f(0.333f,0.6f,0.6f,1f)),
        t(43, "3+1+2",
            f(0f,0f,0.333f,0.45f), f(0.333f,0f,0.667f,0.45f), f(0.667f,0f,1f,0.45f),
            f(0f,0.45f,1f,0.7f),
            f(0f,0.7f,0.5f,1f), f(0.5f,0.7f,1f,1f)),
        t(44, "2+2+2",
            f(0f,0f,0.5f,0.333f), f(0.5f,0f,1f,0.333f),
            f(0f,0.333f,0.5f,0.667f), f(0.5f,0.333f,1f,0.667f),
            f(0f,0.667f,0.5f,1f), f(0.5f,0.667f,1f,1f)),
        // shape-themed
        t(240, "Hexagon",
            f(0.12f,0f,0.5f,0.34f), f(0.5f,0f,0.88f,0.34f),
            f(0f,0.36f,0.5f,0.64f), f(0.5f,0.36f,1f,0.64f),
            f(0.12f,0.66f,0.5f,1f), f(0.5f,0.66f,0.88f,1f)),
        t(241, "Flower 6",
            f(0.1f,0f,0.47f,0.3f), f(0.53f,0f,0.9f,0.3f),
            f(0f,0.34f,0.47f,0.66f), f(0.53f,0.34f,1f,0.66f),
            f(0.1f,0.7f,0.47f,1f), f(0.53f,0.7f,0.9f,1f)),
        t(242, "Star 6",
            f(0.18f,0f,0.5f,0.32f), f(0.5f,0f,0.82f,0.32f),
            f(0f,0.34f,0.44f,0.66f), f(0.56f,0.34f,1f,0.66f),
            f(0.18f,0.68f,0.5f,1f), f(0.5f,0.68f,0.82f,1f)),
        t(243, "Pyramid 6",
            f(0.28f,0f,0.72f,0.3f),
            f(0.1f,0.32f,0.5f,0.62f), f(0.5f,0.32f,0.9f,0.62f),
            f(0f,0.64f,0.333f,1f), f(0.333f,0.64f,0.667f,1f), f(0.667f,0.64f,1f,1f)),
        t(244, "Heart 6",
            f(0.04f,0.05f,0.47f,0.38f), f(0.53f,0.05f,0.96f,0.38f),
            f(0f,0.4f,0.333f,0.72f), f(0.333f,0.4f,0.667f,0.72f), f(0.667f,0.4f,1f,0.72f),
            f(0.22f,0.74f,0.78f,0.98f)),
        t(245, "Circle Ring 6",
            f(0.22f,0f,0.78f,0.24f),
            f(0f,0.2f,0.28f,0.54f), f(0.72f,0.2f,1f,0.54f),
            f(0f,0.56f,0.28f,0.9f), f(0.72f,0.56f,1f,0.9f),
            f(0.22f,0.76f,0.78f,1f)),
        t(246, "Tree 6",
            f(0f,0f,0.25f,0.5f), f(0.25f,0f,0.5f,0.5f),
            f(0.5f,0f,0.75f,0.5f), f(0.75f,0f,1f,0.5f),
            f(0.32f,0.52f,0.5f,1f), f(0.5f,0.52f,0.68f,1f))
    )

    private fun layouts7() = listOf(
        t(50, "3+4",
            f(0f,0f,0.333f,0.5f), f(0.333f,0f,0.667f,0.5f), f(0.667f,0f,1f,0.5f),
            f(0f,0.5f,0.25f,1f), f(0.25f,0.5f,0.5f,1f), f(0.5f,0.5f,0.75f,1f), f(0.75f,0.5f,1f,1f)),
        t(51, "4+3",
            f(0f,0f,0.25f,0.5f), f(0.25f,0f,0.5f,0.5f), f(0.5f,0f,0.75f,0.5f), f(0.75f,0f,1f,0.5f),
            f(0f,0.5f,0.333f,1f), f(0.333f,0.5f,0.667f,1f), f(0.667f,0.5f,1f,1f)),
        t(52, "Feature + 6",
            f(0f,0f,0.6f,0.6f),
            f(0.6f,0f,1f,0.3f), f(0.6f,0.3f,1f,0.6f),
            f(0f,0.6f,0.25f,1f), f(0.25f,0.6f,0.5f,1f), f(0.5f,0.6f,0.75f,1f), f(0.75f,0.6f,1f,1f)),
        t(53, "Mosaic 7",
            f(0f,0f,0.333f,0.4f), f(0.333f,0f,0.667f,0.4f), f(0.667f,0f,1f,0.4f),
            f(0f,0.4f,0.5f,0.7f), f(0.5f,0.4f,1f,0.7f),
            f(0f,0.7f,0.5f,1f), f(0.5f,0.7f,1f,1f)),
        // shape-themed
        t(250, "Tree 7",
            f(0f,0f,0.25f,0.42f), f(0.25f,0f,0.5f,0.42f),
            f(0.5f,0f,0.75f,0.42f), f(0.75f,0f,1f,0.42f),
            f(0.35f,0.44f,0.65f,0.66f),
            f(0.18f,0.68f,0.5f,1f), f(0.5f,0.68f,0.82f,1f)),
        t(251, "Flower 7",
            f(0f,0f,0.333f,0.34f), f(0.333f,0f,0.667f,0.34f), f(0.667f,0f,1f,0.34f),
            f(0.28f,0.36f,0.72f,0.64f),
            f(0f,0.66f,0.333f,1f), f(0.333f,0.66f,0.667f,1f), f(0.667f,0.66f,1f,1f)),
        t(252, "Diamond 7",
            f(0.3f,0f,0.7f,0.22f),
            f(0.08f,0.24f,0.48f,0.5f), f(0.52f,0.24f,0.92f,0.5f),
            f(0f,0.52f,0.333f,0.78f), f(0.333f,0.52f,0.667f,0.78f), f(0.667f,0.52f,1f,0.78f),
            f(0.3f,0.8f,0.7f,1f)),
        t(253, "Hexagon 7",
            f(0f,0f,0.333f,0.38f), f(0.333f,0f,0.667f,0.38f), f(0.667f,0f,1f,0.38f),
            f(0.26f,0.4f,0.74f,0.6f),
            f(0f,0.62f,0.333f,1f), f(0.333f,0.62f,0.667f,1f), f(0.667f,0.62f,1f,1f)),
        t(254, "Star 7",
            f(0.33f,0f,0.67f,0.28f),
            f(0.03f,0.18f,0.32f,0.5f), f(0.68f,0.18f,0.97f,0.5f),
            f(0.33f,0.36f,0.67f,0.64f),
            f(0.03f,0.5f,0.32f,0.82f), f(0.68f,0.5f,0.97f,0.82f),
            f(0.33f,0.72f,0.67f,1f)),
        t(255, "Cascade 7",
            f(0f,0f,0.333f,0.5f),
            f(0.333f,0f,0.667f,0.333f), f(0.667f,0f,1f,0.25f),
            f(0.333f,0.333f,0.667f,0.667f), f(0.667f,0.25f,1f,0.6f),
            f(0.333f,0.667f,0.667f,1f), f(0.667f,0.6f,1f,1f))
    )

    private fun layouts8() = listOf(
        gridTemplate(60, 4, 2),
        gridTemplate(61, 2, 4),
        t(62, "Feature + 7",
            f(0f,0f,0.6f,0.6f),
            f(0.6f,0f,1f,0.3f), f(0.6f,0.3f,1f,0.6f),
            f(0f,0.6f,0.25f,1f), f(0.25f,0.6f,0.5f,1f), f(0.5f,0.6f,0.75f,1f), f(0.75f,0.6f,1f,1f),
            f(0.6f,0.6f,1f,1f)),
        t(63, "3+2+3",
            f(0f,0f,0.333f,0.4f), f(0.333f,0f,0.667f,0.4f), f(0.667f,0f,1f,0.4f),
            f(0f,0.4f,0.5f,0.6f), f(0.5f,0.4f,1f,0.6f),
            f(0f,0.6f,0.333f,1f), f(0.333f,0.6f,0.667f,1f), f(0.667f,0.6f,1f,1f)),
        // shape-themed
        t(260, "Circle Ring 8",
            f(0.25f,0f,0.75f,0.22f),
            f(0.72f,0.1f,1f,0.5f), f(0f,0.1f,0.28f,0.5f),
            f(0.72f,0.5f,1f,0.9f), f(0f,0.5f,0.28f,0.9f),
            f(0.25f,0.78f,0.75f,1f),
            f(0.28f,0.18f,0.5f,0.5f), f(0.5f,0.18f,0.72f,0.5f)),
        t(261, "Diamond 8",
            f(0.2f,0f,0.5f,0.22f), f(0.5f,0f,0.8f,0.22f),
            f(0f,0.24f,0.36f,0.5f), f(0.36f,0.24f,0.64f,0.5f), f(0.64f,0.24f,1f,0.5f),
            f(0f,0.52f,0.36f,0.78f), f(0.36f,0.52f,0.64f,0.78f), f(0.64f,0.52f,1f,0.78f)),
        t(262, "Square Frame 8",
            f(0f,0f,0.25f,0.5f), f(0.25f,0f,0.5f,0.5f), f(0.5f,0f,0.75f,0.5f), f(0.75f,0f,1f,0.5f),
            f(0f,0.5f,0.25f,1f), f(0.25f,0.5f,0.5f,1f), f(0.5f,0.5f,0.75f,1f), f(0.75f,0.5f,1f,1f)),
        t(263, "Hourglass 8",
            f(0f,0f,0.25f,0.42f), f(0.25f,0f,0.5f,0.42f), f(0.5f,0f,0.75f,0.42f), f(0.75f,0f,1f,0.42f),
            f(0.1f,0.44f,0.4f,1f), f(0.4f,0.44f,0.6f,1f), f(0.6f,0.44f,0.9f,1f), f(0.9f,0.44f,1f,1f)),
        t(264, "Star 8",
            f(0.25f,0f,0.75f,0.28f),
            f(0.72f,0.1f,1f,0.42f), f(0f,0.1f,0.28f,0.42f),
            f(0.72f,0.58f,1f,0.9f), f(0f,0.58f,0.28f,0.9f),
            f(0.25f,0.72f,0.75f,1f),
            f(0.3f,0.28f,0.7f,0.5f), f(0.3f,0.5f,0.7f,0.72f))
    )

    private fun layouts9() = listOf(
        gridTemplate(70, 3, 3),
        t(71, "Big + 8",
            f(0f,0f,0.55f,0.55f),
            f(0.55f,0f,0.775f,0.275f), f(0.775f,0f,1f,0.275f),
            f(0.55f,0.275f,0.775f,0.55f), f(0.775f,0.275f,1f,0.55f),
            f(0f,0.55f,0.25f,1f), f(0.25f,0.55f,0.5f,1f),
            f(0.5f,0.55f,0.75f,1f), f(0.75f,0.55f,1f,1f)),
        t(72, "3+3+3",
            f(0f,0f,0.333f,0.333f), f(0.333f,0f,0.667f,0.333f), f(0.667f,0f,1f,0.333f),
            f(0f,0.333f,0.333f,0.667f), f(0.333f,0.333f,0.667f,0.667f), f(0.667f,0.333f,1f,0.667f),
            f(0f,0.667f,0.333f,1f), f(0.333f,0.667f,0.667f,1f), f(0.667f,0.667f,1f,1f)),
        // shape-themed
        t(270, "Hexagon 9",
            f(0.16f,0f,0.5f,0.3f), f(0.5f,0f,0.84f,0.3f), f(0.84f,0f,1f,0.16f),
            f(0f,0.32f,0.333f,0.68f), f(0.333f,0.32f,0.667f,0.68f), f(0.667f,0.32f,1f,0.68f),
            f(0f,0.7f,0.16f,1f), f(0.16f,0.7f,0.5f,1f), f(0.5f,0.7f,0.84f,1f)),
        t(271, "Diamond 9",
            f(0.38f,0f,0.62f,0.18f),
            f(0.18f,0.2f,0.5f,0.4f), f(0.5f,0.2f,0.82f,0.4f),
            f(0f,0.42f,0.333f,0.58f), f(0.333f,0.42f,0.667f,0.58f), f(0.667f,0.42f,1f,0.58f),
            f(0.18f,0.6f,0.5f,0.8f), f(0.5f,0.6f,0.82f,0.8f),
            f(0.38f,0.82f,0.62f,1f)),
        t(272, "Flower 9",
            f(0.32f,0f,0.68f,0.28f),
            f(0.72f,0.06f,1f,0.4f), f(0f,0.06f,0.28f,0.4f),
            f(0.32f,0.32f,0.68f,0.68f),
            f(0.72f,0.6f,1f,0.94f), f(0f,0.6f,0.28f,0.94f),
            f(0.32f,0.72f,0.68f,1f),
            f(0.28f,0.18f,0.5f,0.5f), f(0.5f,0.18f,0.72f,0.5f)),
        t(273, "Snowflake",
            f(0.38f,0f,0.62f,0.32f),
            f(0f,0.38f,0.32f,0.62f), f(0.38f,0.38f,0.62f,0.62f), f(0.68f,0.38f,1f,0.62f),
            f(0.38f,0.68f,0.62f,1f),
            f(0.64f,0.04f,0.9f,0.3f), f(0.1f,0.04f,0.36f,0.3f),
            f(0.64f,0.7f,0.9f,0.96f), f(0.1f,0.7f,0.36f,0.96f)),
        t(274, "Triangle 9",
            f(0.38f,0f,0.62f,0.24f),
            f(0.18f,0.26f,0.5f,0.5f), f(0.5f,0.26f,0.82f,0.5f),
            f(0f,0.52f,0.25f,0.76f), f(0.25f,0.52f,0.5f,0.76f),
            f(0.5f,0.52f,0.75f,0.76f), f(0.75f,0.52f,1f,0.76f),
            f(0.12f,0.78f,0.5f,1f), f(0.5f,0.78f,0.88f,1f))
    )

    private fun layouts10() = listOf(
        gridTemplate(80, 5, 2),
        gridTemplate(81, 2, 5),
        t(82, "4+2+4",
            f(0f,0f,0.25f,0.4f), f(0.25f,0f,0.5f,0.4f), f(0.5f,0f,0.75f,0.4f), f(0.75f,0f,1f,0.4f),
            f(0f,0.4f,0.5f,0.6f), f(0.5f,0.4f,1f,0.6f),
            f(0f,0.6f,0.25f,1f), f(0.25f,0.6f,0.5f,1f), f(0.5f,0.6f,0.75f,1f), f(0.75f,0.6f,1f,1f)),
        // shape-themed
        t(280, "Pyramid 10",
            f(0.38f,0f,0.62f,0.2f),
            f(0.2f,0.22f,0.5f,0.44f), f(0.5f,0.22f,0.8f,0.44f),
            f(0f,0.46f,0.333f,0.68f), f(0.333f,0.46f,0.667f,0.68f), f(0.667f,0.46f,1f,0.68f),
            f(0f,0.7f,0.25f,1f), f(0.25f,0.7f,0.5f,1f), f(0.5f,0.7f,0.75f,1f), f(0.75f,0.7f,1f,1f)),
        t(281, "Star 10",
            f(0.25f,0f,0.5f,0.22f), f(0.5f,0f,0.75f,0.22f),
            f(0.74f,0.1f,1f,0.42f), f(0f,0.1f,0.26f,0.42f),
            f(0.74f,0.58f,1f,0.9f), f(0f,0.58f,0.26f,0.9f),
            f(0.25f,0.78f,0.5f,1f), f(0.5f,0.78f,0.75f,1f),
            f(0.28f,0.28f,0.5f,0.72f), f(0.5f,0.28f,0.72f,0.72f)),
        t(282, "Circle Ring 10",
            f(0.3f,0f,0.7f,0.2f),
            f(0.72f,0.04f,1f,0.36f), f(0f,0.04f,0.28f,0.36f),
            f(0.78f,0.36f,1f,0.64f), f(0f,0.36f,0.22f,0.64f),
            f(0.72f,0.64f,1f,0.96f), f(0f,0.64f,0.28f,0.96f),
            f(0.3f,0.8f,0.7f,1f),
            f(0.28f,0.22f,0.5f,0.5f), f(0.5f,0.22f,0.72f,0.5f)),
        t(283, "Flower 10",
            f(0.32f,0f,0.68f,0.26f),
            f(0.68f,0.06f,0.96f,0.38f), f(0.04f,0.06f,0.32f,0.38f),
            f(0.74f,0.38f,1f,0.62f), f(0f,0.38f,0.26f,0.62f),
            f(0.68f,0.62f,0.96f,0.94f), f(0.04f,0.62f,0.32f,0.94f),
            f(0.32f,0.74f,0.68f,1f),
            f(0.32f,0.3f,0.5f,0.7f), f(0.5f,0.3f,0.68f,0.7f)),
        t(284, "Triangle 10",
            f(0.42f,0f,0.58f,0.18f),
            f(0.26f,0.2f,0.5f,0.38f), f(0.5f,0.2f,0.74f,0.38f),
            f(0.08f,0.4f,0.36f,0.58f), f(0.36f,0.4f,0.64f,0.58f), f(0.64f,0.4f,0.92f,0.58f),
            f(0f,0.6f,0.25f,0.8f), f(0.25f,0.6f,0.5f,0.8f), f(0.5f,0.6f,0.75f,0.8f), f(0.75f,0.6f,1f,0.8f))
    )

    private fun genericLayouts(count: Int): List<CollageLayoutTemplate> {
        val cols = ceil(sqrt(count.toDouble())).toInt()
        val rows = ceil(count.toDouble() / cols).toInt()
        return listOf(
            buildRowLayout(100, count, 4, "Rows of 4"),
            buildRowLayout(101, count, 3, "Rows of 3"),
            gridTemplate(102, cols, rows, count)
        ).distinctBy { it.name }
    }

    private fun buildRowLayout(id: Int, total: Int, rowSize: Int, name: String): CollageLayoutTemplate {
        val rowCount = ceil(total.toDouble() / rowSize).toInt()
        val rowH = 1f / rowCount
        val frames = mutableListOf<FrameLayout>()
        var remaining = total
        for (r in 0 until rowCount) {
            val cells = minOf(rowSize, remaining)
            val cellW = 1f / cells
            for (c in 0 until cells)
                frames.add(f(c * cellW, r * rowH, (c + 1) * cellW, (r + 1) * rowH))
            remaining -= cells
        }
        return CollageLayoutTemplate(id, name, frames, total)
    }
}
