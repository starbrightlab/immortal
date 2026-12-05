/*
 * Copyright (c) 2026 Starbright Lab.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.immortal.launcher

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Remembers how far the photo frame got through a shared album today, so a screensaver that
 * starts many times a day carries on where it stopped instead of replaying the album from its
 * first photo every time. Only used for in-order playback (shuffle off); a new day, or a
 * different album link, starts from the top again.
 *
 * Kept in its own preferences file: it is playback state, not a user setting.
 */
object FramePosition {
  private const val PREFS = "immortal_frame_position"

  private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  /** Index of the photo last shown today for [albumUrl], or -1 to start from the beginning. */
  fun resumeIndex(context: Context, albumUrl: String?, size: Int): Int {
    if (albumUrl.isNullOrBlank() || size <= 0) return -1
    val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    if (p.getString("album", null) != albumUrl || p.getString("day", null) != today()) return -1
    val last = p.getInt("index", -1)
    // Past the end (e.g. the album shrank): start over rather than wrap mid-album.
    return if (last in 0 until size - 1) last else -1
  }

  fun save(context: Context, albumUrl: String?, index: Int) {
    if (albumUrl.isNullOrBlank()) return
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString("album", albumUrl)
        .putString("day", today())
        .putInt("index", index)
        .apply()
  }
}
