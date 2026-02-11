package com.md.bi.JavaScriptInterface;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.md.bi.ActivityAddSurvey;
import com.md.bi.ActivityBackCheckSKUS;
import com.md.bi.ActivityCategories;
import com.md.bi.ActivityRegions;
import com.md.bi.ActivityResult;
import com.md.bi.ActivityStatus;
import com.md.bi.ActivitySurvey;
import com.md.bi.ActivitySurveyList;
import com.md.bi.Database.AppDatabase;
import com.md.bi.Database.DBEntity.AssetEntity;
import com.md.bi.Model.AudioData;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.NewActivitySurveyList;
import com.md.bi.R;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;


public class JavaScriptInterface {

    AppCompatActivity mContext;
    String questionnaireJSON = "";
    KeyValueDB keyValueDB;
    BackCheckSurvey _backCheckSurvey;
    SubArea _region;
    Project _project;
    List<String> _updatedAssets;
    boolean isViewMode;
    Survey survey1;
    AppDatabase roomDb;
    List<AudioData> audioDataList;

    public JavaScriptInterface(AppCompatActivity c, String questionnaire, BackCheckSurvey survey, SubArea region,Project project, Boolean isViewMode, Survey survey1) {
        mContext = c;
        this.questionnaireJSON = questionnaire;
        _backCheckSurvey = survey;
        _region = region;
        _project = project;
        _updatedAssets = new ArrayList<>();
        keyValueDB = new KeyValueDB(c.getSharedPreferences(c.getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        this.isViewMode = isViewMode;
        this.survey1 = survey1;
        roomDb = AppDatabase.getDatabase(mContext);
        audioDataList = new ArrayList<>();
    }

    @JavascriptInterface
    public boolean getIsViewMode(){
        if (isViewMode){
            if (keyValueDB.getValue("backCheckQuestionnaireFlag","").equalsIgnoreCase("true")){
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }

    }
    @JavascriptInterface
    public String getFromAndroid() {

        return questionnaireJSON;
    }

    @JavascriptInterface
    public String getAnswerJSON() {

        return _backCheckSurvey.getAnswerJSON() == null ? new Gson().toJson("") : _backCheckSurvey.getAnswerJSON();
    }

    @JavascriptInterface
    public void sendAudioData(String data, String name, String valName, String audioStates) {
        try {
            AudioData audioData = null;
            boolean audioFound = false;

            String projectName = _project.getProjectName();

            Log.i("audioStates", audioStates);

            for (int i = 0; i < audioDataList.size(); i++) {
                if (valName.equalsIgnoreCase(audioDataList.get(i).getValName())) {
                    audioFound = true;
                    File file = new File(audioDataList.get(i).getValue());
                    if (file.exists()){
                        file.delete();
                    }
                    JSONObject jsonObject = new JSONObject(audioStates);
                    audioData = new AudioData();
                    audioData.setName(name);
                    audioData.setValName(valName);
                    audioData.setValue(data); // In a real scenario, you might append bytes here
                    audioData.setLOI(jsonObject.getString("LOI"));

                    File newFile = Utility.convertToAudio(mContext, audioData, projectName);
                    audioData.setValue(newFile.getAbsolutePath());
                    audioDataList.set(i, audioData);

                    addAudioInAssets(_backCheckSurvey, audioData, Utility.getFilesize(newFile.getAbsolutePath()));
                }
            }

            if (!audioFound) {
                JSONObject jsonObject = new JSONObject(audioStates);
                audioData = new AudioData();
                audioData.setName(name);
                audioData.setValue(data);
                audioData.setValName(valName);
                audioData.setLOI(jsonObject.getString("LOI"));

                File file = Utility.convertToAudio(mContext, audioData, projectName);
                audioData.setValue(file.getAbsolutePath());
                audioDataList.add(audioData);

                addAudioInAssets(_backCheckSurvey, audioData, Utility.getFilesize(file.getAbsolutePath()));
            }

        } catch (Exception e) {
            AppLogger.i("Exception", e.getMessage());
        }
    }

    private void addAudioInAssets(BackCheckSurvey survey, AudioData audioData, long size) {
        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    AssetEntity asset = new AssetEntity(
                            survey.getUserId(),
                            survey.getProjectId(),
                            String.valueOf(survey.getResponseCode()),
                            audioData.getName(),
                            audioData.getValue(),
                            "Audio",
                            Utility.getCurrentDateTime()
                    );

                    roomDb.assetDao().insert(asset);
                    AppLogger.i("RoomDB", "Audio Saved: " + audioData.getName());
                } catch (Exception e) {
                    AppLogger.i("RoomDB Audio Error", e.toString());
                }
            }
        });
    }

    private void addImageInAssets(BackCheckSurvey survey, File file, long size) {
        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    AssetEntity asset = new AssetEntity(
                            survey.getUserId(),
                            survey.getProjectId(),
                            String.valueOf(survey.getResponseCode()),
                            file.getName(),
                            file.getAbsolutePath(),
                            "Image",
                            Utility.getCurrentDateTime()
                    );

                    roomDb.assetDao().insert(asset);
                    AppLogger.i("RoomDB", "Image Saved: " + file.getName());
                } catch (Exception e) {
                    AppLogger.i("RoomDB Image Error", e.toString());
                }
            }
        });
    }

    @JavascriptInterface
    public void sendData(String surveyData) {
        Log.i("surveyData====>", surveyData);
        try {
            Project project = Project.getProjectById(keyValueDB.getValue("projectJSON", ""), _backCheckSurvey.getProjectId());

            AppLogger.i("saving lat", keyValueDB.getValue("qnrlat", ""));
            AppLogger.i("saving lng", keyValueDB.getValue("qnrlng", ""));
            Double lat = Double.parseDouble(keyValueDB.getValue("qnrlat", "").isEmpty() ? "0.0" : keyValueDB.getValue("qnrlat", ""));
            Double lng = Double.parseDouble(keyValueDB.getValue("qnrlng", "").isEmpty() ? "0.0" : keyValueDB.getValue("qnrlng", ""));
            _backCheckSurvey.setLat(lat);
            _backCheckSurvey.setLng(lng);
            _backCheckSurvey.setEndTime(Utility.getCurrentDateTime());
            _backCheckSurvey.setLOI(Utility.getLOI(_backCheckSurvey.getEndTime(), _backCheckSurvey.getStartTime()));
            _backCheckSurvey.setAnswerJSON(surveyData);
            String id = Utility.createTransactionID();
            _backCheckSurvey.setGUID(id);

//               Toast.makeText(mContext, "survey data==> "+ surveyData, Toast.LENGTH_SHORT).show();

            keyValueDB.clearValue("qnrlat");
            keyValueDB.clearValue("qnrlng");
            AppLogger.i("Survey", "Complete");
            //uploadImage();
            if (keyValueDB.getValue("backCheckQuestionnaireFlag","").equalsIgnoreCase("true")){
                sendToResultActivity();
            } else {
                if(!isViewMode){
//                uploadImage();
                    syncNewSurvey(_backCheckSurvey);
                }else {
                    sendToStatusActivity();
                }
            }

        } catch (Exception e) {
            AppLogger.i("Exception", e.getMessage());
            Log.i("Exception", e.getMessage());
            UIHelper.showError("Exception", e.getMessage(), mContext);
        }
    }

    public byte[] addAll(final byte[] array1, byte[] array2) {
        byte[] joinedArray = Arrays.copyOf(array1, array1.length + array2.length);
        System.arraycopy(array2, 0, joinedArray, array1.length, array2.length);
        return joinedArray;
    }

    public byte[] concatenateByteArrays(List<byte[]> blocks) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        for (byte[] b : blocks) {
            os.write(b, 0, b.length);
        }
        return os.toByteArray();
    }


    @JavascriptInterface
    public boolean getLeftToRightSettings() {

        boolean textAlignment = Boolean.parseBoolean(keyValueDB.getValue("textAlignment", ""));
        return textAlignment;
    }

    @JavascriptInterface
    public boolean getUrduFontSettings() {

        boolean urduFontSettings = Boolean.parseBoolean(keyValueDB.getValue("urduFont", ""));
        return urduFontSettings;
    }

    @JavascriptInterface
    public int getFontSize() {

        int fontSize = Integer.parseInt(keyValueDB.getValue("fontSize", "").isEmpty() ? "14"
                : keyValueDB.getValue("fontSize", ""));
        return fontSize;
    }
    private List<Survey> removeCurrentSurvey(String json, long surveyId)
    {
        List<Survey> surveyListFromServer =    Survey.ConvertToSurveyList(json);
        List<Survey> updateSurveyList = new ArrayList<>();
        if (surveyListFromServer!=null) {
            for (Survey item : surveyListFromServer) {
                if (item.getResponseCode() != surveyId) {
                    updateSurveyList.add(item);
                }
            }
        }
        return updateSurveyList;
    }


    private void sendToResultActivity(){
        Intent intent = new Intent(mContext, ActivityResult.class);
        intent.putExtra("project",_project);
        intent.putExtra("survey",survey1);
        intent.putExtra("region",_region);
        Gson gson = new Gson();
        keyValueDB.save("BACKCHECKSURVEYOBJECT",gson.toJson(_backCheckSurvey));
        mContext.startActivity(intent);
        mContext.finish();
    }

    public void sendToStatusActivity() {
        Intent intent = new Intent(mContext, ActivityStatus.class);
        intent.putExtra("project", _project);
        intent.putExtra("survey", survey1);
        intent.putExtra("region", _region);
        mContext.startActivity(intent);
        mContext.finish();
    }

    public void syncNewSurvey(BackCheckSurvey backCheckSurvey){
        if(Utility.isNetworkAvailable(mContext)){
            JSONObject parameters = new JSONObject();
            try{
                parameters.put("userId", backCheckSurvey.getUserId());
                parameters.put("projectId", backCheckSurvey.getProjectId());
                parameters.put("sectionId", -1);
                parameters.put("questionnaireId", 0);
                parameters.put("lat", backCheckSurvey.getLat());
                parameters.put("lng", backCheckSurvey.getLng());
                Object answerJSON = new JSONObject(backCheckSurvey.getAnswerJSON());
                parameters.put("answerJSON", answerJSON);
//                Object answerResult = new JSONArray(survey.getParseJSON());
//                parameters.put("answerResult",answerResult );
                parameters.put("startDateTime", backCheckSurvey.getStartTime());
                parameters.put("endDateTime", backCheckSurvey.getEndTime());
                parameters.put("subAreaName", backCheckSurvey.getSubAreaName());
                parameters.put("subAreaId", backCheckSurvey.getSubAreaId());
                parameters.put("countryId", backCheckSurvey.getCountryId());
                parameters.put("stateId", backCheckSurvey.getStateId());
                parameters.put("cityId", backCheckSurvey.getCityId());
                parameters.put("superAreaId", backCheckSurvey.getSuperAreaId());
                parameters.put("areaId", backCheckSurvey.getAreaId());
                parameters.put("level", backCheckSurvey.getLevel());
                parameters.put("gpsPoints", 0);
                parameters.put("LOI", backCheckSurvey.getLOI());

                parameters.put("surveyNature", "BCAPP_PENDING");
//            String id = Utility.createTransactionID();
                parameters.put("guid", backCheckSurvey.getGUID());
                parameters.put("visitMonth",  backCheckSurvey.getVisitMonth());
                parameters.put("fieldStartDate",  backCheckSurvey.getFieldStartDate());
                parameters.put("fieldEndDate",  backCheckSurvey.getFieldEndDate());
                parameters.put("questionnaireVersion",  "1.0");
//            parameters.put("recordStatus",  survey.getRecordStatus());
                parameters.put("applicationVersion",  "1.0");
                parameters.put("surveyQuotaResponse", "");
//            if (survey.getQuotaItem() == null){
//                parameters.put("surveyQuotaResponse",  "");
//            }else {
//                Object quotaJSON = new JSONObject(survey.getQuotaItem());
//                parameters.put("surveyQuotaResponse", quotaJSON);
//            }
//            if (survey.getProjectId() == 327)
//            {
//                parameters.put("quotaStatus",  "sampleComposition");
//            }
//            else
//            {
//                parameters.put("quotaStatus",  "fixedQuota");
//            }
                parameters.put("quotaStatus",  "fixedQuota");
                parameters.put("roleGroup",  "Mobile");
                parameters.put("noOfExpectedQuestions",  0);
                parameters.put("noOfExpectedImages",  0);
                parameters.put("noOfExpectedAudios",  0);
                parameters.put("noOfPages",  0);
                parameters.put("receivedNoOfQuestions",  0);
                parameters.put("receivedNoOfMicrophones",  0);
                parameters.put("receivedNoOfImages",  0);
                parameters.put("physicalNoOfImages",  0);
                parameters.put("physicalNoOfMicrophones",  0);
            } catch (JSONException jsonException) {
                jsonException.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
            String url =  mContext.getString(R.string.R3baseURL)+"simpleSurvey_responses_V1_2";
            Log.i("Url", url);
            Log.i("params", String.valueOf(parameters));
            new AsyncHandler().execute(url, parameters);
        }else {
            UIHelper.showError("Alert!", "Please check Internet connection", mContext);
        }
    }
    public  void  syncBackCheckData(BackCheckSurvey backCheckRetailAudit)
    {

        JSONObject parameters = new JSONObject();

        try {
            parameters.put("userId", backCheckRetailAudit.getUserId());
            parameters.put("projectId", backCheckRetailAudit.getProjectId());
            parameters.put("lat", backCheckRetailAudit.getLat());
            parameters.put("lng", backCheckRetailAudit.getLng());
            parameters.put("startTime", backCheckRetailAudit.getStartTime());
            parameters.put("endTime", backCheckRetailAudit.getEndTime());
            parameters.put("subAreaName", backCheckRetailAudit.getSubAreaName());
            parameters.put("subAreaId", backCheckRetailAudit.getSubAreaId());
            parameters.put("countryId", backCheckRetailAudit.getStateId());
            parameters.put("stateId", backCheckRetailAudit.getStateId());
            parameters.put("cityId", backCheckRetailAudit.getCityId());
            parameters.put("superAreaId", backCheckRetailAudit.getSuperAreaId());
            parameters.put("areaId", backCheckRetailAudit.getAreaId());
            parameters.put("level", backCheckRetailAudit.getLevel());
            parameters.put("LOI", backCheckRetailAudit.getLOI());
            parameters.put("responseCode", String.valueOf(backCheckRetailAudit.getResponseCode()));
            Object answerJSON = new JSONObject(backCheckRetailAudit.getAnswerJSON());
            parameters.put("answerJSON", answerJSON);
            parameters.put("visitMonth", backCheckRetailAudit.getVisitMonth());
            Object assetJSON = new JSONArray(backCheckRetailAudit.getSurveyAssets());
            parameters.put("surveyAssets", assetJSON);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String url = mContext.getString(R.string.R3baseURL)+"syncCustomizeBackCheckResponses";
        Log.i("Url", url);
        AppLogger.i("REQUEST_SYNC", url);
        AppLogger.i("params", parameters.toString());
        new AsyncHandler().execute(url, parameters);
        //uploadImage();

    }
    private void uploadImage() {
        ProgressDialog pDialog = new ProgressDialog(mContext);
        if(Utility.isNetworkAvailable(mContext)) {
            if (ActivityAddSurvey.assets.size() > 0) {
                File file = new File(ActivityAddSurvey.assets.get(0));
                if (file.exists()) {
                    AppLogger.i("File Category Exist");
                    if (!pDialog.isShowing()) {
                        pDialog.setIndeterminate(true);
                        pDialog.setMessage("Upload Images");
                        pDialog.setCancelable(false);
                        pDialog.show();
                    }
                    Ion.with(mContext)
                            .load(mContext.getString(R.string.R3baseURL) + "syncSimpleSurveyImages")
                            .setMultipartFile("image", "image/jpeg", file)
                            .asJsonObject()
                            .setCallback(new FutureCallback<JsonObject>() {
                                @Override
                                public void onCompleted(Exception e, JsonObject result) {

                                    //do stuff with result
                                    if (result != null && result.get("status").getAsInt() == 200) {

                                        String message = result.get("data").getAsJsonObject().get("message").getAsString();
//                                    String url = result.get("data").getAsJsonObject().get("url").getAsString();
//                                    _updatedAssets.add(url);
                                        ActivityAddSurvey.assets.remove(0);
//                                    AppLogger.i(message);
//                                    AppLogger.i(url);
                                        Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
                                        if (pDialog.isShowing()) {
                                            pDialog.dismiss();
                                        }
                                        uploadImage();

                                    } else if (result != null && result.get("status").getAsInt() == 400) {
                                        if (pDialog.isShowing()) {
                                            pDialog.dismiss();
                                        }
                                        String message = result.get("error").getAsString();
                                        Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
                                        AppLogger.i("Error", message);
                                    } else {
                                        if (pDialog.isShowing()) {
                                            pDialog.dismiss();
                                            AppLogger.i("Exception category", e.getMessage());
                                        }
                                    }
                                }
                            });
                }
            } else {
                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }
//            _backCheckSurvey.setSurveyAssets(new Gson().toJson(_updatedAssets));
                //syncBackCheckData(_backCheckSurvey);
//            syncNewSurvey(_backCheckSurvey);
                Intent intent = new Intent(mContext, NewActivitySurveyList.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("project", _project);
                intent.putExtra("region", _region);
                mContext.startActivity(intent);
                mContext.finish();
            }
        }else {
            UIHelper.showError("Alert!", "Please check Internet connection", mContext);

        }
    }
    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;


        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(mContext);

            pDialog.setMessage("Saving Data");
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

                JSONObject jsonObject = (JSONObject) params[1];
                responseObject = new HttpHandler(url, jsonObject, mContext).PostServer();
                JsonParser parser = new JsonParser();
                String retVal = parser.parse(responseObject).toString();
                final JSONObject json = new JSONObject(retVal);
                final Gson gson = new Gson();
                mContext.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Log.d("SurveySyncResponse", "Full JSON: " + json.toString());
                            if (json.getInt("status") == 200) {
//                                String message = json.getJSONObject("data").getString("message");
//                                Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
//                                String json =  keyValueDB.getValue("user" + _backCheckSurvey.getUserId() + "_region" + _region.getId() + "_surveys"+_backCheckSurvey.getVisitMonth(),"");
//                                List<Survey> surveys =   removeCurrentSurvey(json,_backCheckSurvey.getResponseCode());
//                                keyValueDB.save("user" + _backCheckSurvey.getUserId() + "_region" + _region.getId() + "_surveys"+_backCheckSurvey.getVisitMonth(),
//                                        new Gson().toJson(surveys));
                                uploadImage();
//                                Intent intent = new Intent(mContext, NewActivitySurveyList.class);
//                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                                intent.putExtra("project",_project);
//                                intent.putExtra("region", _region);
//                                mContext.startActivity(intent);
                                //mContext.finish();
                            } else if (json.getInt("status") == 400) {
                                String message = json.getString("error");
                                Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(mContext, "Internal error occured", Toast.LENGTH_SHORT).show();
                                syncNewSurvey(_backCheckSurvey);
                            }
                        } catch (Exception ex) {
                            UIHelper.showError("Exception",ex.getMessage(),mContext);
                        }
                    }
                });

            } catch (JSONException e) {
                e.printStackTrace();
            }


            return responseObject;
        }
    }


}
