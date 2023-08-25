package com.md.bi;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonParser;
import com.md.bi.Model.Project;
import com.md.bi.Model.Region;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.dataaccess.HttpHandler;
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
    String status;
    Survey survey;
    SubArea region;
    Project project;
    Button submitButton;
    String UPDATE_STATUS = "Uploading Status";
    String GETTING_STATUS = "Getting Status";
    RadioGroup radioGroup;
    Map<String, String> descriptionStatusMap;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);
        survey = (Survey) getIntent().getSerializableExtra("survey");
        project = (Project) getIntent().getSerializableExtra("project");
        region = (SubArea) getIntent().getSerializableExtra("region");
        submitButton = findViewById(R.id.submit);
        descriptionStatusMap = new HashMap<>();
        radioGroup = findViewById(R.id.radioGroup);
        getStatusByProjectId();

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
                showToast("Selected Option:"+selectedOption);

            }
        });
        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkRadioButton();
                System.out.println(status);
                Toast.makeText(ActivityStatus.this,status,Toast.LENGTH_SHORT).show();
                syncStatus();
            }
        });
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

    private void checkRadioButton(){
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
        }
    }
    public void syncStatus(){
        JSONObject parameters = new JSONObject();
        try{
            parameters.put("projectId",project.getId());
            parameters.put("surveyId",survey.getId());
            parameters.put("recordStatus", status);
        }catch (JSONException e){
            e.printStackTrace();
        }
//        String url = "http://167.71.76.48:6660/simpleSurvey_responses_V1_2/updateRecordStatus";
        String url = getString(R.string.R3baseURL)+"simpleSurvey_responses_V1_2/updateRecordStatus";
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
                                    String statusJson = jsonObject.getString("surveyStatusJson");
                                    renderRadioButton(statusJson);
                                    System.out.println(statusJson);

                                }
                            } catch (JSONException jsonException) {
                                jsonException.printStackTrace();
                            }
                        }
                    });
                } catch (JSONException jsonException) {
                    jsonException.printStackTrace();
                }
            }


            return responseObject;
        }
    }

}
