package com.md.bi.ui.surveylist;

import static com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_AZURE;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.md.bi.ActivitySurvey;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.DisplayMeta;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.R;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class SurveyGoogleMapFragment extends Fragment implements OnMapReadyCallback {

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
//            getSurveysFromServer();
        }
        return inflater.inflate(R.layout.fragment_google_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(getContext());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.google_map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;
        if(ActivityCompat.checkSelfPermission(requireContext(),Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            googleMap.setMyLocationEnabled(true);
            startLocationUpdates();
            getSurveysFromServer();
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

    private void getSurveysFromServer(){
        if(Utility.isNetworkAvailable(_context)){
            ProgressDialog progressDialog = new ProgressDialog(_context);
            progressDialog.setMessage("Getting Surveys");
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.show();
            RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
            String url = getString(R.string.baseURL_mobile)+getString(R.string.apiGetSurveySimpleResponsesForBackCheck)+"/"+region.getId()+"/"+project.getId()+"/"+waveName;
            Log.i("Url", url);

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
                    UIHelper.showError("Alert!", "No Survey Available", _context);
                }
            });
            requestQueue.add(stringRequest);
        }else{
            UIHelper.showError("Alert","Please Check Internet Connection",_context);
        }
    }

    private void renderSurveyList(String json){
        try{
            if(!json.isEmpty()) {
                JSONObject jsonObject = new JSONObject(json);
                if (!jsonObject.isNull("BackCheckSurveys")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("BackCheckSurveys");
                    List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(jsonArray.toString());
                    for (int i = 0; i < surveyListFromServer.size(); i++) {
                        Survey survey = surveyListFromServer.get(i);
                        addMarkers(survey.getLat(), survey.getLng(), survey);
                    }
                } else {
                    UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
                }
            }else {
                UIHelper.showError("Alert!", "No Surveys Available for BackCheck", _context);
            }
        } catch (JSONException e) {
            UIHelper.showError("Alert!", e.getMessage(), _context);
            e.printStackTrace();
        }
    }

    private void addMarkers(double lat, double lng, Survey survey){
        MarkerOptions markerOptions = new MarkerOptions()
                .position(new LatLng(lat,lng))
                .icon(BitmapDescriptorFactory.defaultMarker(HUE_AZURE));
        Marker marker1 = googleMap.addMarker(markerOptions);
        marker1.setTag(survey);
        googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                Survey survey1 = (Survey) marker.getTag();
                if(survey1 != null ){
//                    List<DisplayMeta> displayMetaList = survey.getDisplayMeta();
//                    DisplayMeta displayMeta = displayMetaList.get(0);
//                    String displayLabel = displayMeta.getDisplayLabel();
//                    String displayValue = displayMeta.getDispalyValue();
                    String alertMessage = "Survey Code:"+survey1.getResponseCode()+"\n"+
                            "Visit Date:"+Utility.DateFormatter(survey1.getStartDateTime())+"\n"+
                            "Sub Area:"+survey1.getSubAreaName();
                    showAlert("Survey", alertMessage,survey1);
                }
                return false;
            }
        });

    }
    private void showAlert(String title, String message, Survey survey) {
        AlertDialog.Builder builder = new AlertDialog.Builder(_context);
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        getQuestionnaire(survey);
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void getQuestionnaire(Survey survey){

        if(Utility.isNetworkAvailable(_context)){
            ProgressDialog progressDialog = new ProgressDialog(_context);
            progressDialog.setMessage("Getting Data");
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.show();
            RequestQueue requestQueue = Volley.newRequestQueue(_context);
            String url = getString(R.string.baseURL_mobile)+"getSimpleSurveyAnswerJSON/"+survey.getId();
            Log.i("Url",url);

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
                i.putExtra("backCheckSurvey", backCheckSurvey);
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
