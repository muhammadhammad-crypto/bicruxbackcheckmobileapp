package com.md.bi.JavaScriptInterface;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Environment;
import android.util.Base64;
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
import com.md.bi.Database.DBEntity.AssetInfoEntity;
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
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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

            JSONObject jsonObject = new JSONObject(audioStates);

            String pageStartTime = jsonObject.has("startTime") ? jsonObject.getString("startTime") : Utility.getCurrentTime();
            String pageEndTime = jsonObject.has("endTime") ? jsonObject.getString("endTime") : Utility.getCurrentTime();
            String loi = jsonObject.optString("LOI", "00:00:00");

            Log.i("AudioTimes", "Name: " + valName + " | Start: " + pageStartTime + " | End: " + pageEndTime);

            for (int i = 0; i < audioDataList.size(); i++) {
                if (valName.equalsIgnoreCase(audioDataList.get(i).getName())) {
                    audioFound = true;
                    File file = new File(audioDataList.get(i).getValue());
                    if (file.exists()) {
                        file.delete();
                    }

                    audioData = new AudioData();
                    audioData.setName(valName);
                    audioData.setValName(name);
                    audioData.setLOI(loi);

                    File newFile = saveBase64ToMp3(data, name, projectName);
                    if (newFile != null) {
                        audioData.setValue(newFile.getAbsolutePath());
                        audioDataList.set(i, audioData);
                        addAudioInAssets(_backCheckSurvey, audioData, Utility.getFilesize(newFile.getAbsolutePath()), pageStartTime, pageEndTime);
                    }
                }
            }

            if (!audioFound) {
                audioData = new AudioData();
                audioData.setName(valName);
                audioData.setValName(name);
                audioData.setLOI(loi);

                File file = saveBase64ToMp3(data, name, projectName);
                if (file != null) {
                    audioData.setValue(file.getAbsolutePath());
                    audioDataList.add(audioData);
                    addAudioInAssets(_backCheckSurvey, audioData, Utility.getFilesize(file.getAbsolutePath()), pageStartTime, pageEndTime);
                }
            }

        } catch (Exception e) {
            AppLogger.i("Exception", e.getMessage());
        }
    }

    private String addTime(String startTime, String loi) {
        try {
            java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault());

            java.util.Date startDate = df.parse(startTime);
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(startDate);

            String[] parts = loi.split(":");
            int hours = 0, minutes = 0, seconds = 0;
            if (parts.length == 3) {
                hours = Integer.parseInt(parts[0]);
                minutes = Integer.parseInt(parts[1]);
                seconds = Integer.parseInt(parts[2]);
            }

            cal.add(java.util.Calendar.HOUR_OF_DAY, hours);
            cal.add(java.util.Calendar.MINUTE, minutes);
            cal.add(java.util.Calendar.SECOND, seconds);

            return df.format(cal.getTime());
        } catch (Exception e) {
            e.printStackTrace();
            return startTime;
        }
    }

    private void addAudioInAssets(BackCheckSurvey survey, AudioData audioData, long size, String pStartTime, String pEndTime) {
        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String fullPath = audioData.getValue();
                    String fileName = new File(fullPath).getName();
                    String fileNameNoExt = fileName.contains(".")
                            ? fileName.substring(0, fileName.lastIndexOf("."))
                            : fileName;
                    String assetName = audioData.getName();

                    AssetEntity asset = new AssetEntity(
                            survey.getUserId(),
                            survey.getProjectId(),
                            _project.getProjectName(),
                            String.valueOf(survey.getResponseCode()),
                            assetName,
                            fileNameNoExt,
                            fileName,
                            fullPath,
                            "Audio",
                            Utility.getCurrentDateTime()
                    );
                    long newAssetId = roomDb.assetDao().insert(asset);

                    String lat = keyValueDB.getValue("qnrlat", "0.0");
                    String lng = keyValueDB.getValue("qnrlng", "0.0");
                    String surveyGuid = String.valueOf(survey.getResponseCode());

                    String startDate = (survey.getFieldStartDate() != null && !survey.getFieldStartDate().isEmpty())
                            ? survey.getFieldStartDate() : Utility.getCurrentDate();
                    String endDate = (survey.getFieldEndDate() != null && !survey.getFieldEndDate().isEmpty())
                            ? survey.getFieldEndDate() : Utility.getCurrentDate();

                    String audioLOI = (audioData.getLOI() != null) ? audioData.getLOI() : "0:0:0";
                    String finalStartTime = (pStartTime != null && !pStartTime.isEmpty()) ? pStartTime : Utility.getCurrentTime();
                    String calculatedEndTime = addTime(finalStartTime, audioLOI);

                    AssetInfoEntity assetInfo = new AssetInfoEntity(
                            newAssetId,
                            surveyGuid,
                            String.valueOf(survey.getProjectId()),
                            String.valueOf(size),
                            startDate,
                            endDate,
                            finalStartTime,
                            calculatedEndTime,
                            audioLOI,
                            lat,
                            lng,
                            "unSynced"
                    );

                    roomDb.assetInfoDao().insert(assetInfo);
                    AppLogger.i("RoomDB", "Audio Saved: " + finalStartTime + " to " + calculatedEndTime);
                } catch (Exception e) {
                    AppLogger.i("RoomDB Audio Error", e.toString());
                }
            }
        });
    }


    private File saveBase64ToMp3(String base64Data, String fileName, String projectName) {
        try {
            String root = Environment.getExternalStorageDirectory().toString();
            File dir = new File(root + "/.BiCruxBackCheck/" + projectName + "/Audios");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(dir, fileName + ".mp3");

            String encodedString = base64Data;
            if (encodedString.contains(",")) {
                encodedString = encodedString.split(",")[1];
            }

            byte[] decodedBytes = Base64.decode(encodedString, Base64.DEFAULT);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(decodedBytes);
            fos.close();

            return file;
        } catch (IOException e) {
            AppLogger.i("SaveMP3Error", e.toString());
            e.printStackTrace();
            return null;
        }
    }

    @JavascriptInterface
    public void setClickedImageName(String name) {
        ActivitySurvey.currentAssetName = name;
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


            keyValueDB.clearValue("qnrlat");
            keyValueDB.clearValue("qnrlng");
            AppLogger.i("Survey", "Complete");

            if (keyValueDB.getValue("backCheckQuestionnaireFlag","").equalsIgnoreCase("true")){
                sendToResultActivity();
            } else {
                if(!isViewMode){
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
                parameters.put("surveyId", survey1.getId());
                parameters.put("projectId", backCheckSurvey.getProjectId());
                parameters.put("sectionId", -1);
                parameters.put("questionnaireId", 0);
                parameters.put("lat", backCheckSurvey.getLat());
                parameters.put("lng", backCheckSurvey.getLng());
                Object answerJSON = new JSONObject(backCheckSurvey.getAnswerJSON());
                parameters.put("answerJSON", answerJSON);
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
                parameters.put("guid", backCheckSurvey.getGUID());
                parameters.put("visitMonth",  backCheckSurvey.getVisitMonth());
                parameters.put("fieldStartDate",  backCheckSurvey.getFieldStartDate());
                parameters.put("fieldEndDate",  backCheckSurvey.getFieldEndDate());
                parameters.put("questionnaireVersion",  "1.0");
                parameters.put("applicationVersion",  "1.0");
                parameters.put("surveyQuotaResponse", "");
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
                                        ActivityAddSurvey.assets.remove(0);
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
                Intent intent = new Intent(mContext, NewActivitySurveyList.class);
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
                                uploadImage();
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