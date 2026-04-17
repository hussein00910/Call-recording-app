package com.callrecorder.app.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.TelephonyManager;

import com.callrecorder.app.services.CallRecorderService;

public class CallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals(TelephonyManager.ACTION_PHONE_STATE_CHANGED) ||
            intent.getAction().equals(Intent.ACTION_NEW_OUTGOING_CALL)) {

            Intent serviceIntent = new Intent(context, CallRecorderService.class);

            // Pass the phone number if available
            if (intent.getAction().equals(Intent.ACTION_NEW_OUTGOING_CALL)) {
                String phoneNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER);
                serviceIntent.putExtra("phone_number", phoneNumber);
                serviceIntent.putExtra("call_type", 2); // Outgoing
            } else {
                String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
                if (state.equals(TelephonyManager.EXTRA_STATE_RINGING)) {
                    String phoneNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
                    serviceIntent.putExtra("phone_number", phoneNumber);
                    serviceIntent.putExtra("call_type", 1); // Incoming
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        }
    }
}
