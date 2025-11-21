package com.md.bi;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;

import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ActivitySplash extends AppCompatActivity {
    KeyValueDB keyValueDB;
    TextView lblApplicationVersion;
    String currentAppVersionName = "";
    private static final String REQUEST_VERSION_CHECK = "VERSION_CHECK";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        lblApplicationVersion = (TextView) findViewById(R.id.lblApplicationVersion);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            currentAppVersionName = pInfo.versionName;
            lblApplicationVersion.setText("Version: " + currentAppVersionName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            currentAppVersionName = getString(R.string.applicationVersion);
        }

        checkAppVersion();
    }

    private void checkAppVersion() {
        if (Utility.isNetworkAvailable(this)) {
            String url = getString(R.string.baseURL_version)
                    + getString(R.string.apiGetActiveVersion)
                    + getString(R.string.applicationId);
            new AsyncHandler(REQUEST_VERSION_CHECK).execute(url);
        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", this);
        }
    }

    private void proceedToNextScreen() {
        String token = keyValueDB.getValue("token", "");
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

    private void showForceUpdateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Required");
        builder.setMessage("A newer version of the application is available. Please update the app to continue.");
        builder.setCancelable(false);

        builder.setPositiveButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity();
                System.exit(0);
            }
        });

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    public class AsyncHandler extends AsyncTask<Object, Void, String> {
        String _request;

        AsyncHandler(String request) {
            _request = request;
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];
            try {
                responseObject = new HttpHandler(url, ActivitySplash.this).getResponse();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return responseObject;
        }

        @Override
        protected void onPostExecute(String response) {
            super.onPostExecute(response);

            if (_request.equalsIgnoreCase(REQUEST_VERSION_CHECK)) {
                try {
                    if (response != null && !response.isEmpty() && !response.equalsIgnoreCase("null")) {

                        JSONArray jsonArray = new JSONArray(response);
                        boolean isVersionAllowed = false;

                        String localStringVersion = getString(R.string.applicationVersion);
                        String localStringVersionId = getString(R.string.applicationVersionId);

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject versionObj = jsonArray.getJSONObject(i);

                            boolean apiStatus = versionObj.optBoolean("status", false);
                            String apiGradleVersion = versionObj.optString("gradleVersion", "");
                            String apiVersion = versionObj.optString("version", "");
                            int apiId = versionObj.optInt("id", -1);

                            boolean isStatusActive = apiStatus;
                            boolean isGradleMatch = apiGradleVersion.trim().equalsIgnoreCase(currentAppVersionName.trim());
                            boolean isStringVerMatch = apiVersion.trim().equalsIgnoreCase(localStringVersion.trim());
                            boolean isIdMatch = String.valueOf(apiId).equals(localStringVersionId.trim());
                            if (isStatusActive && isGradleMatch && isStringVerMatch && isIdMatch) {
                                isVersionAllowed = true;
                                break;
                            }
                        }

                        if (isVersionAllowed) {
                            proceedToNextScreen();
                        } else {
                            showForceUpdateDialog();
                        }

                    } else {
                        UIHelper.showError("Error", "Unable to verify application version.", ActivitySplash.this);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    UIHelper.showError("Error", "Data Parsing Error: " + e.getMessage(), ActivitySplash.this);
                } catch (Exception e) {
                    e.printStackTrace();
                    UIHelper.showError("Error", "System Error: " + e.getMessage(), ActivitySplash.this);
                }
            }
        }
    }
}