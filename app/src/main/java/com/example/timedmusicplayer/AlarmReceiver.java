package com.example.timedmusicplayer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // For now, just show a toast message to confirm the alarm is received.
        // In the next step, this will start a service to play the music.
        Toast.makeText(context, "Alarm Received!", Toast.LENGTH_LONG).show();

        // Pass the ringtone URI to the service
        Intent playbackIntent = new Intent(context, PlaybackService.class);
        if (intent.hasExtra("ringtone-uri")) {
            playbackIntent.putExtra("ringtone-uri", intent.getStringExtra("ringtone-uri"));
        }
        context.startService(playbackIntent);
    }
}
