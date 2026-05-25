package com.md.bi;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.OneOffSetting;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.User;
import com.md.bi.Model.Wave;
import com.md.bi.adapter.WaverAdapter;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.ui.surveylist.SurveyGoogleMapFragment;
import com.md.bi.ui.surveylist.SurveyListFragment;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NewActivitySurveyList extends AppCompatActivity {
    //old Variables
    TextView lblWave;
    KeyValueDB keyValueDB;
    Toolbar toolbar;
    TextView txtSurveyCount;
    User user;
    String REQUEST_ONE_OFF = "oneOff";
    String REQUEST_TRACKING = "tracking";
    String REQUEST_SHOPS = "shops";
    String REQUEST_SURVEYS = "survey";
    String REQUEST_BACK_CHECK_QUESTIONNAIRE = "questionnaire";
    RelativeLayout layoutWave;
    Spinner spinnerWave;
    String waveName;
    TextView RegionHirearchy;
    String Hirearchy;

    //new Feature Variables
    ImageView btnAdd;
    FrameLayout simpleFrameLayout;
    TabLayout tabLayout;
    Project project;
    SubArea region;

    Wave _wave;
    BackCheckSurvey _backCheckSurvey;
    RelativeLayout mapKeyLayouts;
    int roleGroupId;
    String GETTING_ROLEGROUPID = "Getting RoleGroup";
    int interviewerId;
    String finalDate;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey_list_v2);
        //old
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
//        lblWave = (TextView) findViewById(R.id.lblWave);
        layoutWave = (RelativeLayout) findViewById(R.id.layoutWave);
        spinnerWave = (Spinner) findViewById(R.id.spinnerWave);
        mapKeyLayouts = (RelativeLayout) findViewById(R.id.layoutnames);
        toolbar.setTitle("Surveys");
        //toolbar.setSubtitle(region.getName());
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setSubtitleTextColor(Color.WHITE);
        RegionHirearchy = findViewById(R.id.regionHeirarchy);
        txtSurveyCount = findViewById(R.id.txtSurveyCount);

        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        _backCheckSurvey = new BackCheckSurvey();
        project = (Project) getIntent().getSerializableExtra("project");
        region = (SubArea) getIntent().getSerializableExtra("region");
        Hirearchy = (String) getIntent().getSerializableExtra("regionString");
        Integer interviewerIdExtra = (Integer) getIntent().getSerializableExtra("interviewerId");
        if (interviewerIdExtra != null) {
            interviewerId = interviewerIdExtra;
        } else {
            interviewerId = 0;
            Log.e("NewActivitySurveyList", "Warning: interviewerId was missing in Intent");
        }
        finalDate = (String) getIntent().getSerializableExtra("date");
        waveName = (String) getIntent().getSerializableExtra("waveName");
        RegionHirearchy.setText(Hirearchy);



        getUser();
        getRoleGroupId();
//        checkRoleGroupId();


        if (keyValueDB.getValue("backCheckQuestionnaireFlag", "").equalsIgnoreCase("true")) {
            mapKeyLayouts.setVisibility(View.GONE);
        }
        if (project.getProjectClassificationType().equalsIgnoreCase("One-Off")) {
//            layoutWave.setVisibility(View.GONE);
//            lblWave.setVisibility(View.GONE);
            getOnOffWave();
        } else if (project.getProjectClassificationType().equalsIgnoreCase("Tracking")) {
            getTrackingWaves();
        }
        

        spinnerWave.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position!=0)
                {

                    Wave wave = (Wave)parent.getItemAtPosition(position);
                    waveName = wave.getWaveName();
                    //_wave = wave;
                    switchFragment(0);
                    setSurveyParameters(_backCheckSurvey);
                    getBackCheckRecruitmentQuestionnaire();
                    if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit)))
                    {
                        //getShopsFromServer();
                        //openFragment
                    }
                    else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey)))
                    {
                        //getSurveysFromServer();
                        //openFragment
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });



        //New
        btnAdd = findViewById(R.id.btnadd);
        simpleFrameLayout = (FrameLayout) findViewById(R.id.simpleFrameLayout);
        tabLayout = (TabLayout) findViewById(R.id.simpleTabLayout);

        //tabLayout.setVisibility(View.GONE);
        startTablayout();
//        TabLayout.Tab firstTab = tabLayout.newTab();
//        firstTab.setText("Maps");
//        tabLayout.addTab(firstTab);
//
//        TabLayout.Tab secondTab = tabLayout.newTab();
//        secondTab.setText("List"); //ic_launcher_foreground); // set an icon for the second tab
//        tabLayout.addTab(secondTab);
//        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
//            @Override
//            public void onTabSelected(TabLayout.Tab tab) {
//                // get the current selected tab's position and replace the fragment accordingly
//                Fragment fragment = null;
//                switch (tab.getPosition()) {
//                    case 0:
//                        fragment = new SurveyMapFragment();
//                        Bundle args = new Bundle();
//                        args.putSerializable("project", project);
//                        args.putSerializable("region", region);
//                        fragment.setArguments(args);
//                        break;
//                    case 1:
//                        fragment = new SurveyListFragment();
//                        break;
//
//                }
//                FragmentManager fm = getSupportFragmentManager();
//                FragmentTransaction ft = fm.beginTransaction();
//                ft.replace(R.id.simpleFrameLayout, fragment);
//                ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
//                ft.commit();
//            }
//
//            @Override
//            public void onTabUnselected(TabLayout.Tab tab) {
//
//            }
//
//            @Override
//            public void onTabReselected(TabLayout.Tab tab) {
//
//            }
//        });

    //Add Button Listener
        //have to call the backcheckquestionnaire API here
//        setSurveyParameters(_backCheckSurvey);
//        getBackCheckRecruitmentQuestionnaire();
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(NewActivitySurveyList.this,ActivityAddSurvey.class);
                intent.putExtra("project",project);
                intent.putExtra("region",region);
                intent.putExtra("waveName",waveName);
                intent.putExtra("wave",_wave);
                intent.putExtra("backCheckSurvey",_backCheckSurvey);
                startActivity(intent);

            }
        });
    }

    public void setSurveyParameters(BackCheckSurvey backCheckSurvey){
        backCheckSurvey.setProjectId(project.getId());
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
        backCheckSurvey.setVisitMonth(_wave.getWaveName());
        backCheckSurvey.setFieldStartDate(_wave.getWaveStartDate());
        backCheckSurvey.setFieldEndDate(_wave.getWaveEndDate());
//        getBackCheckRecruitmentQuestionnaire();

    }
    public void getBackCheckRecruitmentQuestionnaire(){
        if(Utility.isNetworkAvailable(NewActivitySurveyList.this)){
            String url = getString(R.string.baseURL_mobile) + "getBackCheckRecruitmentQuestionnaire/"+project.getId();
            Log.i("URL", url);

            new NewActivitySurveyList.AsyncHandler(REQUEST_BACK_CHECK_QUESTIONNAIRE).execute(url);
        }
        else{
            UIHelper.showError("Error","Please Check Internet", NewActivitySurveyList.this);
        }
    }


    public void updateSurveyCount(int count) {
        if (txtSurveyCount != null) {
            txtSurveyCount.setText("Total Surveys: " + count);
        }
    }


    private void startTablayout(){
        //tabLayout.setVisibility(View.VISIBLE);
        TabLayout.Tab firstTab = tabLayout.newTab();
        firstTab.setText("Maps");
        tabLayout.addTab(firstTab);

        TabLayout.Tab secondTab = tabLayout.newTab();
        secondTab.setText("List"); //ic_launcher_foreground); // set an icon for the second tab
        tabLayout.addTab(secondTab);
        //switchFragment(0);

        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // get the current selected tab's position and replace the fragment accordingly
                switchFragment(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
    }

    public void switchFragment(int position){
        Fragment fragment = null;
        Bundle args = new Bundle();

        args.putSerializable("project", project);
        args.putSerializable("region", region);
        args.putString("wave", waveName);
        args.putSerializable("interviewerId", interviewerId);
        args.putString("date", finalDate);

        switch (position){
            case 0:
                fragment = new SurveyGoogleMapFragment(NewActivitySurveyList.this);
                args.putSerializable("_wave", _wave);
                fragment.setArguments(args);
                break;

            case 1:
                fragment = new SurveyListFragment(NewActivitySurveyList.this);
                args.putSerializable("user", user);
                fragment.setArguments(args);
                break;
        }

        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.simpleFrameLayout, fragment);
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commit();
    }


    private void getUser() {
        user = User.ConvertToUserEntityUser(keyValueDB.getValue("token", ""));
    }
    private void getRoleGroupId(){
        String url = getString(R.string.baseURL_mobile)+"getRoleGroupIdOfUser/"+user.getId();
        new AsyncHandler(GETTING_ROLEGROUPID).execute(url);
    }
    private void checkRoleGroupId(){
        if (roleGroupId == 7){
            mapKeyLayouts.setVisibility(View.GONE);
        }
    }

    private void getOnOffWave() {
        if (Utility.isNetworkAvailable(NewActivitySurveyList.this)) {
            String url = getString(R.string.baseURL_mobile) +
                    getString(R.string.apiOneOffSetting) + "/" + project.getId();

            Log.i("Url", url);

            new NewActivitySurveyList.AsyncHandler(REQUEST_ONE_OFF).execute(url);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", NewActivitySurveyList.this);
        }

    }
    private void getTrackingWaves(){
        if (Utility.isNetworkAvailable(NewActivitySurveyList.this)) {
            String url = getString(R.string.baseURL_mobile) +
                    getString(R.string.apiGetProjectWave) + "/" + project.getId();

            Log.i("Url", url);

            new NewActivitySurveyList.AsyncHandler(REQUEST_TRACKING).execute(url);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", NewActivitySurveyList.this);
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
        WaverAdapter waverAdapter = new WaverAdapter(NewActivitySurveyList.this, R.layout.spinner_item, waves);
        spinnerWave.setAdapter(waverAdapter);

        for (int i = 0; i < waveArrayList.size(); i++) {
            Wave currentWave = waveArrayList.get(i);
            _wave = currentWave;
            if (waveName != null && !waveName.isEmpty()) {
                if (currentWave.getWaveName().equalsIgnoreCase(waveName)) {
                    spinnerWave.setSelection(i);
                    break;
                }
            } else if (currentWave.isCurrentWave()) {
                spinnerWave.setSelection(i);
            }
        }
    }

    //Async Handler
    public class AsyncHandler extends AsyncTask<Object, Void, String> {
        ProgressDialog progressDialog = null;
        String _request;

        AsyncHandler(String request) {
            _request = request;
        }

        @Override
        protected void onPreExecute() {
            progressDialog = new ProgressDialog(NewActivitySurveyList.this);
            if (_request.equalsIgnoreCase(REQUEST_TRACKING) || _request.equalsIgnoreCase(REQUEST_ONE_OFF)) {
                progressDialog.setMessage("Getting Waves");
            }
            else if(_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)){
                progressDialog.setMessage("Getting Questionnaire");
            }
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected void onPostExecute(String result) {
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];

            try {
                if (_request.equalsIgnoreCase(REQUEST_ONE_OFF)) {
                    responseObject = new HttpHandler(url, NewActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                OneOffSetting oneOffSetting = OneOffSetting.getOneOfSettings(json.getJSONObject("projectOneOffSettings").toString());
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
                                if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit))) {
                                    //getShopsFromServer();
                                } else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey))) {
                                    //getSurveysFromServer();
                                }

                            } catch (Exception e) {
                                UIHelper.showError("Error", e.getMessage(), NewActivitySurveyList.this);
                            }
                        }
                    });
                }
                else if (_request.equalsIgnoreCase(REQUEST_TRACKING)) {
                    responseObject = new HttpHandler(url, NewActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                //pullToRefresh.setRefreshing(false);
                                String waveJSON =    json.getJSONArray("projectWaveSettings").toString();
                                ArrayList<Wave> waveArrayList = Wave.ConvertToWavesList(waveJSON);
                                renderWaveDropDown(waveArrayList);
                            } catch (Exception e) {
                               // pullToRefresh.setRefreshing(false);
                                UIHelper.showError("Error", e.getMessage(), NewActivitySurveyList.this);
                            }
                        }
                    });
                }
                else if(_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)){
                    responseObject = new HttpHandler(url, NewActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try{
                                if(!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("[]")){
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if(jsonObject.has("data")){
                                        String questionnaire = jsonObject.getJSONObject("data").getString("questionnaireJSON");
                                        int id = jsonObject.getJSONObject("data").getInt("id");
                                        _backCheckSurvey.setQuestionnaireId(id);
                                        _backCheckSurvey.setQnrJSON(questionnaire);

                                    }
                                    else{
                                        UIHelper.showError("Error", "No Questionnaire Available",NewActivitySurveyList.this);
                                    }
                                }
                                else{
                                    UIHelper.showError("Error", "No Questionnaire Available",NewActivitySurveyList.this);
                                }
                            } catch (JSONException jsonException) {
                                jsonException.printStackTrace();
                            }
                        }
                    });
                } else if (_request.equalsIgnoreCase(GETTING_ROLEGROUPID)) {
                    responseObject = new HttpHandler(url, NewActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject jsonObject = new JSONObject(retVal);
                                if (jsonObject.has("data")){
                                    roleGroupId = jsonObject.getJSONObject("data").getInt("roleGroupId");
                                    checkRoleGroupId();
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                    });
                }


            } catch (JSONException e) {
                e.printStackTrace();
            }


            return responseObject;
        }
    }
}


