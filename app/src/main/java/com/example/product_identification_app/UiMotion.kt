package com.example.product_identification_app

import android.animation.ValueAnimator
import android.os.Build
import android.view.View
import android.view.animation.AnimationUtils

internal object UiMotion {
    @JvmStatic
    fun reveal(view: View, distanceDp: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) return

        view.animate().cancel()
        view.alpha = 0.65f
        view.translationY = distanceDp * view.resources.displayMetrics.density
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(240L)
            .setInterpolator(AnimationUtils.loadInterpolator(view.context, R.interpolator.labellens_linear_out_slow_in))
            .start()
    }
}
