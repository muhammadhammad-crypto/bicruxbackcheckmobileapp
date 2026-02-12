package com.md.bi;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.md.bi.Database.AppDatabase;
import com.md.bi.Database.DBEntity.AssetEntity;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Project;
import com.md.bi.Model.Question;
import com.md.bi.Model.Region;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.Model.User;
import com.md.bi.adapter.QuestionAdapter;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.Executors;

public class ActivityResult extends AppCompatActivity {

    KeyValueDB keyValueDB;
    Project project;
    SubArea region;
    Survey survey;
    BackCheckSurvey backCheckSurvey;
    User user;
    LinearLayout mainLayout;
    TextView resultText;
    Button nextButton;
    ListView listView;
    String backCheckResult;
    private AppDatabase roomDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        mainLayout = (LinearLayout) findViewById(R.id.main);
        resultText = (TextView) findViewById(R.id.result);
        nextButton = (Button) findViewById(R.id.btnNext);
        listView = (ListView) findViewById(R.id.recyclerViewQuestions);
        mainLayout.setVisibility(View.GONE);
        keyValueDB = new KeyValueDB(getSharedPreferences(getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        project = (Project) getIntent().getSerializableExtra("project");
        region = (SubArea) getIntent().getSerializableExtra("region");
        survey = (Survey) getIntent().getSerializableExtra("survey");
        getUser();
        String backCheckSurveyObject = keyValueDB.getValue("BACKCHECKSURVEYOBJECT","");
        if (!backCheckSurveyObject.isEmpty()){
            try {
                Gson gson = new Gson();
                Type type = new TypeToken<BackCheckSurvey>(){}.getType();
                backCheckSurvey = gson.fromJson(backCheckSurveyObject, type);
            } catch (Exception e){
                e.printStackTrace();
            }
        }
        roomDb = AppDatabase.getDatabase(this);


        syncSurvey();
    }

    private void getUser() {
        user = User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }

    private void syncSurvey(){
        if (Utility.isNetworkAvailable(ActivityResult.this)){
            ProgressDialog progressDialog = new ProgressDialog(ActivityResult.this);
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Syncing Responses");
            progressDialog.setCancelable(false);
            progressDialog.show();
            String url = getString(R.string.R3baseURL)+"syncCustomizeBackCheckResponses";
            JSONObject parameters = new JSONObject();
            try {
                parameters.put("simpleSurveyResponseId",survey.getId());
                parameters.put("userId", user.getId());
                parameters.put("projectId", backCheckSurvey.getProjectId());
                parameters.put("lat", backCheckSurvey.getLat());
                parameters.put("lng", backCheckSurvey.getLng());
                parameters.put("startTime", backCheckSurvey.getStartTime());
                parameters.put("endTime", backCheckSurvey.getEndTime());
                parameters.put("subAreaName", backCheckSurvey.getSubAreaName());
                parameters.put("subAreaId", backCheckSurvey.getSubAreaId());
                parameters.put("countryId", backCheckSurvey.getCountryId());
                parameters.put("stateId", backCheckSurvey.getStateId());
                parameters.put("cityId", backCheckSurvey.getCityId());
                parameters.put("superAreaId", backCheckSurvey.getSuperAreaId());
                parameters.put("areaId", backCheckSurvey.getAreaId());
                parameters.put("level", backCheckSurvey.getLevel());
                parameters.put("LOI", backCheckSurvey.getLOI());
                parameters.put("responseCode", String.valueOf(survey.getResponseCode()));
                Object answerJSON = new JSONObject(backCheckSurvey.getAnswerJSON());
                parameters.put("answerJSON", answerJSON);
                parameters.put("visitMonth", backCheckSurvey.getVisitMonth());
            } catch (JSONException e) {
                e.printStackTrace();
            }

            RequestQueue requestQueue = Volley.newRequestQueue(ActivityResult.this);
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, parameters, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    progressDialog.dismiss();
                    try {
                        if (response.has("status") && response.getInt("status") == 201) {
                            JSONObject dataObject = response.getJSONObject("data");
                            if (dataObject.has("recordId")) {
                                int recordId = dataObject.getInt("recordId");
                                updateAssetsWithRecordId(recordId);
                            }
                            JSONObject backCheckObject = dataObject.getJSONObject("backCheck");
                            renderScreen(backCheckObject);
                        }
                    } catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    String errorBody = "";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        errorBody = new String(error.networkResponse.data);
                    }
                    UIHelper.showError("Connection Error", "Server returned: " + error.toString(), ActivityResult.this);
                }
            });
            requestQueue.add(jsonObjectRequest);
        }
    }

    private void updateAssetsWithRecordId(int recordId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String surveyId = String.valueOf(survey.getResponseCode());
                List<AssetEntity> assets = roomDb.assetDao().getAssetsByResponseCode(surveyId);

                if (assets != null && !assets.isEmpty()) {
                    for (AssetEntity asset : assets) {
                        asset.setBcqResponseId(recordId);
                        roomDb.assetDao().update(asset);
                        AppLogger.i("DB_UPDATE", "Updated Asset: " + asset.getFileName() + " with bcqResponseId: " + recordId);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void renderScreen(JSONObject backCheckObject){
        mainLayout.setVisibility(View.VISIBLE);
        try {
            backCheckResult = backCheckObject.getString("result");
            resultText.setText("RESULT: "+backCheckResult);
            keyValueDB.save("backCheckResult",backCheckResult);

            List<Question> questionList = Question.convertToList(backCheckObject.getJSONArray("comparisons").toString());
            QuestionAdapter questionAdapter = new QuestionAdapter(ActivityResult.this, questionList);
            listView.setAdapter(questionAdapter);
        } catch (Exception e){
            e.printStackTrace();
        }
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ActivityResult.this, ActivityStatus.class);
                backCheckResult = keyValueDB.getValue("backCheckResult","");
                intent.putExtra("project", project);
                intent.putExtra("BCResult", backCheckResult);
                intent.putExtra("survey", survey);
                intent.putExtra("region", region);
                startActivity(intent);
                finish();
            }
        });
    }
}
