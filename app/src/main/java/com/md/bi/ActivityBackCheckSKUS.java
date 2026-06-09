package com.md.bi;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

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

import com.github.lassana.recorder.AudioRecorder;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.md.bi.Model.BackCheckComparisonSku;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.BackCheckSKUSetting;
import com.md.bi.Model.BackCheckSkus;
import com.md.bi.Model.Category;
import com.md.bi.Model.CategorySKUDistributionSettings;
import com.md.bi.Model.Project;
import com.md.bi.Model.SKU;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.Model.User;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.helper.ViewController;
import com.md.bi.logger.AppLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class ActivityBackCheckSKUS extends AppCompatActivity {
    public enum ViewType {
        OVERALL,
        BYCATEGORY
    }
    ViewType viewType = ViewType.OVERALL;
    long backCheckSKUPercentage = 20;
    KeyValueDB keyValueDB;
    Project project;
    MaterialButton btnSave;
    LinearLayout categoryLayout;
    Toolbar toolbar;
    Shop shop;
    BackCheckRetailAudit backCheckRetailAudit;
    BackCheckSKUSetting backCheckSKUSetting;
    String REQUEST_GET_SKUS_SETTINGS = "backCheckSKUSSettings";
    String REQUEST_SYNC = "backCheckDataSync";
    SubArea region;
    List<SKU> skus;
    List<Category>  distinctCategories;
    List<CategorySKUDistributionSettings> categorySKUDistributionSettingsList;
    int skusCount ;
    Map<String, Integer> categorySKUCountsMap;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_back_check_skus);
        toolbar = (Toolbar)findViewById(R.id.toolbar);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        btnSave = (MaterialButton)findViewById(R.id.btnSave);
        btnSave.setOnClickListener(btnSave_OnClickListener);
        project = (Project)getIntent().getSerializableExtra("project");
        shop = (Shop) getIntent().getSerializableExtra("shop");
        region = (SubArea) getIntent().getSerializableExtra("region");
        backCheckRetailAudit = (BackCheckRetailAudit) getIntent().getSerializableExtra("backCheckRetailAudit");
        skus = (List<SKU>) getIntent().getSerializableExtra("skus");
//        Log.d("hello",skus.toString());
//        distinctCategories = (List<Category>) getIntent().getSerializableExtra("distinct_categories");
        toolbar.setTitle("Back Check SKUS");
        toolbar.setSubtitle("SKUS");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setSubtitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        categoryLayout = (LinearLayout)findViewById(R.id.categoryLayout);
        getRetailAuditBackCheckSettings();
        StartRecording();
        setupKeyboardListener();
        Log.d("hello", "Waiting for settings...");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_back_check_skus, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_save) {
            if (validate()) {
                showSummaryDialog();
            }
            return true;
        } else if (item.getItemId() == android.R.id.home) {
            onBackPressed();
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

    private void getRetailAuditBackCheckSettings(){
        getBackCheckSKUSSettings();
    }
    private void initializing(){
         skusCount = skus.size();
         distinctCategories = backCheckRetailAudit.getCategoryList();
         categorySKUCountsMap = new HashMap<>();
       
        if(ViewType.OVERALL.equals(viewType)){
            if(skus.size()>10){
                int totalBackCheckCount = (int) (skusCount * (backCheckSKUPercentage / 100.0));
                if (distinctCategories != null && !distinctCategories.isEmpty()) {
                    int baseCount = totalBackCheckCount / distinctCategories.size();
                    int remainder = totalBackCheckCount % distinctCategories.size();
                    for (int i = 0; i < distinctCategories.size(); i++) {
                        int count = baseCount;
                        if (i == 0) {
                            count += remainder;
                        }
                        categorySKUCountsMap.put(distinctCategories.get(i).getName(), count);
                    }
                }
            }else{
                if (distinctCategories != null && !distinctCategories.isEmpty()) {
                    int baseCount = skusCount / distinctCategories.size();
                    int remainder = skusCount % distinctCategories.size();
                    for (int i = 0; i < distinctCategories.size(); i++) {
                        int count = baseCount;
                        if (i == 0) {
                            count += remainder;
                        }
                        categorySKUCountsMap.put(distinctCategories.get(i).getName(), count);
                    }
                }
            }

        }else if(viewType.equals(ViewType.BYCATEGORY)){
            if (distinctCategories != null) {
                if(skusCount>10){
                    for (Category category : distinctCategories) {
                        List<SKU> skusInCategory = getCategoryWiseData(category, skus);
                        int allowedCount = (int) (skusInCategory.size() * (backCheckSKUPercentage / 100.0));
                        categorySKUCountsMap.put(category.getName(), allowedCount);
                    }
                }
                else{
                    for (Category category : distinctCategories) {
                        List<SKU> skusInCategory = getCategoryWiseData(category, skus);
                        int allowedCount = (int) (skusInCategory.size());
                        categorySKUCountsMap.put(category.getName(), allowedCount);
                    }
                }

            }
        }
        if (skus != null && distinctCategories != null) {
            List<SKU> updatedSkus = getUpdatedSKUs(skus);
            Collections.shuffle(updatedSkus);
            renderSKUs(updatedSkus, distinctCategories);
        }
    }


    private void StartRecording() {

        try {
            if (ViewController.mAudioRecorder == null) {

                String path = Utility.createTransactionID() + "_" + System.currentTimeMillis();
                Utility.recordAudio(path, ActivityBackCheckSKUS.this);
                AppLogger.i("AudioPath", path);
            }
        } catch (Exception ex) {
            AppLogger.e("ExceptionAudio", ex.getMessage());
            Toast.makeText(ActivityBackCheckSKUS.this, "Audio Recording Not Started", Toast.LENGTH_SHORT).show();
        }

    }
    private void uploadAudio() {
        File file = Utility.getFile("Audio", backCheckRetailAudit.getAudioPath());
        if (file != null && file.exists()) {
            ProgressDialog pDialog = new ProgressDialog(ActivityBackCheckSKUS.this);
            pDialog.setIndeterminate(true);
            pDialog.setMessage("Uploading Audio");
            pDialog.setCancelable(false);
            pDialog.show();
            Ion.with(ActivityBackCheckSKUS.this)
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
                                backCheckRetailAudit.setAudioPath(url);
                                navigateToAddNew();
                            } else {
                                navigateToAddNew();
                            }
                        }
                    });
        } else {
            navigateToAddNew();
        }
    }
    private void captureAndNavigate() {
        saveListOnly(); // Capture current layout data into backCheckRetailAudit
        if (ViewController.mAudioRecorder != null) {
            ViewController.mAudioRecorder.pause(new AudioRecorder.OnPauseListener() {
                @Override
                public void onPaused(String activeRecordFileName) {
                    ViewController.saveCurrentRecordToMediaDB(activeRecordFileName, ActivityBackCheckSKUS.this);
                    final MyApplication application = MyApplication.getApplication(ActivityBackCheckSKUS.this);
                    application.setRecorder(null);
                    ViewController.mAudioRecorder = null;
                    backCheckRetailAudit.setAudioPath(Utility.getFileName(activeRecordFileName));
                    uploadAudio();
                }

                @Override
                public void onException(Exception e) {
                    navigateToAddNew();
                }
            });
        } else {
            navigateToAddNew();
        }
    }

    private void navigateToAddNew() {
        Intent intent = new Intent(ActivityBackCheckSKUS.this, ActivityAddNewSKU.class);
        intent.putExtra("project", project);
        intent.putExtra("shop", shop);
        intent.putExtra("region", region);
        intent.putExtra("backCheckRetailAudit", backCheckRetailAudit);
        startActivityForResult(intent, 1122);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1122) {
            finish();
        }
    }

    private void saveListOnly() {
        SKU sku = null;
        List<SKU> backCheckSKUSList = new ArrayList<>();
        List<SKU> shopSKUSList = new ArrayList<>();
        for (int i = 0; i < categoryLayout.getChildCount(); i++) {
            final View categoryRootView = categoryLayout.getChildAt(i);
            LinearLayout linearLayout = (LinearLayout) categoryRootView.findViewById(R.id.skuLayout);
            for (int index = 0; index < linearLayout.getChildCount(); index++) {
                final View rootView = linearLayout.getChildAt(index);
                TextView lblSKU = (TextView) rootView.findViewById(R.id.lblSKU);
                sku = (SKU) lblSKU.getTag();
                Spinner spinner = rootView.findViewById(R.id.spinnerND);
                EditText etSF = rootView.findViewById(R.id.editTextStockFront);
                EditText etSB = rootView.findViewById(R.id.editTextStockBack);
                EditText etF = rootView.findViewById(R.id.editTextFacing);
                EditText etOU = rootView.findViewById(R.id.editTextOpenUnits);
                EditText etQty = rootView.findViewById(R.id.editTextQty);
                EditText etPP = rootView.findViewById(R.id.editTextPP);
                EditText etCP = rootView.findViewById(R.id.editTextCP);
                
                sku.setND((String) spinner.getSelectedItem());
                sku.setStockFront(getInt(etSF));
                sku.setStockBack(getInt(etSB));
                sku.setOpenUnits(getInt(etOU));
                sku.setFacing(getInt(etF));
                sku.setQuantity(getInt(etQty));
                sku.setPurchasePrice(getInt(etPP));
                sku.setConsumerPrice(getInt(etCP));
                sku.setMobileTime(Utility.getCurrentDateTime());
                sku.setUserId(User.ConvertToUserEntityUser(keyValueDB.getValue("token", "")).getId());
                sku.setShopCode(shop.getShopCode());
                sku.setDailyRecordId((int) shop.getId());

                 if (sku.getSkuStatus().equalsIgnoreCase("BACK_CHECK_SKU")) {
                    backCheckSKUSList.add(sku);
                }
            }
        }
//        backCheckRetailAudit.setEndTime(Utility.getCurrentDateTime());
        backCheckRetailAudit.setBackCheckSKUS(backCheckSKUSList);
        backCheckRetailAudit.setBackCheckSKUSJSON(new Gson().toJson(backCheckSKUSList));
    }

    public void StopRecording() {
        try {
            if (ViewController.mAudioRecorder != null) {
                ViewController.mAudioRecorder.pause(new AudioRecorder.OnPauseListener() {
                    @Override
                    public void onPaused(String activeRecordFileName) {
                        ViewController.saveCurrentRecordToMediaDB(activeRecordFileName, ActivityBackCheckSKUS.this);
                        final MyApplication application = MyApplication.getApplication(ActivityBackCheckSKUS.this);
                        ViewController.mAudioRecorder = application.getRecorder();
                        application.setRecorder(null);
                        ViewController.mAudioRecorder = null;
                        backCheckRetailAudit.setAudioPath(Utility.getFileName(activeRecordFileName));
                        saveListOnly();

                      // addAudioFile();

                    }

                    @Override
                    public void onException(Exception e) {

                    }
                });
            }
            else
            {
                saveListOnly();
            }
        } catch (Exception e) {
            Toast.makeText(ActivityBackCheckSKUS.this,
                    e.getMessage().toString(), Toast.LENGTH_SHORT).show();
        }
    }
    private View.OnClickListener btnSave_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (validate()) {
                showSummaryDialog();
           }
        }
    };

    private void showSummaryDialog() {
        int passCount = 0;
        int failCount = 0;
        int totalCount = 0;

        for (int i = 0; i < categoryLayout.getChildCount(); i++) {
            LinearLayout skuLayout = categoryLayout.getChildAt(i).findViewById(R.id.skuLayout);
            for (int j = 0; j < skuLayout.getChildCount(); j++) {
                SKU sku = (SKU) skuLayout.getChildAt(j).findViewById(R.id.lblSKU).getTag();
                totalCount++;
                if (sku.getFlag()) {
                    passCount++;
                } else {
                    failCount++;
                }
            }
        }

        String overallStatus = "Fail";
        if (totalCount > 0) {
            double passPercentage = (double) passCount / totalCount * 100;
            if (passPercentage >= 80) {
                overallStatus = "Pass";
            }
        } else {
            overallStatus = "Pass";
        }

        backCheckRetailAudit.setBackCheckStatus(overallStatus);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Validation Summary");
        builder.setMessage("Passed SKUs: " + passCount + "\n" +
                "Failed SKUs: " + failCount + "\n\n" +
                "Current Backcheck Status: " + overallStatus);
        builder.setCancelable(false);

        builder.setPositiveButton("Submit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                captureAndNavigate();
            }
        });
//        builder.setNegativeButton("Review", null);
        builder.show();
    }

    private List<SKU> getCategoryWiseData(Category category,List<SKU> skus)
    {
        List<SKU> skuList = new ArrayList<>();
        for (int i = 0; i < skus.size(); i++)
        {
            if (category.getName().equalsIgnoreCase(skus.get(i).getCategory()))
            {
                skuList.add(skus.get(i));
            }
        }
       return skuList;
    }

    private int getBackCheckSKUSByCategoryDistribution(Category category ,List<CategorySKUDistributionSettings> categorySKUDistributionSettingsList)
    {
        int count = 0;
        for (int i=0; i< categorySKUDistributionSettingsList.size(); i++)
        {
            if (category.getName().equalsIgnoreCase(categorySKUDistributionSettingsList.get(i).getCategory()))
            {
                count =  categorySKUDistributionSettingsList.get(i).getBackCheckSkusCount();
            }
        }
        return count;
    }
    private int getShopSKUSByCategoryDistribution(Category category ,List<CategorySKUDistributionSettings> categorySKUDistributionSettingsList)
    {
        int count = 0;
        for (int i=0; i< categorySKUDistributionSettingsList.size(); i++)
        {
            if (category.getName().equalsIgnoreCase(categorySKUDistributionSettingsList.get(i).getCategory()))
            {
                count =  categorySKUDistributionSettingsList.get(i).getInterviewerSkusCount();
            }
        }
        return count;
    }
    public static <SKU> List<SKU> removeDuplicates(List<SKU> list)
    {

        // Create a new LinkedHashSet
        Set<SKU> set = new LinkedHashSet<>();

        // Add the elements to set
        set.addAll(list);

        // Clear the list
        list.clear();

        // add the elements of set
        // with no duplicates to the list
        list.addAll(set);

        // return the list
        return list;
    }
    private void renderSKUs(List<SKU> backCheckSkusList, List<Category> categoryList) {
        categoryLayout.removeAllViews();
        for (int k = 0; k < categoryList.size(); k++) {
            LayoutInflater inflater = LayoutInflater.from(ActivityBackCheckSKUS.this);
            final View categoryRootView = inflater.inflate(R.layout.item_sku_category, null);
            TextView lblCategory = (TextView) categoryRootView.findViewById(R.id.lblCategory);
            LinearLayout skuLayout = (LinearLayout) categoryRootView.findViewById(R.id.skuLayout);
            lblCategory.setText(categoryList.get(k).getName());

            int limit = 0;
            if (categorySKUCountsMap != null && categorySKUCountsMap.containsKey(categoryList.get(k).getName())) {
                limit = categorySKUCountsMap.get(categoryList.get(k).getName());
            }
            int renderedCount = 0;

            for (int i = 0; i < backCheckSkusList.size(); i++) {
                if (categoryList.get(k).getName().equalsIgnoreCase(backCheckSkusList.get(i).getCategory())) {

                    if (renderedCount >= limit) {
                        break;
                    }

                    inflateSKURow(skuLayout, backCheckSkusList.get(i));
                    renderedCount++;
                }

            }
            categoryLayout.addView(categoryRootView);
        }

    }

    private void inflateSKURow(LinearLayout skuLayout, SKU sku) {
        LayoutInflater inflaterSKU = LayoutInflater.from(ActivityBackCheckSKUS.this);
        final View rootView = inflaterSKU.inflate(R.layout.item_skus, null);
        Spinner spinnerND = (Spinner) rootView.findViewById(R.id.spinnerND);
        TextView lblSKU = (TextView) rootView.findViewById(R.id.lblSKU);
        lblSKU.setText(sku.getSkuDisplayName());
        lblSKU.setTag(sku);

        ArrayAdapter<String> spinnerMysteryArrayAdapter = new ArrayAdapter<String>(this, R.layout.spinner_item, R.id.lblName, getResources().getStringArray(R.array.arrayOfNdD));
        spinnerND.setAdapter(spinnerMysteryArrayAdapter);
        spinnerND.setTag(rootView);
        spinnerND.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                ViewGroup viewGroup = (ViewGroup) spinnerND.getParent().getParent();
                EditText editTextStockFront = (EditText) viewGroup.findViewById(R.id.editTextStockFront);
                EditText editTextStockBack = (EditText) viewGroup.findViewById(R.id.editTextStockBack);
                EditText editTextFacing = (EditText) viewGroup.findViewById(R.id.editTextFacing);
                EditText editTextQty = (EditText) viewGroup.findViewById(R.id.editTextQty);
                EditText editTextPP = (EditText) viewGroup.findViewById(R.id.editTextPP);
                EditText editTextCP = (EditText) viewGroup.findViewById(R.id.editTextCP);
                EditText editTextOpenUnits = (EditText) viewGroup.findViewById(R.id.editTextOpenUnits);

                if (position == 3 || position == 2) {
                    editTextStockFront.setEnabled(false);
                    editTextStockBack.setEnabled(false);
                    editTextFacing.setEnabled(false);
                    editTextOpenUnits.setEnabled(false);

                    editTextStockFront.setText("");
                    editTextStockBack.setText("");
                    editTextFacing.setText("");
                    editTextOpenUnits.setText("");

                    editTextStockBack.setBackgroundResource(R.drawable.custom_edittext_disabled);
                    editTextStockFront.setBackgroundResource(R.drawable.custom_edittext_disabled);
                    editTextFacing.setBackgroundResource(R.drawable.custom_edittext_disabled);
                    editTextOpenUnits.setBackgroundResource(R.drawable.custom_edittext_disabled);

                    editTextQty.setEnabled(true);
                    editTextCP.setEnabled(true);
                    editTextPP.setEnabled(true);
                    editTextQty.setBackgroundResource(R.drawable.custom_edittext);
                    editTextCP.setBackgroundResource(R.drawable.custom_edittext);
                    editTextPP.setBackgroundResource(R.drawable.custom_edittext);

                } else {
                    editTextStockFront.setEnabled(true);
                    editTextStockBack.setEnabled(true);
                    editTextFacing.setEnabled(true);
                    editTextQty.setEnabled(true);
                    editTextCP.setEnabled(true);
                    editTextPP.setEnabled(true);
                    editTextOpenUnits.setEnabled(true);

                    editTextStockBack.setBackgroundResource(R.drawable.custom_edittext);
                    editTextStockFront.setBackgroundResource(R.drawable.custom_edittext);
                    editTextFacing.setBackgroundResource(R.drawable.custom_edittext);
                    editTextQty.setBackgroundResource(R.drawable.custom_edittext);
                    editTextCP.setBackgroundResource(R.drawable.custom_edittext);
                    editTextPP.setBackgroundResource(R.drawable.custom_edittext);
                    editTextOpenUnits.setBackgroundResource(R.drawable.custom_edittext);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        skuLayout.addView(rootView);
    }


    private void getBackCheckSKUSSettings() {

        if (Utility.isNetworkAvailable(ActivityBackCheckSKUS.this)) {
            String url = getString(R.string.baseURL_mobile) +
                    getString(R.string.apiGetBackCheckSkusByProjectId) + project.getId();

            Log.i("Url", url);

            new AsyncHandler(REQUEST_GET_SKUS_SETTINGS).execute(url);

        } else {
            UIHelper.showError("Alert!", "Please check Internet connection", ActivityBackCheckSKUS.this);
        }
    }

    private boolean
    validate() {
        SKU sku = null;

        // Step 1: Check for basic missing availability
        for (int i = 0; i < categoryLayout.getChildCount(); i++) {
            final View categoryRootView = categoryLayout.getChildAt(i);
            LinearLayout linearLayout = (LinearLayout) categoryRootView.findViewById(R.id.skuLayout);
            for (int index = 0; index < linearLayout.getChildCount(); index++) {
                final View rootView = linearLayout.getChildAt(index);
                TextView lblSKU = (TextView) rootView.findViewById(R.id.lblSKU);
                Spinner spinnerND = rootView.findViewById(R.id.spinnerND);
                if (spinnerND.getSelectedItemPosition() == 0) {
                    Toast.makeText(ActivityBackCheckSKUS.this, "Please mark Availability " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        }

        // Step 2: Check for OOS/NA and add replacements if needed
        int addedCount = 0;
        for (int i = 0; i < categoryLayout.getChildCount(); i++) {
            final View categoryRootView = categoryLayout.getChildAt(i);
            TextView lblCategory = (TextView) categoryRootView.findViewById(R.id.lblCategory);
            String categoryName = lblCategory.getText().toString();
            LinearLayout skuLayout = (LinearLayout) categoryRootView.findViewById(R.id.skuLayout);

            int oosOrNaCount = 0;
            Set<Integer> currentSkuIds = new HashSet<>();

            for (int index = 0; index < skuLayout.getChildCount(); index++) {
                View row = skuLayout.getChildAt(index);
                sku = (SKU) ((TextView) row.findViewById(R.id.lblSKU)).getTag();
                currentSkuIds.add(sku.getSkuId());

                Spinner spinnerND = row.findViewById(R.id.spinnerND);
                int pos = spinnerND.getSelectedItemPosition();
                if (pos == 2 || pos == 3) { // Out Of Stock or Not Available
                    oosOrNaCount++;
                }
            }

            // If we have OOS/NA, we need to ensure we have (limit + oosCount) SKUs total in this category
            int limit = categorySKUCountsMap.containsKey(categoryName) ? categorySKUCountsMap.get(categoryName) : 0;
            int currentTotalInLayout = skuLayout.getChildCount();
            int targetTotal = limit + oosOrNaCount;

            if (currentTotalInLayout < targetTotal) {
                int toAdd = targetTotal - currentTotalInLayout;
                for (SKU candidate : skus) {
                    if (candidate.getCategory().equalsIgnoreCase(categoryName) && !currentSkuIds.contains(candidate.getSkuId())) {
                        inflateSKURow(skuLayout, candidate);
                        currentSkuIds.add(candidate.getSkuId());
                        addedCount++;
                        toAdd--;
                        if (toAdd == 0) break;
                    }
                }
            }
        }

        if (addedCount > 0) {
            Toast.makeText(this, "Added " + addedCount + " replacement SKU(s) for Out Of Stock / Not Available items.", Toast.LENGTH_LONG).show();
            return false; // Force user to stay and fill new SKUs
        }

        // Step 3: Check required fields for Available SKUs and Perform Comparison
        List<SKU> originalSKUs = backCheckRetailAudit.getOriginalShopSKUS();
        List<BackCheckComparisonSku> comparisonSkuList = new ArrayList<>();
        boolean allPassed = true;

        for (int i = 0; i < categoryLayout.getChildCount(); i++) {
            final View categoryRootView = categoryLayout.getChildAt(i);
            LinearLayout linearLayout = (LinearLayout) categoryRootView.findViewById(R.id.skuLayout);
            for (int index = 0; index < linearLayout.getChildCount(); index++) {
                final View rootView = linearLayout.getChildAt(index);
                TextView lblSKU = (TextView) rootView.findViewById(R.id.lblSKU);
                sku = (SKU) lblSKU.getTag();
                Spinner spinnerND = rootView.findViewById(R.id.spinnerND);
                EditText editTextStockFront = (EditText) rootView.findViewById(R.id.editTextStockFront);
                EditText editTextStockBack = (EditText) rootView.findViewById(R.id.editTextStockBack);
                EditText editTextFacing = (EditText) rootView.findViewById(R.id.editTextFacing);
                EditText editTextOpenUnits = (EditText) rootView.findViewById(R.id.editTextOpenUnits);
                EditText editTextQty = (EditText) rootView.findViewById(R.id.editTextQty);
                EditText editTextPP = (EditText) rootView.findViewById(R.id.editTextPP);
                EditText editTextCP = (EditText) rootView.findViewById(R.id.editTextCP);

                int stockFront = getInt(editTextStockFront);
                int stockBack = getInt(editTextStockBack);
                int stockFacing = getInt(editTextFacing);
                int stockOpen = getInt(editTextOpenUnits);
                int stockQty = getInt(editTextQty);
                int pp = getInt(editTextPP);
                int cp = getInt(editTextCP);

                // Update current SKU object with UI values
                sku.setND((String) spinnerND.getSelectedItem());
                sku.setStockFront(stockFront);
                sku.setStockBack(stockBack);
                sku.setFacing(stockFacing);
                sku.setOpenUnits(stockOpen);
                sku.setQuantity(stockQty);
                sku.setPurchasePrice(pp);
                sku.setConsumerPrice(cp);
                sku.setMobileTime(Utility.getCurrentDateTime());
                sku.setUserId(User.ConvertToUserEntityUser(keyValueDB.getValue("token", "")).getId());
                sku.setShopCode(shop.getShopCode());
                sku.setDailyRecordId((int) shop.getId());

                int pos = spinnerND.getSelectedItemPosition();
                if (pos == 1) { // Available
                    if (stockFront == 0 || stockBack == 0 || stockFacing == 0 || stockOpen == 0 || stockQty == 0 || pp == 0 || cp == 0) {
                        Toast.makeText(ActivityBackCheckSKUS.this, "All fields are required for Available SKU: " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (cp < pp) {
                        Toast.makeText(ActivityBackCheckSKUS.this, "Consumer price cannot be less than Purchase price for " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                } else if (pos == 2 || pos == 3) { // Out of Stock or Not Available
                    if (stockQty == 0 || pp == 0 || cp == 0) {
                        Toast.makeText(ActivityBackCheckSKUS.this, "Qty, PP and CP are required for " + (pos == 2 ? "Out of Stock" : "Not Available") + " SKU: " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (cp < pp) {
                        Toast.makeText(ActivityBackCheckSKUS.this, "Consumer price cannot be less than Purchase price for " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }

                if (pos == 1) { // Available
                    // Comparison Logic
                    SKU originalSku = null;
                    if (originalSKUs != null) {
                        for (SKU os : originalSKUs) {
                            if (os.getSkuId() == sku.getSkuId()) {
                                originalSku = os;
                                break;
                            }
                        }
                    }

                    if (originalSku != null) {
                        boolean pass = true;
                        if (backCheckSKUSetting != null && backCheckSKUSetting.getGridData() != null) {
                            int tSF = backCheckSKUSetting.getGridData().getStockFront();
                            int tSB = backCheckSKUSetting.getGridData().getStockBack();
                            int tF = backCheckSKUSetting.getGridData().getFacing();
                            int tOU = backCheckSKUSetting.getGridData().getOpenUnits();

                            if (!isWithinBound(stockFront, originalSku.getStockFront(), tSF)) pass = false;
                            if (!isWithinBound(stockBack, originalSku.getStockBack(), tSB)) pass = false;
                            if (!isWithinBound(stockFacing, originalSku.getFacing(), tF)) pass = false;
                            if (!isWithinBound(stockOpen, originalSku.getOpenUnits(), tOU)) pass = false;
                        }
                        sku.setFlag(pass);
                        if (pass) {
                            rootView.setBackgroundColor(Color.parseColor("#3300FF00")); // Low opacity Green
                        } else {
                            rootView.setBackgroundColor(Color.parseColor("#33FF0000")); // Low opacity Red
                            allPassed = false;
                        }

                        BackCheckComparisonSku comparisonSku = new BackCheckComparisonSku();
                        comparisonSku.populate(originalSku, sku);
                        comparisonSku.setSkuStatus(pass ? "Pass" : "Fail");
                        comparisonSkuList.add(comparisonSku);

                    } else {
                        // Mark as passed if no original to compare against
                        sku.setFlag(true);
                        rootView.setBackgroundColor(Color.parseColor("#3300FF00"));
                    }
                } else {
                    // OOS or NA items are marked as passed
                    sku.setFlag(true);
                    rootView.setBackgroundColor(Color.parseColor("#3300FF00"));

                    // For comparison list, even OOS/NA should be recorded if they were in original?
                    // Usually we only compare what we found.
                    SKU originalSku = null;
                    if (originalSKUs != null) {
                        for (SKU os : originalSKUs) {
                            if (os.getSkuId() == sku.getSkuId()) {
                                originalSku = os;
                                break;
                            }
                        }
                    }
                    if(originalSku != null){
                        BackCheckComparisonSku comparisonSku = new BackCheckComparisonSku();
                        comparisonSku.populate(originalSku, sku);
                        comparisonSku.setSkuStatus("Pass");
                        comparisonSkuList.add(comparisonSku);
                    }
                }
            }
        }

        backCheckRetailAudit.setBackCheckComparisonSkus(comparisonSkuList);
        backCheckRetailAudit.setBackCheckComparisonSkusJSON(new Gson().toJson(comparisonSkuList));

        if (!allPassed) {
            // Show the colored status but still return true if user wants to see popup
            // However, previous prompt said "donot proceed forward" if fail.
            // But now user says "a button that will submit that survey" in the popup.
            // So I will return true here to allow the popup to show.
            return true;
        }

        return true;
    }

    private int getInt(EditText et) {
        String s = et.getText().toString();
        if (s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean isWithinBound(int userVal, int originalVal, int threshold) {
        return userVal >= (originalVal - threshold) && userVal <= (originalVal + threshold);
    }
    //create a unique SKU List
    private List<SKU> getUniqueSKUS(List<SKU> shopSKUs, List<SKU> backCheckSKUs) {
        List<SKU> mergeList = new ArrayList<>(backCheckSKUs);
        for (SKU sku:shopSKUs )
        {
            sku.setSkuStatus("SHOP_SKU");
        }
        mergeList.addAll(shopSKUs);


        return mergeList;
    }
    //update sku status
    private List<SKU> getUpdatedSKUs(List<SKU> skuList) {
        for (int i = 0; i < skuList.size(); i++) {
            skuList.get(i).setSkuStatus("BACK_CHECK_SKU");
        }
        return skuList;
    }
    private List<SKU> getUpdatedShopSKUs(List<SKU> skuList) {
        for (int i = 0; i < skuList.size(); i++) {
            skuList.get(i).setSkuStatus("SHOP_SKU");
        }
        return skuList;
    }
    //set skip SKU List
    private List<SKU> getSkipSKUs(List<SKU> uniqueSKUsList, List<SKU> shopSKUsList) {
        List<SKU> SkipSKUs = new ArrayList<>();
        if (shopSKUsList != null) {
            for (int i = 0; i < shopSKUsList.size(); i++) {
                for (int k = 0; k < uniqueSKUsList.size(); k++) {
                    SKU uniqueSKU = uniqueSKUsList.get(k);
                    if (uniqueSKU.getSkuId() != shopSKUsList.get(i).getSkuId() && shopSKUsList.get(i).getSkuStatus() == null) {
                        shopSKUsList.get(i).setSkuStatus("SKIP_SKU");
                        SkipSKUs.add(shopSKUsList.get(i));
                    }
                }
            }
        }
        backCheckRetailAudit.setOriginalSkipSKUSJSON(new Gson().toJson(SkipSKUs));
        Log.i("SKipSUs",new Gson().toJson(SkipSKUs));
        return SkipSKUs;
    }
    public static <SKU> List<SKU> pickNRandomElements(List<SKU> list, int n, Random r) {
        int length = list.size();

        if (length < n) return null;

        //We don't need to shuffle the whole list
        for (int i = length - 1; i >= length - n; --i)
        {
            Collections.swap(list, i , r.nextInt(i + 1));
        }
        return list.subList(length - n, length);
    }
    public static <SKU> List<SKU> pickNRandomElements(List<SKU> list, int n) {
        return pickNRandomElements(list, n, ThreadLocalRandom.current());
    }
    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;

        AsyncHandler(String request)
        {
            _request =request;
        }

        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(ActivityBackCheckSKUS.this);
            pDialog.setMessage("Getting SKUS Settings");
            pDialog.setIndeterminate(true);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected void onPostExecute(String result) {
            if (pDialog.isShowing()) {
                pDialog.dismiss();
            }
        }


        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];

            try {
                if (_request.equalsIgnoreCase(REQUEST_GET_SKUS_SETTINGS)) {
                    responseObject = new HttpHandler(url, ActivityBackCheckSKUS.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    Log.d("hello.skus",retVal);
                    final JSONObject json = new JSONObject(retVal);

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                JSONObject backCheckSkus = json.getJSONObject("BackCheckSkus");
                                JSONObject backCheckSkusSettingsJson = backCheckSkus.getJSONObject("backCheckSKUSetting");
                                Log.d("hello00",backCheckSkusSettingsJson.toString());
                                backCheckSKUSetting = BackCheckSKUSetting.convertToBackCheckSKUSetting(backCheckSkusSettingsJson.toString());
                                backCheckRetailAudit.setBackCheckSKUSetting(backCheckSKUSetting);
                                if (backCheckSKUSetting != null && backCheckSKUSetting.getBackcheckSettings() != null) {
                                    backCheckSKUPercentage = backCheckSKUSetting.getBackcheckSettings().getSkuThreshold();
                                    String segment = backCheckSKUSetting.getBackcheckSettings().getSkuSegment();
                                    Log.d("hello00"+String.valueOf(backCheckSKUPercentage),segment);
                                    if (segment.equalsIgnoreCase("overall")) {
                                        viewType = ViewType.OVERALL;
                                    } else {
                                        viewType = ViewType.BYCATEGORY;
                                    }
                                }

                                initializing();

                            } catch (Exception e) {
                                e.printStackTrace();
                                UIHelper.showError("Error",e.getMessage(),ActivityBackCheckSKUS.this);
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