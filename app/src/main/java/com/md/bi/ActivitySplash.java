package com.md.bi;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;

import com.md.bi.helper.KeyValueDB;

public class ActivitySplash extends AppCompatActivity {
    private static int SPLASH_TIME_OUT = 3000;
    KeyValueDB keyValueDB;
    TextView lblApplicationVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        lblApplicationVersion = (TextView) findViewById(R.id.lblApplicationVersion);

        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = pInfo.versionName;
            int verCode = pInfo.versionCode;
            lblApplicationVersion.setText(version);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                String token = keyValueDB.getValue("token", "");
//                int isRemember = Integer.parseInt(keyValueDB.getValue("isRemember","").isEmpty()?"0":keyValueDB.getValue("isRemember",""));
                if (token.isEmpty()) {
                    Intent i = new Intent(ActivitySplash.this, ActivityLogin.class);
                    startActivity(i);
                    finish();
                } else {
                    Intent i = new Intent(ActivitySplash.this, MainActivity.class);
                    startActivity(i);
                    finish();
                }
            }
        }, SPLASH_TIME_OUT);
    }

}