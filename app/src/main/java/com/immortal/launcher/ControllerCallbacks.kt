/*
 * Copyright (c) 2026 Starbright Lab.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.immortal.launcher

/** A single UI lifetime. Start, stop and dispatched callbacks run on the UI thread.
 * A worker can race with queue removal during teardown, so check again at dispatch. */
internal class ControllerCallbacks(private val enqueue: (Runnable) -> Unit) {
  private enum class State { NEW, ACTIVE, STOPPED }

  @Volatile private var state = State.NEW

  val isActive: Boolean get() = state == State.ACTIVE

  fun start(): Boolean {
    if (state != State.NEW) return false
    state = State.ACTIVE
    return true
  }

  fun stop(): Boolean {
    if (state == State.STOPPED) return false
    state = State.STOPPED
    return true
  }

  fun post(action: () -> Unit) {
    if (!isActive) return
    enqueue(Runnable { if (isActive) action() })
  }
}
