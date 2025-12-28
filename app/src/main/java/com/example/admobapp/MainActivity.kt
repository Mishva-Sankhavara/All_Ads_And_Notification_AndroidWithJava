package com.example.admobapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.AdView

class MainActivity : AppCompatActivity() {

    private lateinit var btnInterstitial: Button
    private lateinit var btnRewarded: Button
    private lateinit var adFrame: FrameLayout
    private lateinit var shimmerNative: ShimmerFrameLayout
    private lateinit var shimmerBanner: ShimmerFrameLayout
    private lateinit var adsManager: AdsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        btnInterstitial = findViewById(R.id.btn_click)
        btnRewarded = findViewById(R.id.btn_reward)
        adFrame = findViewById(R.id.ad_frame)
        shimmerNative = findViewById(R.id.shimmer_native)
        shimmerBanner = findViewById(R.id.shimmer_banner)

        // Initialize AdsManager
        adsManager = AdsManager(this)
        adsManager.initializeAds()

        // Load Ads
        adsManager.loadCollapsibleBanner(this, findViewById(R.id.bannerAdView))


        adsManager.loadNativeAd(3, shimmerNative, adFrame)

        // Button Clicks
        btnInterstitial.setOnClickListener {
            adsManager.showInterstitialAd{
                val intent = Intent(this, SecondActivity::class.java)
                startActivity(intent)   //ad closed and redirect to new activity
            }
        }

        btnRewarded.setOnClickListener {
            adsManager.showRewardedAd {
                val intent = Intent(this, SecondActivity::class.java)
                startActivity(intent)   //ad closed and redirect to new activity
            }
        }

    }

    override fun onDestroy() {
        adsManager.destroyAds()
        super.onDestroy()
    }
}
