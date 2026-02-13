package com.md.bi;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.md.bi.Database.AppDatabase;
import com.md.bi.Database.DBEntity.AssetEntity;
import com.md.bi.Database.DBEntity.AssetInfoEntity;
import com.md.bi.JavaScriptInterface.JavaScriptInterface;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.helper.Constants;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;


public class ActivitySurvey extends AppCompatActivity {
    WebView webView;
    Toolbar toolbar;
    KeyValueDB keyValueDB;
    private AppDatabase roomDb;
    BackCheckSurvey backCheckSurvey;
    Survey survey;
    String activityState = "comingFromActivity";
    private PermissionRequest myRequest;
    private static final int FILECHOOSER_RESULTCODE = 5173;
    private String mCM;
    private ValueCallback<Uri> mUM;
    private ValueCallback<Uri[]> mUMA;
    private final static int FCR = 1;
    private static final int MY_PERMISSIONS_REQUEST_RECORD_AUDIO = 101;
    private static final int MY_PERMISSIONS_REQUEST_CAMERA = 102;
    private ValueCallback<Uri> mUploadMessage;
    double longitudeBest, latitudeBest;
    private FusedLocationProviderClient mFusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    boolean isLocationRequest = false;
    RelativeLayout progress_overlay;
    private ResultReceiver resultReceiver;
    SubArea region;
    LocationManager locationManager;
    TextView lblTestIDMsg;
    User user;
    Button btnRotate;
    Project project;
   public static List<String> assets;
    public static String currentAssetName = "";
    @Override
    public void onBackPressed() {
        showDialog("Are you sure to discard the survey?");
    }

    private void showDialog(String message) {
        final AlertDialog.Builder builder =
                new AlertDialog.Builder(this);
        builder.setTitle("Alert!");
        builder.setMessage(message);
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
                //  mFusedLocationClient.removeLocationUpdates(locationCallback);
                finish();

            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

            }
        });

        builder.show();
    }

    @Override
    public void onStop() {
        // Do your stuff here
        super.onStop();
//        mFusedLocationClient.removeLocationUpdates(locationCallback);
        if (Boolean.parseBoolean(keyValueDB.getValue("googleLocation", "").isEmpty()?"false":keyValueDB.getValue("googleLocation", "")))
        {
            LocationServices.getFusedLocationProviderClient(ActivitySurvey.this)
                                            .removeLocationUpdates(locationCallvback);
        }
        else
        {

            locationManager.removeUpdates(locationListenerBest);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey);
        roomDb = AppDatabase.getDatabase(this);
        // toolbar = (Toolbar)findViewById(R.id.toolbar);
        webView = (WebView) findViewById(R.id.webview);
        resultReceiver = new AddressResultReceiver(new Handler());
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        progress_overlay = (RelativeLayout) findViewById(R.id.progress_overlay);
        assets = new ArrayList<>();
//        toolbar.setTitle("Survey");
//        toolbar.setSubtitle("Survey");
//        toolbar.setTitleTextColor(Color.WHITE);
//        toolbar.setSubtitleTextColor(Color.WHITE);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        getUser();
        project = (Project)getIntent().getSerializableExtra("project");

        if (project == null) {
            String projectJson = keyValueDB.getValue("projectJSON", "");
            if (!projectJson.isEmpty()) {
                if (survey != null) {
                    project = Project.getProjectById(projectJson, survey.getProjectId());
                }
            }
        }

        survey = (Survey) getIntent().getSerializableExtra("survey");
        region = (SubArea) getIntent().getSerializableExtra("region");
//        backCheckSurvey = (BackCheckSurvey) getIntent().getSerializableExtra("backCheckSurvey");
        // [NEW] Read the serialized JSON string from temp storage
        String backCheckSurveyObjectJson = keyValueDB.getValue("backCheckSurveyObject", "");

        if (!backCheckSurveyObjectJson.isEmpty()){ // Check if the JSON was successfully saved
            try {
                Gson gson = new Gson();
                Type type = new TypeToken<BackCheckSurvey>(){}.getType();
                // [NEW] Deserialize the object from the JSON string
                backCheckSurvey = gson.fromJson(backCheckSurveyObjectJson, type);

                // [NEW] Clear the temporary storage immediately after use
                keyValueDB.clearValue("backCheckSurveyObject");
            } catch (Exception e){
                e.printStackTrace();
            }
        }
        keyValueDB.save("comingFromActivity", activityState);
        keyValueDB.clearValue("qnrlat");
        keyValueDB.clearValue("qnrlng");
        String QuotaJSON =  keyValueDB.getValue("user" + user.getId() + "_project" + survey.getProjectId() + "_Quota_"+survey.getVisitMonth(),"");
        // StartRecording();
        if (Build.VERSION.SDK_INT >= 19) {
            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            AppLogger.i("SDK LAYER_TYPE_HARDWARE",String.valueOf(Build.VERSION.SDK_INT));
        }
        else {
            webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            AppLogger.i("SDK LAYER_TYPE_SOFTWARE",String.valueOf(Build.VERSION.SDK_INT));
        }
        String json = keyValueDB.getValue("user" + user.getId() + "_project" + survey.getProjectId() + "_Settings", "");

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(true);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webView.getSettings().setPluginState(WebSettings.PluginState.ON);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setJavaScriptCanOpenWindowsAutomatically(true);
        webView.getSettings().setDomStorageEnabled(true);
        /// google location updates on web-view
        webView.setVisibility(View.GONE);
        progress_overlay.setVisibility(View.VISIBLE);

        initialize();
        if (Boolean.parseBoolean(keyValueDB.getValue("googleLocation", "").isEmpty()?"false":keyValueDB.getValue("googleLocation", "")))
        {
          getCurrentLocationRequest();
        }
        else
        {

            getLocation();
        }


        webView.addJavascriptInterface(new JavaScriptInterface(this, backCheckSurvey.getQnrJSON(), backCheckSurvey,region,project,true, survey), "Android");
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                AppLogger.i("onPermissionRequest");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    AppLogger.i("Grant",request.toString());
                    AppLogger.i("getOrigin",request.getOrigin().toString());
                    request.grant(request.getResources());
                }
                if(request.getOrigin().toString().equals("file:///")) {
                    AppLogger.i("GRANTED", "GRANTED");
                 //   request.grant(request.getResources());
                } else {
                    Log.d("DENIED", "DENIED");
                    request.deny();
                }
                myRequest = request;

                //   askForPermission(request.getOrigin().toString(), Manifest.permission.RECORD_AUDIO, MY_PERMISSIONS_REQUEST_RECORD_AUDIO);
                //   askForPermission(request.getOrigin().toString(), Manifest.permission.CAMERA, MY_PERMISSIONS_REQUEST_CAMERA);
//                for (String permission : request.getResources()) {
//                    switch (permission) {
//                        case "android.webkit.resource.AUDIO_CAPTURE": {
//                            askForPermission(request.getOrigin().toString(), Manifest.permission.RECORD_AUDIO, MY_PERMISSIONS_REQUEST_RECORD_AUDIO);
//                            break;
//                        }
//
//                    }
//                }
            }
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.i("WebView Log: " , consoleMessage.message() + " -- From line "
                        + consoleMessage.lineNumber() + " of "
                        + consoleMessage.sourceId());
                AppLogger.i("WebView Log: " , consoleMessage.message());
                AppLogger.i("WebView Log:", consoleMessage.message() + " -- From line "
                        + consoleMessage.lineNumber() + " of "
                        + consoleMessage.sourceId());
                return true;
            }
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);

            }

            public void openFileChooser(ValueCallback<Uri> uploadMsg) {
                this.openFileChooser(uploadMsg, "*/*");
            }

            public void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType) {
                this.openFileChooser(uploadMsg, acceptType, null);
            }

            public void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType, String capture) {
                mUploadMessage = uploadMsg;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                startActivityForResult(Intent.createChooser(i, "File Browser"),
                        FILECHOOSER_RESULTCODE);
            }


            public boolean onShowFileChooser(
                    WebView webView, ValueCallback<Uri[]> filePathCallback,
                    FileChooserParams fileChooserParams) {
                if (mUMA != null) {
                    mUMA.onReceiveValue(null);
                }
                mUMA = filePathCallback;
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (takePictureIntent.resolveActivity(ActivitySurvey.this.getPackageManager()) != null) {
                    File photoFile = null;
                    try {
                        photoFile = Utility.createImageFile();
                        AppLogger.i("Image-File-Path", photoFile.getAbsolutePath());
                        takePictureIntent.putExtra("PhotoPath", mCM);
                    } catch (IOException ex) {
                        Log.e("TAG", "Image file creation failed", ex);
                        AppLogger.i("Image-File-creation-failed", ex.toString());
                    }
                    if (photoFile != null) {
                        mCM = "file:" + photoFile.getAbsolutePath();
                        AppLogger.i("Image-File-Path", photoFile.getAbsolutePath());
                        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(photoFile));
                    } else {
                        takePictureIntent = null;
                    }
                }

                Intent contentSelectionIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                contentSelectionIntent.addCategory(Intent.CATEGORY_OPENABLE);
                contentSelectionIntent.setType("*/*");
                Intent[] intentArray;
                if (takePictureIntent != null) {
                    intentArray = new Intent[]{takePictureIntent};
                } else {
                    intentArray = new Intent[0];
                }

                Intent chooserIntent = new Intent(Intent.ACTION_CHOOSER);
                chooserIntent.putExtra(Intent.EXTRA_INTENT, contentSelectionIntent);
                chooserIntent.putExtra(Intent.EXTRA_TITLE, "Image Chooser");
                chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, intentArray);
                startActivityForResult(chooserIntent, FCR);
                return true;
            }
        });
        webView.loadUrl("file:///android_asset/survey.html");
       // webView.loadUrl("https://www.google.com");

    }


    @Override
    public void onRequestPermissionsResult  (int requestCode,
                                           String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_RECORD_AUDIO: {
                AppLogger.i("WebView", "PERMISSION FOR AUDIO");
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {


                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    myRequest.grant(myRequest.getResources());
                    //   myWebView.loadUrl("file:///android_asset/first.html");

                } else {

                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                }
            }
            // other 'case' lines to check for other
            // permissions this app might request
        }
    }


    public void askForPermission(String origin, String permission, int requestCode) {
        Log.d("WebView", "inside askForPermission for" + origin + "with" + permission);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(),
                    permission)
                    != PackageManager.PERMISSION_GRANTED) {

                // Should we show an explanation?
                if (ActivityCompat.shouldShowRequestPermissionRationale(ActivitySurvey.this,
                        permission)) {

                    // Show an expanation to the user *asynchronously* -- don't block
                    // this thread waiting for the user's response! After the user
                    // sees the explanation, try again to request the permission.

                } else {

                    // No explanation needed, we can request the permission.

                    ActivityCompat.requestPermissions(ActivitySurvey.this,
                            new String[]{permission},
                            requestCode);
                }
            } else {
                myRequest.grant(myRequest.getResources());
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (Build.VERSION.SDK_INT >= 21) {
            Uri[] results = null;

            if (resultCode == Activity.RESULT_OK) {
                if (requestCode == FCR) {
                    if (null == mUMA) {
                        return;
                    }
                    if (intent == null) {
                        if (mCM != null) {
                            results = new Uri[]{Uri.parse(mCM)};
                        }
                    } else {
                        if (mCM != null) {
                            results = new Uri[]{Uri.parse(mCM)};
                        }
                    }
                }
            }

            if (results != null) {
                final File originalFile = new File(results[0].getPath()); // This is the one in Pictures
                final String capturedAssetName = currentAssetName;
                currentAssetName = "";

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (project == null) {
                            project = Project.getProjectById(keyValueDB.getValue("projectJSON", ""), survey.getProjectId());
                        }

                        if (project != null) {
                            String root = Environment.getExternalStorageDirectory().toString();
                            File destDir = new File(root + "/.BiCruxBackCheck/" + project.getProjectName() + "/Images");
                            if (!destDir.exists()) {
                                destDir.mkdirs();
                            }

                            Utility.ImageCompression imageCompression = new Utility().new ImageCompression(ActivitySurvey.this);
                            imageCompression.execute(originalFile.getAbsolutePath(), destDir.getAbsolutePath(), originalFile.getName());

                            File newFile = new File(destDir, originalFile.getName());
                            assets.add(newFile.getAbsolutePath());
                            saveAssetToRoomDB(newFile, "image", capturedAssetName);

                            new Handler().postDelayed(() -> {
                                if (originalFile.exists()) {
                                    originalFile.delete();
                                }
                            }, 3000);

                        } else {
                            AppLogger.i("Error: Project object is null during image save.");
                        }
                    }
                }, 1000);

                mUMA.onReceiveValue(results);
                mUMA = null;
            } else {
                mUMA.onReceiveValue(results);
                mUMA = null;
            }
        } else {
            if (requestCode == FCR) {
                if (null == mUM) return;
                Uri result = intent == null || resultCode != RESULT_OK ? null : intent.getData();
                mUM.onReceiveValue(result);
                mUM = null;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    private void saveAssetToRoomDB(File file, String type, String assetName) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String validSurveyId = String.valueOf(survey.getResponseCode());
                if (validSurveyId.equals("0") || validSurveyId.equals("null")) {
                    if (backCheckSurvey != null) {
                        validSurveyId = String.valueOf(backCheckSurvey.getResponseCode());
                    }
                }

                String fileName = file.getName();
                String fileNameNoExt = fileName.contains(".")
                        ? fileName.substring(0, fileName.lastIndexOf("."))
                        : fileName;
                AssetEntity asset = new AssetEntity(
                        user.getId(),
                        project.getId(),
                        project.getProjectName(),
                        validSurveyId,
                        assetName,
                        fileNameNoExt,
                        fileName,
                        file.getAbsolutePath(),
                        type,
                        Utility.getCurrentDateTime()
                );

                roomDb.assetDao().insert(asset);
                AppLogger.i("RoomDB", "Saved Image Asset: " + fileName);
            } catch (Exception e) {
                AppLogger.i("RoomDB Error", e.getMessage());
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    private void initialize() {
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    LocationCallback locationCallvback = new LocationCallback(){
        @Override
        public void onLocationResult(LocationResult locationResult) {
            super.onLocationResult(locationResult);

            if (locationResult != null && locationResult.getLocations().size() > 0) {
                int latestLocationIndex = locationResult.getLocations().size() - 1;
                double lat = locationResult.getLocations().get(latestLocationIndex).getLatitude();
                double lng = locationResult.getLocations().get(latestLocationIndex).getLongitude();
                double acc = locationResult.getLocations().get(latestLocationIndex).getAccuracy();
                long time = locationResult.getLocations().get(latestLocationIndex).getTime();
                Date date = new Date();
                date.setTime(time);
                SimpleDateFormat curFormater = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String newDateStr = curFormater.format(date);
                keyValueDB.save("lat", String.valueOf(lat));
                keyValueDB.save("lng", String.valueOf(lng));
                AppLogger.i("Before Checking out of boundary");
                AppLogger.i("lat",String.valueOf(lat));
                AppLogger.i("lng",String.valueOf(lng));

                Log.i("Google","");
                Log.i("qnrLat",""+latitudeBest);
                Log.i("qnrLng",""+longitudeBest);
                        if (latitudeBest == 0.0 && longitudeBest == 0.0){

//                                    LocationServices.getFusedLocationProviderClient(ActivitySurvey.this)
//                                            .removeLocationUpdates(this);
                                    latitudeBest = lat;
                                    longitudeBest = lng;
                                    keyValueDB.save("qnrlat", String.valueOf(lat));
                                    keyValueDB.save("qnrlng", String.valueOf(lng));
                                    keyValueDB.save("qnracc", String.valueOf(locationResult.getLocations().get(latestLocationIndex).getAccuracy()));
                                    AppLogger.e("Exact Point", lat + "," + lng);
                                    AppLogger.i("Fake Location",""+ locationResult.getLocations().get(latestLocationIndex).isFromMockProvider());
                                    progress_overlay.setVisibility(View.GONE);
                                    webView.setVisibility(View.VISIBLE);

                                    Toast.makeText(ActivitySurvey.this, "Google Current Location : Lat" + lat
                                            + "\n Lng: " + lng + "Accuracy: " + acc + " Time: " + newDateStr, Toast.LENGTH_SHORT).show();
                                }



            }
        }
    };




    private void getCurrentLocationRequest() {
        isLocationRequest = true;
        locationRequest = new LocationRequest();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(3000);
        //locationRequest.setSmallestDisplacement(2);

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
        LocationServices.getFusedLocationProviderClient(ActivitySurvey.this)
                .requestLocationUpdates(locationRequest, locationCallvback, Looper.myLooper());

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
                Toast.makeText(ActivitySurvey.this, resultData.getString(Constants.RESULT_DATA_KEY),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(ActivitySurvey.this, resultData.getString(Constants.RESULT_DATA_KEY),
                        Toast.LENGTH_SHORT).show();

            }
        }
    }
    private void getUser()
    {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }

    public void getLocation() {
        //  AppLogger.i("Location Calling Start");
        if (!checkLocation()) {
            return;
        }
        Criteria criteria = new Criteria();
        criteria.setAccuracy(Criteria.ACCURACY_FINE);
        criteria.setAltitudeRequired(false);
        criteria.setBearingRequired(false);
        criteria.setCostAllowed(true);
        criteria.setPowerRequirement(Criteria.POWER_HIGH);
        String provider = locationManager.getBestProvider(criteria, true);

        AppLogger.i("Location Provider", provider);
        AppLogger.i("Location Calling Start");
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
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0.0f, locationListenerBest);

    }
    private boolean checkLocation() {
        if(!isLocationEnabled())
            showAlert();
        return isLocationEnabled();
    }

    private void showAlert() {
        final AlertDialog.Builder dialog = new AlertDialog.Builder(ActivitySurvey.this);
        dialog.setTitle("Enable GPSPoint")
                .setMessage("Your Locations Settings is set to 'Off'.\nPlease Enable GPSPoint to " +
                        "use this app")
                .setPositiveButton("GPSPoint Settings", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface paramDialogInterface, int paramInt) {
                        Intent myIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivity(myIntent);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface paramDialogInterface, int paramInt) {
                    }
                });
        dialog.show();
    }
    private boolean isLocationEnabled() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private final LocationListener locationListenerBest = new LocationListener() {
        public void onLocationChanged(final Location location) {
            AppLogger.i("Location Change Call",""+location.getAccuracy());

            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {

                    Log.i("GPS","");
                    Log.i("qnrLat",""+latitudeBest);
                    Log.i("qnrLng",""+longitudeBest);
                    if (latitudeBest == 0.0 && longitudeBest == 0.0) {
                        Log.i("Location"," xero xero");

                            latitudeBest = 0.0;
                            longitudeBest = 0.0;
                            latitudeBest = location.getLatitude();
                            longitudeBest = location.getLongitude();
                            keyValueDB.save("qnrlat", String.valueOf(location.getLatitude()));
                            keyValueDB.save("qnrlng", String.valueOf(location.getLongitude()));
                            keyValueDB.save("qnracc", String.valueOf(location.getAccuracy()));
                            keyValueDB.save("fakeLocation", String.valueOf(location.isFromMockProvider()));
                            AppLogger.i("Found Accuracy", "" + location.getAccuracy());
                            AppLogger.i("Location Found");
                            AppLogger.i("lat", String.valueOf(location.getLatitude()));
                            AppLogger.i("lng", String.valueOf(location.getLongitude()));
                            AppLogger.i("fakeLocation", String.valueOf(location.isFromMockProvider()));
                            progress_overlay.setVisibility(View.GONE);
                            webView.setVisibility(View.VISIBLE);
                            locationManager.removeUpdates(locationListenerBest);
                        }
                        //   AppLogger.i("Accuracy",""+location.getAccuracy());
                        Toast.makeText(ActivitySurvey.this, "Best Provider GPS update\n" + location.getLongitude() + " " + location.getLatitude() + " " + "Accuracy: " + location.getAccuracy(), Toast.LENGTH_SHORT).show();

                        Log.d("UI thread", "I am the UI thread");
                    }

            });
        }

        @Override
        public void onStatusChanged(String s, int i, Bundle bundle) {

        }

        @Override
        public void onProviderEnabled(String s) {

        }

        @Override
        public void onProviderDisabled(String s) {

        }
    };





}
