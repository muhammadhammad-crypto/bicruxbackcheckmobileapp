package com.md.bi;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.ActivityManager;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.bosphere.filelogger.FL;
import com.bosphere.filelogger.FLConfig;
import com.bosphere.filelogger.FLConst;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.Model.User;
import com.md.bi.backgroundService.FetchAddressService;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.Constants;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;
import com.md.bi.logger.CustomFormatter;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;

public class ActivityLogin extends AppCompatActivity {
    private static final int REQUEST_CODE_PERMISSIONS = 0x1;
    TextInputEditText textInputEditTextUserName, textInputEditTextPassword;
    TextView tvVersion;
    TextInputLayout textInputLayoutUserName, textInputLayoutPassword;
    KeyValueDB keyValueDB;
    LocationManager locationManager;
    double longitudeBest, latitudeBest;
    String address = "";
    private FusedLocationProviderClient mFusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    boolean isLocationRequest = false;
    public String REQUEST_LOGIN = "LOGIN";
    ProgressDialog pDialog = null;
    Button btnLogin;
    String token = "";
    private ResultReceiver resultReceiver;

    @RequiresApi(api = Build.VERSION_CODES.R)
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        textInputEditTextUserName = (TextInputEditText) findViewById(R.id.username_edit_text);
        textInputEditTextPassword = (TextInputEditText) findViewById(R.id.password_edit_text);
        tvVersion = findViewById(R.id.tvVersion);
        textInputLayoutUserName = (TextInputLayout) findViewById(R.id.username_text_input);
        textInputLayoutPassword = (TextInputLayout) findViewById(R.id.password_text_input);
        btnLogin = (Button)findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(btnLogin_OnClickListener);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        pDialog = new ProgressDialog(ActivityLogin.this);
        resultReceiver = new AddressResultReceiver(new Handler());
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = pInfo.versionName;
            tvVersion.setText("Version: " + version);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            tvVersion.setText("Version: N/A");
        }
        setPermissions();
        initialize();
        isLocationPermissionGranted();
    }

    @RequiresApi(api = Build.VERSION_CODES.R)
    private void setPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            final int checkAudio = ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA);
            final int checkStorage = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
            final int manageStorage = ContextCompat.checkSelfPermission(this, Manifest.permission.MANAGE_EXTERNAL_STORAGE);
            final int checkTIme = ContextCompat.checkSelfPermission(this, android.Manifest.permission.SET_TIME);
            final int checkLocation = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION);
            final int checkCorse = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION);
            int permissionCheck = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_PHONE_STATE);

            if (checkAudio != PackageManager.PERMISSION_GRANTED || checkStorage != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.RECORD_AUDIO)) {
                    showNeedPermissionsMessage();
                }

                    if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.CAMERA)) {
                    showNeedPermissionsMessage();
                } else if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    showNeedPermissionsMessage();
                } else {
                    requestPermissions(new String[]{
                                    android.Manifest.permission.READ_PHONE_STATE,
                                    android.Manifest.permission.CAMERA,
                                    android.Manifest.permission.RECORD_AUDIO,
                                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.SET_TIME,
                                    android.Manifest.permission.ACCESS_WIFI_STATE,
                                    Manifest.permission.READ_PHONE_STATE},
                            REQUEST_CODE_PERMISSIONS);
                }
            } else {

            }
        } else {

        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.MANAGE_EXTERNAL_STORAGE}, 1);
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                Uri uri = Uri.fromParts("package", this.getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            }
        }
    }


    private void showNeedPermissionsMessage() {

        message("");
    }

    private void message(String message) {
        Toast.makeText(ActivityLogin.this, message, Toast.LENGTH_SHORT).show();
    }

    private View.OnClickListener btnLogin_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (validate()) {
                if (isLocationRequest) {
                //    getUpdatedCurrentDateTime();
                    login();
//                    if (checkMobileApplicationTime()) {
//
//                        //Toast.makeText(getApplicationContext(), "checkMobileApplicationTime", Toast.LENGTH_SHORT).show();
//                        getUpdatedCurrentDateTime();
//
//                        //UIHelper.showDialogSetTime("Alert","Your Date Is Incorrect!",ActivityLogin.this);
//                    } else {
//                        checkApplicationVersion();
//                    }
//                    Intent i = new Intent(ActivityLogin.this, ActivityMap.class);
//                    startActivity(i);
                } else {

                    getCurrentLocationRequest();
                }
                // login();
            }
        }
    };

    private void initialize() {
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void isLocationPermissionGranted() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // reuqest for permission

        } else {
            // already permission granted
            mFusedLocationClient.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location location) {
                    if (location != null) {
                        Toast.makeText(ActivityLogin.this, "Last Location : Lat" + location.getLatitude() + " Lng: " + location.getLongitude(), Toast.LENGTH_SHORT).show();
                        getCurrentLocationRequest();
                    } else {
                        getCurrentLocationRequest();
                    }
                }
            });
        }
    }

    private void getCurrentLocationRequest() {
        isLocationRequest = true;
        locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(0);
        locationRequest.setFastestInterval(0);
        locationRequest.setSmallestDisplacement(0.0f);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                mFusedLocationClient.removeLocationUpdates(locationCallback);
                if (locationResult != null && locationResult.getLocations().size() > 0) {
                    int latestLocationIndex = locationResult.getLocations().size() - 1;

                    double lat = locationResult.getLocations().get(latestLocationIndex).getLatitude();
                    double lng = locationResult.getLocations().get(latestLocationIndex).getLongitude();
                    double acc = locationResult.getLocations().get(latestLocationIndex).getAccuracy();
                    long time = locationResult.getLocations().get(latestLocationIndex).getTime();
                    latitudeBest = lat;
                    longitudeBest = lng;
                    keyValueDB.save("lat", String.valueOf(lat));
                    keyValueDB.save("lng", String.valueOf(lng));
                    keyValueDB.save("acc", String.valueOf(acc));
                    Toast.makeText(ActivityLogin.this, "Current Location : Lat" + lat
                            + "\n Lng: " + lng
                            + "\n Accuracy: " + acc, Toast.LENGTH_SHORT).show();
                    Location location = new Location("providerNA");
                    location.setLatitude(lat);
                    location.setLongitude(lng);
                    fetchAddressFromLatLng(location);
                }
            }


        };
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        mFusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.myLooper());

    }
    private boolean validate()
    {

        if (textInputEditTextUserName.getText().toString().isEmpty() || textInputEditTextUserName.getText().toString().length() ==0)
        {
            textInputLayoutUserName.setErrorEnabled(true);
            textInputLayoutUserName.setError("Please Enter UserName");
            textInputLayoutUserName.setBoxStrokeColor(Color.RED);
            return false;
        }
        if (textInputEditTextPassword.getText().toString().isEmpty() || textInputEditTextPassword.getText().toString().length() ==0)
        {
            textInputLayoutUserName.setErrorEnabled(true);
            textInputLayoutUserName.setError("Please Enter Password");
            textInputLayoutUserName.setBoxStrokeColor(Color.RED);
            return false;
        }

//       Double acc = Double.valueOf( keyValueDB.getValue("acc","")) ;
//        if (acc >=15)
//        {
//            return false;
//        }
        return true;
    }
    private void login() {
        if (Utility.isNetworkAvailable(ActivityLogin.this)) {

            String url = getString(R.string.baseURL_mobile) + getString(R.string.apiLogin);
            JSONObject parameters = new JSONObject();
            try {
                parameters.put("userName", textInputEditTextUserName.getText().toString());
                parameters.put("password", textInputEditTextPassword.getText().toString());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            AppLogger.i(REQUEST_LOGIN, url);

            new AsyncHandler(REQUEST_LOGIN).execute(url, parameters);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", ActivityLogin.this);
        }
    }
    private void enableLogger(int userId)
    {
        Utility.createDirectory("/sdcard/.BiCruxBackCheck/AppLogger/");
        FL.init(new FLConfig.Builder(this)
                .minLevel(FLConst.Level.V)
                .logToFile(true)
                .formatter(new CustomFormatter(""+userId))
                .dir( new File(new File("/sdcard/.BiCruxBackCheck/"), "AppLogger"))
                .retentionPolicy(FLConst.RetentionPolicy.FILE_COUNT)
                .build());
        FL.setEnabled(true);
        AppLogger.i(this.getClass().getName());
    }

    private void fetchAddressFromLatLng(Location location)
    {
        Intent intent = new Intent(this, FetchAddressService.class);
        intent.putExtra(Constants.RECEIVER,resultReceiver);
        intent.putExtra(Constants.LOCATION_DATA_EXTRA,location);
        startService(intent);
    }
    private class AddressResultReceiver extends ResultReceiver {

        /**
         * Create a new ResultReceive to receive results.  Your
         * {@link #onReceiveResult} method will be called from the thread running
         * <var>handler</var> if given, or from an arbitrary thread if null.
         *
         * @param handler
         */
        AddressResultReceiver(Handler handler) {
            super(handler);
        }

        @Override
        protected void onReceiveResult(int resultCode, Bundle resultData) {
            super.onReceiveResult(resultCode, resultData);
            if (resultCode == Constants.SUCCESS_RESULT) {
                Toast.makeText(ActivityLogin.this, resultData.getString(Constants.RESULT_DATA_KEY),
                        Toast.LENGTH_SHORT).show();
                address = resultData.getString(Constants.RESULT_DATA_KEY);
                keyValueDB.save("address",String.valueOf(resultData.getString(Constants.RESULT_DATA_KEY)));
            } else {
                Toast.makeText(ActivityLogin.this, resultData.getString(Constants.RESULT_DATA_KEY),
                        Toast.LENGTH_SHORT).show();

            }
        }
    }
    public class AsyncHandler extends AsyncTask<Object, Void, String> {


        String _request;

        AsyncHandler(String request)
        {
            _request = request;
        }

        @Override
        protected void onPreExecute() {


            pDialog.setMessage("Signing");
            pDialog.setIndeterminate(true);
            pDialog.setCancelable(false);
            if (!pDialog.isShowing()) {
                pDialog.show();
            }

        }

        @Override
        protected void onPostExecute(String result) {


            try {


                    if (pDialog.isShowing()) {
                        pDialog.dismiss();
                    }



            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }


        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];


            try {

                if (_request.equalsIgnoreCase(REQUEST_LOGIN)) {
                    AppLogger.i(REQUEST_LOGIN);
                    JSONObject jsonObject = (JSONObject) params[1];
                    AppLogger.i(REQUEST_LOGIN,jsonObject.toString());
                    responseObject = new HttpHandler(url, jsonObject, ActivityLogin.this).PostServer();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {


                            try {
//                                if (json.getInt("status") == 200 && json.getString("data")!=null)
//                                {
                                token = json.getString("token");
                                keyValueDB.save("token", json.getString("token"));
                                //       keyValueDB.save("projectJSON", json.getJSONArray("projects").toString());
                                keyValueDB.save("textAlignment", "false");
                                User user = User.ConvertToUserEntityUser(json.getString("token"));
                                enableLogger(user.getId());
                                AppLogger.i("token",token);
                                  keyValueDB.save("token", token);


                                Intent i = new Intent(ActivityLogin.this, MainActivity.class);
                                finish();
                                startActivity(i);

                            } catch (Exception e) {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                }
                                AppLogger.i("Exception",e.getMessage());
                                UIHelper.showError("Error!",e.getMessage(),ActivityLogin.this);;
                            }
                        }
                    });
                }


            } catch (JSONException e) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        AppLogger.i("Exception",e.getMessage());
                        UIHelper.showError("Error!",e.getMessage(),ActivityLogin.this);;
                    }
                });

            }
            return responseObject;
        }
    }
}