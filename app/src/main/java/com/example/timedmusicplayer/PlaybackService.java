package com.example.timedmusicplayer;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.media.AudioDeviceInfo;


public class PlaybackService extends Service implements MediaPlayer.OnPreparedListener, MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {

    private static final String TAG = "PlaybackService";
    private MediaPlayer mediaPlayer;
    private Uri ringtoneUri;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("ringtone-uri")) {
            String uriString = intent.getStringExtra("ringtone-uri");
            ringtoneUri = Uri.parse(uriString);
        }

        if (ringtoneUri == null) {
            Log.e(TAG, "No ringtone URI provided.");
            stopSelf();
            return START_NOT_STICKY;
        }

        if (!isHeadphonesConnected()) {
            Log.d(TAG, "Headphones not connected. Stopping service.");
            stopSelf();
            return START_NOT_STICKY;
        }

        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setOnPreparedListener(this);
            mediaPlayer.setOnCompletionListener(this);
            mediaPlayer.setOnErrorListener(this);
            mediaPlayer.setDataSource(this, ringtoneUri);
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            Log.e(TAG, "Error setting up MediaPlayer", e);
            stopSelf();
        }

        return START_STICKY;
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        // Play on left channel only
        mp.setVolume(1.0f, 0.0f);
        mp.start();
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        stopSelf();
    }

    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {
        Log.e(TAG, "MediaPlayer error: " + what + ", " + extra);
        stopSelf();
        return true;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private boolean isHeadphonesConnected() {
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioDeviceInfo[] audioDevices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            for (AudioDeviceInfo deviceInfo : audioDevices) {
                if (deviceInfo.getType() == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || deviceInfo.getType() == AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || deviceInfo.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || deviceInfo.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {
                    return true;
                }
            }
        } else {
            // Deprecated but necessary for older APIs
            return audioManager.isWiredHeadsetOn() || audioManager.isBluetoothA2dpOn();
        }
        return false;
    }
}
