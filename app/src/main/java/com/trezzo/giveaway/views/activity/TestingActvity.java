package com.trezzo.giveaway.views.activity;


import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.trezzo.giveaway.R;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;

public class TestingActvity extends AppCompatActivity implements IUnityAdsInitializationListener {

    private static final String TAG = "UnityAdsExample";

    // Replace these with your real values
    private final String unityGameID = "5964772";
    private final boolean testMode = true;
    private final String adUnitId = "Interstitial_Android";

    private final IUnityAdsLoadListener loadListener = new IUnityAdsLoadListener() {
        @Override
        public void onUnityAdsAdLoaded(String placementId) {
            Log.v(TAG, "onUnityAdsAdLoaded: " + placementId);
            // Show the ad using the Activity instance (not application context)
            // Use this activity reference to call UnityAds.show(...)
            Activity activity = TestingActvity.this;
            if (activity != null) {
                UnityAds.show(activity, adUnitId, new UnityAdsShowOptions(), showListener);
            } else {
                Log.e(TAG, "Activity is null - cannot show ad");
            }
        }

        @Override
        public void onUnityAdsFailedToLoad(String placementId, com.unity3d.ads.UnityAds.UnityAdsLoadError error, String message) {
            Log.e(TAG, "Unity Ads failed to load ad for " + placementId + " with error: [" + error + "] " + message);
            runOnUiThread(() -> Toast.makeText(TestingActvity.this, "Ad failed to load: " + error, Toast.LENGTH_SHORT).show());
        }
    };

    private final IUnityAdsShowListener showListener = new IUnityAdsShowListener() {
        @Override
        public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
            Log.e(TAG, "Unity Ads failed to show ad for " + placementId + " with error: [" + error + "] " + message);
            runOnUiThread(() -> Toast.makeText(TestingActvity.this, "Ad failed to show: " + error, Toast.LENGTH_SHORT).show());
        }

        @Override
        public void onUnityAdsShowStart(String placementId) {
            Log.v(TAG, "onUnityAdsShowStart: " + placementId);
        }

        @Override
        public void onUnityAdsShowClick(String placementId) {
            Log.v(TAG, "onUnityAdsShowClick: " + placementId);
        }

        @Override
        public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
            Log.v(TAG, "onUnityAdsShowComplete: " + placementId + " state: " + state);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_testing_actvity); // keep your actual layout name

        // Initialize the SDK. Pass an Activity or Context — here we pass application context and this as listener.
        // You may also use 'this' (Activity) as the first param depending on your Unity Ads SDK version.
        UnityAds.initialize(getApplicationContext(), unityGameID, testMode, this);

        Button button = findViewById(R.id.btnDownloadIfMissing);
        button.setOnClickListener(v -> DisplayInterstitialAd());
    }

    @Override
    public void onInitializationComplete() {
        Log.v(TAG, "Unity Ads initialization complete");
        runOnUiThread(() -> Toast.makeText(this, "UnityAds initialized", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onInitializationFailed(com.unity3d.ads.UnityAds.UnityAdsInitializationError error, String message) {
        Log.e(TAG, "Unity Ads initialization failed with error: [" + error + "] " + message);
        runOnUiThread(() -> Toast.makeText(this, "UnityAds init failed: " + error, Toast.LENGTH_LONG).show());
    }

    // Load an interstitial ad — on load complete it will be shown.
    public void DisplayInterstitialAd() {
        if (!UnityAds.isInitialized()) {
            Log.w(TAG, "UnityAds not initialized yet - attempting to initialize again");
            // Optionally attempt to initialize again or notify user
            UnityAds.initialize(getApplicationContext(), unityGameID, testMode, this);
            runOnUiThread(() -> Toast.makeText(this, "Initializing ad SDK. Try again in a moment.", Toast.LENGTH_SHORT).show());
            return;
        }

        Log.v(TAG, "Loading ad for placement: " + adUnitId);
        UnityAds.load(adUnitId, loadListener);
    }
}
