package com.app.glassesreader

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.app.glassesreader.accessibility.service.ScreenTextService

/**
 * Shortcut / AI 键入口：触发无障碍点击翻页后立即结束。
 * 下一页点屏幕右侧，上一页点左侧。
 */
class PageTurnActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val next = when (intent?.action) {
            ACTION_PAGE_NEXT -> true
            ACTION_PAGE_PREV -> false
            else -> {
                Log.w(TAG, "Unknown action: ${intent?.action}")
                finish()
                return
            }
        }

        val service = ScreenTextService.instance
        if (service == null) {
            Toast.makeText(this, "请先开启 GlassesReader 无障碍服务", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 稍延迟再点，减少 Shortcut 抢焦点；本页立刻结束
        Handler(Looper.getMainLooper()).postDelayed({
            val ok = if (next) {
                service.tapRightForNextPage()
            } else {
                service.tapLeftForPrevPage()
            }
            if (!ok) {
                Log.w(TAG, "Page turn gesture failed")
            }
        }, 120L)
        finish()
    }

    companion object {
        private const val TAG = "PageTurnActivity"
        const val ACTION_PAGE_NEXT = "com.app.glassesreader.action.PAGE_NEXT"
        const val ACTION_PAGE_PREV = "com.app.glassesreader.action.PAGE_PREV"
    }
}
