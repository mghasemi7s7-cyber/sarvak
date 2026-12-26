package ir.sarvak.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Original single-weight geometry. All icons inherit their host's tint and semantics. */
internal object NotesGlyphs {
    private fun outline(name: String, data: String, width: Float = 1.65f) = lazy {
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(
                pathData = PathParser().parsePathString(data).toNodes(),
                stroke = SolidColor(Color.Black), strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
            )
        }.build()
    }

    val Note by outline("Note", "M6 3H18Q21 3 21 6V18Q21 21 18 21H6Q3 21 3 18V6Q3 3 6 3Z M3 8H21 M7 12H17 M7 16H14")
    val Compose by outline("Compose", "M12 4H6Q3 4 3 7V18Q3 21 6 21H17Q20 21 20 18V12 M9 15L10 11L19 2Q20 1 21.5 2.5Q23 4 22 5L13 14Z M17 4L20 7")
    val Folder by outline("Folder", "M2 7Q2 4 5 4H9L12 7H19Q22 7 22 10V17Q22 20 19 20H5Q2 20 2 17Z M2 10H22")
    val NewFolder by outline("NewFolder", "M12 20H5Q2 20 2 17V7Q2 4 5 4H9L12 7H19Q22 7 22 10V12 M2 10H22 M18 14V22 M14 18H22")
    val Share by outline("Share", "M8 9H5Q3.5 9 3.5 11V19Q3.5 22 6 22H18Q20.5 22 20.5 19V11Q20.5 9 19 9H16 M12 14V2 M7.5 6.5L12 2L16.5 6.5")
    val Lock by outline("Lock", "M7 10V7C7 0 17 0 17 7V10 M7 10H17Q20 10 20 13V18Q20 21 17 21H7Q4 21 4 18V13Q4 10 7 10Z M12 14V17")
    val Trash by outline("Trash", "M3 6H21 M9 6V3H15V6 M5 6L6 19Q6 21 8 21H16Q18 21 18 19L19 6 M10 10V17 M14 10V17")
    val CheckList by outline("CheckList", "M2 6L4.5 8.5L9 3 M12 6H22 M12 17H22 M9 17C9 21.7 2 21.7 2 17C2 12.3 9 12.3 9 17Z")
    val Clip by outline("Clip", "M20 11L11 20C5 26 -2 18 4 12L13 3C18 -2 24 4 19 9L10 18C7 21 4 18 7 15L15 7")
    val More by outline("More", "M5 12H5.01 M12 12H12.01 M19 12H19.01", 3.25f)
    val MoreCircle by outline("MoreCircle", "M12 2.500C24.600 2.500 24.600 21.500 12 21.500C-0.600 21.500 -0.600 2.500 12 2.500Z M7.700 12H7.710 M12 12H12.010 M16.300 12H16.310", 1.75f)
    val Undo by outline("Undo", "M8 4L3 9L8 14 M3 9H14.500C22.800 9 22.800 20 14.500 20H11", 1.75f)
    val Redo by outline("Redo", "M16 4L21 9L16 14 M21 9H9.500C1.200 9 1.200 20 9.500 20H13", 1.75f)
    val Table by outline("Table", "M5 4H19Q22 4 22 7V17Q22 20 19 20H5Q2 20 2 17V7Q2 4 5 4Z M2 9.300H22 M2 14.700H22 M12 4V20", 1.6f)
    val Close by outline("Close", "M5 5L19 19 M19 5L5 19", 1.75f)
    val Left by outline("Left", "M15.5 4L7.5 12L15.5 20", 2.4f)
    val Right by outline("Right", "M8.5 4L16.5 12L8.5 20", 2.4f)
    val Phone by outline("Phone", "M7 3H4.5Q3 3 3 4.7C3.6 13.6 10.4 20.4 19.3 21Q21 21 21 19.5V17L16.5 15L14.4 17.1C11 15.5 8.5 13 6.9 9.6L9 7.5Z")
    val Bubble by outline("Bubble", "M12 3C17.5 3 21.5 6.6 21.5 11.2S17.5 19.4 12 19.4Q10.300 19.400 8.800 19L4 21L5 17.200C3.300 15.700 2.500 13.600 2.500 11.200C2.500 6.600 6.500 3 12 3Z", 1.75f)
    val Scribble by outline("Scribble", "M12 14L13 10L19 4Q20.300 2.700 21.600 4Q22.900 5.300 21.600 6.600L15.600 12.600Z M9 7C5 6 2 9 5 11C8 13 2.500 15 5 18C8 21 14 17 19 20")
    val Pen by outline("Pen", "M4 20L5 15L16 4Q17.500 2.500 19.500 4.500Q21.500 6.500 20 8L9 19Z M14 6L18 10")
    val Marker by outline("Marker", "M9 13L15 4Q16 2.600 17.500 3.600L20 5.200Q21.400 6.200 20.400 7.600L14 16Z M9 13L8 17L10.500 18.500L14 16 M3 21.500H14")
    val Eraser by outline("Eraser", "M3.800 14.200L13 5Q14.500 3.500 16 5L20 9Q21.500 10.500 20 12L12 20H8L3.800 16.800Q2.500 15.500 3.800 14.200Z M8.500 9.500L15.500 16.500 M12 20H21")
    val Lasso by outline("Lasso", "M12 3.500C6.500 3.500 3 6.300 3 9.700C3 13.100 6.500 15.900 12 15.900C17.500 15.900 21 13.100 21 9.700C21 6.300 17.500 3.500 12 3.500Z M8 15.300C6 14.700 4.500 16 5 17.500C5.500 19 8 19 8.400 17.300C8.600 16.500 8.400 15.800 8 15.300 M6 18.500C6.500 20 6 21 5 21.700")
    val People by outline("People", "M13 8C13 13.3 5 13.3 5 8C5 2.7 13 2.7 13 8Z M2 20C2 12 16 12 16 20Z M16 5C20 5 20 11 16 11 M17 14Q22 15 22 20H19")
}
