package com.md.bi;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.gson.JsonParser;
import com.md.bi.Model.Project;
import com.md.bi.Model.Region;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.ui.surveylist.SurveyMapFragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.helpers.Util;

import java.util.HashMap;
import java.util.Map;

public class ActivityStatus extends AppCompatActivity {
    RadioButton selectedRadioButton;
    EditText statusComment;
    String status;
    Survey survey;
    SubArea region;
    String backCheckResult;
    Project project;
    Button submitButton;
    String UPDATE_STATUS = "Uploading Status";
    String GETTING_STATUS = "Getting Status";
    static String GETTING_ROLEGROUP = "Getting RoleGroup";
    RadioGroup radioGroup;
    Map<String, String> descriptionStatusMap;
    FusedLocationProviderClient fusedLocationProviderClient;
    LocationCallback locationCallback;
    double latitude;
    double longitude;
    int roleGroup;
    User user;
    KeyValueDB keyValueDB;
    boolean runByBackCheckQuestionnaire;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);
        keyValueDB = new KeyValueDB(getSharedPreferences(getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        survey = (Survey) getIntent().getSerializableExtra("survey");
        backCheckResult = keyValueDB.getValue("backCheckResult","");
        project = (Project) getIntent().getSerializableExtra("project");
        region = (SubArea) getIntent().getSerializableExtra("region");
        getUser();
        submitButton = findViewById(R.id.submit);
        descriptionStatusMap = new HashMap<>();
        radioGroup = findViewById(R.id.radioGroup);
        statusComment = findViewById(R.id.statusComment);
        getRoleGroup();
        getStatusByProjectId();
        runByBackCheckQuestionnaire = keyValueDB.getValue("backCheckQuestionnaireFlag", "").equalsIgnoreCase("true");

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    if (location.getAccuracy() <= 20) {
                        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
                        Toast.makeText(ActivityStatus.this, "Latitude:" + location.getLatitude() + "Longitude:" + location.getLongitude() + "Accuracy:" + location.getAccuracy(), Toast.LENGTH_SHORT).show();
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                    }
                }
            }
        };

        startLocationUpdates();
//        String[] options = {"Shop Matched", "Shop not exist", "Channel not required","Picture mismatch","Information missing"};
//        for (int i=0;i<options.length;i++){
//            RadioButton radioButton = new RadioButton(this);
//            radioButton.setText(options[i]);
//            radioButton.setId(i);
//
//            radioGroup.addView(radioButton);
//        }

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                selectedRadioButton = findViewById(checkedId);
                String selectedOption = selectedRadioButton.getText().toString();
                showToast("Selected Option:" + selectedOption);

            }
        });
        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkRadioButton()) {
                    if(checkCommentValue()) {
                        System.out.println(status);
                        Toast.makeText(ActivityStatus.this, status, Toast.LENGTH_SHORT).show();
                        syncStatus();
                    }
                }
            }
        });
    }
    private void getUser()
    {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }

    private void startLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);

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
        fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);
    }

    @Override
    protected void onStop() {
        super.onStop();
        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
    }

    private void showToast(String message){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void renderRadioButton(String statusJson){
        try{

            JSONArray jsonArray = new JSONArray(statusJson);
            for (int i = 0; i < jsonArray.length();i++){
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String description = jsonObject.getString("description");
                String status = jsonObject.getString("status");
                RadioButton radioButton = new RadioButton(ActivityStatus.this);
                radioButton.setText(description);
                radioButton.setId(i);

                radioGroup.addView(radioButton);
                descriptionStatusMap.put(description,status);

            }
        } catch (JSONException jsonException) {
            jsonException.printStackTrace();
        }
    }

    private boolean checkRadioButton(){
        if(!selectedRadioButton.getText().toString().isEmpty()){
            String selected = selectedRadioButton.getText().toString();
//            if(selected.equalsIgnoreCase("Shop Matched")){
//                status = "Pass";
//            }
//            else if(selected.equalsIgnoreCase("Shop not exist") || selected.equalsIgnoreCase("Channel not required")){
//                status = "Reject";
//            }
//            else if(selected.equalsIgnoreCase("Picture mismatch") || selected.equalsIgnoreCase("Information missing")){
//                status = "Fail";
//            }
            status = descriptionStatusMap.get(selected);
            return true;
        }
        else{
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Select a button")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // Do something when the user clicks the OK button
                            dialog.dismiss(); // Dismiss the dialog
                        }
                    });

            // Create and show the AlertDialog
            AlertDialog dialog = builder.create();
            dialog.show();
            return false;
        }
    }
    private boolean checkCommentValue(){
        String statusCommentValue = statusComment.getText().toString();
        if(statusCommentValue.isEmpty()){
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Comment Box cannot be empty")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
            AlertDialog dialog = builder.create();
            dialog.show();
            return false;
        }
        else {
            return true;
        }
    }
    private void getRoleGroup(){
        if (Utility.isNetworkAvailable(ActivityStatus.this)){
            String url = getString(R.string.baseURL_mobile)+"getRoleGroupIdOfUser/"+user.getId();
            new AsyncHandler(GETTING_ROLEGROUP).execute(url);
        }
    }
    public void syncStatus(){
        JSONObject parameters = new JSONObject();
        try{


            if (roleGroup == 7){
                parameters.put("userId", user.getId());
                parameters.put("simpleSurveyResponseId",survey.getId());
                parameters.put("clientReviewComment",statusComment.getText().toString());
                parameters.put("clientReviewDescription",selectedRadioButton.getText().toString());
                parameters.put("clientReviewStatus",status);
                parameters.put("lat", String.valueOf(latitude));
                parameters.put("lng", String.valueOf(longitude));
            } else if (runByBackCheckQuestionnaire) {
                parameters.put("surveyId",survey.getId());
                parameters.put("BCSystemStatus", backCheckResult);
                parameters.put("projectId",project.getId());
                parameters.put("BCSupervisiorStatus", status);
                parameters.put("backCheckerComment", statusComment.getText().toString());
                parameters.put("BClat", String.valueOf(latitude));
                parameters.put("BClng", String.valueOf(longitude));
            } else {
                parameters.put("surveyId",survey.getId());
                parameters.put("recordStatus", status);
                parameters.put("projectId",project.getId());
                parameters.put("QAedComment", statusComment.getText().toString());
                parameters.put("BClat", String.valueOf(latitude));
                parameters.put("BClng", String.valueOf(longitude));
            }


        }catch (JSONException e){
            e.printStackTrace();
        }
//        String url = "http://167.71.76.48:6660/simpleSurvey_responses_V1_2/updateRecordStatus";
        String url;
        if (roleGroup == 7) {
            url = getString(R.string.R3baseURL)+"clientReviewSimpleSurveyResponses";
        }else {
            url = getString(R.string.R3baseURL) + "simpleSurvey_responses_V1_2/updateRecordStatus";
        }
        Log.i("URL", url);
        new ActivityStatus.AsyncHandler(UPDATE_STATUS).execute(url,parameters);


    }
    public void getStatusByProjectId(){
        if(Utility.isNetworkAvailable(ActivityStatus.this)){
//            String url = "http://167.71.76.48:6050/api/v1/getBackCheckSettingsByProjectId/" + project.getId();
            String url = getString(R.string.baseURL_mobile)+"getBackCheckSettingsByProjectId/"+project.getId();
            Log.i("URL",url);

            new AsyncHandler(GETTING_STATUS).execute(url);

        }
    }


    public class AsyncHandler extends AsyncTask<Object, Void, String>{
        ProgressDialog pDialog = null;
        String _request ;

        AsyncHandler(String request){
            this._request = request;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(ActivityStatus.this);
            if(_request.equalsIgnoreCase("Uploading Status")){
                pDialog.setMessage("Saving Data");
            }
            else if(_request.equalsIgnoreCase("Getting Status")){
                pDialog.setMessage("Getting Status");
            }
            pDialog.setIndeterminate(true);
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if(pDialog.isShowing()){
                pDialog.dismiss();
            }
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];
            if(_request.equalsIgnoreCase("Uploading Status")) {
                try {
                    JSONObject jsonObject = (JSONObject) params[1];
                    responseObject = new HttpHandler(url, jsonObject, ActivityStatus.this).PostServer();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
//                final JSONObject json = new JSONObject(retVal);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject jsonObject1 = new JSONObject(retVal);
                                if (roleGroup == 7){
                                    if (jsonObject1.has("message")) {
                                        Toast.makeText(ActivityStatus.this, jsonObject1.getString("message"), Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(ActivityStatus.this, NewActivitySurveyList.class);
//                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        intent.putExtra("project", project);
                                        intent.putExtra("region", region);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        UIHelper.showError("Error", "Not synced", ActivityStatus.this);
                                    }
                                }else {
                                    if (jsonObject1.getInt("status") == 200) {
                                        Toast.makeText(ActivityStatus.this, "Sync Successfully", Toast.LENGTH_SHORT);
//                                String message = jsonObject1.getJSONObject("data").getJSONObject("message").toString();
//                                System.out.println(message);
                                        Intent intent = new Intent(ActivityStatus.this, NewActivitySurveyList.class);
//                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        intent.putExtra("project", project);
                                        intent.putExtra("region", region);
                                        startActivity(intent);
                                        finish();
                                        //Toast.makeText(ActivityStatus.this, message, Toast.LENGTH_SHORT);
                                    } else {
                                        UIHelper.showError("Error", "Not synced", ActivityStatus.this);
                                    }
                                }

                            } catch (JSONException jsonException) {
                                jsonException.printStackTrace();
                                UIHelper.showError("Error","Not Synced",ActivityStatus.this);
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            else if(_request.equalsIgnoreCase("Getting Status")){
                try{
                    responseObject = new HttpHandler(url, ActivityStatus.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try{
                                if(!json.getJSONObject("backCheckQuestionnaireSettings").toString().isEmpty()){
                                    JSONObject jsonObject = json.getJSONObject("backCheckQuestionnaireSettings");
                                    if (roleGroup == 7){
                                        String clientStatusJson = jsonObject.getString("clientReviewStatusJSON");
                                        renderRadioButton(clientStatusJson);
                                    } else {

                                        String statusJson = jsonObject.getString("surveyStatusJson");
                                        renderRadioButton(statusJson);
                                        System.out.println(statusJson);
                                    }

                                }
                            } catch (JSONException jsonException) {
                                jsonException.printStackTrace();
                            }
                        }
                    });
                } catch (JSONException jsonException) {
                    jsonException.printStackTrace();
                }
            } else if (_request.equalsIgnoreCase(GETTING_ROLEGROUP)){
                try {
                    responseObject = new HttpHandler(url,ActivityStatus.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject jsonObject = new JSONObject(retVal);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (jsonObject.has("data")){
                                    JSONObject data = jsonObject.getJSONObject("data");
                                    roleGroup = data.getInt("roleGroupId");
                                }
                            } catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                    });
                } catch (Exception e){
                    e.printStackTrace();
                }


            }


            return responseObject;
        }
    }

}
