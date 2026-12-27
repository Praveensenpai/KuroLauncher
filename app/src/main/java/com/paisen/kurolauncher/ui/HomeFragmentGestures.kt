package com.paisen.kurolauncher.ui

import android.content.Context
import android.view.View
import com.paisen.kurolauncher.helper.triggerHapticFeedback
import com.paisen.kurolauncher.listener.OnSwipeTouchListener
import com.paisen.kurolauncher.listener.ViewSwipeTouchListener

internal fun createHomeSwipeListener(
    context: Context,
    hapticTarget: View,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onLongClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onClick: () -> Unit,
): View.OnTouchListener {
    return object : OnSwipeTouchListener(context) {
        override fun onSwipeLeft() {
            super.onSwipeLeft()
            hapticTarget.triggerHapticFeedback(context)
            onSwipeLeft()
        }

        override fun onSwipeRight() {
            super.onSwipeRight()
            hapticTarget.triggerHapticFeedback(context)
            onSwipeRight()
        }

        override fun onSwipeUp() {
            super.onSwipeUp()
            hapticTarget.triggerHapticFeedback(context)
            onSwipeUp()
        }

        override fun onSwipeDown() {
            super.onSwipeDown()
            hapticTarget.triggerHapticFeedback(context)
            onSwipeDown()
        }

        override fun onLongClick() {
            super.onLongClick()
            onLongClick()
        }

        override fun onDoubleClick() {
            super.onDoubleClick()
            onDoubleClick()
        }

        override fun onClick() {
            super.onClick()
            onClick()
        }
    }
}

internal fun createHomeAppSwipeListener(
    context: Context,
    view: View,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onLongClick: (View) -> Unit,
    onClick: (View) -> Unit,
): View.OnTouchListener {
    return object : ViewSwipeTouchListener(context, view) {
        override fun onSwipeLeft() {
            super.onSwipeLeft()
            view.triggerHapticFeedback(context)
            onSwipeLeft()
        }

        override fun onSwipeRight() {
            super.onSwipeRight()
            view.triggerHapticFeedback(context)
            onSwipeRight()
        }

        override fun onSwipeUp() {
            super.onSwipeUp()
            view.triggerHapticFeedback(context)
            onSwipeUp()
        }

        override fun onSwipeDown() {
            super.onSwipeDown()
            view.triggerHapticFeedback(context)
            onSwipeDown()
        }

        override fun onLongClick(view: View) {
            super.onLongClick(view)
            onLongClick(view)
        }

        override fun onClick(view: View) {
            super.onClick(view)
            onClick(view)
        }
    }
}
