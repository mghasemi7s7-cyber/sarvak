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
    val Left by outline("Left", "M15.5 4L7.5 12L15.5 20", 2.4f)
    val Right by outline("Right", "M8.5 4L16.5 12L8.5 20", 2.4f)
    val Phone by outline("Phone", "M7 3H4.5Q3 3 3 4.7C3.6 13.6 10.4 20.4 19.3 21Q21 21 21 19.5V17L16.5 15L14.4 17.1C11 15.5 8.5 13 6.9 9.6L9 7.5Z")
    val Bubble by outline("Bubble", "M12 3C17.5 3 21.5 6.6 21.5 11.2S17.5 19.4 12 19.4Q10.300 19.400 8.800 19L4 21L5 17.200C3.300 15.700 2.500 13.600 2.500 11.200C2.500 6.600 6.500 3 12 3Z M8 11.200H8.010 M12 11.200H12.010 M16 11.200H16.010", 1.75f)
    val BaleChat by outline("BaleChat", "M12 3C17 3 21 7 21 12S17 21 12 21H4.500Q3 21 3 19.500V12C3 7 7 3 12 3Z M8 12L11 15L16.200 9.300", 1.75f)
    val WhatsApp by outline("WhatsApp", "M12 3C17 3 21 7 21 12S17 21 12 21Q9.500 21 7.500 19.800L3 21L4.200 16.500Q3 14.500 3 12C3 7 7 3 12 3Z M9.600 7.800L8.200 8.600C8 12.500 11.500 16 15.400 15.800L16.200 14.400L14 13L12.900 14Q10.800 13 10 11.100L11 10Z", 1.6f)
    val Plane by outline("Plane", "M21 4L2.500 11.200L8.800 13.500L18 6.500L11 15L17.300 20Z M8.800 13.500V19.500L11.800 15.700")
    val People by outline("People", "M13 8C13 13.3 5 13.3 5 8C5 2.7 13 2.7 13 8Z M2 20C2 12 16 12 16 20Z M16 5C20 5 20 11 16 11 M17 14Q22 15 22 20H19")
}
