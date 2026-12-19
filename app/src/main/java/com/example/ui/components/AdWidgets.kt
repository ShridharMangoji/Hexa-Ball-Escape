package com.example.ui.components

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ads.AdConfig
import com.example.ads.AdManager
import com.example.ui.theme.SpaceVoid
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Lifecycle-aware Anchored Adaptive Banner Ad that safely pauses, resumes,
 * and destroys its AdView and collapses gracefully if offline/no-fill.
 */
@Composable
fun AdBannerBar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLoaded by remember { mutableStateOf(false) }

    val adView = remember(context) {
        val displayMetrics = context.resources.displayMetrics
        val widthDp = (displayMetrics.widthPixels / displayMetrics.density).toInt().coerceAtLeast(320)
        val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)

        AdView(context).apply {
            setAdSize(adaptiveSize)
            adUnitId = AdConfig.bannerId
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    isLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoaded = false
                    Log.w("AdBannerBar", "Banner failed (${error.code}): ${error.message}")
                }
            }
            runCatching { loadAd(AdRequest.Builder().build()) }
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { adView.destroy() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { if (isLoaded) it.heightIn(min = 50.dp) else it }
            .background(SpaceVoid.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = {
                (adView.parent as? ViewGroup)?.removeView(adView)
                adView
            }
        )
    }
}

/**
 * Policy-compliant Google AdMob Native Advanced Ad card styled to match
 * the Hexa-Ball Escape dark neon interface (includes required "AD" badge,
 * icon/headline/body/CTA, and proper destroy() cleanup).
 */
@Composable
fun NativeAdCard(
    adManager: AdManager,
    modifier: Modifier = Modifier
) {
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(adManager) {
        var disposed = false
        adManager.loadNativeAd(
            onLoaded = { ad ->
                if (disposed) {
                    ad.destroy()
                } else {
                    nativeAd?.destroy()
                    nativeAd = ad
                }
            },
            onFailed = {
                if (!disposed) nativeAd = null
            }
        )
        onDispose {
            disposed = true
            nativeAd?.destroy()
            nativeAd = null
        }
    }

    val ad = nativeAd ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            factory = { ctx ->
                NativeAdView(ctx).apply {
                    val density = ctx.resources.displayMetrics.density
                    fun dp(v: Int) = (v * density).toInt()

                    background = GradientDrawable().apply {
                        setColor(android.graphics.Color.parseColor("#121C42"))
                        cornerRadius = dp(18).toFloat()
                        setStroke(dp(1), android.graphics.Color.parseColor("#6600D9FF"))
                    }
                    setPadding(dp(14), dp(12), dp(14), dp(12))

                    val root = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }

                    val iconView = ImageView(ctx).apply {
                        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply {
                            marginEnd = dp(12)
                        }
                        scaleType = ImageView.ScaleType.FIT_CENTER
                    }

                    val textCol = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    }

                    val topRow = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }

                    val adBadge = TextView(ctx).apply {
                        text = "AD"
                        setTextColor(android.graphics.Color.parseColor("#090D20"))
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
                        typeface = Typeface.DEFAULT_BOLD
                        background = GradientDrawable().apply {
                            setColor(android.graphics.Color.parseColor("#FFD34E"))
                            cornerRadius = dp(4).toFloat()
                        }
                        setPadding(dp(5), dp(1), dp(5), dp(1))
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { marginEnd = dp(6) }
                    }

                    val headlineView = TextView(ctx).apply {
                        setTextColor(android.graphics.Color.parseColor("#F4F7FF"))
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                        typeface = Typeface.DEFAULT_BOLD
                        maxLines = 1
                    }

                    topRow.addView(adBadge)
                    topRow.addView(headlineView)

                    val bodyView = TextView(ctx).apply {
                        setTextColor(android.graphics.Color.parseColor("#9EB1DB"))
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                        maxLines = 2
                    }

                    textCol.addView(topRow)
                    textCol.addView(bodyView)

                    val ctaView = Button(ctx).apply {
                        setTextColor(android.graphics.Color.parseColor("#090D20"))
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                        typeface = Typeface.DEFAULT_BOLD
                        background = GradientDrawable().apply {
                            setColor(android.graphics.Color.parseColor("#36E89A"))
                            cornerRadius = dp(12).toFloat()
                        }
                        minHeight = dp(40)
                        setPadding(dp(12), dp(4), dp(12), dp(4))
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { marginStart = dp(10) }
                    }

                    root.addView(iconView)
                    root.addView(textCol)
                    root.addView(ctaView)
                    addView(root)

                    this.iconView = iconView
                    this.headlineView = headlineView
                    this.bodyView = bodyView
                    this.callToActionView = ctaView
                }
            },
            update = { nav ->
                (nav.headlineView as? TextView)?.text = ad.headline
                (nav.bodyView as? TextView)?.apply {
                    text = ad.body.orEmpty()
                    visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
                }
                (nav.callToActionView as? Button)?.apply {
                    text = ad.callToAction ?: "Open"
                    visibility = if (ad.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE
                }
                (nav.iconView as? ImageView)?.apply {
                    val icon = ad.icon
                    if (icon != null) {
                        setImageDrawable(icon.drawable)
                        visibility = View.VISIBLE
                    } else {
                        visibility = View.GONE
                    }
                }
                nav.setNativeAd(ad)
            }
        )
    }
}
