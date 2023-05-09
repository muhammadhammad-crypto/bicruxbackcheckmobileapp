package com.md.bi;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.github.lassana.recorder.AudioRecorder;
import com.onesignal.OneSignal;


public class MyApplication extends MultiDexApplication {
    private static Context context;

    private static MyApplication mInstance;
    @Override
    public void onCreate() {
        super.onCreate();

        // OneSignal Initialization
        MyApplication.context = getApplicationContext();
        mInstance = this;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }
    public static Context getAppContext() {
        return MyApplication.context;
    }
    public static MyApplication getApplication(@NonNull Context context) {
        if (context instanceof MyApplication) {
            return (MyApplication) context;
        }
        return (MyApplication) context.getApplicationContext();
    }

    public static Context getContext() {
        return mInstance.getApplicationContext();
    }

    private AudioRecorder mAudioRecorder;

    public void setRecorder(@NonNull AudioRecorder recorder) {
        mAudioRecorder = recorder;
    }

    public AudioRecorder getRecorder() {
        return mAudioRecorder;
    }
    public static synchronized MyApplication getInstance() {
        return mInstance;
    }

}
