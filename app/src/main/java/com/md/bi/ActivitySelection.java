package com.md.bi;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.md.bi.Model.Interviewer;
import com.md.bi.Model.OneOffSetting;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.User;
import com.md.bi.Model.Wave;
import com.md.bi.adapter.WaverAdapter;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.Utility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ActivitySelection extends AppCompatActivity {

    Toolbar toolbar;
    Project project;
    SubArea region;
    User user;
    Spinner waveSpinner;
    String waveName;
    Wave _wave;
    Spinner interviewerSpinner;
    Spinner datesSpinner;
    KeyValueDB keyValueDB;
    RequestQueue requestQueue;
    ArrayList<Interviewer> globalInterviewerList;
    Interviewer finalInterviewer = null;
    String finalDate = null;
    Button btnNext;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        waveSpinner = (Spinner) findViewById(R.id.spinner_wave);
        interviewerSpinner = (Spinner) findViewById(R.id.spinner_interviewer);
        datesSpinner = (Spinner) findViewById(R.id.spinner_dates);
        btnNext = (Button) findViewById(R.id.btn_next);
        keyValueDB = new KeyValueDB(getSharedPreferences(getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        project = (Project) getIntent().getSerializableExtra("project");
        region = (SubArea) getIntent().getSerializableExtra("region");
        String regionHierarchy = (String) getIntent().getSerializableExtra("regionString");
        requestQueue = Volley.newRequestQueue(ActivitySelection.this);
        getUser();
        if (project.getProjectClassificationType().equalsIgnoreCase("One-Off")){
            getOneOffWave();
        }else if (project.getProjectClassificationType().equalsIgnoreCase("Tracking")){
            getTrackingWaves();
        }
        waveSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                if (position != 0){
                    Wave wave = (Wave) adapterView.getItemAtPosition(position);
                    waveName = wave.getWaveName();
                    getInterviewerList();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        interviewerSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {

                Interviewer interviewer = globalInterviewerList.get(position);
                finalInterviewer = interviewer;
                getInterviewerDates(interviewer.getId());

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        datesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                finalDate = (String) adapterView.getItemAtPosition(i);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validate()){
                    Intent intent = new Intent(ActivitySelection.this, NewActivitySurveyList.class);
                    intent.putExtra("project", project);
                    intent.putExtra("region", region);
                    intent.putExtra("regionString", regionHierarchy);
                    intent.putExtra("interviewerId", finalInterviewer.getId());
                    intent.putExtra("waveName", waveName);
                    intent.putExtra("date", finalDate);
                    startActivity(intent);
                }
            }
        });

    }

    private void getUser() {
        user = User.ConvertToUserEntityUser(keyValueDB.getValue("token", ""));
    }

    private void getOneOffWave(){
        if (Utility.isNetworkAvailable(ActivitySelection.this)){
            String url = getString(R.string.baseURL_mobile) +
                    getString(R.string.apiOneOffSetting) + "/" + project.getId();
            Log.i("Url", url);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        OneOffSetting oneOffSetting = OneOffSetting.getOneOfSettings(jsonObject.getJSONObject("projectOneOffSettings").toString());
                        waveName = oneOffSetting.getName();
                        Wave wave = new Wave();
                        wave.setActiveWave(true);
                        wave.setCurrentWave(true);
                        wave.setWaveName(oneOffSetting.getName());
                        wave.setWaveStartDate(oneOffSetting.getFieldStartDate());
                        wave.setWaveEndDate(oneOffSetting.getFieldEndDate());
                        _wave = wave;
                        ArrayList<Wave> waveArrayList = new ArrayList<>();
                        waveArrayList.add(wave);
                        renderWaveDropDown(waveArrayList);
                    } catch (JSONException e){
                        Log.e("Exception:",e.getLocalizedMessage());
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            requestQueue.add(stringRequest);
        }
    }

    private void getTrackingWaves(){
        if (Utility.isNetworkAvailable(ActivitySelection.this)){
            String url = getString(R.string.baseURL_mobile) +
                    getString(R.string.apiGetProjectWave) + "/" + project.getId();
            Log.d("Url", url);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String waveJSON = jsonObject.getJSONArray("projectWaveSettings").toString();
                        ArrayList<Wave> waveArrayList = Wave.ConvertToWavesList(waveJSON);
                        renderWaveDropDown(waveArrayList);
                    } catch (JSONException e) {
                        Log.e("Exception:", e.toString());
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            requestQueue.add(stringRequest);
        }
    }

    private void renderWaveDropDown(List<Wave> waveArrayList) {

        Wave wave = new Wave();
        wave.setActiveWave(true);
        wave.setCurrentWave(false);
        wave.setWaveName("Select Wave");
        wave.setProjectId(project.getId());
        waveArrayList.add(0, wave);
        Wave[] waves = waveArrayList.toArray(new Wave[0]);
        WaverAdapter waverAdapter = new WaverAdapter(ActivitySelection.this, R.layout.spinner_item, waves);
        waveSpinner.setAdapter(waverAdapter);

        for (int i = 0; i < waveArrayList.size(); i++) {
            Wave currentWave = waveArrayList.get(i);
            _wave = currentWave;
            if (currentWave.isCurrentWave())
            {
                waveSpinner.setSelection(i);
            }
        }
    }

    private void getInterviewerList(){
        if (Utility.isNetworkAvailable(ActivitySelection.this)){
            Log.d("error.hammad",project.getStudyType());

            String url = getString(R.string.baseURL_mobile)+"getInterviewersByRegionIdForBackcheck" + "/" + region.getId() + "/"
                    + project.getId() + "/" + waveName+ "/" + project.getStudyType();
            Log.d("Url", url);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        renderInterviewerList(jsonObject.getJSONArray("Interviewers").toString());
                    } catch (JSONException e){
                        Log.e("Exception:", e.toString());
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.e("Exception:", error.toString());
                }
            });
            requestQueue.add(stringRequest);
        }
    }

    private void renderInterviewerList(String response){
        if (!response.isEmpty()){
            ArrayList<Interviewer> interviewers = Interviewer.convertJSONtoList(response);
            if (interviewers != null){
                globalInterviewerList = interviewers;
                ArrayAdapter<Interviewer> adapter = new ArrayAdapter<>(
                        ActivitySelection.this,
                        R.layout.spinner_item,
                        R.id.lblName,
                        interviewers
                );
                adapter.setDropDownViewResource(R.layout.spinner_item);
                interviewerSpinner.setAdapter(adapter);
            }
        }
    }

    private void getInterviewerDates(int id){
        if (Utility.isNetworkAvailable(ActivitySelection.this)){
            Log.d("error.hammad",project.getStudyType());
            String url = getString(R.string.baseURL_mobile) + "getSurveyDatesByInterviewerForBackcheck/" + id + "/" +
                    project.getId() + "/" + waveName + "/" + project.getStudyType();
            Log.d("Url", url);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {

                    renderSurveyDates(response);

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            requestQueue.add(stringRequest);
        }
    }

    public void renderSurveyDates(String json){
        if (!json.isEmpty()){
            ArrayList<String> dateList = parseDatesNative(json);
            if (!dateList.isEmpty()){
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        ActivitySelection.this,
                        R.layout.spinner_item,
                        R.id.lblName,
                        dateList
                );
                adapter.setDropDownViewResource(R.layout.spinner_item);
                datesSpinner.setAdapter(adapter);
            }
        }
    }

    public ArrayList<String> parseDatesNative(String jsonString) {
        ArrayList<String> resultList = new ArrayList<>();

        try {
            // 1. Parse root object
            JSONObject root = new JSONObject(jsonString);

            // 2. Get the array
            JSONArray jsonArray = root.getJSONArray("surveyDates");

            // 3. Loop and extract strings
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject innerObject = jsonArray.getJSONObject(i);
                String dateStr = innerObject.getString("surveyDate");
                resultList.add(dateStr);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultList;
    }

    public boolean validate(){
        return !waveName.isEmpty() && finalDate != null && finalInterviewer != null;
    }

}
