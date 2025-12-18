package com.daangn.dilo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.RememberObserver
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.daangn.dilo.Dilo
import com.daangn.dilo.core.toStateColor
import com.daangn.dilo.decode.DataSource
import com.daangn.dilo.decode.SuccessImageResult
import com.daangn.dilo.request.RequestInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun rememberDiloPainter(
    url: String,
    placeholder: Painter? = null
): DiloPainter {
    val requestInfo = RequestInfo(url)
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    val painter = remember(requestInfo.cacheKey.key, scope) { DiloPainter(requestInfo, scope, placeholder, textMeasurer) }

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (lifecycleState == Lifecycle.State.RESUMED) {
        painter.reloadIfNeeded()
    }

    return painter
}

@Stable
class DiloPainter(
    private val requestInfo: RequestInfo,
    private val scope: CoroutineScope,
    private val placeholder: Painter?,
    private val textMeasurer: TextMeasurer
) : Painter(), RememberObserver {
    private var imageBitmap: ImageBitmap? by mutableStateOf(null)
    private var bitmapSize: Size by mutableStateOf(Size.Unspecified)
    private var dataSource: DataSource? by mutableStateOf(null)

    private var job: Job? = null
        set(value) {
            field?.cancel()
            field = value
        }

    override fun DrawScope.onDraw() {
        val bitmap = imageBitmap
        if (bitmap == null) {
            placeholder?.run {
                draw(size)
            }
        } else {
            drawImage(image = bitmap, dstSize = size.toIntSize())
            drawDebug()
        }
    }

    private fun DrawScope.drawDebug() {
        if (Dilo.DEBUG) {
            val debugText = "${dataSource}\n${intrinsicSize}"
            val style = TextStyle.Default.copy(
                color = Color.White,
                fontSize = 8.sp
            )
            val result = textMeasurer.measure(text = debugText, style = style)

            drawRect(color = dataSource.toStateColor(), size = result.size.toSize())
            drawText(
                textMeasurer = textMeasurer,
                text = debugText,
                style = style
            )
        }
    }

    override val intrinsicSize: Size get() = bitmapSize

    override fun onAbandoned() {
        job = null
    }

    override fun onForgotten() {
        job = null
    }

    override fun onRemembered() {
        job = launchJob()
    }

    fun reloadIfNeeded() {
        val bitmap = imageBitmap ?: return
        if (!bitmap.asAndroidBitmap().isRecycled) return
        if (job?.isActive == true) return

        imageBitmap = null
        bitmapSize = Size.Unspecified
        dataSource = null

        job = launchJob()
    }

    private fun launchJob(): Job {
        val disposable = Dilo.enqueue(requestInfo)

        return scope.launch(Dispatchers.Default) {
            val result = disposable.job.await()

            withContext(Dispatchers.Main.immediate) {
                imageBitmap = result.image?.asImageBitmap()
                bitmapSize = result.image?.intrinsicSize ?: Size.Unspecified
                dataSource = (result as? SuccessImageResult)?.dataSource
            }
        }
    }
}