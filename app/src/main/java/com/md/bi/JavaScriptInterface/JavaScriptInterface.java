package com.md.bi.JavaScriptInterface;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.ActivitySurveyList;
import com.md.bi.Model.BackCheckSurvey;
import com.md.bi.Model.Project;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.Survey;
import com.md.bi.R;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class JavaScriptInterface {

    AppCompatActivity mContext;
    String questionnaireJSON = "";
    KeyValueDB keyValueDB;
    BackCheckSurvey _backCheckSurvey;
    SubArea _region;
    Project _project;


    public JavaScriptInterface(AppCompatActivity c, String questionnaire, BackCheckSurvey survey, SubArea region,Project project) {
        mContext = c;
        this.questionnaireJSON = questionnaire;
        _backCheckSurvey = survey;
        _region = region;
        _project = project;
        keyValueDB = new KeyValueDB(c.getSharedPreferences(c.getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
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

               Toast.makeText(mContext, "survey data==> "+ surveyData, Toast.LENGTH_SHORT).show();

            keyValueDB.clearValue("qnrlat");
            keyValueDB.clearValue("qnrlng");
            AppLogger.i("Survey", "Complete");
           syncBackCheckData(_backCheckSurvey);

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
            Object originalShopSKUS = new JSONObject(backCheckRetailAudit.getAnswerJSON());
            parameters.put("answerJSON", originalShopSKUS);
            parameters.put("visitMonth", backCheckRetailAudit.getVisitMonth());

        } catch (JSONException e) {
            e.printStackTrace();
        }
        String url = mContext.getString(R.string.R3baseURL)+"syncCustomizeBackCheckResponses";
        Log.i("Url", url);
        AppLogger.i("REQUEST_SYNC", url);
        AppLogger.i("params", parameters.toString());
        new AsyncHandler().execute(url, parameters);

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
                            if (json.getInt("status") == 200) {
                                String message = json.getJSONObject("data").getString("message");
                                Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
                                String json =  keyValueDB.getValue("user" + _backCheckSurvey.getUserId() + "_region" + _region.getId() + "_surveys"+_backCheckSurvey.getVisitMonth(),"");
                                List<Survey> surveys =   removeCurrentSurvey(json,_backCheckSurvey.getResponseCode());
                                keyValueDB.save("user" + _backCheckSurvey.getUserId() + "_region" + _region.getId() + "_surveys"+_backCheckSurvey.getVisitMonth(),
                                        new Gson().toJson(surveys));
                                Intent intent = new Intent(mContext, ActivitySurveyList.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                intent.putExtra("project",_project);
                                intent.putExtra("region", _region);
                                mContext.startActivity(intent);
                                mContext.finish();
                            } else if (json.getInt("status") == 400) {
                                String message = json.getString("error");
                                Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(mContext, "Internal error occured", Toast.LENGTH_SHORT).show();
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
