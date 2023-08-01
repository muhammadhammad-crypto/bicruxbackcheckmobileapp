package com.md.bi;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.Image;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.OneOffSetting;
import com.md.bi.Model.Project;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.Model.Wave;
import com.md.bi.adapter.ShopListAdapter;
import com.md.bi.adapter.SurveyListAdapter;
import com.md.bi.adapter.WaverAdapter;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.ui.surveylist.SurveyListFragment;
import com.md.bi.ui.surveylist.SurveyMapFragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ActivitySurveyList extends AppCompatActivity {

    TextView lblWave;
    Project project;
    SubArea region;
    KeyValueDB keyValueDB;
    Toolbar toolbar;
    User user;
    String REQUEST_ONE_OFF = "oneOff";
    String REQUEST_TRACKING = "tracking";
    String REQUEST_SHOPS = "shops";
    String REQUEST_SURVEYS = "survey";
    String REQUEST_BACK_CHECK_QUESTIONNAIRE = "questionnaire";
    RelativeLayout layoutWave;
    Spinner spinnerWave;
    String waveName;
    ListView listviewSurveys;
    SwipeRefreshLayout pullToRefresh;
    Survey survey;
    ImageView btnAdd;
    FrameLayout simpleFrameLayout;
    TabLayout tabLayout;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey_list);
        toolbar = (Toolbar)findViewById(R.id.toolbar);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        project = (Project)getIntent().getSerializableExtra("project");
        region = (SubArea) getIntent().getSerializableExtra("region");
        lblWave = (TextView) findViewById(R.id.lblWave);
        layoutWave = (RelativeLayout)findViewById(R.id.layoutWave);
        spinnerWave = (Spinner)findViewById(R.id.spinnerWave);
        listviewSurveys = (ListView)findViewById(R.id.listviewSurveys);
        pullToRefresh = (SwipeRefreshLayout)findViewById(R.id.pullToRefresh);
        toolbar.setTitle("Surveys");
        toolbar.setSubtitle(region.getName());
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setSubtitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        //btnAdd = findViewById(R.id.btnadd);
        //simpleFrameLayout = (FrameLayout) findViewById(R.id.simpleFrameLayout);
        //tabLayout = (TabLayout) findViewById(R.id.simpleTabLayout);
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
        getUser();
        if (project.getProjectClassificationType().equalsIgnoreCase("One-Off")) {
//            layoutWave.setVisibility(View.GONE);
//            lblWave.setVisibility(View.GONE);
            getOnOffWave();
        } else if (project.getProjectClassificationType().equalsIgnoreCase("Tracking")) {
            geTrackingWaves();
        }
        spinnerWave.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position!=0)
                {
                    Wave wave = (Wave)parent.getItemAtPosition(position);
                    waveName = wave.getWaveName();
                    if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit)))
                    {
                        getShopsFromServer();
                    }
                    else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey)))
                    {
                        getSurveysFromServer();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        // this Listener should be in the SurveyListFragment
        listviewSurveys.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit)))
                {
                    Shop shop = (Shop) parent.getItemAtPosition(position);
                    BackCheckRetailAudit backCheckRetailAudit =  getShopsParameters();
                    backCheckRetailAudit.setShopCode(shop.getShopCode());
                    Intent i = new Intent(ActivitySurveyList.this, ActivityShopProfile.class);
                    i.putExtra("project", project);
                    i.putExtra("shop", shop);
                    i.putExtra("region", region);
                    i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
                    startActivity(i);
                }
                else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey)))
                {
                     survey = (Survey) parent.getItemAtPosition(position);
                     getBackCheckQuestionnaire();

                }

            }
        });
        pullToRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if (Utility.isNetworkAvailable(ActivitySurveyList.this)) {
                    keyValueDB.clearValue("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName);
                    if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit)))
                    {
                        getShopsFromServer();
                    }
                    else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey)))
                    {
                        getSurveysFromServer();
                    }
                } else {
                    UIHelper.showError("Alert!", "Please check Internet connection", ActivitySurveyList.this);
                }
            }
        });

        // Scheme colors for animation
        pullToRefresh.setColorSchemeColors(
                getResources().getColor(android.R.color.holo_blue_bright),
                getResources().getColor(android.R.color.holo_green_light),
                getResources().getColor(android.R.color.holo_orange_light),
                getResources().getColor(android.R.color.holo_red_light)
        );
    }

    private BackCheckRetailAudit getShopsParameters()
    {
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
    private void getUser()
    {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }
    private void getOnOffWave()
    {
            if (Utility.isNetworkAvailable(ActivitySurveyList.this)) {
                String url = getString(R.string.baseURL_mobile)+
                        getString(R.string.apiOneOffSetting) +  "/" +project.getId();

                Log.i("Url", url);

                new AsyncHandler(REQUEST_ONE_OFF).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivitySurveyList.this);
            }

    }

    private void geTrackingWaves() {

        if (Utility.isNetworkAvailable(ActivitySurveyList.this)) {
            String url = getString(R.string.baseURL_mobile) +
                    getString(R.string.apiGetProjectWave) + "/" + project.getId();

            Log.i("Url", url);

            new AsyncHandler(REQUEST_TRACKING).execute(url);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", ActivitySurveyList.this);
        }
    }

    private void getShopsFromServer() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName,"" );
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(ActivitySurveyList.this)) {
                String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetRetailAuditResponsesForBackCheck) + "/" + region.getId() + "/" + project.getId() + "/" + waveName;
                Log.i("Url", url);

                new AsyncHandler(REQUEST_SHOPS).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivitySurveyList.this);
            }
        } else {
            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json);
            renderShopList(surveyListFromServer);
            //
        }
    }
    private void getSurveysFromServer() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName,"" );
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(ActivitySurveyList.this)) {
                String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetSurveySimpleResponsesForBackCheck) + "/" + region.getId() + "/" + project.getId() + "/" + waveName;
                Log.i("Url", url);

                new AsyncHandler(REQUEST_SURVEYS).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivitySurveyList.this);
            }
        } else {
            List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json);
           renderSurveyList(surveyListFromServer);
           //remove the surveylist renderer and inflate the fragment over here
        }
    }
    // this method should be called in the Fragment
    private void getBackCheckQuestionnaire() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName,"" );
        json ="";
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(ActivitySurveyList.this)) {
                String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetBackcheckQuestionnaireByProjectId) +"/" + project.getId();
                Log.i("Url", url);

                new AsyncHandler(REQUEST_BACK_CHECK_QUESTIONNAIRE).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivitySurveyList.this);
            }
        } else {
//            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json);
//            renderSurveyList(surveyListFromServer);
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
        WaverAdapter waverAdapter = new WaverAdapter(ActivitySurveyList.this, R.layout.spinner_item, waves);
        spinnerWave.setAdapter(waverAdapter);

        for (int i = 0; i < waveArrayList.size(); i++) {
            Wave currentWave = waveArrayList.get(i);
            if (currentWave.isCurrentWave())
            {
                spinnerWave.setSelection(i);
            }
        }
    }
    //this method should be called in the Fragment
    private void renderShopList(List<Shop> surveyList) {
        ShopListAdapter surveyListAdapter  = new ShopListAdapter(ActivitySurveyList.this, surveyList);
        listviewSurveys.setAdapter(surveyListAdapter);
    }
    //this method should be called in the Fragment
    private void renderSurveyList(List<Survey> surveyList) {
        SurveyListAdapter surveyListAdapter  = new SurveyListAdapter(ActivitySurveyList.this, surveyList);
        listviewSurveys.setAdapter(surveyListAdapter);
    }
    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;

        AsyncHandler(String request) {
            _request = request;
        }



        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(ActivitySurveyList.this);
            if (_request.equalsIgnoreCase(REQUEST_TRACKING) ||_request.equalsIgnoreCase(REQUEST_ONE_OFF)  ) {
                pDialog.setMessage("Getting Waves");
            }
           else if (_request.equalsIgnoreCase(REQUEST_SHOPS) ) {
                pDialog.setMessage("Getting Shops");
            }
            else if (_request.equalsIgnoreCase(REQUEST_SURVEYS) ) {
                pDialog.setMessage("Getting Surveys");
            }
            else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE) ) {
                pDialog.setMessage("Getting BackCheck Questionnaire");
            }
            pDialog.setIndeterminate(true);
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected void onPostExecute(String result) {

            if (pDialog.isShowing()) {

                pDialog.dismiss();
            }
            try {

                pullToRefresh.setRefreshing(false);

            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }


        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];

            try {
                if (_request.equalsIgnoreCase(REQUEST_ONE_OFF)) {
                    responseObject = new HttpHandler(url, ActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                OneOffSetting oneOffSetting = OneOffSetting.getOneOfSettings( json.getJSONObject("projectOneOffSettings").toString());
                                waveName = oneOffSetting.getName();
                                Wave wave = new Wave();
                                wave.setActiveWave(true);
                                wave.setCurrentWave(true);
                                wave.setWaveName(oneOffSetting.getName());
                                wave.setWaveStartDate(oneOffSetting.getFieldStartDate());
                                wave.setWaveEndDate(oneOffSetting.getFieldEndDate());
                                ArrayList<Wave> waveArrayList = new ArrayList<>();
                                waveArrayList.add(wave);
                                renderWaveDropDown(waveArrayList);
                                if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit)))
                                {
                                    getShopsFromServer();
                                }
                               else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey)))
                                {
                                    getSurveysFromServer();
                                }

                            } catch (Exception e) {
                                UIHelper.showError("Error", e.getMessage(), ActivitySurveyList.this);
                            }
                        }
                    });
                }

                if (_request.equalsIgnoreCase(REQUEST_TRACKING)) {
                    responseObject = new HttpHandler(url, ActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                pullToRefresh.setRefreshing(false);
                             String waveJSON =    json.getJSONArray("projectWaveSettings").toString();
                                ArrayList<Wave> waveArrayList = Wave.ConvertToWavesList(waveJSON);
                                renderWaveDropDown(waveArrayList);
                            } catch (Exception e) {
                                pullToRefresh.setRefreshing(false);
                                UIHelper.showError("Error", e.getMessage(), ActivitySurveyList.this);
                            }
                        }
                    });
                }
                else if (_request.equalsIgnoreCase(REQUEST_SHOPS)) {
                    responseObject = new HttpHandler(url, ActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("[]")) {
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", ActivitySurveyList.this);
                                    } else {
                                        if (!jsonObject.isNull("BackCheckSurveys")) {
                                            final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                            keyValueDB.save("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName, json.toString());
                                            final Gson gson = new Gson();
                                            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json.toString());
                                            renderShopList(surveyListFromServer);
                                        }
                                        else {
                                            Toast.makeText(ActivitySurveyList.this, "No shop available for back check", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                } else {

                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), ActivitySurveyList.this);
                                e.printStackTrace();
                            }
                        }
                    });

                }
                else if (_request.equalsIgnoreCase(REQUEST_SURVEYS)) {
                    responseObject = new HttpHandler(url, ActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("[]")) {
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", ActivitySurveyList.this);
                                    } else {
                                        if (!jsonObject.isNull("BackCheckSurveys")) {
                                            final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                            keyValueDB.save("user" + user.getId() + "_region" + region.getId() + "_surveys"+waveName, json.toString());
                                            final Gson gson = new Gson();
                                            List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json.toString());
                                            renderSurveyList(surveyListFromServer);
                                            //remove the surveylist renderer and inflate the fragment over here
                                        }
                                        else {
                                            Toast.makeText(ActivitySurveyList.this, "No shop available for back check", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                } else {

                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), ActivitySurveyList.this);
                                e.printStackTrace();
                            }
                        }
                    });

                }
                else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)) {
                    responseObject = new HttpHandler(url, ActivitySurveyList.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                JSONObject jsonObject = new JSONObject(retVal);
                                if (jsonObject.has("status") && jsonObject.getInt("status") == 400) {
                                    UIHelper.showError("Error", "No Back Check Questionnaire Available", ActivitySurveyList.this);
                                } else {
                                    if (!jsonObject.isNull("backCheckQuestionnaire")) {
                                        String QNR = jsonObject.getJSONObject("backCheckQuestionnaire").getJSONObject("questionnaireJSON").toString();
                                        BackCheckSurvey backCheckSurvey =  getSurveyParameters();
                                        backCheckSurvey.setResponseCode(survey.getResponseCode());
                                        backCheckSurvey.setQnrJSON(QNR);
                                        Intent i = new Intent(ActivitySurveyList.this, ActivitySurvey.class);
                                        i.putExtra("project", project);
                                        i.putExtra("survey", survey);
                                        i.putExtra("region", region);
                                        i.putExtra("backCheckSurvey", backCheckSurvey);
                                        startActivity(i);
                                    }

                                }

                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), ActivitySurveyList.this);
                                e.printStackTrace();
                            }
                        }
                    });

                }
            }
            catch (JSONException e) {
                e.printStackTrace();
            }


            return responseObject;
        }
    }
}