package com.md.bi.ui.surveylist;

import static android.graphics.Color.*;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_AZURE;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_BLUE;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_ORANGE;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_ROSE;
import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorSpace;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.JointType;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.maps.model.RoundCap;
import com.google.gson.Gson;
import com.md.bi.ActivityAddSurvey;
import com.md.bi.ActivitySurvey;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Coordinates;
import com.md.bi.Model.DisplayMeta;
import com.md.bi.Model.KML;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.Model.Wave;
import com.md.bi.R;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class  SurveyGoogleMapFragment extends Fragment implements OnMapReadyCallback {

    private Context _context;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationCallback locationCallback;
    private Marker marker;
    SubArea region;
    Project project;
    String waveName;
    KeyValueDB keyValueDB;
    User user;
    Survey _survey;

    double lat;
    double lng;
    int id;
    private static final int COLOR_BLACK_ARGB = 0xff000000;
    private static final int POLYLINE_STROKE_WIDTH_PX = 12;
    private Wave _wave;
    private Boolean runByBackCheckQuestionnaire = false;



    public SurveyGoogleMapFragment(Context context) {
        this._context = context;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        keyValueDB = new KeyValueDB(_context.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        getUser();
        Bundle args = getArguments();
        if(args != null){
            project = (Project) args.getSerializable("project");
            region = (SubArea) args.getSerializable("region");
            waveName = args.getString("wave");
            _wave = (Wave) args.getSerializable("_wave");

//            getSurveysFromServer();
        }
        return inflater.inflate(R.layout.fragment_google_map,
                container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(getContext());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.google_map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        if (keyValueDB.getValue("backCheckQuestionnaireFlag","").equalsIgnoreCase("true")){
            runByBackCheckQuestionnaire = true;
        } else {
            runByBackCheckQuestionnaire = false;
        }

    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            startLocationUpdates();
            getSurveysFromServer();
            FusedLocationProviderClient fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext());
            fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(currentLatLng, 15); // Adjust the zoom level as needed
                    googleMap.moveCamera(cameraUpdate);
                }
            });
        }
        if (region.getCordinates() != null) {
            KML kml = KML.getKML(region.getCordinates());
            List<LatLng> latLngList = new ArrayList<>();
            LatLngBounds.Builder latLngBounds = LatLngBounds.builder();
            for (int i = 0; i < kml.getBoundariesSet().get(0).getCoordinates().size(); i++) {
                Coordinates coordinates = kml.getBoundariesSet().get(0).getCoordinates().get(i);
                latLngList.add(new LatLng(coordinates.getLat(), coordinates.getLng()));

                latLngBounds.include(new LatLng(coordinates.getLat(), coordinates.getLng()));
                latLngBounds.build();
            }
            Polyline polyline = googleMap.addPolyline(new PolylineOptions()
                    .addAll(latLngList));
            polyline.setEndCap(new RoundCap());
            polyline.setWidth(POLYLINE_STROKE_WIDTH_PX);
            polyline.setColor(COLOR_BLACK_ARGB);
            polyline.setJointType(JointType.ROUND);
        }
    }

    private void getUser()
    {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }

    private void startLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult != null) {
                    Location location = locationResult.getLastLocation();
                    lat = location.getLatitude();
                    lng = location.getLongitude();
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(_context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(_context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);

    }

    @Override
    public void onPause() {
        super.onPause();
        if(locationCallback != null){
            fusedLocationProviderClient.removeLocationUpdates(locationCallback);
        }
    }

    private void validateID(){
        switch (region.getLevel()){
            case 1:
                this.id = region.getCountryId();
                break;
            case 2:
                this.id = region.getStateId();
                break;
            case 3:
                this.id = region.getCityId();
                break;
            case 4:
                this.id = region.getSuperAreaId();
                break;
            case 5:
                this.id = region.getAreaId();
                break;
            case 6:
                this.id = region.getId();
                break;
        }
    }

    private void getSurveysFromServer(){
        if(Utility.isNetworkAvailable(_context)){
            ProgressDialog progressDialog = new ProgressDialog(_context);
            progressDialog.setMessage("Getting Surveys");
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.show();
            RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
            validateID();
            String url = getString(R.string.baseURL_mobile)+getString(R.string.apiGetSurveySimpleResponsesForBackCheck)+"/"+id+"/"+project.getId()+"/"+waveName+"/"+region.getLevel()+"/"+user.getId();
            Log.i("Url", url);
            AppLogger.i("Getting Surveys",url);

            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    progressDialog.dismiss();
                    renderSurveyList(response);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    UIHelper.showError("Alert!", "No Survey Available"+error.getMessage(), _context);
                    AppLogger.i("Exception Getting Surveys",error.getMessage());
                }
            });
            requestQueue.add(stringRequest);
        }else{
            UIHelper.showError("Alert","Please Check Internet Connection",_context);
        }
    }

    private void renderSurveyList(String json){
        ProgressDialog progressDialog = new ProgressDialog(_context);
        progressDialog.setMessage("Please Wait");
        progressDialog.setIndeterminate(true);
        progressDialog.setCancelable(false);
        progressDialog.show();
        try{
            if(!json.isEmpty()) {
                JSONObject jsonObject = new JSONObject(json);
                if (!jsonObject.isNull("BackCheckSurveys")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("BackCheckSurveys");
                    List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(jsonArray.toString());
                    for (int i = 0; i < surveyListFromServer.size(); i++) {
                        Survey survey = surveyListFromServer.get(i);
                        addMarkers(survey.getLat(), survey.getLng(), survey);
                        System.out.println(survey.getRecordStatus());
                    }
                } else {
                    UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
                }
            }else {
                UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
            }
        } catch (JSONException e) {
            UIHelper.showError("Alert!", e.getMessage(), _context);
            AppLogger.i("Exception Rendering Surveys:",e.getMessage());
            e.printStackTrace();
        }
        if (progressDialog.isShowing()){
            progressDialog.dismiss();
        }
    }

    private void addMarkers(double lat, double lng, Survey survey){
        MarkerOptions markerOptions = null;
        Drawable vectorDrawable;
        if (survey.getRecordStatus().equalsIgnoreCase("pending")) {
            ;

//            vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
//            BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);

            //  Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.baseline_pin_drop_24);
            // Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 32, 32, false);
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .title("Pending")
                    // .icon(vectorMarker);
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
            // .icon(BitmapDescriptorFactory.fromBitmap(vectorMarker));
        } else if (survey.getRecordStatus().equalsIgnoreCase("Fail")) {
//            vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
//            BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);

            // Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.baseline_pin_drop_24);
            // Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 32, 32, false);
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_YELLOW));

            //.icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
        } else if (survey.getRecordStatus().equalsIgnoreCase("Pass")) {
            // BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
//            vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
//            BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);


            //  Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.baseline_pin_drop_24);
            // Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 32, 32, false);
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
            // .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
        } else if (survey.getRecordStatus().equalsIgnoreCase("Reject")) {
            // BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED);
//            vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
//            BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);

            // Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.baseline_pin_drop_24);
            //Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 32, 32, false);
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            //.icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
        } else if (survey.getRecordStatus().equalsIgnoreCase("Redone")) {
            //BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_);
            vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
            BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);

            //    Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.baseline_pin_drop_24);
            //  Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 32, 32, false);
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(vectorMarker);
            // .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
        } else if (survey.getRecordStatus().equalsIgnoreCase("undelete")) {
            //vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
            // BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);

            //Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.baseline_pin_drop_24);
            // Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 32, 32, false);
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET));
            //.icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
        }

//        if(survey.getRecordStatus().equalsIgnoreCase("pending")){
//            Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.blue_marker);
//            Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 84, 84, false);
//            markerOptions = new MarkerOptions()
//                    .position(new LatLng(lat,lng))
//                    .title("Pending")
//                    .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
//        }
//        else if(survey.getRecordStatus().equalsIgnoreCase("Fail")){
//            Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.yellow_marker);
//            Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 84, 84, false);
//            markerOptions = new MarkerOptions()
//                    .position(new LatLng(lat,lng))
//                    .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
//        } else if (survey.getRecordStatus().equalsIgnoreCase("Pass")) {
//            Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.green_marker);
//            Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 84, 84, false);
//            markerOptions = new MarkerOptions()
//                    .position(new LatLng(lat,lng))
//                    .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
//        } else if (survey.getRecordStatus().equalsIgnoreCase("Reject")) {
//            Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.red_marker);
//            Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 84, 84, false);
//            markerOptions = new MarkerOptions()
//                    .position(new LatLng(lat,lng))
//                    .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
//        } else if (survey.getRecordStatus().equalsIgnoreCase("Redone")) {
//            Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.black_marker);
//            Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 84, 84, false);
//            markerOptions = new MarkerOptions()
//                    .position(new LatLng(lat,lng))
//                    .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
//        } else if (survey.getRecordStatus().equalsIgnoreCase("undelete")) {
//            Bitmap bitmapIcon = BitmapFactory.decodeResource(getResources(), R.drawable.purple_marker);
//            Bitmap scaledIcon = Bitmap.createScaledBitmap(bitmapIcon, 84, 84, false);
//            markerOptions = new MarkerOptions()
//                    .position(new LatLng(lat,lng))
//                    .icon(BitmapDescriptorFactory.fromBitmap(scaledIcon));
//        }
        Marker marker1 = googleMap.addMarker(markerOptions);
        marker1.setTag(survey);
        googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                Survey survey1 = (Survey) marker.getTag();
                if(survey1 != null ){
                    List<DisplayMeta> displayMetaList = survey1.getDisplayMeta();
//                    DisplayMeta displayMeta = displayMetaList.get(0);
//                    String displayLabel = displayMeta.getDisplayLabel();
//                    String displayValue = displayMeta.getDispalyValue();
                    String alertMessage = "Survey Code:"+survey1.getResponseCode()+"\n"+
                            "Visit Date:"+Utility.DateFormatter(survey1.getStartDateTime())+"\n"+
                            "Sub Area:"+survey1.getSubAreaName()+"\n"+
                             "Record status:"+survey1.getRecordStatus();
                    if(displayMetaList != null){
                        String dpMessage = "";
                        for (int i = 0;i<displayMetaList.size();i++ ){
                            String message = "\n"+displayMetaList.get(i).getDisplayLabel()+":"+displayMetaList.get(i).getDispalyValue();
                            dpMessage = dpMessage + message;

                        }
//                        String displayMessage = "\n"+displayMetaList.get(0).getDisplayLabel()+":"+displayMetaList.get(0).getDispalyValue()+"\n"
//                                +displayMetaList.get(1).getDisplayLabel()+":"+displayMetaList.get(1).getDispalyValue()+"\n"
//                                +displayMetaList.get(2).getDisplayLabel()+":"+displayMetaList.get(2).getDispalyValue();
                        showAlert("Survey",alertMessage+dpMessage,survey1);
                    }
                    else {
                        showAlert("Survey", alertMessage, survey1);
                    }
                }
                return false;
            }
        });

    }
    private BitmapDescriptor getBitmapDescriptorFromVector(Drawable vectorDrawable){
        int width = vectorDrawable.getIntrinsicWidth();
        int height = vectorDrawable.getIntrinsicHeight();
        vectorDrawable.setBounds(0, 0, width, height);

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }
    private void showAlert(String title, String message, Survey survey) {
        AlertDialog.Builder builder = new AlertDialog.Builder(_context);
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
//                        getQuestionnaire(survey);
                        if (runByBackCheckQuestionnaire){
                            getBackCheckQuestionnaire(survey);
                        } else {
                            getQuestionnaire(survey);
                        }

//                        getBackCheckQuestionnaire(survey);
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                })
                .setNeutralButton("Open Map", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        openLocation(survey.getLat(), survey.getLng());
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void openLocation(double latitude, double longitude) {
        // Format coordinates into Google Maps URI
        String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f", latitude, longitude, latitude, longitude);
        Uri gmmIntentUri = Uri.parse(uri);

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        // Check if Google Maps is installed
        if (mapIntent.resolveActivity(_context.getPackageManager()) != null) {
            _context.startActivity(mapIntent);
        } else {
            Toast.makeText(_context, "Google Maps not installed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void getBackCheckQuestionnaire(Survey survey){
        if (Utility.isNetworkAvailable(_context)){
            ProgressDialog progressDialog = new ProgressDialog(_context);
            progressDialog.setMessage("Getting Back Check Questionnaire");
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.show();
            RequestQueue requestQueue = Volley.newRequestQueue(_context);
            String url = getString(R.string.baseURL_mobile)+getString(R.string.apiGetBackcheckQuestionnaireByProjectId) + "/" + project.getId();
            Log.d("Url", url);
            AppLogger.i("URL", url);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    progressDialog.dismiss();
                    Log.d("Response:", response);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONObject questionnaireObject = jsonObject.getJSONObject("backCheckQuestionnaire");
                        Intent intent = new Intent(_context, ActivitySurvey.class);

                        BackCheckSurvey backCheckSurvey = getSurveyParameters();
                        backCheckSurvey.setQnrJSON(questionnaireObject.getJSONObject("questionnaireJSON").toString());
                        intent.putExtra("project", project);
                        intent.putExtra("survey", survey);
                        intent.putExtra("region", region);
                        backCheckSurvey.setResponseCode(survey.getResponseCode());
//                i.putExtra("backCheckSurvey", backCheckSurvey);
                        //saving backCheckSurvey in keyValueDB to stop parcel exception
                        Gson gson = new Gson();
                        keyValueDB.save("backCheckSurveyObject", gson.toJson(backCheckSurvey));
                        _context.startActivity(intent);
                    } catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    Log.e("Error:", error.getMessage());
                }
            });
            requestQueue.add(stringRequest);
        }
    }

    private void getQuestionnaire(Survey survey){

        if(Utility.isNetworkAvailable(_context)){
            ProgressDialog progressDialog = new ProgressDialog(_context);
            progressDialog.setMessage("Getting Data");
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.show();
            RequestQueue requestQueue = Volley.newRequestQueue(_context);
            String url = getString(R.string.baseURL_mobile)+"getSimpleSurveyAnswerJSONV2/"+survey.getId();
            Log.i("Url",url);
            AppLogger.i("Get Questionnaire:",url);


            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    progressDialog.dismiss();
                    sendDataToWebview(response,survey);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    UIHelper.showError("Alert!", "No Back Check Questionnaire Available", _context);
                    AppLogger.i("Exception getting Questionnaire:",error.getMessage());
                }
            });
            requestQueue.add(stringRequest);
        }
    }

    //Parcel size Exception while sending intent
    private void sendDataToWebview(String json, Survey survey){
        this._survey = survey;
        try{
            JSONObject jsonObject = new JSONObject(json);
            if(!jsonObject.isNull("answerJson") && !jsonObject.isNull("questionnairJson")){
                String answerJson = jsonObject.getJSONObject("answerJson").toString();
                String questionnaireJson = jsonObject.getJSONObject("questionnairJson").toString();
                BackCheckSurvey backCheckSurvey = getSurveyParameters();

                backCheckSurvey.setResponseCode(survey.getResponseCode());
                backCheckSurvey.setAnswerJSON(answerJson);
                backCheckSurvey.setQnrJSON(questionnaireJson);

                Intent i = new Intent(_context, ActivitySurvey.class);
                i.putExtra("project", project);
                i.putExtra("survey", _survey);
                i.putExtra("region", region);
//                i.putExtra("backCheckSurvey", backCheckSurvey);
                //saving backCheckSurvey in keyValueDB to stop parcel exception
                Gson gson = new Gson();
                keyValueDB.save("backCheckSurveyObject", gson.toJson(backCheckSurvey));
                startActivity(i);
            }
        } catch (JSONException e) {
            UIHelper.showError("Error","No Questionnaire Available",_context);
        }
    }


    private BackCheckSurvey getSurveyParameters()
    {
        BackCheckSurvey backCheckSurvey = new BackCheckSurvey();
        backCheckSurvey.setProjectId(project.getId());
        backCheckSurvey.setUserId(user.getId());
        backCheckSurvey.setCountryId(region.getCountryId());
        backCheckSurvey.setStateId(region.getStateId());
        backCheckSurvey.setCityId(region.getCityId());
        backCheckSurvey.setSuperAreaId(region.getSuperAreaId());
        backCheckSurvey.setAreaId(region.getAreaId());
        backCheckSurvey.setSubAreaId(region.getId());
        backCheckSurvey.setSubAreaName(region.getName());
        backCheckSurvey.setStartTime(Utility.getCurrentDateTime());
        backCheckSurvey.setVisitMonth(waveName);
        return backCheckSurvey;
    }

}
