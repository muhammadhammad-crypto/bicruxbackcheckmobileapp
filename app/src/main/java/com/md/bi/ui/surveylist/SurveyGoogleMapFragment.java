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
import com.android.volley.toolbox.JsonObjectRequest;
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
import com.md.bi.ActivityShopProfile;
import com.md.bi.ActivitySurvey;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Coordinates;
import com.md.bi.Model.DisplayMeta;
import com.md.bi.Model.KML;
import com.md.bi.Model.Project;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.Model.Wave;
import com.md.bi.NewActivitySurveyList;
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

public class SurveyGoogleMapFragment extends Fragment implements OnMapReadyCallback {

    private Context _context;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationCallback locationCallback;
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

    // Store polygon coordinates (kept for visual drawing purposes if needed)
    private List<LatLng> polygonBoundary = new ArrayList<>();
    int interviewerId;
    String selectedDate;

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
            interviewerId = (Integer) args.getSerializable("interviewerId");
            selectedDate = (String) args.getSerializable("date");
        }
        return inflater.inflate(R.layout.fragment_google_map, container, false);
    }
    private boolean isLocationInsidePolygon(double latitude, double longitude, List<LatLng> polygon) {
        if (polygon == null || polygon.isEmpty()) {
            return true;
        }
        int intersectCount = 0;
        for (int i = 0; i < polygon.size() - 1; i++) {
            LatLng vertex1 = polygon.get(i);
            LatLng vertex2 = polygon.get(i + 1);
            if (rayCastIntersect(latitude, longitude, vertex1, vertex2)) {
                intersectCount++;
            }
        }
        if (polygon.size() > 2) {
            LatLng vertex1 = polygon.get(polygon.size() - 1);
            LatLng vertex2 = polygon.get(0);
            if (rayCastIntersect(latitude, longitude, vertex1, vertex2)) {
                intersectCount++;
            }
        }
        return (intersectCount % 2) == 1;
    }
    private boolean rayCastIntersect(double pointLat, double pointLng, LatLng vertex1, LatLng vertex2) {
        double lat1 = vertex1.latitude;
        double lng1 = vertex1.longitude;
        double lat2 = vertex2.latitude;
        double lng2 = vertex2.longitude;
        if ((lng1 > pointLng) == (lng2 > pointLng)) {
            return false;
        }
        double slope = (pointLat - lat1) * (lng2 - lng1) - (lat2 - lat1) * (pointLng - lng1);
        return (lng2 > lng1) ? (slope > 0) : (slope < 0);
    }
    private void showBoundaryAlert() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Out of Boundary")
                .setMessage("Sorry, you are out of boundary. You must be inside the designated area to proceed.")
                .setPositiveButton("Back", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setCancelable(false);
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext());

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
        drawBoundary();

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            startLocationUpdates();
            // Call API V2
            if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit))) {
                getShopsFromServer();
            } else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey))) {
                getSurveysFromServer();
            }


            FusedLocationProviderClient fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext());
            fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(currentLatLng, 15);
                    googleMap.moveCamera(cameraUpdate);
                }
            });
        }

        // Draw Polygon
        if (region.getCordinates() != null) {
            KML kml = KML.getKML(region.getCordinates());
            if (kml.getBoundariesSet() != null && !kml.getBoundariesSet().isEmpty()) {
                List<LatLng> latLngList = new ArrayList<>();
                LatLngBounds.Builder latLngBounds = LatLngBounds.builder();
                for (int i = 0; i < kml.getBoundariesSet().get(0).getCoordinates().size(); i++) {
                    Coordinates coordinates = kml.getBoundariesSet().get(0).getCoordinates().get(i);
                    LatLng latLng = new LatLng(coordinates.getLat(), coordinates.getLng());
                    latLngList.add(latLng);
                    polygonBoundary.add(latLng);
                    latLngBounds.include(latLng);
                }
                if(!latLngList.isEmpty()) {
                    latLngBounds.build();
                    Polyline polyline = googleMap.addPolyline(new PolylineOptions().addAll(latLngList));
                    polyline.setEndCap(new RoundCap());
                    polyline.setWidth(POLYLINE_STROKE_WIDTH_PX);
                    polyline.setColor(COLOR_BLACK_ARGB);
                    polyline.setJointType(JointType.ROUND);
                }
            }
        }

        googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    UIHelper.showError("Permission", "Location permission is required to verify boundary.", requireContext());
                    return false;
                }
                fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location != null) {
                        double currentLat = location.getLatitude();
                        double currentLng = location.getLongitude();
                        if (!isLocationInsidePolygon(currentLat, currentLng, polygonBoundary)) {
                            showBoundaryAlert();
                        } else {
                            Object tag = marker.getTag();
                            if (tag instanceof Survey) {
                                Survey survey1 = (Survey) tag;
                                List<DisplayMeta> displayMetaList = survey1.getDisplayMeta();
                                String alertMessage = "Survey Code:" + survey1.getResponseCode() + "\n" +
                                        "Visit Date:" + Utility.DateFormatter(survey1.getStartDateTime()) + "\n" +
                                        "Sub Area:" + survey1.getSubAreaName() + "\n" +
                                        "Record status:" + survey1.getRecordStatus();
                                if (displayMetaList != null) {
                                    String dpMessage = "";
                                    for (int i = 0; i < displayMetaList.size(); i++) {
                                        String message = "\n" + displayMetaList.get(i).getDisplayLabel() + ":" + displayMetaList.get(i).getDispalyValue();
                                        dpMessage = dpMessage + message;
                                    }
                                    showAlert("Survey", alertMessage + dpMessage, survey1);
                                } else {
                                    showAlert("Survey", alertMessage, survey1);
                                }
                            } else if (tag instanceof Shop) {
                                Shop shop1 = (Shop) tag;
                                List<DisplayMeta> displayMetaList = shop1.getDisplayMeta();
                                String alertMessage = "Shop Code:" + shop1.getShopCode() + "\n" +
                                        "Visit Date:" + Utility.DateFormatter(shop1.getStartDateTime()) + "\n" +
                                        "Sub Area:" + shop1.getSubAreaName() + "\n" +
                                        "Record status:" + shop1.getRecordStatus();
                                if (displayMetaList != null) {
                                    String dpMessage = "";
                                    for (int i = 0; i < displayMetaList.size(); i++) {
                                        String message = "\n" + displayMetaList.get(i).getDisplayLabel() + ":" + displayMetaList.get(i).getDispalyValue();
                                        dpMessage = dpMessage + message;
                                    }
                                    showAlert("Shop Audit", alertMessage + dpMessage, shop1);
                                } else {
                                    showAlert("Shop Audit", alertMessage, shop1);
                                }
                            }
                        }
                    } else {
                        Toast.makeText(requireContext(), "Unable to get current location. Please ensure GPS is enabled.", Toast.LENGTH_LONG).show();

                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Location Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

                return true;
            }
        });
    }

    private void getUser() {
        user = User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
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

        if (ActivityCompat.checkSelfPermission(_context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(_context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
            case 1: this.id = region.getCountryId(); break;
            case 2: this.id = region.getStateId(); break;
            case 3: this.id = region.getCityId(); break;
            case 4: this.id = region.getSuperAreaId(); break;
            case 5: this.id = region.getAreaId(); break;
            case 6: this.id = region.getId(); break;
        }
    }

    // --- API Call (V2 POST) ---

    public void getShopsFromServer() {
            if(Utility.isNetworkAvailable(_context)){
                ProgressDialog progressDialog = new ProgressDialog(_context);
                progressDialog.setMessage("Getting Shops");
                progressDialog.setIndeterminate(true);
                progressDialog.setCancelable(false);
                progressDialog.show();
                RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
                validateID();

                String url = getString(R.string.baseURL_mobile)+ "getRetailAuditResponsesForBackCheck"+ "/" + region.getId() + "/" + project.getId() + "/" + waveName;

                Log.i("Url", url);
                AppLogger.i("Getting Shops",url);

                JSONObject parameters = new JSONObject();
                try {
                    parameters.put("regionId", id);
                    parameters.put("projectId", project.getId());
                    parameters.put("visitMonth", waveName);
//                    parameters.put("level", region.getLevel());
//                    parameters.put("surveyDate", selectedDate);
//                    parameters.put("userId", interviewerId);
                } catch (JSONException e){
                    e.printStackTrace();
                }
                JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, parameters, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("com.md.hammad","shops :"+response.toString());
                        progressDialog.dismiss();
                        renderShopList(response.toString());
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();

                        String statusCode = "0";
                        String responseBody = "";
                        String errorMessage = error.getMessage() != null ? error.getMessage() : "No error message";

                        // Extract status code and body if network response is available
                        if (error.networkResponse != null) {
                            statusCode = String.valueOf(error.networkResponse.statusCode);
                            try {
                                responseBody = new String(error.networkResponse.data, "UTF-8");
                            } catch (Exception e) {
                                AppLogger.e("ErrorParsingBody", e.getMessage());
                            }
                        }

                        // Log detailed info
                        AppLogger.e("ExceptionGettingShops",
                                "Status: " + statusCode +
                                        ", Body: " + responseBody +
                                        ", Message: " + errorMessage);

                        // Show refined error to user
                        UIHelper.showError("Alert!", "No Shops Available\n" +
                                "Code: " + statusCode, _context);
                    }

                });
                requestQueue.add(jsonObjectRequest);
            } else {
                UIHelper.showError("Alert","Please Check Internet Connection",_context);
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

            String url = getString(R.string.baseURL_mobile)+ "getSimpleSurveyResponsesForBackCheckV2";

            Log.i("Url", url);
            AppLogger.i("Getting Surveys",url);

            JSONObject parameters = new JSONObject();
            try {
                parameters.put("regionId", id);
                parameters.put("projectId", project.getId());
                parameters.put("visitMonth", waveName);
                parameters.put("level", region.getLevel());
                parameters.put("surveyDate", selectedDate);
                parameters.put("userId", interviewerId);
            } catch (JSONException e){
                e.printStackTrace();
            }

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, parameters, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    progressDialog.dismiss();
                    renderSurveyList(response.toString());
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    UIHelper.showError("Alert!", "No Survey Available"+error.getMessage(), _context);
                    AppLogger.i("Exception Getting Surveys",error.getMessage());
                }
            });
            requestQueue.add(jsonObjectRequest);
        } else {
            UIHelper.showError("Alert","Please Check Internet Connection",_context);
        }
    }

    // --- JSON Parsing (Handle Array vs Object) ---

    private void renderShopList(String json) {
        try {
            if (json != null && !json.isEmpty()) {
                JSONObject jsonObject = new JSONObject(json);
                if (!jsonObject.isNull("BackCheckSurveys")) {
                    Object backCheckShops = jsonObject.get("BackCheckSurveys");
                    if (googleMap != null) {
                        googleMap.clear(); // Clear old markers
                        drawBoundary();
                    }
                    // CASE 1: Standard List (JSONArray)
                    if (backCheckShops instanceof JSONArray) {
                        JSONArray jsonArray = (JSONArray) backCheckShops;
                        ArrayList<Shop> shopListFromServer = Shop.ConvertToShopList(jsonArray.toString());
Log.d("com.md.hammad",shopListFromServer.toString());
                        if (getActivity() instanceof NewActivitySurveyList) {
                            ((NewActivitySurveyList) getActivity()).updateSurveyCount(shopListFromServer.size());
                        }

                        for (Shop shop : shopListFromServer) {
                            addMarkers(shop.getLat(), shop.getLng(), shop);
                        }
                    } else if (backCheckShops instanceof JSONObject) {
                        JSONObject messageObject = (JSONObject) backCheckShops;

                        // Show Alert instead of Toast for message
                        if (messageObject.has("message")) {
                            String msg = messageObject.getString("message");
                            UIHelper.showError("Alert!", msg, _context);
                        } else {
                            // Fallback if no message found
                            UIHelper.showError("Alert!", "No Shops Available for BackCheck", _context);
                        }

                        // Extract data if it exists within the object
                        if (messageObject.has("data") && !messageObject.isNull("data")) {
                            JSONArray dataArray = messageObject.getJSONArray("data");
                            if (dataArray.length() > 0) {
                                List<Shop> shopListFromServer = Shop.ConvertToShopList(dataArray.toString());

                                if (getActivity() instanceof NewActivitySurveyList) {
                                    ((NewActivitySurveyList) getActivity()).updateSurveyCount(shopListFromServer.size());
                                }

                                for (Shop shop : shopListFromServer) {
                                    addMarkers(shop.getLat(), shop.getLng(), shop);
                                }
                            }
                        }
                    }
                } else {
                    UIHelper.showError("Alert!", "No Shops Available for BackCheck", _context);
                }
            } else {
                UIHelper.showError("Alert!", "No Shops Available for BackCheck", _context);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    private void renderSurveyList(String json) {
        try {
            if (json != null && !json.isEmpty()) {
                JSONObject jsonObject = new JSONObject(json);
                if (!jsonObject.isNull("BackCheckSurveys")) {
                    Object backCheckSurveys = jsonObject.get("BackCheckSurveys");

                    if (googleMap != null) {
                        googleMap.clear(); // Clear old markers
                        drawBoundary();
                    }

                    // CASE 1: Standard List (JSONArray)
                    if (backCheckSurveys instanceof JSONArray) {
                        JSONArray jsonArray = (JSONArray) backCheckSurveys;
                        List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(jsonArray.toString());

                        if (getActivity() instanceof NewActivitySurveyList) {
                            ((NewActivitySurveyList) getActivity()).updateSurveyCount(surveyListFromServer.size());
                        }

                        for (Survey survey : surveyListFromServer) {
                            addMarkers(survey.getLat(), survey.getLng(), survey);
                        }
                    }
                    // CASE 2: Message Object (JSONObject) - e.g., "Batch complete"
                    else if (backCheckSurveys instanceof JSONObject) {
                        JSONObject messageObject = (JSONObject) backCheckSurveys;

                        // Show Alert instead of Toast for message
                        if (messageObject.has("message")) {
                            String msg = messageObject.getString("message");
                            UIHelper.showError("Alert!", msg, _context);
                        } else {
                            // Fallback if no message found
                            UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
                        }

                        // Extract data if it exists within the object
                        if (messageObject.has("data") && !messageObject.isNull("data")) {
                            JSONArray dataArray = messageObject.getJSONArray("data");
                            if (dataArray.length() > 0) {
                                List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(dataArray.toString());

                                if (getActivity() instanceof NewActivitySurveyList) {
                                    ((NewActivitySurveyList) getActivity()).updateSurveyCount(surveyListFromServer.size());
                                }


                                for (Survey survey : surveyListFromServer) {
                                    addMarkers(survey.getLat(), survey.getLng(), survey);
                                }
                            }
                        }
                    }
                } else {
                    UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
                }
            } else {
                UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
            }
        } catch (JSONException e) {
            UIHelper.showError("Alert!", e.getMessage(), _context);
            AppLogger.i("Exception Rendering Surveys:", e.getMessage());
            e.printStackTrace();
        }
    }

    private void addMarkers(double lat, double lng, Survey survey){
        MarkerOptions markerOptions = null;
        Drawable vectorDrawable;

        if (runByBackCheckQuestionnaire) {
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        } else {
            if (survey.getRecordStatus().equalsIgnoreCase("pending")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .title("Pending")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
            } else if (survey.getRecordStatus().equalsIgnoreCase("Fail")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_YELLOW));
            } else if (survey.getRecordStatus().equalsIgnoreCase("Pass")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
            } else if (survey.getRecordStatus().equalsIgnoreCase("Reject")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            } else if (survey.getRecordStatus().equalsIgnoreCase("Redone")) {
                vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
                BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(vectorMarker);
            } else if (survey.getRecordStatus().equalsIgnoreCase("undelete")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET));
            }
        }

        if (markerOptions != null) {
            Marker marker1 = googleMap.addMarker(markerOptions);
            marker1.setTag(survey);
        }
    }

    private void addMarkers(double lat, double lng, Shop shop){
        MarkerOptions markerOptions = null;
        Drawable vectorDrawable;

        if (runByBackCheckQuestionnaire) {
            markerOptions = new MarkerOptions()
                    .position(new LatLng(lat, lng))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        } else {
            if (shop.getRecordStatus().equalsIgnoreCase("pending")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .title("Pending")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
            } else if (shop.getRecordStatus().equalsIgnoreCase("Fail")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_YELLOW));
            } else if (shop.getRecordStatus().equalsIgnoreCase("Pass")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
            } else if (shop.getRecordStatus().equalsIgnoreCase("Reject")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            } else if (shop.getRecordStatus().equalsIgnoreCase("Redone")) {
                vectorDrawable = getResources().getDrawable(R.drawable.baseline_pin_drop_24);
                BitmapDescriptor vectorMarker = getBitmapDescriptorFromVector(vectorDrawable);
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(vectorMarker);
            } else if (shop.getRecordStatus().equalsIgnoreCase("undelete")) {
                markerOptions = new MarkerOptions()
                        .position(new LatLng(lat, lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET));
            }
        }

        if (markerOptions != null) {
            Marker marker1 = googleMap.addMarker(markerOptions);
            marker1.setTag(shop);
        }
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
                        if (runByBackCheckQuestionnaire){
                            getBackCheckQuestionnaire(survey);
                        } else {
                            getQuestionnaire(survey);
                        }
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

    private void showAlert(String title, String message, Shop shop) {
        AlertDialog.Builder builder = new AlertDialog.Builder(_context);
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("Audit Shop", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        BackCheckRetailAudit backCheckRetailAudit = getShopsParameters();
                        backCheckRetailAudit.setShopCode(shop.getShopCode());
                        Intent i = new Intent(_context, ActivityShopProfile.class);
                        i.putExtra("project", project);
                        i.putExtra("shop", shop);
                        i.putExtra("region", region);
                        i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
                        _context.startActivity(i);
                    }
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Open Map", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        openLocation(shop.getLat(), shop.getLng());
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private BackCheckRetailAudit getShopsParameters() {
        BackCheckRetailAudit backCheckRetailAudit = new BackCheckRetailAudit();
        backCheckRetailAudit.setProjectId(project.getId());
        backCheckRetailAudit.setUserId(user.getId());
        backCheckRetailAudit.setCountryId(region.getCountryId());
        backCheckRetailAudit.setStateId(region.getStateId());
        backCheckRetailAudit.setCityId(region.getCityId());
        backCheckRetailAudit.setSuperAreaId(region.getSuperAreaId());
        backCheckRetailAudit.setAreaId(region.getAreaId());
        backCheckRetailAudit.setSubAreaId(region.getId());
        backCheckRetailAudit.setSubAreaName(region.getName());
        backCheckRetailAudit.setStartTime(Utility.getCurrentDateTime());
        backCheckRetailAudit.setVisitMonth(waveName);
        return backCheckRetailAudit;
    }

    private void openLocation(double latitude, double longitude) {
        String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f", latitude, longitude, latitude, longitude);
        Uri gmmIntentUri = Uri.parse(uri);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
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
                Gson gson = new Gson();
                keyValueDB.save("backCheckSurveyObject", gson.toJson(backCheckSurvey));
                startActivity(i);
            }
        } catch (JSONException e) {
            UIHelper.showError("Error","No Questionnaire Available",_context);
        }
    }

    private BackCheckSurvey getSurveyParameters() {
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


    // Add this method
    private void drawBoundary() {
        if (region.getCordinates() != null) {
            KML kml = KML.getKML(region.getCordinates());
            if (kml.getBoundariesSet() != null && !kml.getBoundariesSet().isEmpty()) {
                List<LatLng> latLngList = new ArrayList<>();
                polygonBoundary.clear(); // clear old boundary data too
                for (int i = 0; i < kml.getBoundariesSet().get(0).getCoordinates().size(); i++) {
                    Coordinates coordinates = kml.getBoundariesSet().get(0).getCoordinates().get(i);
                    LatLng latLng = new LatLng(coordinates.getLat(), coordinates.getLng());
                    latLngList.add(latLng);
                    polygonBoundary.add(latLng);
                }
                if (!latLngList.isEmpty()) {
                    Polyline polyline = googleMap.addPolyline(new PolylineOptions().addAll(latLngList));
                    polyline.setEndCap(new RoundCap());
                    polyline.setWidth(POLYLINE_STROKE_WIDTH_PX);
                    polyline.setColor(COLOR_BLACK_ARGB);
                    polyline.setJointType(JointType.ROUND);
                }
            }
        }
    }
}