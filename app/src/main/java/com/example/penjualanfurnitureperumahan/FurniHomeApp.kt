package com.example.penjualanfurnitureperumahan

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle
import com.example.penjualanfurnitureperumahan.network.ApiClient
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.ui.activity.LoginActivity
import com.example.penjualanfurnitureperumahan.ui.activity.PinLockActivity
import com.example.penjualanfurnitureperumahan.ui.activity.RegisterActivity
import com.example.penjualanfurnitureperumahan.ui.activity.SplashActivity
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.utils.SettingsManager

class FurniHomeApp : Application() {

    private var startedActivityCount = 0
    private var wentToBackground = false

    override fun onCreate() {
        super.onCreate()
        SettingsManager(this).applyAll()
        ApiClient.init(this)
        CartRepository.getInstance(this)

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

            override fun onActivityStarted(activity: Activity) {
                val wasInBackground = startedActivityCount == 0 && wentToBackground
                startedActivityCount++
                wentToBackground = false

                if (wasInBackground) {
                    if (skipNextForegroundLock) {
                        skipNextForegroundLock = false
                        return
                    }
                    val exempt = activity is SplashActivity ||
                        activity is LoginActivity ||
                        activity is RegisterActivity ||
                        activity is PinLockActivity

                    if (!exempt &&
                        SessionManager(this@FurniHomeApp).isLoggedIn() &&
                        SettingsManager(this@FurniHomeApp).isPinEnabled()
                    ) {
                        val intent = Intent(activity, PinLockActivity::class.java).apply {
                            putExtra(PinLockActivity.EXTRA_MODE, PinLockActivity.MODE_RESUME)
                            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        activity.startActivity(intent)
                    }
                }
            }

            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}

            override fun onActivityStopped(activity: Activity) {
                startedActivityCount = maxOf(0, startedActivityCount - 1)
                if (startedActivityCount == 0 && !activity.isChangingConfigurations) {
                    wentToBackground = true
                }
            }

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    companion object {
        @Volatile
        var skipNextForegroundLock: Boolean = false
    }
}
