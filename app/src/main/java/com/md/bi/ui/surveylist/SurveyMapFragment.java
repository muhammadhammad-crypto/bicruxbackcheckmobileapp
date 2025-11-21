package com.md.bi.ui.surveylist;

import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.work.impl.model.Preference;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.md.bi.ActivitySurvey;
import com.md.bi.ActivitySurveyList;
//import com.md.bi.Manifest;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.NewActivitySurveyList;
import com.md.bi.R;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.ItemizedIconOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.OverlayItem;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import org.slf4j.helpers.Util;

import java.util.ArrayList;
import java.util.List;

public class SurveyMapFragment extends Fragment implements LocationListener{
    private MapView mapView;
    private MapController mapController;
    private MyLocationNewOverlay myLocationNewOverlay;
    private LocationManager locationManager;
    Context _context;
    Project project;
    SubArea region;
    String waveName;
    String REQUEST_SURVEYS = "survey";
    String REQUEST_BACK_CHECK_QUESTIONNAIRE="AnswerJson";
    String REQUEST_QUESTIONNAIRE ="questionnaire";

    List<String> questionnareList = new ArrayList<>();

    KeyValueDB keyValueDB;
    User user;
    Survey _survey;


    public SurveyMapFragment(NewActivitySurveyList newActivitySurveyList) {
        _context = newActivitySurveyList;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        keyValueDB = new KeyValueDB(_context.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        getUser();
        Bundle args = getArguments();
        if (args != null) {
            project = (Project) args.getSerializable("project");
            region = (SubArea) args.getSerializable("region");
            waveName = args.getString("wave");

            System.out.println(project.getId());
            System.out.println(region.getAreaId());
            System.out.println(waveName);
        }

        Configuration.getInstance().load(getContext(), PreferenceManager.getDefaultSharedPreferences(getContext()));
        View rootView = inflater.inflate(R.layout.survey_map_fragment, container, false);
        FrameLayout mapContainer = rootView.findViewById(R.id.mapContainer);
        mapView = new MapView(getContext());
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);
        locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
        if(ActivityCompat.checkSelfPermission(getContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            && ActivityCompat.checkSelfPermission(getContext(), android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0,0, (LocationListener) this);
        }
        myLocationNewOverlay = new MyLocationNewOverlay(mapView);
        mapView.getOverlays().add(myLocationNewOverlay);
        mapContainer.addView(mapView);
        MapController mapController = (MapController) mapView.getController();
        mapController.setZoom(11.0);

        //addMarker(51.6555, 10.0077, "test");
        getSurveysFromServer();

        return rootView;

    }

    private void getUser()
    {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }

    private void addMarker(double latitude, double longitude, String title, Survey survey) {
//        if (mapView != null) {
//            Marker marker = new Marker(mapView);
//            marker.setPosition(new GeoPoint(latitude, longitude));
//            marker.setTitle(title); // Optional: Set a title for the marker
//            marker.setIcon(getResources().getDrawable());
//            mapView.getOverlays().add(marker);
//            mapView.invalidate(); // Refresh the map to show the marker
//
//        }
        ArrayList<OverlayItem> items = new ArrayList<>();
        OverlayItem marker = new OverlayItem(title, null, new GeoPoint(latitude, longitude));
        items.add(marker);


        ItemizedIconOverlay<OverlayItem> overlay = new ItemizedIconOverlay<>(
                items,
                new ItemizedIconOverlay.OnItemGestureListener<OverlayItem>() {
                    @Override
                    public boolean onItemSingleTapUp(int index, OverlayItem item) {
                        // Handle marker click event
                        _survey = survey;
                        //getQuestionnarie();
                        String alertMessage = "Survey Code:"+survey.getResponseCode()+"\n"+
                                "Visit Date:"+Utility.DateFormatter(survey.getStartDateTime())+"\n"+
                                "Sub Area:"+survey.getSubAreaName();

//                        System.out.println(survey.getDisplayMeta());
                        AlertDialog.Builder builder = new AlertDialog.Builder(_context);
                        builder.setTitle("Are you sure to want to go into survey details");
                        builder.setMessage(alertMessage);
                        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getBackCheckQuestionnaire(_survey.getId());
                            }
                        });
                        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        });
                        builder.setCancelable(false);
                        AlertDialog dialog = builder.create();
                        dialog.show();
                        return true;
                    }

                    @Override
                    public boolean onItemLongPress(int index, OverlayItem item) {
                        // Handle long press event

                        return false;
                    }
                },
                _context.getApplicationContext()
        );


        mapView.getOverlays().add(overlay);
        mapView.invalidate();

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

    private void getSurveysFromServer() {
        if (Utility.isNetworkAvailable(_context)) {
            String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetSurveySimpleResponsesForBackCheck) + "/" + region.getId() + "/" + project.getId() + "/" + waveName;
            Log.i("Url", url);
            new AsyncHandler(REQUEST_SURVEYS).execute(url);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", _context);
        }

    }
    private void getBackCheckQuestionnaire(long surveyId){
        if(Utility.isNetworkAvailable(_context)){
            //String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetBackcheckQuestionnaireByProjectId) +"/" + project.getId();

            String url = getString(R.string.baseURL_mobile)+"getSimpleSurveyAnswerJSONV2/"+surveyId;
//            String url = "http://167.71.76.48:6050/api/v1/getSimpleSurveyAnswerJSON/103815";
                    //"http://54.179.225.22:6050/api/v1/getSimpleSurveyAnswerJSON/"+id;
            Log.i("Url", url);

            new AsyncHandler(REQUEST_BACK_CHECK_QUESTIONNAIRE).execute(url);
        }
        else {
            UIHelper.showError("Alert!", "Please check Internet connection", _context);
        }
    }
    private void getQuestionnarie(){
        if(Utility.isNetworkAvailable(_context)){
            String url = "http://54.179.225.22:6050/api/v1/getProjectSectionByUser/"+user.getId()+"/"+project.getId();
            Log.i("Url", url);

            new AsyncHandler(REQUEST_QUESTIONNAIRE).execute(url);
        }
        else {
            UIHelper.showError("Alert!", "Please check Internet connection", _context);
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        myLocationNewOverlay.enableMyLocation();
//        myLocationNewOverlay.enableFollowLocation();
//        mapView.getController().animateTo(new GeoPoint(location.getLatitude(),location.getLongitude()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if(locationManager != null){
            locationManager.removeUpdates(this);
        }
    }

    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;

        AsyncHandler(String request) {
            _request = request;
        }

        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(_context);
            if (_request.equalsIgnoreCase(REQUEST_SURVEYS)) {
                pDialog.setMessage("Getting Surveys");
            }
            else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE) ) {
                pDialog.setMessage("Getting Data");
            }
            else if(_request.equalsIgnoreCase(REQUEST_QUESTIONNAIRE)){
                pDialog.setMessage("Getting Questionnaire");
            }
            pDialog.setIndeterminate(true);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected void onPostExecute(String s) {
            if(pDialog.isShowing()){
                pDialog.dismiss();
            }
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];

           try {
               if (_request.equalsIgnoreCase(REQUEST_SURVEYS)) {
                   responseObject = new HttpHandler(url, _context).getResponse();
                   JsonParser parser = new JsonParser();
                   String retVal = parser.parse(responseObject).toString();
                   getActivity().runOnUiThread(new Runnable() {
                       @Override
                       public void run() {
                           try {

                               if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("[]")) {
                                   JSONObject jsonObject = new JSONObject(retVal);
                                   if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                       UIHelper.showError("Error", "Unable to connect with the server", _context);
                                   } else {
                                       if (!jsonObject.isNull("BackCheckSurveys")) {
                                           final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                           //keyValueDB.save("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName, json.toString());
                                           final Gson gson = new Gson();
                                           List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json.toString());
                                           //renderSurveyList(surveyListFromServer);
                                           //remove the surveylist renderer and inflate the fragment over here
                                           //System.out.println(surveyListFromServer);
                                           for(int i=0; i<surveyListFromServer.size();i++){
                                               Survey survey = surveyListFromServer.get(i);
                                               addMarker(survey.getLat(), survey.getLng(), survey.getGuid(), survey);
                                           }


                                       } else {
                                           Toast.makeText(_context, "No shop available for back check", Toast.LENGTH_SHORT).show();
                                       }
                                   }
                               } else {

                               }
                           } catch (Exception e) {
                               UIHelper.showError("Alert!", e.getMessage(), _context);
                               e.printStackTrace();
                           }
                       }
                   });
               }
               else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)) {
                   responseObject = new HttpHandler(url, _context).getResponse();
                   JsonParser parser = new JsonParser();
                   String retVal = parser.parse(responseObject).toString();
                   getActivity().runOnUiThread(new Runnable() {
                       @Override
                       public void run() {
                           try {

                               JSONObject jsonObject = new JSONObject(retVal);
                               if (jsonObject.has("status") && jsonObject.getInt("status") == 400) {
                                   UIHelper.showError("Error", "No Back Check Questionnaire Available", _context);
                               } else {
                                   if (!jsonObject.isNull("answerJson")&& !jsonObject.isNull("questionnairJson")) {
                                       String answerJSON = jsonObject.getJSONObject("answerJson").toString();
                                       String quetionnaireJson = jsonObject.getJSONObject("questionnairJson").toString();
                                       BackCheckSurvey backCheckSurvey = getSurveyParameters();
                                       backCheckSurvey.setResponseCode(_survey.getResponseCode());
                                       //getQuestionnarie();
                                       //backCheckSurvey.setQnrJSON(questionnareList.get(0));
                                       backCheckSurvey.setAnswerJSON(answerJSON);
                                       backCheckSurvey.setQnrJSON(quetionnaireJson);

                                       Intent i = new Intent(_context, ActivitySurvey.class);
                                       i.putExtra("project", project);
                                       i.putExtra("survey", _survey);
                                       i.putExtra("region", region);
                                       i.putExtra("backCheckSurvey", backCheckSurvey);
                                       startActivity(i);


                                   }
                               }



                           }
                        catch (Exception e) {
                           UIHelper.showError("Alert!", e.getMessage(), _context);
                           e.printStackTrace();
                       }
                   }
               });
               }
               else if(_request.equalsIgnoreCase(REQUEST_QUESTIONNAIRE)){
                   responseObject = new HttpHandler(url, _context).getResponse();
                   JsonParser parser = new JsonParser();
                   String retVal = parser.parse(responseObject).toString();
                   getActivity().runOnUiThread(new Runnable() {
                       @Override
                       public void run() {
                           try{
                               JSONObject jsonObject = new JSONObject(retVal);
                               if (jsonObject.has("status")&& jsonObject.getInt("status")==400){
                                   UIHelper.showError("Error", "No Back Check Questionnaire Available", _context);
                               }
                               else {
                                   if(!jsonObject.isNull("sections")){
                                       JSONArray jsonArray = jsonObject.getJSONArray("sections");
                                       System.out.println(jsonArray);
                                       for(int i=0;i<jsonArray.length();i++){
                                           JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                           String jsonString = jsonObject1.getJSONObject("questionnaire").getJSONObject("questionnaireJSON").toString();
                                           questionnareList.add(jsonString);
                                       }

                                   }
                               }
                           }catch (JSONException e){
                               UIHelper.showError("Alert!", e.getMessage(), _context);
                               e.printStackTrace();
                           }
                       }
                   });
               }
           }catch (Exception e){
               e.printStackTrace();
           }
           return responseObject;
        }
    }
}
