package com.md.bi;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.lassana.recorder.AudioRecorder;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.Category;
import com.md.bi.Model.Project;
import com.md.bi.Model.SKU;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.User;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.Utility;
import com.md.bi.helper.ViewController;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ActivityAddNewSKU extends AppCompatActivity {

    Toolbar toolbar;
    LinearLayout addedSkusLayout;
    MaterialButton btnSubmit;

    Project project;
    Shop shop;
    SubArea region;
    BackCheckRetailAudit backCheckRetailAudit;
    KeyValueDB keyValueDB;

    List<SKU> manuallyAddedList = new ArrayList<>();
    private final int REQUEST_SEARCH = 1234;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_new_sku);

        toolbar = findViewById(R.id.toolbar);
        addedSkusLayout = findViewById(R.id.addedSkusLayout);
        btnSubmit = findViewById(R.id.btnSubmit);

        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        project = (Project) getIntent().getSerializableExtra("project");
        shop = (Shop) getIntent().getSerializableExtra("shop");
        region = (SubArea) getIntent().getSerializableExtra("region");
        backCheckRetailAudit = (BackCheckRetailAudit) getIntent().getSerializableExtra("backCheckRetailAudit");

        toolbar.setTitle("Add New SKU");
        toolbar.setTitleTextColor(Color.WHITE);
        setSupportActionBar(toolbar);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateAndCapture()) {
                    showFinalSummary();
                }
            }
        });

        StartRecording();
        setupKeyboardListener();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_sku, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_add_sku) {
            Intent intent = new Intent(ActivityAddNewSKU.this, ActivitySearchSKU.class);
            intent.putExtra("project", project);
            intent.putExtra("backCheckRetailAudit", backCheckRetailAudit);
            startActivityForResult(intent, REQUEST_SEARCH);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupKeyboardListener() {
        final View root = findViewById(R.id.rootLayout);
        root.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                android.graphics.Rect r = new android.graphics.Rect();
                root.getWindowVisibleDisplayFrame(r);
                int screenHeight = root.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) { // Keyboard is visible
                    toolbar.setVisibility(View.GONE);
                } else { // Keyboard is hidden
                    toolbar.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void StartRecording() {
        try {
            if (ViewController.mAudioRecorder == null) {
                String path = Utility.createTransactionID() + "_" + System.currentTimeMillis();
                Utility.recordAudio(path, ActivityAddNewSKU.this);
            }
        } catch (Exception ex) {
            Toast.makeText(this, "Audio Recording Not Started", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SEARCH && resultCode == RESULT_OK && data != null) {
            SKU selectedSku = (SKU) data.getSerializableExtra("selected_sku");
            if (selectedSku != null) {
                // Check uniqueness with sampled list
                if (backCheckRetailAudit.getBackCheckSKUS() != null) {
                    for (SKU s : backCheckRetailAudit.getBackCheckSKUS()) {
                        if (s.getSkuId() == selectedSku.getSkuId()) {
                            Toast.makeText(this, "SKU already exists in Sampled list", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }

                // Check uniqueness with manually added list
                for (SKU s : manuallyAddedList) {
                    if (s.getSkuId() == selectedSku.getSkuId()) {
                        Toast.makeText(this, "SKU already added", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                captureDataFromLayout(); // Capture current data before re-rendering
                manuallyAddedList.add(selectedSku);
                renderAddedSkus();
            }
        }
    }

    private void captureDataFromLayout() {
        for (int m = 0; m < addedSkusLayout.getChildCount(); m++) {
            View catView = addedSkusLayout.getChildAt(m);
            LinearLayout skuLayout = catView.findViewById(R.id.skuLayout);
            if (skuLayout == null) continue;
            for (int j = 0; j < skuLayout.getChildCount(); j++) {
                View row = skuLayout.getChildAt(j);
                SKU sku = (SKU) row.findViewById(R.id.lblSKU).getTag();
                Spinner spinner = row.findViewById(R.id.spinnerND);
                
                sku.setND((String) spinner.getSelectedItem());
                sku.setStockFront(getInt(row, R.id.editTextStockFront));
                sku.setStockBack(getInt(row, R.id.editTextStockBack));
                sku.setFacing(getInt(row, R.id.editTextFacing));
                sku.setQuantity(getInt(row, R.id.editTextQty));
                sku.setPurchasePrice(getInt(row, R.id.editTextPP));
                sku.setConsumerPrice(getInt(row, R.id.editTextCP));
                sku.setOpenUnits(getInt(row, R.id.editTextOpenUnits));
                sku.setSkuStatus("BACK_CHECK_SKU");
                sku.setMobileTime(Utility.getCurrentDateTime());
                sku.setUserId(User.ConvertToUserEntityUser(keyValueDB.getValue("token", "")).getId());
                sku.setShopCode(shop.getShopCode());
                sku.setDailyRecordId((int) shop.getDailyRecordId());
                sku.setFlag(true); 
            }
        }
    }

    private void renderAddedSkus() {
        addedSkusLayout.removeAllViews();
        
        // Group by category
        Map<String, List<SKU>> grouped = new LinkedHashMap<>();
        for (SKU s : manuallyAddedList) {
            String cat = s.getCategory() != null ? s.getCategory() : "Uncategorized";
            if (!grouped.containsKey(cat)) grouped.put(cat, new ArrayList<SKU>());
            grouped.get(cat).add(s);
        }

        for (Map.Entry<String, List<SKU>> entry : grouped.entrySet()) {
            LayoutInflater inflater = LayoutInflater.from(this);
            View catHeader = inflater.inflate(R.layout.item_sku_category, null);
            TextView lblCategory = catHeader.findViewById(R.id.lblCategory);
            LinearLayout skuLayout = catHeader.findViewById(R.id.skuLayout);
            lblCategory.setText(entry.getKey());

            for (SKU sku : entry.getValue()) {
                inflateSKURow(skuLayout, sku);
            }
            addedSkusLayout.addView(catHeader);
        }
    }

    private void inflateSKURow(LinearLayout skuLayout, final SKU sku) {
        LayoutInflater inflater = LayoutInflater.from(this);
        final View rootView = inflater.inflate(R.layout.item_skus, null);
        
        TextView lblSKU = rootView.findViewById(R.id.lblSKU);
        final Spinner spinnerND = rootView.findViewById(R.id.spinnerND);
        
        lblSKU.setText(sku.getSkuDisplayName());
        lblSKU.setTag(sku);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, R.id.lblName, getResources().getStringArray(R.array.arrayOfNdD));
        spinnerND.setAdapter(adapter);

        EditText etSF = rootView.findViewById(R.id.editTextStockFront);
        EditText etSB = rootView.findViewById(R.id.editTextStockBack);
        EditText etF = rootView.findViewById(R.id.editTextFacing);
        EditText etQty = rootView.findViewById(R.id.editTextQty);
        EditText etPP = rootView.findViewById(R.id.editTextPP);
        EditText etCP = rootView.findViewById(R.id.editTextCP);
        EditText etOU = rootView.findViewById(R.id.editTextOpenUnits);

        // Pre-fill fields from SKU object
        if (sku.getND() != null) {
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i).equalsIgnoreCase(sku.getND())) {
                    spinnerND.setSelection(i);
                    break;
                }
            }
        }
        if (sku.getStockFront() > 0) etSF.setText(String.valueOf(sku.getStockFront()));
        if (sku.getStockBack() > 0) etSB.setText(String.valueOf(sku.getStockBack()));
        if (sku.getFacing() > 0) etF.setText(String.valueOf(sku.getFacing()));
        if (sku.getQuantity() > 0) etQty.setText(String.valueOf(sku.getQuantity()));
        if (sku.getPurchasePrice() > 0) etPP.setText(String.valueOf(sku.getPurchasePrice()));
        if (sku.getConsumerPrice() > 0) etCP.setText(String.valueOf(sku.getConsumerPrice()));
        if (sku.getOpenUnits() > 0) etOU.setText(String.valueOf(sku.getOpenUnits()));

        spinnerND.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFieldVisibility(rootView, position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        skuLayout.addView(rootView);
    }

    private void updateFieldVisibility(View rootView, int position) {
        EditText etSF = rootView.findViewById(R.id.editTextStockFront);
        EditText etSB = rootView.findViewById(R.id.editTextStockBack);
        EditText etF = rootView.findViewById(R.id.editTextFacing);
        EditText etQty = rootView.findViewById(R.id.editTextQty);
        EditText etPP = rootView.findViewById(R.id.editTextPP);
        EditText etCP = rootView.findViewById(R.id.editTextCP);
        EditText etOU = rootView.findViewById(R.id.editTextOpenUnits);

        boolean isAvailable = (position == 1);
        boolean isOOS = (position == 2);
        boolean isNA = (position == 3);

        etSF.setEnabled(isAvailable);
        etSB.setEnabled(isAvailable);
        etF.setEnabled(isAvailable);
        etQty.setEnabled(isAvailable || isOOS || isNA);
        etPP.setEnabled(isAvailable || isOOS || isNA);
        etCP.setEnabled(isAvailable || isOOS || isNA);
        etOU.setEnabled(isAvailable);

        etSF.setBackgroundResource(isAvailable ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
        etSB.setBackgroundResource(isAvailable ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
        etF.setBackgroundResource(isAvailable ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
        etQty.setBackgroundResource((isAvailable || isOOS || isNA) ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
        etPP.setBackgroundResource((isAvailable || isOOS || isNA) ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
        etCP.setBackgroundResource((isAvailable || isOOS || isNA) ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
        etOU.setBackgroundResource(isAvailable ? R.drawable.custom_edittext : R.drawable.custom_edittext_disabled);
    }

    private boolean validateAndCapture() {
        int settingsCount = 0;
        String segment = "overall";
        if (backCheckRetailAudit.getBackCheckSKUSetting() != null && 
            backCheckRetailAudit.getBackCheckSKUSetting().getBackcheckSettings() != null) {
            settingsCount = backCheckRetailAudit.getBackCheckSKUSetting().getBackcheckSettings().getAddNewSku();
            segment = backCheckRetailAudit.getBackCheckSKUSetting().getBackcheckSettings().getSkuSegment();
        }

        List<Category> categoriesInAudit = backCheckRetailAudit.getCategoryList();
        if (categoriesInAudit == null) categoriesInAudit = new ArrayList<>();
        
        Map<String, Integer> requiredCounts = new HashMap<>();
        if (segment.equalsIgnoreCase("overall")) {
            if (!categoriesInAudit.isEmpty()) {
                int base = settingsCount / categoriesInAudit.size();
                int rem = settingsCount % categoriesInAudit.size();
                for (int i = 0; i < categoriesInAudit.size(); i++) {
                    requiredCounts.put(categoriesInAudit.get(i).getName(), base + (i == 0 ? rem : 0));
                }
            }
        } else {
            for (Category cat : categoriesInAudit) {
                requiredCounts.put(cat.getName(), settingsCount);
            }
        }

        // Capture current data and calculate actual counts
        Map<String, Integer> actualCounts = new HashMap<>();
        manuallyAddedList.clear();
        for (int k = 0; k < addedSkusLayout.getChildCount(); k++) {
            View catView = addedSkusLayout.getChildAt(k);
            TextView lblCat = catView.findViewById(R.id.lblCategory);
            String catName = lblCat.getText().toString();
            LinearLayout skuLayout = catView.findViewById(R.id.skuLayout);
            
            int countInThisCat = 0;
            for (int j = 0; j < skuLayout.getChildCount(); j++) {
                View row = skuLayout.getChildAt(j);
                SKU sku = (SKU) row.findViewById(R.id.lblSKU).getTag();
                Spinner spinner = row.findViewById(R.id.spinnerND);
                
                if (spinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(this, "Please select availability for " + sku.getSkuDisplayName(), Toast.LENGTH_SHORT).show();
                    return false;
                }

                sku.setND((String) spinner.getSelectedItem());
                int stockFront = getInt(row, R.id.editTextStockFront);
                int stockBack = getInt(row, R.id.editTextStockBack);
                int facing = getInt(row, R.id.editTextFacing);
                int quantity = getInt(row, R.id.editTextQty);
                int pp = getInt(row, R.id.editTextPP);
                int cp = getInt(row, R.id.editTextCP);
                int openUnits = getInt(row, R.id.editTextOpenUnits);

                int pos = spinner.getSelectedItemPosition();
                if (pos == 1) { // Available - ALL fields required
                    if (stockFront == 0 || stockBack == 0 || facing == 0 || openUnits == 0 || quantity == 0 || pp == 0 || cp == 0) {
                        Toast.makeText(this, "All fields are required for Available SKU: " + sku.getSkuDisplayName(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (cp < pp) {
                        Toast.makeText(this, "Consumer price cannot be less than Purchase price for " + sku.getSkuDisplayName(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                } else if (pos == 2 || pos == 3) { // OOS or NA - Qty, PP, CP required
                    if (quantity == 0 || pp == 0 || cp == 0) {
                        Toast.makeText(this, "Qty, PP and CP are required for " + (pos == 2 ? "Out of Stock" : "Not Available") + " SKU: " + sku.getSkuDisplayName(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (cp < pp) {
                        Toast.makeText(this, "Consumer price cannot be less than Purchase price for " + sku.getSkuDisplayName(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }

                sku.setStockFront(stockFront);
                sku.setStockBack(stockBack);
                sku.setFacing(facing);
                sku.setQuantity(quantity);
                sku.setPurchasePrice(pp);
                sku.setConsumerPrice(cp);
                sku.setOpenUnits(openUnits);
                sku.setSkuStatus("BACK_CHECK_SKU");
                sku.setMobileTime(Utility.getCurrentDateTime());
                sku.setUserId(User.ConvertToUserEntityUser(keyValueDB.getValue("token", "")).getId());
                sku.setShopCode(shop.getShopCode());
                sku.setDailyRecordId((int) shop.getId());
                sku.setFlag(true); 
                manuallyAddedList.add(sku);
                countInThisCat++;
            }
            actualCounts.put(catName, countInThisCat);
        }

        // Validate counts
        for (Category cat : categoriesInAudit) {
            int required = requiredCounts.containsKey(cat.getName()) ? requiredCounts.get(cat.getName()) : 0;
            int actual = actualCounts.containsKey(cat.getName()) ? actualCounts.get(cat.getName()) : 0;
            if (actual < required) {
                Toast.makeText(this, "Category '" + cat.getName() + "' requires at least " + required + " manual SKUs. Current: " + actual, Toast.LENGTH_LONG).show();
                return false;
            }
        }

        return true;
    }

    private int getInt(View root, int id) {
        String s = ((EditText) root.findViewById(id)).getText().toString();
        return s.isEmpty() ? 0 : Integer.parseInt(s);
    }

    private void showFinalSummary() {
        List<SKU> mainList = backCheckRetailAudit.getBackCheckSKUS();
        int pass = 0, fail = 0;
        int total = 0;
        if (mainList != null) {
            total = mainList.size();
            for (SKU s : mainList) {
                if (s.getFlag()) pass++;
                else fail++;
            }
        }

        String overallStatus = "Fail";
        if (total > 0) {
            double passPercentage = (double) pass / total * 100;
            if (passPercentage >= 80) {
                overallStatus = "Pass";
            }
        } else {
            // If no sampled SKUs (only manual), maybe default to Pass or handle differently
            overallStatus = "Pass";
        }

        backCheckRetailAudit.setBackCheckStatus(overallStatus);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Final Validation Summary");
        builder.setMessage("Sampled Passed: " + pass + "\n" +
                "Sampled Failed: " + fail + "\n" +
                "Manual Added: " + manuallyAddedList.size() + "\n\n" +
                "Overall Backcheck Status: " + overallStatus);

        builder.setPositiveButton("Submit All", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                StopRecordingAndSync();
            }
        });
        builder.setNegativeButton("Review", null);
        builder.show();
    }

    private void StopRecordingAndSync() {
        if (ViewController.mAudioRecorder != null) {
            ViewController.mAudioRecorder.pause(new AudioRecorder.OnPauseListener() {
                @Override
                public void onPaused(String activeRecordFileName) {
                    ViewController.saveCurrentRecordToMediaDB(activeRecordFileName, ActivityAddNewSKU.this);
                    MyApplication application = MyApplication.getApplication(ActivityAddNewSKU.this);
                    application.setRecorder(null);
                    ViewController.mAudioRecorder = null;
                    backCheckRetailAudit.setAudioPathAddNewSku(Utility.getFileName(activeRecordFileName));
                    uploadAudio();
                }
                @Override
                public void onException(Exception e) {
                    uploadAudio();
                }
            });
        } else {
            syncBackCheckData();
        }
    }

    private void uploadAudio() {
        File file = Utility.getFile("Audio", backCheckRetailAudit.getAudioPathAddNewSku());
        if (file != null && file.exists()) {
            ProgressDialog pDialog = new ProgressDialog(ActivityAddNewSKU.this);
            pDialog.setIndeterminate(true);
            pDialog.setMessage("Uploading Audio");
            pDialog.setCancelable(false);
            pDialog.show();
            Ion.with(ActivityAddNewSKU.this)
                    .load(getString(R.string.R3baseURL) + "uploadAudios/uploadBackCheckAudio")
                    .setMultipartFile("backCheckAudio", "", file)
                    .asJsonObject()
                    .setCallback(new FutureCallback<JsonObject>() {
                        @Override
                        public void onCompleted(Exception e, JsonObject result) {
                            if (pDialog.isShowing()) {
                                pDialog.dismiss();
                            }
                            if (result != null && result.get("status").getAsInt() == 200) {
                                String message = result.get("data").getAsJsonObject().get("message").getAsString();
                                String url = result.get("data").getAsJsonObject().get("url").getAsString();
                                backCheckRetailAudit.setAudioPathAddNewSku(url);
                                syncBackCheckData();
                            } else {
                                syncBackCheckData();
                            }
                        }
                    });
        } else {
            syncBackCheckData();
        }
    }

    private void syncBackCheckData() {
        backCheckRetailAudit.setManuallyAddedSKUS(manuallyAddedList);
        backCheckRetailAudit.setManuallyAddedSKUSJSON(new Gson().toJson(manuallyAddedList));
        backCheckRetailAudit.setEndTime(Utility.getCurrentDateTime());

        JSONObject parameters = new JSONObject();
        try {
            parameters.put("userId", backCheckRetailAudit.getUserId());
            parameters.put("projectId", backCheckRetailAudit.getProjectId());
            parameters.put("lat", backCheckRetailAudit.getLat());
            parameters.put("lng", backCheckRetailAudit.getLng());
            parameters.put("shopFaciaImage", backCheckRetailAudit.getShopFaciaImage());
            parameters.put("categoryList", new JSONArray(backCheckRetailAudit.getCategoryJSON()));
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
            parameters.put("shopCode", String.valueOf(backCheckRetailAudit.getShopCode()));
//            parameters.put("channel", backCheckRetailAudit.getChannel());
//            parameters.put("shopClassification", backCheckRetailAudit.getShopClassification());
//            parameters.put("originalShopSKUS", new JSONArray(backCheckRetailAudit.getOriginalShopSKUSJSON()));
            parameters.put("backCheckSKUS", new JSONArray(backCheckRetailAudit.getBackCheckSKUSJSON()));
            parameters.put("manuallyAddedSKUS", new JSONArray(backCheckRetailAudit.getManuallyAddedSKUSJSON()));
            if (backCheckRetailAudit.getBackCheckComparisonSkusJSON() != null) {
                parameters.put("backCheckComparisonSkus", new JSONArray(backCheckRetailAudit.getBackCheckComparisonSkusJSON()));
            }
            parameters.put("backCheckStatus", backCheckRetailAudit.getBackCheckStatus());
            parameters.put("visitMonth", backCheckRetailAudit.getVisitMonth());
            parameters.put("audioPath", backCheckRetailAudit.getAudioPath());
            parameters.put("audioPathAddNewSku", backCheckRetailAudit.getAudioPathAddNewSku());
        } catch (Exception e) {
            e.printStackTrace();
        }

        String url = getString(R.string.R3baseURL) + "syncBackCheckResponses";
        new AsyncHandler("SYNC").execute(url, parameters);
    }

    private List<Shop> removeCurrentSurvey(String json, long surveyId) {
        List<Shop> surveyListFromServer = Shop.ConvertToShopList(json);
        List<Shop> updateSurveyList = new ArrayList<>();
        if (surveyListFromServer != null) {
            for (Shop item : surveyListFromServer) {
                if (item.getShopCode() != surveyId) {
                    updateSurveyList.add(item);
                }
            }
        }
        return updateSurveyList;
    }

    private class AsyncHandler extends AsyncTask<Object, Void, String> {
        String requestType;
        ProgressDialog pDialog;

        AsyncHandler(String type) {
            this.requestType = type;
        }

        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(ActivityAddNewSKU.this);
            pDialog.setMessage("Syncing Audit Data...");
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(Object... params) {
            String url = (String) params[0];
            JSONObject jsonObject = (JSONObject) params[1];
            return new HttpHandler(url, jsonObject, ActivityAddNewSKU.this).PostServer();
        }

        @Override
        protected void onPostExecute(String result) {
            if (pDialog != null && pDialog.isShowing()) pDialog.dismiss();
            try {
                JSONObject json = new JSONObject(result);
                if (json.getInt("status") == 200) {
                    String message = json.getJSONObject("data").getString("message");
                    Toast.makeText(ActivityAddNewSKU.this, message, Toast.LENGTH_SHORT).show();

                    // Clear cached SKUs for search
                    String cacheKey = "cached_skus_project_" + project.getId();
                    keyValueDB.clearValue(cacheKey);

                    String surveysJson = keyValueDB.getValue("user" + backCheckRetailAudit.getUserId() + "_region" + region.getId() + "_surveys" + backCheckRetailAudit.getVisitMonth(), "");
                    List<Shop> shops = removeCurrentSurvey(surveysJson, backCheckRetailAudit.getShopCode());
                    keyValueDB.save("user" + backCheckRetailAudit.getUserId() + "_region" + region.getId() + "_surveys" + backCheckRetailAudit.getVisitMonth(), new Gson().toJson(shops));

                    Intent intent = new Intent(ActivityAddNewSKU.this, NewActivitySurveyList.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    intent.putExtra("project", project);
                    intent.putExtra("region", region);
                    startActivity(intent);
                    finish();
                } else {
                    String message = json.optString("error", "Sync Failed");
                    Toast.makeText(ActivityAddNewSKU.this, message, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
