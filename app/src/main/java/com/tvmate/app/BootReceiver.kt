package com.tvmate.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** "Auto start app on boot": opens the app when the TV has started, if the setting is on. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != "android.intent.action.QUICKBOOT_POWERON") return
        if (!Tm.savedBool(context, Tm.bootStart)) return
        launchApp(context)
    }

    companion object {
        fun launchApp(context: Context) {
            try {
                context.startActivity(
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                )
            } catch (_: Exception) {
                // Android may refuse to start an app from the background without "Display over other apps"
            }
        }
    }
}

/** "Auto start app on wake up": registered by the keep-alive service, since SCREEN_ON is never sent to the manifest. */
class WakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_SCREEN_ON && Tm.savedBool(context, Tm.wakeStart)) BootReceiver.launchApp(context)
    }
}
