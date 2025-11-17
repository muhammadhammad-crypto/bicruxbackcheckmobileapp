package com.md.bi;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.md.bi.Model.Project;
import com.md.bi.Model.Region;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.User;
import com.md.bi.adapter.NearByAreaAdapter;
import com.md.bi.adapter.RegionAdapter;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ActivityRegions extends AppCompatActivity {

    MaterialButton btnNext;
    Project project;
    KeyValueDB keyValueDB;
    Toolbar toolbar;
    User user;
    String REQUEST_ASSIGNED_REGION = "assignRegions";
    String REQUEST_NEXT_LEVEL = "nextLevel";
    String REQUEST_MAX_LEVEL = "maxLevel";
    int level = 0;
    int maxLevel;
    TextView lblLevel1,lblLevel2,lblLevel3,lblLevel4,lblLevel5,lblLevel6, lblSearch;
//    RelativeLayout layoutLevel1,layoutLevel2,layoutLevel3,layoutLevel4,layoutLevel5,layoutLevel6;
    SubArea lastSelectedRegion;

    String regionHierarchyString = null;
    SubArea NearbyArea;
    List<SubArea> nearbyRegionList = new ArrayList<>();
    AutoCompleteTextView autoCompleteLevel1,autoCompleteLevel2,autoCompleteLevel3,autoCompleteLevel4,autoCompleteLevel5,
    autoCompleteLevel6 , autoCompleteSearchBy;
    RadioGroup radioGroup;
    CheckBox checkBox;
    RelativeLayout relativeLayout;
    Boolean ischeckedNearBy  = false;
    SubArea subArealevel1, subArealevel2, subArealevel3,subArealevel4, subArealevel5, subArealevel6;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regions);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        project = (Project) getIntent().getSerializableExtra("project");
        btnNext = (MaterialButton) findViewById(R.id.btnNext);
        checkBox= findViewById(R.id.check);


        autoCompleteSearchBy = findViewById(R.id.autoCompleteSearch);
        autoCompleteSearchBy.setVisibility(View.INVISIBLE);
        autoCompleteLevel1 = (AutoCompleteTextView) findViewById(R.id.autoCompleteLevel1);
        autoCompleteLevel2 = (AutoCompleteTextView) findViewById(R.id.autoCompleteLevel2);
        autoCompleteLevel3 = (AutoCompleteTextView) findViewById(R.id.autoCompleteLevel3);
        autoCompleteLevel4 = (AutoCompleteTextView) findViewById(R.id.autoCompleteLevel4);
        autoCompleteLevel5 = (AutoCompleteTextView) findViewById(R.id.autoCompleteLevel5);
        autoCompleteLevel6 = (AutoCompleteTextView) findViewById(R.id.autoCompleteLevel6);

        lblLevel1 = (TextView) findViewById(R.id.lblLevel1);
        lblLevel2 = (TextView) findViewById(R.id.lblLevel2);
        lblLevel3 = (TextView) findViewById(R.id.lblLevel3);
        lblLevel4 = (TextView) findViewById(R.id.lblLevel4);
        lblLevel5 = (TextView) findViewById(R.id.lblLevel5);
        lblLevel6 = (TextView) findViewById(R.id.lblLevel6);

        toolbar.setTitle("Regions");
        toolbar.setSubtitle("Assigned Regions");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setSubtitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        btnNext.setOnClickListener(btnNext_OnClickListener);
        getUser();
        getRegionsByUserByProject();
        getBackCheckSettings();

        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ischeckedNearBy = isChecked;
                if (isChecked) {
                   autoCompleteSearchBy.setVisibility(View.VISIBLE);

                } else {
                    autoCompleteSearchBy.setVisibility(View.INVISIBLE);
                }
            }
        });



        autoCompleteLevel1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(TextUtils.isEmpty(s)){
                    if(subArealevel1!= null){
                        int index = 0;
                        index = nearbyRegionList.indexOf(subArealevel1);
                        nearbyRegionList.remove(subArealevel1);
                    }

                    autoCompleteLevel2.setText("");
                    autoCompleteLevel3.setText("");
                    autoCompleteLevel4.setText("");
                    autoCompleteLevel5.setText("");
                    autoCompleteLevel6.setText("");
                    nearbyRegionList.clear();


                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        autoCompleteLevel2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

               if(TextUtils.isEmpty(s)){
                    if(subArealevel2!= null){
                        int index;
                        index = nearbyRegionList.indexOf(subArealevel2);
                        nearbyRegionList.remove(subArealevel2);
                    }

                    autoCompleteLevel3.setText("");
                    autoCompleteLevel4.setText("");
                    autoCompleteLevel5.setText("");
                    autoCompleteLevel6.setText("");


            }}

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        autoCompleteLevel3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(TextUtils.isEmpty(s)){
                    if(subArealevel3!= null){
                        int index;
                        index = nearbyRegionList.indexOf(subArealevel3);
                        nearbyRegionList.remove(subArealevel3);
                    }

                    autoCompleteLevel4.setText("");
                    autoCompleteLevel5.setText("");
                    autoCompleteLevel6.setText("");
                    //autoCompleteLevel5.setText("");

            }}

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        autoCompleteLevel4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(TextUtils.isEmpty(s)){
                    if(subArealevel4!= null){
                        int index;
                        index = nearbyRegionList.indexOf(subArealevel4);
                        nearbyRegionList.remove(subArealevel4);
                    }

                    //autoCompleteLevel2.setText("");
                   // autoCompleteLevel3.setText("");
                    autoCompleteLevel5.setText("");
                    autoCompleteLevel6.setText("");

            }
        }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        autoCompleteLevel5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(TextUtils.isEmpty(s)){
                    if(subArealevel5!= null){
                        int index;
                        index = nearbyRegionList.indexOf(subArealevel5);
                        nearbyRegionList.remove(subArealevel5);
                    }


                    autoCompleteLevel6.setText("");

                    }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        autoCompleteLevel1.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {


                autoCompleteLevel1.showDropDown();
//


            }

        });
        autoCompleteLevel2.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                autoCompleteLevel2.showDropDown();

            }

        });
        autoCompleteLevel3.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                autoCompleteLevel3.showDropDown();

            }

        });
        autoCompleteLevel4.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                autoCompleteLevel4.showDropDown();

            }

        });
        autoCompleteLevel5.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                autoCompleteLevel5.showDropDown();

            }

        });
        autoCompleteLevel6.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                autoCompleteLevel6.showDropDown();

            }

        });
        autoCompleteLevel1.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                autoCompleteLevel1.showDropDown();

            }

        });
        autoCompleteLevel1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                lastSelectedRegion = subArea;
                subArealevel1 = subArea;
                nearbyRegionList.add(subArea);

                if (maxLevel != subArea.getLevel()) {
                    level = subArea.getLevel() + 1; // Calculate next level
                    int nextRegionId = getRegionIdForNextLevel(subArea); // Get correct ID
                    getNextLevelRegion(level, nextRegionId);
                }
            }
        });

        autoCompleteLevel2.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                lastSelectedRegion = subArea;
                subArealevel2 = subArea;
                nearbyRegionList.add(subArea);

                if (maxLevel != subArea.getLevel()) {
                    level = subArea.getLevel() + 1;
                    int nextRegionId = getRegionIdForNextLevel(subArea);
                    getNextLevelRegion(level, nextRegionId);
                }
            }
        });

        autoCompleteLevel3.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                lastSelectedRegion = subArea;
                subArealevel3 = subArea;
                nearbyRegionList.add(subArea);

                if (maxLevel != subArea.getLevel()) {
                    level = subArea.getLevel() + 1;
                    int nextRegionId = getRegionIdForNextLevel(subArea);
                    getNextLevelRegion(level, nextRegionId);
                }
            }
        });

        autoCompleteLevel4.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                lastSelectedRegion = subArea;
                subArealevel4 = subArea;
                nearbyRegionList.add(subArea);

                if (maxLevel != subArea.getLevel()) {
                    level = subArea.getLevel() + 1;
                    int nextRegionId = getRegionIdForNextLevel(subArea);
                    getNextLevelRegion(level, nextRegionId);
                }
            }
        });

        autoCompleteLevel5.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                lastSelectedRegion = subArea;
                subArealevel5 = subArea;
                nearbyRegionList.add(subArea);

                if (maxLevel != subArea.getLevel()) {
                    level = subArea.getLevel() + 1;
                    int nextRegionId = getRegionIdForNextLevel(subArea);
                    getNextLevelRegion(level, nextRegionId);
                }
            }
        });

        autoCompleteLevel6.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                lastSelectedRegion = subArea;
                subArealevel6 = subArea;
            }
        });


        autoCompleteSearchBy.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                    NearbyArea = null;
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        NearByAreaAdapter adapter = new NearByAreaAdapter(this, R.layout.activity_regions,
                R.id.lblName, nearbyRegionList);



        autoCompleteSearchBy.setAdapter(adapter);
        autoCompleteSearchBy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                String stringValue = "None";
//                SubArea subArea = new SubArea(stringValue);
//                nearbyRegionList.add(subArea);
                autoCompleteSearchBy.showDropDown();
            }
        });
        autoCompleteSearchBy.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SubArea subArea = (SubArea) parent.getItemAtPosition(position);
                NearbyArea = subArea;


            }
        });
    }

    private int getRegionIdForNextLevel(SubArea subArea) {
        int currentLevel = subArea.getLevel();
        switch (currentLevel) {
            case 1:
                return subArea.getCountryId(); // Level 1 uses Country ID
            case 2:
                return subArea.getStateId();   // Level 2 uses State ID (Fixes your bug)
            case 3:
                return subArea.getCityId();    // Level 3 uses City ID
            case 4:
                return subArea.getSuperAreaId();
            case 5:
                return subArea.getAreaId();
            default:
                return 0;
        }
    }

    private View.OnClickListener btnNext_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            getRegionHierarchyString();
            if (validate() ) {
                if(ischeckedNearBy ){
                    if(ValidateNearBy()){
                        Intent i = new Intent(ActivityRegions.this, NewActivitySurveyList.class);
                        i.putExtra("project", project);
                        i.putExtra("region", NearbyArea);
                        i.putExtra("regionString",regionHierarchyString);
                        startActivity(i);
                    }
                }
                else{
                    Intent i = new Intent(ActivityRegions.this, NewActivitySurveyList.class);
                    i.putExtra("project", project);
                    i.putExtra("region", lastSelectedRegion);
                    i.putExtra("regionString",regionHierarchyString);
                    startActivity(i);
                }
            }



        }
    };
    public void getRegionHierarchyString(){
        if(subArealevel1 != null){
            regionHierarchyString = subArealevel1.getName();
            if(subArealevel2 != null){
                regionHierarchyString = regionHierarchyString+"==>"+subArealevel2.getName();
            }if(subArealevel3 != null){
                regionHierarchyString = regionHierarchyString+"==>"+subArealevel3.getName();
            }if(subArealevel4 != null){
                regionHierarchyString = regionHierarchyString+"==>"+subArealevel4.getName();
            }if(subArealevel5 != null){
                regionHierarchyString = regionHierarchyString+"==>"+subArealevel5.getName();
            }
            if(subArealevel6 != null ){
                regionHierarchyString = regionHierarchyString+"==>"+subArealevel6.getName();
            }
        }
    }
    private void getUser()
    {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }
    private void getRegionsByUserByProject() {
        String json = keyValueDB.getValue("project" + project.getId() + "_categories", "");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(ActivityRegions.this)) {
                String url = getString(R.string.baseURL_mobile) +
                        getString(R.string.apiUserRegions)+ user.getId() + "/" + project.getId();

                Log.i("Url", url);

                new AsyncHandler(REQUEST_ASSIGNED_REGION).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivityRegions.this);
            }
        } else {

        }
    }
    private void getNextLevelRegion(int level,int regionId) {


            if (Utility.isNetworkAvailable(ActivityRegions.this)) {
                String url = getString(R.string.baseURL_mobile) +
                        getString(R.string.apiGetRegionsByLevelById)+ level + "/" + regionId;

                Log.i("Url", url);

                new AsyncHandler(REQUEST_NEXT_LEVEL).execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivityRegions.this);
            }

    }

    private void getBackCheckSettings(){
        if (Utility.isNetworkAvailable(ActivityRegions.this)){
            ProgressDialog progressDialog = new ProgressDialog(ActivityRegions.this);
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.setMessage("Getting Back Check Settings");
            progressDialog.show();
            RequestQueue requestQueue = Volley.newRequestQueue(ActivityRegions.this);
            String url = getString(R.string.baseURL_mobile)+"getBackCheckSettingsByProjectId/"+project.getId();
            Log.d("Url", url);
            AppLogger.i("URL", url);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    if (progressDialog.isShowing()){
                        progressDialog.dismiss();
                    }
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONObject settingsObject = jsonObject.getJSONObject("backCheckQuestionnaireSettings");
                        if (settingsObject.has("runByOption")){
                            String runByOption = settingsObject.getString("runByOption");
                            if (runByOption.equalsIgnoreCase("RUN_BY_BACKCHECK_QUESTIONNAIRE")){
                                keyValueDB.save("backCheckQuestionnaireFlag","true");
                            } else {
                                keyValueDB.save("backCheckQuestionnaireFlag","false");
                            }
                        }
                    } catch (Exception e){
                        Log.e("Exception:", e.getMessage());
                        AppLogger.e(e.getMessage());
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if (progressDialog.isShowing()){
                        progressDialog.dismiss();
                    }
                }
            });
            requestQueue.add(stringRequest);
        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", ActivityRegions.this);
        }
    }


    private void setLevel1Spinner(List<SubArea> subAreaList) {
        lblLevel1.setVisibility(View.VISIBLE);
     //   layoutLevel1.setVisibility(View.VISIBLE);
        RegionAdapter regionAdapter = new RegionAdapter(this, R.layout.activity_regions, R.id.lblName, subAreaList);
        autoCompleteLevel1.setAdapter(regionAdapter);
        autoCompleteLevel1.showDropDown();
    }
    private void setNextLevelSpinner(Spinner spinner ,List<SubArea> subAreaList)
    {
        RegionAdapter regionAdapter = new RegionAdapter(this, R.layout.activity_regions, R.id.lblName, subAreaList);
        spinner.setAdapter(regionAdapter);
    }
    private void setNextLevelSpinner(AutoCompleteTextView spinner ,List<SubArea> subAreaList)
    {
        RegionAdapter regionAdapter = new RegionAdapter(this, R.layout.activity_regions, R.id.lblName, subAreaList);
        spinner.setAdapter(regionAdapter);
    }

    private boolean validate() {
        if (lastSelectedRegion == null) {
            Toast.makeText(ActivityRegions.this, "Some thing went wrong", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (maxLevel == lastSelectedRegion.getLevel()) {
//            Toast.makeText(ActivityRegions.this, "please select last level of region", Toast.LENGTH_SHORT).show();
            return true;
        }
        else {
            Toast.makeText(ActivityRegions.this, "please select last level of region", Toast.LENGTH_SHORT).show();
            return false;
        }


    }
    private  boolean ValidateNearBy(){
        if (NearbyArea == null) {
            Toast.makeText(ActivityRegions.this, "please select Near By Area", Toast.LENGTH_SHORT).show();
            return false;
        }

        else {

            return true;
        }

    }
    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;

        AsyncHandler(String request) {
            _request = request;
        }



        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(ActivityRegions.this);
            pDialog.setMessage("Getting Regions");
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
                if (_request.equalsIgnoreCase(REQUEST_ASSIGNED_REGION)) {
                    responseObject = new HttpHandler(url, ActivityRegions.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (json.has("status") && json.getInt("status") != 500) {
                                    UIHelper.showError("Error", "Unable to connect with the server", ActivityRegions.this);

                                } else {
                                    JSONArray jsonArray = json.getJSONArray("UserAssignedRegions");
                                    maxLevel = json.getInt("lastLevel");
                                    List<Region> regions = Region.ConvertToRegions(jsonArray.toString());
                                    setLevel1Spinner(SubArea.getSubAreaList(regions));

                                }
                            } catch (Exception e) {
                                UIHelper.showError("Error", e.getMessage(), ActivityRegions.this);
                            }
                        }
                    });
                }

                    if (_request.equalsIgnoreCase(REQUEST_NEXT_LEVEL)) {
                        responseObject = new HttpHandler(url, ActivityRegions.this).getResponse();
                        JsonParser parser = new JsonParser();
                        String retVal = parser.parse(responseObject).toString();
                        final JSONObject json = new JSONObject(retVal);
                        final Gson gson = new Gson();

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    if (json.has("status") && json.getInt("status") != 500) {
                                        UIHelper.showError("Error", "Unable to connect with the server", ActivityRegions.this);
                                    }else {
                                        JSONArray jsonArray = json.getJSONArray("regions");
                                        List<SubArea> subAreaList = SubArea.ConvertToSubArea(jsonArray.toString());
                                        if (level == 2) {
                                            lblLevel2.setVisibility(View.VISIBLE);
                                            autoCompleteLevel2.setVisibility(View.VISIBLE);
                                            setNextLevelSpinner(autoCompleteLevel2, subAreaList);
                                        } else if (level == 3) {
                                            lblLevel3.setVisibility(View.VISIBLE);
                                            autoCompleteLevel3.setVisibility(View.VISIBLE);
                                            setNextLevelSpinner(autoCompleteLevel3, subAreaList);
                                        } else if (level == 4) {
                                            lblLevel4.setVisibility(View.VISIBLE);
                                            autoCompleteLevel4.setVisibility(View.VISIBLE);
                                            setNextLevelSpinner(autoCompleteLevel4, subAreaList);
                                        } else if (level == 5) {
                                            lblLevel5.setVisibility(View.VISIBLE);
                                            autoCompleteLevel5.setVisibility(View.VISIBLE);
                                            setNextLevelSpinner(autoCompleteLevel5, subAreaList);
                                        } else if (level == 6) {
                                            lblLevel6.setVisibility(View.VISIBLE);
                                            autoCompleteLevel6.setVisibility(View.VISIBLE);
                                            setNextLevelSpinner(autoCompleteLevel6, subAreaList);
                                        }

                                    }
                                } catch (Exception e) {
                                    UIHelper.showError("Error", e.getMessage(), ActivityRegions.this);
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