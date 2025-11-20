package com.md.bi.ui.surveylist;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;

import android.os.AsyncTask;
import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.ActivityShopProfile;
import com.md.bi.ActivitySurvey;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Project;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.NewActivitySurveyList;
import com.md.bi.R;
import com.md.bi.adapter.ShopListAdapter;
import com.md.bi.adapter.SurveyListAdapter;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class SurveyListFragment extends Fragment {
    ListView listviewSurveys;
    Project project;
    SubArea region;
    KeyValueDB keyValueDB;
    User user;
    String REQUEST_SHOPS = "shops";
    String Request_Simple_Survey = "Simple_Survey";
    String REQUEST_SURVEYS = "survey";
    String REQUEST_BACK_CHECK_QUESTIONNAIRE = "questionnaire";
    String waveName;
    SwipeRefreshLayout pullToRefresh;
    ProgressBar progressBar;
    Survey survey;
    Context context;
    Bundle args;
    int id;

    public SurveyListFragment(NewActivitySurveyList newActivitySurveyList){
        context = newActivitySurveyList;
    }
    @Override
    public void onResume() {
        super.onResume();
        // This ensures that whenever the user comes back to this screen (via Back button),
        // the loading state is cleared and the list is clickable again.
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        if (listviewSurveys != null) {
            listviewSurveys.setEnabled(true);
        }
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_list, container, false);
        keyValueDB = new KeyValueDB(context.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        listviewSurveys = view.findViewById(R.id.listviewSurveys);
        progressBar = view.findViewById(R.id.progressBar);

        // getSurveysFromServer();
        pullToRefresh = view.findViewById(R.id.pullToRefresh);

        Bundle args = getArguments();
        if (args != null) {
            user =(User) args.getSerializable("user");
            project = (Project) args.getSerializable("project");
            region = (SubArea) args.getSerializable("region");
            waveName = args.getString("wave");

            System.out.println(project.getId());
            System.out.println(region.getAreaId());
            System.out.println(waveName);
        }
        listviewSurveys.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // 2. DISABLE UI AND SHOW LOADER ON CLICK
                listviewSurveys.setEnabled(false);
                progressBar.setVisibility(View.VISIBLE);

                if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit))) {
                    Shop shop = (Shop) parent.getItemAtPosition(position);
                    BackCheckRetailAudit backCheckRetailAudit = getShopsParameters();
                    backCheckRetailAudit.setShopCode(shop.getShopCode());
                    Intent i = new Intent(context, ActivityShopProfile.class);
                    i.putExtra("project", project);
                    i.putExtra("shop", shop);
                    i.putExtra("region", region);
                    i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
                    startActivity(i);

                    // Since ActivityShopProfile is launched, we can hide the loader and re-enable the list here,
                    // assuming the current fragment won't resume quickly.
                    listviewSurveys.setEnabled(true);
                    progressBar.setVisibility(View.GONE);
                } else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey))) {
                    survey = (Survey) parent.getItemAtPosition(position);

                    // 3. START ASYNC TASK FOR SIMPLE SURVEY
                    // Note: The UI control will be handled inside the AsyncTask now, as the new Activity launch is delayed.
                    getBackCheckQuestionnaire(survey.getId());

                }

            }
        });
//         pullToRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
//             @Override
//             public void onRefresh() {
        if (Utility.isNetworkAvailable(context)) {
            keyValueDB.clearValue("user" + user.getId() + "_region" + region.getId() + "_surveys" + waveName);
            if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit))) {
                getShopsFromServer();
            } else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey))) {
                getSurveysFromServer();


            }
            pullToRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
                @Override
                public void onRefresh() {
                    pullToRefresh.setRefreshing(false);

                }
            });

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", context);
        }

//
//                 //Scheme colors for animation
//                 pullToRefresh.setColorSchemeColors(
//                         getResources().getColor(android.R.color.holo_blue_bright),
//                         getResources().getColor(android.R.color.holo_green_light),
//                         getResources().getColor(android.R.color.holo_orange_light),
//                         getResources().getColor(android.R.color.holo_red_light)
//                 );
//
//             }
//         });
        return view;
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

    public BackCheckSurvey getSurveyParameters() {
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

    public void getShopsFromServer() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "_surveys" + waveName, "");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(context)) {

                String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetRetailAuditResponsesForBackCheck) + "/" + region.getId() + "/" + project.getId() + "/" + waveName;
                Log.i("Url", url);

                new AsyncHandler(REQUEST_SHOPS).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", context);
            }
        } else {
            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json);
            renderShopList(surveyListFromServer);
        }
    }

    public void getSurveysFromServer() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "s_surveys" + waveName, "");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(context)) {
                validateID();
                String url = getString(R.string.baseURL_mobile)+getString(R.string.apiGetSurveySimpleResponsesForBackCheck)+"/"+id+"/"+project.getId()+"/"+waveName+"/"+region.getLevel();
                Log.i("Url", url);

                new AsyncHandler(REQUEST_SURVEYS).execute(url);

            } else {

                UIHelper.showError("Alert!", "Please check Internet connection", context);
            }
        } else {
            List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json);
            renderSurveyList(surveyListFromServer);
        }
    }

    private void getBackCheckQuestionnaire(long surveyId) {
//        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "_surveys" + waveName, "");
//        json = "";
        //if (json.isEmpty()) {
        if (Utility.isNetworkAvailable(context)) {
            //String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetBackcheckQuestionnaireByProjectId) + "/" + project.getId();
//            String url = "http://167.71.76.48:6050/api/v1/getSimpleSurveyAnswerJSON/103815";
            //"http://54.179.225.22:6050/api/v1/getSimpleSurveyAnswerJSON/"+id;
            String url = getString(R.string.baseURL_mobile)+"getSimpleSurveyAnswerJSON/"+surveyId;
            Log.i("Url", url);

            new AsyncHandler(REQUEST_BACK_CHECK_QUESTIONNAIRE).execute(url);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", context);
            listviewSurveys.setEnabled(true);
            progressBar.setVisibility(View.GONE);
        }
//        } else {
//            //List<Shop> surveyListFromServer = Shop.ConvertToShopList(json);
//            //renderSurveyList(surveyListFromServer);
//        }
    }

    public void renderShopList(List<Shop> surveyList) {
        ShopListAdapter surveyListAdapter = new ShopListAdapter(context, surveyList);
        listviewSurveys.setAdapter(surveyListAdapter);
    }

    public void renderSurveyList(List<Survey> surveyList) {
        SurveyListAdapter surveyListAdapter = new SurveyListAdapter(context, surveyList);
        listviewSurveys.setAdapter(surveyListAdapter);
    }







    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    public class AsyncHandler extends AsyncTask<Object, Void, String> {
        //ProgressDialog pDialog;

        String _request;
        AsyncHandler(String request) {


            _request = request;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (!_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)) {
                listviewSurveys.setEnabled(true);
                progressBar.setVisibility(View.GONE);
            }
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];
            try {

                if (_request.equalsIgnoreCase(REQUEST_SHOPS)) {
                    responseObject = new HttpHandler(url, context).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("[]")) {
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", context);
                                    } else {
                                        if (!jsonObject.isNull("BackCheckSurveys")) {
                                            final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                            //listFragment.keyValueDB.save("user" + listFragment.user.getId() + "_region" + listFragment.region.getId() + "_surveys" + listFragment.waveName, json.toString());
                                            final Gson gson = new Gson();
                                            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json.toString());
                                            renderShopList(surveyListFromServer);
                                        } else {
                                            Toast.makeText(context, "No shop available for back check", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                } else {

                                }
                            } catch (Exception e) {
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        UIHelper.showError("Alert!", e.getMessage(), context);
                                        listviewSurveys.setEnabled(true); // 👈 RE-ENABLE
                                        progressBar.setVisibility(View.GONE); // 👈 HIDE LOADER
                                    }
                                });
                                e.printStackTrace();
                            }
                        }
                    });

                } else if (_request.equalsIgnoreCase(REQUEST_SURVEYS)) {
                    responseObject = new HttpHandler(url, context).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                //pullToRefresh.setRefreshing(false);

                                if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("BackCheckS")) {
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", context);
                                    } else {
                                        if (!jsonObject.isNull("BackCheckSurveys")) {
                                            final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                            //listFragment.keyValueDB.save("user" + listFragment.user.getId() + "_region" + listFragment.region.getId() + "_surveys" + listFragment.waveName, json.toString());
                                            final Gson gson = new Gson();
                                            List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json.toString());
                                            renderSurveyList(surveyListFromServer);
                                        } else {
                                            Toast.makeText(context, "No shop available for back check", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                } else {

                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), context);
                                e.printStackTrace();
                            }
                        }
                    });

                } else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)) {
                    responseObject = new HttpHandler(url, context).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                JSONObject jsonObject = new JSONObject(retVal);
                                if (jsonObject.has("status") && jsonObject.getInt("status") == 400) {
                                    UIHelper.showError("Error", "No Back Check Questionnaire Available", context);
                                } else {
                                    if (!jsonObject.isNull("answerJson")) {
                                        String QNR = jsonObject.getJSONObject("questionnairJson").toString();
                                        String ANSR = jsonObject.getJSONObject("answerJson").toString();
                                        BackCheckSurvey backCheckSurvey = getSurveyParameters();
                                        backCheckSurvey.setResponseCode(survey.getResponseCode());
                                        backCheckSurvey.setQnrJSON(QNR);
                                        backCheckSurvey.setAnswerJSON(ANSR);

                                        // 2. [NEW] Serialize and save the large object to KeyValueDB
                                        Gson gson = new Gson();
                                        String backCheckSurveyObjectJson = gson.toJson(backCheckSurvey);
                                        // Use a consistent key to retrieve it later
                                        keyValueDB.save("backCheckSurveyObject", backCheckSurveyObjectJson);

                                        Intent i = new Intent(context, ActivitySurvey.class);
                                        i.putExtra("project", project);
                                        i.putExtra("survey", survey);
                                        i.putExtra("region", region);
//                                        i.putExtra("backCheckSurvey", backCheckSurvey);
                                        startActivity(i);
                                    }

                                }

                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), context);
                                e.printStackTrace();
                            }
                        }
                    });

                }

            } catch (Exception e) {
                UIHelper.showError("Alert!", e.getMessage(), context);
                e.printStackTrace();
            }
            return responseObject;
        }


    }
}



