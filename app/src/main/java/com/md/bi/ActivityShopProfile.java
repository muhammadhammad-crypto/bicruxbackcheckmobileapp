package com.md.bi;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.gson.JsonObject;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.Project;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ActivityShopProfile extends AppCompatActivity {
    MaterialButton btnNext;
    Spinner spinnerChannel,spinnerLMS;
    private int CAMERA_PIC_REQUEST = 699;
    private Uri mImageCaptureUri;
    Button btnShopFaciaImageCapture;
    double longitudeBest, latitudeBest;
    private FusedLocationProviderClient mFusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    LocationManager locationManager;
    boolean isFakeLocation;
    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 101;
    int img = 0;
    KeyValueDB keyValueDB;
    ImageView shopFaciaImage;
    Bitmap bitmapShopFacia;
    boolean isLocationRequest = false;
//    RelativeLayout layoutClassification;
//    TextView lblClassification;
    Toolbar toolbar;
    Project project;
    Shop shop;
    BackCheckRetailAudit backCheckRetailAudit;
    SubArea region;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_profile);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        toolbar = (Toolbar)findViewById(R.id.toolbar);
        btnNext = (MaterialButton) findViewById(R.id.btnNext);
//        spinnerChannel = (Spinner)findViewById(R.id.spinnerChannel);
//        spinnerLMS = (Spinner)findViewById(R.id.spinnerClassification);
        btnShopFaciaImageCapture = (Button)findViewById(R.id.btnShopFaciaImageCapture);
        shopFaciaImage = (ImageView) findViewById(R.id.imgShopFacia);
//        layoutClassification = (RelativeLayout)findViewById(R.id.layoutClassification);
//        lblClassification = (TextView)findViewById(R.id.lblClassification);
        btnNext.setOnClickListener(btnNext_OnClickListener);
        btnShopFaciaImageCapture.setOnClickListener(btnShopFaciaImage_OnClickListener);
        toolbar.setTitle("Shop Profile");
        toolbar.setSubtitle("Shop Details");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setSubtitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        project = (Project)getIntent().getSerializableExtra("project");
        shop = (Shop) getIntent().getSerializableExtra("shop");
        region = (SubArea) getIntent().getSerializableExtra("region");
        backCheckRetailAudit = (BackCheckRetailAudit) getIntent().getSerializableExtra("backCheckRetailAudit");
        initialize();
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

//        String channelArr[] = getResources().getStringArray(R.array.channelArray);
//        ArrayAdapter<String> spinnerChannelArrayAdapter = new ArrayAdapter<String>
//                (this, android.R.layout.simple_spinner_item,
//                        channelArr);
//        spinnerChannelArrayAdapter.setDropDownViewResource(android.R.layout
//                .simple_spinner_dropdown_item);
//
//        spinnerChannel.setAdapter(spinnerChannelArrayAdapter);
//        spinnerChannel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                String item =(String) parent.getItemAtPosition(position);
//                if (position == 1 || position == 2)
//                {
//                    backCheckRetailAudit.setChannel(item);
////                    layoutClassification.setVisibility(View.VISIBLE);
////                    lblClassification.setVisibility(View.VISIBLE);
//                    ArrayAdapter<String> spinnerLMSArrayAdapter = new ArrayAdapter<String>
//                            (ActivityShopProfile.this, android.R.layout.simple_spinner_item,
//                                    getResources().getStringArray(R.array.LMSClassificationArray));
//                    spinnerLMSArrayAdapter.setDropDownViewResource(android.R.layout
//                            .simple_spinner_dropdown_item);
//
//                    spinnerLMS.setAdapter(spinnerLMSArrayAdapter);
//                }
//                else
//                {
//                    backCheckRetailAudit.setChannel(item);
////                    layoutClassification.setVisibility(View.GONE);
//                    lblClassification.setVisibility(View.GONE);
//                }
//            }
//
//
//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {
//
//            }
//        });

//        spinnerLMS.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                String item =(String) parent.getItemAtPosition(position);
//                if (position!=0)
//                {
//                    backCheckRetailAudit.setShopClassification(item);
//                }
//            }

//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {
//
//            }
//        });
    }
    private void initialize() {
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }
    private void getCurrentLocationRequestGoogleAPI() {
        isLocationRequest = true;
        locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(0);
        locationRequest.setFastestInterval(0);
        //    locationRequest.setSmallestDisplacement(0.0f);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        LocationServices.getFusedLocationProviderClient(ActivityShopProfile.this)
                .requestLocationUpdates(locationRequest, new LocationCallback() {

                    @Override
                    public void onLocationResult(LocationResult locationResult) {
                        super.onLocationResult(locationResult);

                        if (locationResult != null && locationResult.getLocations().size() > 0) {
                            int latestLocationIndex = locationResult.getLocations().size() - 1;
                            double lat = locationResult.getLocations().get(latestLocationIndex).getLatitude();
                            double lng = locationResult.getLocations().get(latestLocationIndex).getLongitude();
                            double acc = locationResult.getLocations().get(latestLocationIndex).getAccuracy();
                            long time = locationResult.getLocations().get(latestLocationIndex).getTime();
                            isFakeLocation =  locationResult.getLocations().get(latestLocationIndex).isFromMockProvider();
                            Date date = new Date();
                            date.setTime(time);
                            SimpleDateFormat curFormater = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String newDateStr = curFormater.format(date);
                            AppLogger.i("Before Checking out of boundary");
                            AppLogger.i("lat", String.valueOf(lat));
                            AppLogger.i("lng", String.valueOf(lng));
                            AppLogger.i("acc", String.valueOf(acc));
                            AppLogger.i("time", String.valueOf(newDateStr));
                            AppLogger.i("FakeLocation", String.valueOf(isFakeLocation));
                            //     if (Utility.checkShopLocation(region, lng, lat)) {
                            AppLogger.i("Before Checking Accuracy");

                            if (acc <= 30) {
                                AppLogger.i("After matches  Accuracy");
                                LocationServices.getFusedLocationProviderClient(ActivityShopProfile.this)
                                        .removeLocationUpdates(this);
                                latitudeBest = 0.0;
                                longitudeBest = 0.0;
                                latitudeBest = lat;
                                longitudeBest = lng;
                                keyValueDB.save("lat", String.valueOf(latitudeBest));
                                keyValueDB.save("lng", String.valueOf(longitudeBest));
                                keyValueDB.save("acc", String.valueOf(acc));
                                backCheckRetailAudit.setLat(latitudeBest);
                                backCheckRetailAudit.setLng(longitudeBest);

                                AppLogger.e("Exact Point", lat + "," + lng);
                            }
                            Toast.makeText(ActivityShopProfile.this, "Current Location : Lat" + lat
                                    + "\n Lng: " + lng + "Accuracy: " + acc + " Time: " + newDateStr , Toast.LENGTH_SHORT).show();

                        }
                    }
                }, Looper.myLooper());

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        //   mFusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.myLooper());

    }
    private View.OnClickListener btnNext_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
//            if (validate()) {
                uploadImage();

            }
//            Intent i = new Intent(ActivityShopProfile.this, ActivityCategories.class);
//            i.putExtra("project", project);
//            i.putExtra("shop", shop);
//            i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
//            startActivity(i);
//        }
    };

    private View.OnClickListener btnShopFaciaImage_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if(checkAndRequestPermissions(ActivityShopProfile.this)){
                img = 0;
                selectImage();
            }
        }
    };

    private void selectImage() {
        final CharSequence[] items = {"Take Photo", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(
                ActivityShopProfile.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                if (items[item].equals("Take Photo")) {

                    //getCurrentLocationRequest();
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.TITLE, "New Picture");
                    values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
                    mImageCaptureUri = getContentResolver().insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, mImageCaptureUri);
                    startActivityForResult(intent, CAMERA_PIC_REQUEST);


                } else if (items[item].equals("Cancel") ) {
                    dialog.dismiss();
                }

            }
        });
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == CAMERA_PIC_REQUEST) {



                String path = Utility.getRealPathFromURI(mImageCaptureUri, ActivityShopProfile.this);
                Bitmap newBitmap = Utility.rotateBitmapOrientation(path);
                int nh = (int) (newBitmap.getHeight() * (512.0 / newBitmap.getWidth()));
                Bitmap scaled = Bitmap.createScaledBitmap(newBitmap, 512, nh, true);
                Utility.ImageCompression imageCompression = new Utility().new ImageCompression(ActivityShopProfile.this);
                if (img == 0) {
                    //   getCurrentLocationRequest();
                    boolean isLocationAtEnd =   Boolean.parseBoolean(keyValueDB.getValue("pickLocationEnd", "").isEmpty() ?
                            "false" : keyValueDB.getValue("pickLocationEnd", ""));
                    if (!isLocationAtEnd) {
                        if (Boolean.parseBoolean(keyValueDB.getValue("googleLocation", "").isEmpty() ? "false" : keyValueDB.getValue("googleLocation", ""))) {
                            getCurrentLocationRequestGoogleAPI();
                        } else {

                            getCurrentLocationGPS();
                        }
                    }
                    shopFaciaImage.setImageBitmap(scaled);
                    bitmapShopFacia = scaled;// BitmapFactory.decodeFile(path, btmapOptions);
                    String path1 = null;
                    try {
                        path1 = Utility.createTransactionID();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    imageCompression.execute(path, Utility.imageFolderPath("ShopFacing"), path1);
                    backCheckRetailAudit.setShopFaciaImage(path1 + ".jpg");

                    AppLogger.i("ShopFacing", path1);
                }
            }
        }
    }
    public void getCurrentLocationGPS() {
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
//        if (provider != null) {
//            if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                // TODO: Consider calling
//                //    Activity#requestPermissions
//                // here to request the missing permissions, and then overriding
//                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                //                                          int[] grantResults)
//                // to handle the case where the user grants the permission. See the documentation
//                // for Activity#requestPermissions for more details.
//                return;
//            }
//
//            locationManager.requestLocationUpdates(provider, 0, 0.0f, locationListenerBest);
//
//        }
//        else
//        {
//            AppLogger.i("Location Calling Start");
//            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0.0f, locationListenerBest);
//        }
    }

    private boolean checkLocation() {
        if (!isLocationEnabled())
            showAlert();
        return isLocationEnabled();
    }

    private void showAlert() {
        final AlertDialog.Builder dialog = new AlertDialog.Builder(ActivityShopProfile.this);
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
            AppLogger.i("Location Change Call", "" + location.getAccuracy());

            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
           //         int projectLocationAccuracy = projectSettings.getLocationAccuracy()==0?20: projectSettings.getLocationAccuracy();
             //       Log.i("projectAccuracy ",String.valueOf(projectLocationAccuracy));
                    if (location.getAccuracy() <= 30) {
                        latitudeBest = 0.0;
                        longitudeBest = 0.0;
                        latitudeBest = location.getLatitude();
                        longitudeBest = location.getLongitude();
                        isFakeLocation = location.isFromMockProvider();
                        backCheckRetailAudit.setLat(latitudeBest);
                        backCheckRetailAudit.setLng(longitudeBest);
                        keyValueDB.save("lat", String.valueOf(latitudeBest));
                        keyValueDB.save("lng", String.valueOf(longitudeBest));
                        keyValueDB.save("acc", String.valueOf(location.getAccuracy()));
                        keyValueDB.save("acc", String.valueOf(location.getAccuracy()));
                        AppLogger.i("Found Accuracy", "" + location.getAccuracy());
                        AppLogger.i("Location Found");
                        AppLogger.i("Fake Location ",String.valueOf(location.isFromMockProvider()));
                        locationManager.removeUpdates(locationListenerBest);

//                        progressBar.setVisibility(View.GONE);
//                        updateCurrentLocation.setVisibility(View.VISIBLE);
                    }
                    AppLogger.i("Accuracy", "" + location.getAccuracy());
                    Toast.makeText(ActivityShopProfile.this, "Best Provider update\n" +
                            location.getLongitude() + " " + location.getLatitude() + "\n " +
                            "Accuracy: " + location.getAccuracy() , Toast.LENGTH_SHORT).show();

                    Log.d("UI thread", "I am the UI thread");
                }
            });
            //  longitudeValueBest.setText(longitudeBest + "");
            //  latitudeValueBest.setText(latitudeBest + "");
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

    public static boolean checkAndRequestPermissions(final Activity context) {
        int ExtstorePermission = ContextCompat.checkSelfPermission(context,
                android.Manifest.permission.READ_EXTERNAL_STORAGE);
        int cameraPermission = ContextCompat.checkSelfPermission(context,
                android.Manifest.permission.CAMERA);
        List<String> listPermissionsNeeded = new ArrayList<>();
        if (cameraPermission != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(android.Manifest.permission.CAMERA);
        }

//        if (ExtstorePermission != PackageManager.PERMISSION_GRANTED) {
//            listPermissionsNeeded
//                    .add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
//        }
        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(context, listPermissionsNeeded
                            .toArray(new String[listPermissionsNeeded.size()]),
                    REQUEST_ID_MULTIPLE_PERMISSIONS);
            return false;
        }

        return true;
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_ID_MULTIPLE_PERMISSIONS:
                if (ContextCompat.checkSelfPermission(ActivityShopProfile.this,
                        Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getApplicationContext(),
                            "FlagUp Requires Access to Camera.", Toast.LENGTH_SHORT)
                            .show();
                    finish();
                } else if (ContextCompat.checkSelfPermission(ActivityShopProfile.this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getApplicationContext(),
                            "FlagUp Requires Access to Your Storage.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    //doWork();
                }
                break;
        }
    }

    private boolean validate()
    {
//        if (bitmapShopFacia == null) {
//            Toast.makeText(ActivityShopProfile.this, "Please capture shop front facing image", Toast.LENGTH_SHORT).show();
//            return false;
//        }
//        boolean isLocationAtEnd =   Boolean.parseBoolean(keyValueDB.getValue("pickLocationEnd", "").isEmpty() ?
//                "false" : keyValueDB.getValue("pickLocationEnd", ""));
//        if (!isLocationAtEnd) {
//            if (latitudeBest == 0.0) {
//                Toast.makeText(ActivityShopProfile.this, "Please wait until getting location", Toast.LENGTH_SHORT).show();
//                return false;
//            }
//
//            if (!Utility.checkShopLocation(region, longitudeBest, latitudeBest)) {
//                Toast.makeText(ActivityShopProfile.this, "You are out of boundary", Toast.LENGTH_SHORT).show();
//                return false;
//            }
//        }
//        if (spinnerChannel.getSelectedItemPosition() == 0)
//        {
//            Toast.makeText(ActivityShopProfile.this, "Please select channel", Toast.LENGTH_SHORT).show();
//            return false;
//        }
//        if (layoutClassification.getVisibility() == View.VISIBLE)
//        {
//            if (spinnerLMS.getSelectedItemPosition() == 0)
//            {
//                Toast.makeText(ActivityShopProfile.this, "Please select LMS Classification", Toast.LENGTH_SHORT).show();
//                return false;
//            }
//        }
        return true;
    }
    private void uploadImage() {

        File file = Utility.getFile("ShopFacing", backCheckRetailAudit.getShopFaciaImage());
        if (file.exists()) {
            AppLogger.i("File Category Exist");
            ProgressDialog pDialog = new ProgressDialog(ActivityShopProfile.this);
            pDialog.setIndeterminate(true);
            pDialog.setMessage("Uploading Image");
            pDialog.setCancelable(false);
            pDialog.show();
            Ion.with(ActivityShopProfile.this)
                    .load(getString(R.string.R3baseURL) + "uploadImages/uploadBackCheckImage")
                    .setMultipartFile("image", "image/jpeg", file)
                    .asJsonObject()
                    .setCallback(new FutureCallback<JsonObject>() {
                        @Override
                        public void onCompleted(Exception e, JsonObject result) {

                            //do stuff with result
                            if (result != null && result.get("status").getAsInt() == 200) {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                }
                                String message = result.get("data").getAsJsonObject().get("message").getAsString();
                                String url = result.get("data").getAsJsonObject().get("url").getAsString();
                                backCheckRetailAudit.setShopFaciaImage(url);
                                AppLogger.i(message);
                                Toast.makeText(ActivityShopProfile.this, message, Toast.LENGTH_SHORT).show();
                                // file.delete();
                                Intent i = new Intent(ActivityShopProfile.this, ActivityCategories.class);
                                i.putExtra("project", project);
                                i.putExtra("shop", shop);
                                i.putExtra("region", region);
                                i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
                                startActivity(i);

                            } else if (result != null && result.get("status").getAsInt() == 400) {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                }
                                String message = result.get("error").getAsString();
                                Toast.makeText(ActivityShopProfile.this, message, Toast.LENGTH_SHORT).show();
                                AppLogger.i("Error", message);
                            } else {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                    AppLogger.i("Exception category", e.getMessage());
                                }
                            }
                        }
                    });
        } else {
            AppLogger.i("File Not Exist");

        }

    }
}