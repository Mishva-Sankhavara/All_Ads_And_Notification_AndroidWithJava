package com.example.admobapp

import android.app.Activity
import android.app.ProgressDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlin.jvm.java

class AdsManager(private val activity: Activity) {

    private var nativeAd: NativeAd? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private val TAG = "AdsManager"

    // Initialize the SDK
    fun initializeAds() {
        MobileAds.initialize(activity) {}
    }

    fun loadCollapsibleBanner(activity: Activity, adContainer: FrameLayout) {
        val adRequest = AdRequest.Builder()
            // This extra parameter enables collapsible behavior
            .addNetworkExtrasBundle(
                AdMobAdapter::class.java,
                Bundle().apply { putString("collapsible", "bottom") } // "top" or "bottom"
            )
            .build()

        val display = activity.windowManager.defaultDisplay
        val outMetrics = DisplayMetrics()
        display.getMetrics(outMetrics)

        val density = outMetrics.density
        var adWidthPixels = adContainer.width.toFloat()
        if (adWidthPixels == 0f) {
            adWidthPixels = outMetrics.widthPixels.toFloat()
        }
        val adWidth = (adWidthPixels / density).toInt()

        val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)

        val adView = AdView(activity)
        adView.adUnitId = "ca-app-pub-3940256099942544/9214589741" // ✅ Google test ad unit
        adView.setAdSize(adSize)

        adContainer.removeAllViews()
        adContainer.addView(adView)

        adView.loadAd(adRequest)
    }



    // Native Ad
    fun loadNativeAd(
        layoutType: Int,
        shimmerNative: ShimmerFrameLayout,
        adFrame: FrameLayout
    ) {
        val layoutId = when (layoutType) {
            1 -> R.layout.small_native_ad
            2 -> R.layout.medium_native_ad
            3 -> R.layout.large_native_ad
            else -> R.layout.medium_native_ad
        }

        shimmerNative.startShimmer()
        shimmerNative.visibility = View.VISIBLE
        adFrame.visibility = View.GONE

        val adLoader = AdLoader.Builder(activity, "ca-app-pub-3940256099942544/2247696110")
            .forNativeAd { ad: NativeAd ->
                nativeAd?.destroy()
                nativeAd = ad

                val adView = LayoutInflater.from(activity).inflate(layoutId, null) as NativeAdView
                populateNativeAdView(ad, adView)

                adFrame.removeAllViews()
                adFrame.addView(adView)

                shimmerNative.stopShimmer()
                shimmerNative.visibility = View.GONE
                adFrame.visibility = View.VISIBLE
                Log.d(TAG, "Native Ad Loaded Successfully")
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    shimmerNative.stopShimmer()
                    shimmerNative.visibility = View.GONE
                    adFrame.visibility = View.GONE
                    Log.e(TAG, "Native Ad Failed: ${adError.message}")
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE)
                    .build()
            )
            .build()

        adLoader.loadAd(AdRequest.Builder().build())

        Handler(Looper.getMainLooper()).postDelayed({
            if (adFrame.visibility != View.VISIBLE) {
                shimmerNative.stopShimmer()
                shimmerNative.visibility = View.GONE
                adFrame.visibility = View.VISIBLE
            }
        }, 6000)
    }

    // Interstitial Ad
    fun showInterstitialAd(onAdClosed: () -> Unit) {    //parameter passed for ad closed and redirect to new activity
        val progressDialog = ProgressDialog(activity)
        progressDialog.setMessage("Loading Ads...")
        progressDialog.setCancelable(false)
        progressDialog.show()

        InterstitialAd.load(
            activity,
            "ca-app-pub-3940256099942544/1033173712",
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    progressDialog.dismiss()
                    Log.d(TAG, "Interstitial Ad Loaded")

                    interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Interstitial Ad closed by user")
                            onAdClosed() //ad closed and redirect to new activity
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "Failed to show interstitial ad: ${adError.message}")
                            onAdClosed() //ad closed and redirect to new activity
                        }
                    }

                    interstitialAd?.show(activity)
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    progressDialog.dismiss()
                    Log.e(TAG, "Interstitial Failed to load: ${adError.message}")
                    onAdClosed() //ad closed and redirect to new activity
                }
            }
        )
    }


    // Rewarded Ad
    fun showRewardedAd(onAdClosed: () -> Unit) { //parameter passed for ad closed and redirect to new activity
        val progressDialog = ProgressDialog(activity)
        progressDialog.setMessage("Loading Ads...")
        progressDialog.setCancelable(false)
        progressDialog.show()

        RewardedAd.load(
            activity,
            "ca-app-pub-3940256099942544/5224354917", // test ad ID
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    progressDialog.dismiss()
                    rewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {

                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Rewarded Ad closed by user")
                            onAdClosed() //ad closed and redirect to new activity
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "Failed to show rewarded ad: ${adError.message}")
                        }
                    }

                    rewardedAd?.show(activity) { rewardItem ->
                        android.widget.Toast.makeText(
                            activity,
                            "You earned ${rewardItem.amount} ${rewardItem.type}",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    progressDialog.dismiss()
                    Log.e(TAG, "Rewarded Ad Failed: ${adError.message}")
                }
            }
        )
    }


    // Helper: Populate Native Ad
    private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
        adView.mediaView = adView.findViewById(R.id.ad_media)
        adView.headlineView = adView.findViewById(R.id.ad_headline)
        adView.bodyView = adView.findViewById(R.id.ad_body)
        adView.iconView = adView.findViewById(R.id.ad_app_icon)
        adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)

        (adView.headlineView as? android.widget.TextView)?.text = nativeAd.headline
        (adView.bodyView as? android.widget.TextView)?.text = nativeAd.body
        (adView.callToActionView as? android.widget.Button)?.text = nativeAd.callToAction
        nativeAd.icon?.let {
            (adView.iconView as? android.widget.ImageView)?.setImageDrawable(it.drawable)
        }

        adView.setNativeAd(nativeAd)
    }

    // Clean up native ad
    fun destroyAds() {
        nativeAd?.destroy()
    }
}
