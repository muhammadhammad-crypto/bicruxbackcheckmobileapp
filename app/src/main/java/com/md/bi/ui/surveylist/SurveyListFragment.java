package com.md.bi.ui.surveylist;


import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;

import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.ActivityShopProfile;
import com.md.bi.ActivitySurvey;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Coordinates;
import com.md.bi.Model.KML;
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

import java.util.ArrayList;
import java.util.List;

public class SurveyListFragment extends Fragment {
    ListView listviewSurveys;
    Project project;
    SubArea region;
    KeyValueDB keyValueDB;
    User user;
    EditText etSearch;
    List<Survey> fullSurveyList = new ArrayList<>();
    String REQUEST_SHOPS = "shops";
    String REQUEST_SURVEYS = "survey";
    String REQUEST_BACK_CHECK_QUESTIONNAIRE = "questionnaire";
    String REQUEST_BACK_CHECK_TEMPLATE = "back_check_template";
    String waveName;
    SwipeRefreshLayout pullToRefresh;
    ProgressBar progressBar;
    Survey survey;
    Context context;
    int interviewerId = 0;
    String selectedDate = "";
    Bundle args;
    int id;
    private Boolean runByBackCheckQuestionnaire = false;
    private FusedLocationProviderClient fusedLocationClient;
    private List<LatLng> polygonBoundary = new ArrayList<>();

    public SurveyListFragment(NewActivitySurveyList newActivitySurveyList){
        context = newActivitySurveyList;
    }

    public SurveyListFragment() {}

    @Override
    public void onResume() {
        super.onResume();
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
        keyValueDB = new KeyValueDB(requireContext().getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        listviewSurveys = view.findViewById(R.id.listviewSurveys);

        etSearch = view.findViewById(R.id.etSearch);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSurveys(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        progressBar = view.findViewById(R.id.progressBar);

        pullToRefresh = view.findViewById(R.id.pullToRefresh);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());

        if (keyValueDB.getValue("backCheckQuestionnaireFlag", "").equalsIgnoreCase("true")) {
            runByBackCheckQuestionnaire = true;
        } else {
            runByBackCheckQuestionnaire = false;
        }

        Bundle args = getArguments();
        if (args != null) {
            user =(User) args.getSerializable("user");
            project = (Project) args.getSerializable("project");
            region = (SubArea) args.getSerializable("region");
            waveName = args.getString("wave");

            if(args.containsKey("interviewerId")) {
                interviewerId = (Integer) args.getSerializable("interviewerId");
            }
            if(args.containsKey("date")) {
                selectedDate = args.getString("date");
            }

            if (region.getCordinates() != null) {
                KML kml = KML.getKML(region.getCordinates());
                if(kml.getBoundariesSet() != null && !kml.getBoundariesSet().isEmpty()) {
                    for (int i = 0; i < kml.getBoundariesSet().get(0).getCoordinates().size(); i++) {
                        Coordinates coordinates = kml.getBoundariesSet().get(0).getCoordinates().get(i);
                        polygonBoundary.add(new LatLng(coordinates.getLat(), coordinates.getLng()));
                    }
                }
            }
        }

        listviewSurveys.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    UIHelper.showError("Permission", "Location permission is required to verify boundary.", requireContext());
                    return;
                }

                listviewSurveys.setEnabled(false);
                progressBar.setVisibility(View.VISIBLE);

                fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location != null) {
                        double currentLat = location.getLatitude();
                        double currentLng = location.getLongitude();
                        if (!isLocationInsidePolygon(currentLat, currentLng, polygonBoundary)) {
//                            progressBar.setVisibility(View.GONE);
//                            listviewSurveys.setEnabled(true);
//                            showBoundaryAlert();
                            proceedWithSelection(parent, position);

                        } else {
                            proceedWithSelection(parent, position);
                        }
                    } else {
                        Toast.makeText(requireContext(), "Unable to get current location. Please ensure GPS is enabled.", Toast.LENGTH_LONG).show();
                        progressBar.setVisibility(View.GONE);
                        listviewSurveys.setEnabled(true);
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Location Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    listviewSurveys.setEnabled(true);
                });
            }
        });

        if (Utility.isNetworkAvailable(requireContext())) {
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
            UIHelper.showError("Alert!", "Please check Internet connection", requireContext());
        }

        return view;
    }

    private void proceedWithSelection(AdapterView<?> parent, int position) {
        if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeRetailAudit))) {
            Shop shop = (Shop) parent.getItemAtPosition(position);
            BackCheckRetailAudit backCheckRetailAudit = getShopsParameters();
            backCheckRetailAudit.setShopCode(shop.getShopCode());
            Intent i = new Intent(requireContext(), ActivityShopProfile.class);
            i.putExtra("project", project);
            i.putExtra("shop", shop);
            i.putExtra("region", region);
            i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
            startActivity(i);

            listviewSurveys.setEnabled(true);
            progressBar.setVisibility(View.GONE);

        } else if (project.getStudyType().equalsIgnoreCase(getString(R.string.studyTypeSimpleSurvey))) {
            survey = (Survey) parent.getItemAtPosition(position);

            if (runByBackCheckQuestionnaire) {
                getBackCheckTemplate();
            } else {
                getBackCheckQuestionnaire(survey.getId());
            }
        }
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

    private void filterSurveys(String text) {
        // If the original list is empty, there is nothing to filter
        if (fullSurveyList == null || fullSurveyList.isEmpty()) {
            return;
        }

        List<Survey> filteredList = new ArrayList<>();

        // If text is empty, show original full list
        if (text == null || text.isEmpty()) {
            filteredList.addAll(fullSurveyList);
        } else {
            String searchText = text.toLowerCase();
            for (Survey survey : fullSurveyList) {

                // FIXED: Convert long to String first, then check contains.
                // We removed the null check because 'long' is a primitive and cannot be null.
                String responseCodeStr = String.valueOf(survey.getResponseCode());

                if (responseCodeStr.contains(searchText)) {
                    filteredList.add(survey);
                }
            }
        }

        // Render the filtered list
        renderSurveyList(filteredList);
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
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Out of Boundary")
                .setMessage("Sorry, you are out of boundary. You must be inside the designated area to proceed.")
                .setPositiveButton("Back", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void getBackCheckTemplate() {
        if (Utility.isNetworkAvailable(requireContext())) {
            String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetBackcheckQuestionnaireByProjectId) + "/" + project.getId();
            Log.i("Url", url);
            new AsyncHandler(REQUEST_BACK_CHECK_TEMPLATE).execute(url);
        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", requireContext());
            listviewSurveys.setEnabled(true);
            progressBar.setVisibility(View.GONE);
        }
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
            case 1: this.id = region.getCountryId(); break;
            case 2: this.id = region.getStateId(); break;
            case 3: this.id = region.getCityId(); break;
            case 4: this.id = region.getSuperAreaId(); break;
            case 5: this.id = region.getAreaId(); break;
            case 6: this.id = region.getId(); break;
        }
    }

    public void getShopsFromServer() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "_surveys" + waveName, "");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(requireContext())) {
                String url = getString(R.string.baseURL_mobile) + getString(R.string.apiGetRetailAuditResponsesForBackCheck) + "/" + region.getId() + "/" + project.getId() + "/" + waveName;
                Log.i("Url", url);
                new AsyncHandler(REQUEST_SHOPS).execute(url);
            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", requireContext());
            }
        } else {
            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json);
            renderShopList(surveyListFromServer);
        }
    }

    public void getSurveysFromServer() {
        String json = keyValueDB.getValue("user" + user.getId() + "_region" + region.getId() + "s_surveys" + waveName, "");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(requireContext())) {
                validateID();
                String url = getString(R.string.baseURL_mobile) + "getSimpleSurveyResponsesForBackCheckV2";
                Log.i("Url", url);

                JSONObject parameters = new JSONObject();
                try {
                    parameters.put("regionId", id);
                    parameters.put("projectId", project.getId());
                    parameters.put("visitMonth", waveName);
                    parameters.put("level", region.getLevel());
                    parameters.put("surveyDate", selectedDate != null ? selectedDate : "");
                    parameters.put("userId", interviewerId);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                Log.d("JSON OBJECT LIST", parameters.toString());

                RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
                JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, parameters,
                        new Response.Listener<JSONObject>() {
                            @Override
                            public void onResponse(JSONObject response) {
                                try {
                                    if (response.has("BackCheckSurveys") && !response.isNull("BackCheckSurveys")) {

                                        // NEW: BackCheckSurveys can be either a JSONObject OR a JSONArray
                                        Object backCheckSurveys = response.get("BackCheckSurveys");

                                        if (backCheckSurveys instanceof JSONObject) {
                                            // e.g. {"success": true, "message": "Batch complete", "data": []}
                                            JSONObject backCheckObj = (JSONObject) backCheckSurveys;
                                            String message = backCheckObj.optString("message", "No surveys available");

                                            // Use Alert instead of Toast
                                            UIHelper.showError("Alert!", message, requireContext());
                                            renderSurveyList(new ArrayList<>());

                                        } else if (backCheckSurveys instanceof JSONArray) {
                                            // Normal case — array of surveys
                                            JSONArray jsonArray = (JSONArray) backCheckSurveys;
                                            List<Survey> surveyList = Survey.ConvertToSurveyList(jsonArray.toString());
                                            fullSurveyList = new ArrayList<>(surveyList);
                                            renderSurveyList(surveyList);
                                        }

                                    } else {
                                        renderSurveyList(new ArrayList<>());
                                        Toast.makeText(requireContext(), "No surveys found", Toast.LENGTH_SHORT).show();
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    UIHelper.showError("Error", "JSON Parse Error: " + e.getMessage(), requireContext());
                                }

                                if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                UIHelper.showError("Alert!", "No Survey Available: " + error.getMessage(), requireContext());
                                if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
                            }
                        }
                );
                requestQueue.add(jsonObjectRequest);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", requireContext());
            }
        } else {
            List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json);
            fullSurveyList = new ArrayList<>(surveyListFromServer);
            renderSurveyList(surveyListFromServer);
        }
    }

    private void getBackCheckQuestionnaire(long surveyId) {
        if (Utility.isNetworkAvailable(requireContext())) {
            String url = getString(R.string.baseURL_mobile)+"getSimpleSurveyAnswerJSONV2/"+surveyId;
            Log.i("Url", url);
            new AsyncHandler(REQUEST_BACK_CHECK_QUESTIONNAIRE).execute(url);
        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", requireContext());
            listviewSurveys.setEnabled(true);
            progressBar.setVisibility(View.GONE);
        }
    }

    public void renderShopList(List<Shop> surveyList) {
        ShopListAdapter surveyListAdapter = new ShopListAdapter(requireContext(), surveyList);
        listviewSurveys.setAdapter(surveyListAdapter);
    }

    public void renderSurveyList(List<Survey> surveyList) {
        // Add this block to update Activity
        if (getActivity() instanceof NewActivitySurveyList) {
            ((NewActivitySurveyList) getActivity()).updateSurveyCount(surveyList != null ? surveyList.size() : 0);
        }

        SurveyListAdapter surveyListAdapter = new SurveyListAdapter(requireContext(), surveyList);
        listviewSurveys.setAdapter(surveyListAdapter);
    }

    public class AsyncHandler extends AsyncTask<Object, Void, String> {
        String _request;

        AsyncHandler(String request) {
            _request = request;
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];
            try {
                responseObject = new HttpHandler(url, requireContext()).getResponse();
                final String finalResponse = responseObject;

                if (_request.equalsIgnoreCase(REQUEST_SHOPS)) {
                    JsonParser parser = new JsonParser();
                    final String retVal = parser.parse(responseObject).toString();

                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("[]")) {
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", requireContext());
                                    } else {
                                        if (!jsonObject.isNull("BackCheckSurveys")) {
                                            final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                            List<Shop> surveyListFromServer = Shop.ConvertToShopList(json.toString());
                                            renderShopList(surveyListFromServer);
                                        } else {
                                            Toast.makeText(requireContext(), "No shop available for back check", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), requireContext());
                                e.printStackTrace();
                            } finally {
                                listviewSurveys.setEnabled(true);
                                progressBar.setVisibility(View.GONE);
                            }
                        }
                    });
                }
                else if (_request.equalsIgnoreCase(REQUEST_SURVEYS)) {
                    JsonParser parser = new JsonParser();
                    final String retVal = parser.parse(responseObject).toString();

                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (!retVal.equalsIgnoreCase("null") && !retVal.equalsIgnoreCase("BackCheckS")) {
                                    JSONObject jsonObject = new JSONObject(retVal);
                                    if (jsonObject.has("status") && jsonObject.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", requireContext());
                                    } else {
                                        if (!jsonObject.isNull("BackCheckSurveys")) {
                                            final JSONArray json = jsonObject.getJSONArray("BackCheckSurveys");
                                            List<Survey> surveyListFromServer = Survey.ConvertToSurveyList(json.toString());
                                            fullSurveyList = new ArrayList<>(surveyListFromServer);
                                            renderSurveyList(surveyListFromServer);
                                        } else {
                                            Toast.makeText(requireContext(), "No surveys available", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), requireContext());
                                e.printStackTrace();
                            } finally {
                                listviewSurveys.setEnabled(true);
                                progressBar.setVisibility(View.GONE);
                            }
                        }
                    });
                }
                else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_TEMPLATE)) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject jsonObject = new JSONObject(finalResponse);

                                if (jsonObject.has("backCheckQuestionnaire") && !jsonObject.isNull("backCheckQuestionnaire")) {
                                    JSONObject questionnaireObject = jsonObject.getJSONObject("backCheckQuestionnaire");

                                    Intent intent = new Intent(requireContext(), ActivitySurvey.class);
                                    BackCheckSurvey backCheckSurvey = getSurveyParameters();

                                    // Load ONLY Questionnaire JSON (No Answers)
                                    backCheckSurvey.setQnrJSON(questionnaireObject.getJSONObject("questionnaireJSON").toString());
                                    backCheckSurvey.setResponseCode(survey.getResponseCode());

                                    intent.putExtra("project", project);
                                    intent.putExtra("survey", survey);
                                    intent.putExtra("region", region);

                                    // Save to DB
                                    Gson gson = new Gson();
                                    keyValueDB.save("backCheckSurveyObject", gson.toJson(backCheckSurvey));

                                    requireContext().startActivity(intent);
                                } else {
                                    UIHelper.showError("Error", "No Back Check Questionnaire Available", requireContext());
                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", "Template Error: " + e.getMessage(), requireContext());
                                e.printStackTrace();
                            } finally {
                                listviewSurveys.setEnabled(true);
                                progressBar.setVisibility(View.GONE);
                            }
                        }
                    });
                }
                else if (_request.equalsIgnoreCase(REQUEST_BACK_CHECK_QUESTIONNAIRE)) {
                    JsonParser parser = new JsonParser();
                    final String retVal = parser.parse(responseObject).toString();

                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject jsonObject = new JSONObject(retVal);
                                if (jsonObject.has("status") && jsonObject.getInt("status") == 400) {
                                    UIHelper.showError("Error", "No Back Check Questionnaire Available", requireContext());
                                } else {
                                    if (!jsonObject.isNull("answerJson") && !jsonObject.isNull("questionnairJson")) {
                                        String QNR = jsonObject.getJSONObject("questionnairJson").toString();
                                        String ANSR = jsonObject.getJSONObject("answerJson").toString();

                                        BackCheckSurvey backCheckSurvey = getSurveyParameters();
                                        backCheckSurvey.setResponseCode(survey.getResponseCode());
                                        backCheckSurvey.setQnrJSON(QNR);
                                        backCheckSurvey.setAnswerJSON(ANSR); // Load Answers

                                        // Save to DB
                                        Gson gson = new Gson();
                                        keyValueDB.save("backCheckSurveyObject", gson.toJson(backCheckSurvey));

                                        Intent i = new Intent(requireContext(), ActivitySurvey.class);
                                        i.putExtra("project", project);
                                        i.putExtra("survey", survey);
                                        i.putExtra("region", region);
                                        startActivity(i);
                                    }
                                }
                            } catch (Exception e) {
                                UIHelper.showError("Alert!", e.getMessage(), requireContext());
                                e.printStackTrace();
                            } finally {
                                listviewSurveys.setEnabled(true);
                                progressBar.setVisibility(View.GONE);
                            }
                        }
                    });
                }

            } catch (Exception e) {
                final String errMsg = e.getMessage();
                if(getActivity() != null) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            UIHelper.showError("Alert!", errMsg, requireContext());
                            listviewSurveys.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                        }
                    });
                }
                e.printStackTrace();
            }
            return responseObject;
        }
    }
}

