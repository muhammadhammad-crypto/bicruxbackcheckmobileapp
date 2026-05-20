package com.md.bi;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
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
        btnSave.setOnClickListener(btnSave_OnClickListener);
        getRetailAuditBackCheckSettings();
        StartRecording();
        Log.d("hello", "Waiting for settings...");
    }

    private void getRetailAuditBackCheckSettings(){
        getBackCheckSKUSSettings();
    }
    private void initializing(){
         skusCount = skus.size();
         distinctCategories = backCheckRetailAudit.getCategoryList();
         categorySKUCountsMap = new HashMap<>();
       
        if(ViewType.OVERALL.equals(viewType)){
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
        }else if(viewType.equals(ViewType.BYCATEGORY)){
            if (distinctCategories != null) {
                for (Category category : distinctCategories) {
                    List<SKU> skusInCategory = getCategoryWiseData(category, skus);
                    int allowedCount = (int) (skusInCategory.size() * (backCheckSKUPercentage / 100.0));
                    categorySKUCountsMap.put(category.getName(), allowedCount);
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
                        saveList();

                      // addAudioFile();

                    }

                    @Override
                    public void onException(Exception e) {

                    }
                });
            }
            else
            {
                saveList();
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
                StopRecording();
                //syncBackCheckData();
           }
        }
    };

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

                    LayoutInflater inflaterSKU = LayoutInflater.from(ActivityBackCheckSKUS.this);
                    final View rootView = inflaterSKU.inflate(R.layout.item_skus, null);
                    SKU sku = backCheckSkusList.get(i);
                    Spinner spinnerND = (Spinner) rootView.findViewById(R.id.spinnerND);
                    TextView lblSKU = (TextView) rootView.findViewById(R.id.lblSKU);
                    if (sku.getSkuStatus() != null && sku.getSkuStatus().equalsIgnoreCase("SHOP_SKU")) {
                        lblSKU.setText(sku.getSkuDisplayName());

                    } else {
                        lblSKU.setText( sku.getSkuDisplayName());
                    }
                    lblSKU.setTag(sku);
//
//                    EditText editTextStockFront = (EditText) rootView.findViewById(R.id.editTextStockFront);
//                    EditText editTextStockBack = (EditText) rootView.findViewById(R.id.editTextStockBack);
//                    EditText editTextFacing = (EditText) rootView.findViewById(R.id.editTextFacing);
//                    EditText editTextQty = (EditText) rootView.findViewById(R.id.editTextQty);
//                    EditText editTextPP = (EditText) rootView.findViewById(R.id.editTextPP);
//                    EditText editTextCP = (EditText) rootView.findViewById(R.id.editTextCP);
//
//                    if (backCheckSKUSetting != null && backCheckSKUSetting.getGridData() != null) {
//                        editTextStockFront.setVisibility(backCheckSKUSetting.getGridData().getStockFront() > 0 ? View.VISIBLE : View.GONE);
//                        editTextStockBack.setVisibility(backCheckSKUSetting.getGridData().getStockBack() > 0 ? View.VISIBLE : View.GONE);
//                        editTextFacing.setVisibility(backCheckSKUSetting.getGridData().getFacing() > 0 ? View.VISIBLE : View.GONE);
//                        editTextQty.setVisibility(backCheckSKUSetting.getGridData().getQuantity() > 0 ? View.VISIBLE : View.GONE);
//                        editTextPP.setVisibility(backCheckSKUSetting.getGridData().getPurchasePrice() > 0 ? View.VISIBLE : View.GONE);
//                        editTextCP.setVisibility(backCheckSKUSetting.getGridData().getConsumerPrice() > 0 ? View.VISIBLE : View.GONE);
//                    }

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
                            if (position == 3) {
                                editTextStockFront.setEnabled(false);
                                editTextStockBack.setEnabled(false);
                                editTextFacing.setEnabled(false);
                                editTextQty.setEnabled(false);

                                editTextCP.setEnabled(false);
                                 editTextPP.setEnabled(false);
                                editTextStockFront.setText("");
                                editTextStockBack.setText("");
                                editTextFacing.setText("");
                                editTextQty.setText("");
                                editTextCP.setText("");
                                editTextPP.setText("");
                                editTextStockBack.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextStockFront.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextFacing.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextQty.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                //   editTextMRP.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextCP.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                     editTextPP.setBackgroundResource(R.drawable.custom_edittext_disabled);

                            } else if (position == 2) {
                                editTextStockFront.setEnabled(false);
                                editTextStockBack.setEnabled(false);
                                editTextFacing.setEnabled(false);
                                editTextCP.setEnabled(false);
                                editTextStockFront.setText("");
                                editTextStockBack.setText("");
                                editTextFacing.setText("");
                                editTextCP.setText("");
                                editTextStockBack.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextStockFront.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextFacing.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                //   editTextMRP.setBackgroundResource(R.drawable.custom_edittext_disabled);
                                editTextCP.setBackgroundResource(R.drawable.custom_edittext_disabled);
                            } else {
                                editTextStockFront.setEnabled(true);
                                editTextStockBack.setEnabled(true);
                                editTextFacing.setEnabled(true);
                                editTextQty.setEnabled(true);
                                //    editTextMRP.setEnabled(true);
                                editTextCP.setEnabled(true);
                                editTextPP.setEnabled(true);
                                editTextStockBack.setBackgroundResource(R.drawable.custom_edittext);
                                editTextStockFront.setBackgroundResource(R.drawable.custom_edittext);
                                editTextFacing.setBackgroundResource(R.drawable.custom_edittext);
                                editTextQty.setBackgroundResource(R.drawable.custom_edittext);
                                //  editTextMRP.setBackgroundResource(R.drawable.custom_edittext);
                                editTextCP.setBackgroundResource(R.drawable.custom_edittext);
                                editTextPP.setBackgroundResource(R.drawable.custom_edittext);
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });
                    skuLayout.addView(rootView);
                    renderedCount++;
                }

            }
            categoryLayout.addView(categoryRootView);
        }

    }

    private void saveList() {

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
                EditText editTextStockFront = (EditText) rootView.findViewById(R.id.editTextStockFront);
                EditText editTextStockBack = (EditText) rootView.findViewById(R.id.editTextStockBack);
                EditText editTextFacing = (EditText) rootView.findViewById(R.id.editTextFacing);
                EditText editTextOpenUnits = (EditText) rootView.findViewById(R.id.editTextOpenUnits);
                EditText editTextQty = (EditText) rootView.findViewById(R.id.editTextQty);
                EditText editTextPP = (EditText) rootView.findViewById(R.id.editTextPP);
                EditText editTextCP = (EditText) rootView.findViewById(R.id.editTextCP);
                User user = User.ConvertToUserEntityUser(keyValueDB.getValue("token", ""));
                sku.setND((String) spinner.getSelectedItem());
                sku.setStockFront(Integer.parseInt(editTextStockFront.getText().toString().isEmpty() ? "0" : editTextStockFront.getText().toString()));
                sku.setStockBack(Integer.parseInt(editTextStockBack.getText().toString().isEmpty() ? "0" : editTextStockBack.getText().toString()));
                sku.setOpenUnits(Integer.parseInt(editTextOpenUnits.getText().toString().isEmpty() ? "0" : editTextOpenUnits.getText().toString()));
                sku.setFacing(Integer.parseInt(editTextFacing.getText().toString().isEmpty() ? "0" : editTextFacing.getText().toString()));
                sku.setQuantity(Integer.parseInt(editTextQty.getText().toString().isEmpty() ? "0" : editTextQty.getText().toString()));
                sku.setPurchasePrice(Integer.parseInt(editTextPP.getText().toString().isEmpty() ? "0" : editTextPP.getText().toString()));
                sku.setConsumerPrice(Integer.parseInt(editTextCP.getText().toString().isEmpty() ? "0" : editTextCP.getText().toString()));
                sku.setMobileTime(Utility.getCurrentDateTime());
                sku.setUserId(user.getId());
                sku.setProjectId(sku.getProjectId());
                sku.setSkuId(sku.getSkuId());
                sku.setRetailAuditStockId(sku.getRetailAuditStockId());
                sku.setFlag(true);
                if (sku.getSkuStatus().equalsIgnoreCase("SHOP_SKU")) {
                    shopSKUSList.add(sku);
                } else if (sku.getSkuStatus().equalsIgnoreCase("BACK_CHECK_SKU")) {
                    backCheckSKUSList.add(sku);
                }
            }

        }
        backCheckRetailAudit.setEndTime(Utility.getCurrentDateTime());
        backCheckRetailAudit.setBackCheckSKUSJSON(new Gson().toJson(backCheckSKUSList));
        backCheckRetailAudit.setOriginalShopSKUSJSON(new Gson().toJson(shopSKUSList));
        uploadAudio();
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

    private boolean validate() {
        SKU sku = null;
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
                EditText editTextQty = (EditText) rootView.findViewById(R.id.editTextQty);
                EditText editTextPP = (EditText) rootView.findViewById(R.id.editTextPP);
                EditText editTextCP = (EditText) rootView.findViewById(R.id.editTextCP);

                int StockFront = Integer.parseInt(editTextStockFront.getText().toString().isEmpty() ? "0" : editTextStockFront.getText().toString());
                int StockBack = Integer.parseInt(editTextStockBack.getText().toString().isEmpty() ? "0" : editTextStockBack.getText().toString());
                int StockFacing = Integer.parseInt(editTextFacing.getText().toString().isEmpty() ? "0" : editTextFacing.getText().toString());
                int StockQty = Integer.parseInt(editTextQty.getText().toString().isEmpty() ? "0" : editTextQty.getText().toString());
                int PP = Integer.parseInt(editTextPP.getText().toString().isEmpty() ? "0" : editTextPP.getText().toString());
                int CP = Integer.parseInt(editTextCP.getText().toString().isEmpty() ? "0" : editTextCP.getText().toString());

                if (spinnerND.getSelectedItemPosition() == 0) {
                    Toast.makeText(ActivityBackCheckSKUS.this, "Please mark Availability " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                    return false;
                }
                //if ND is available
                //&& StockBack == 0
                if (spinnerND.getSelectedItemPosition() == 1) {

                    if (backCheckSKUSetting != null && backCheckSKUSetting.getGridData() != null && backCheckSKUSetting.getGridData().getStockFront() > 0) {
                        if (StockFront == 0) {
                            Toast.makeText(ActivityBackCheckSKUS.this, "Please fill " + editTextStockFront.getHint().toString() + "" + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                            return false;
                        }
                    }

                    if (backCheckSKUSetting != null && backCheckSKUSetting.getGridData() != null && backCheckSKUSetting.getGridData().getPurchasePrice() > 0) {
                        if (PP == 0) {
                            Toast.makeText(ActivityBackCheckSKUS.this, "Please fill " + editTextPP.getHint().toString() + " of  " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                            return false;
                        }
                    }

                    if (backCheckSKUSetting != null && backCheckSKUSetting.getGridData() != null && backCheckSKUSetting.getGridData().getConsumerPrice() > 0) {
                        if (CP < PP) {
                            Toast.makeText(ActivityBackCheckSKUS.this, "Please check " + editTextCP.getHint().toString() + " of  " + lblSKU.getText().toString(), Toast.LENGTH_SHORT).show();
                            return false;
                        }
                    }
                }

            }
        }
        return true;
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
    private void syncBackCheckData()
    {

            JSONObject parameters = new JSONObject();

            try {
                parameters.put("userId", backCheckRetailAudit.getUserId());
                parameters.put("projectId", backCheckRetailAudit.getProjectId());
                parameters.put("lat", backCheckRetailAudit.getLat());
                parameters.put("lng", backCheckRetailAudit.getLng());
                parameters.put("shopFaciaImage", backCheckRetailAudit.getShopFaciaImage() );
                Object categoryJSON = new JSONArray(backCheckRetailAudit.getCategoryJSON());
                parameters.put("categoryList", categoryJSON);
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
                parameters.put("channel", backCheckRetailAudit.getChannel());
                parameters.put("shopClassification", backCheckRetailAudit.getShopClassification());
                Object originalShopSKUS = new JSONArray(backCheckRetailAudit.getOriginalShopSKUSJSON());
                parameters.put("originalShopSKUS", originalShopSKUS);
                Object backCheckSKUS = new JSONArray(backCheckRetailAudit.getBackCheckSKUSJSON());
                parameters.put("backCheckSKUS", backCheckSKUS);
//                Object originalSkipSKUS = new JSONArray(backCheckRetailAudit.getOriginalSkipSKUSJSON());
//                parameters.put("originalSkipSKUS",originalSkipSKUS);
                parameters.put("visitMonth", backCheckRetailAudit.getVisitMonth());
                parameters.put("audioPath", backCheckRetailAudit.getAudioPath());


            } catch (JSONException e) {
                e.printStackTrace();
            }
           String url = getString(R.string.R3baseURL)+"syncBackCheckResponses";
            Log.i("Url", url);
            AppLogger.i("REQUEST_SYNC", url);
            AppLogger.i("params", parameters.toString());
            new AsyncHandler(REQUEST_SYNC).execute(url, parameters);

    }
    private List<Shop> removeCurrentSurvey(String json,long surveyId)
    {
        List<Shop> surveyListFromServer =    Shop.ConvertToShopList(json);
        List<Shop> updateSurveyList = new ArrayList<>();
        if (surveyListFromServer!=null) {
            for (Shop item : surveyListFromServer) {
                if (item.getShopCode() != surveyId) {
                    updateSurveyList.add(item);
                }
            }
        }
        return updateSurveyList;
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
            if (_request.equalsIgnoreCase(REQUEST_GET_SKUS_SETTINGS)) {
                pDialog.setMessage("Getting SKUS Settings");
            } else {
                pDialog.setMessage("Saving Data");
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

                } else if (_request.equalsIgnoreCase(REQUEST_SYNC)) {
                    JSONObject jsonObject = (JSONObject) params[1];
                    responseObject = new HttpHandler(url, jsonObject, ActivityBackCheckSKUS.this).PostServer();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (json.getInt("status") == 200) {
                                    String message = json.getJSONObject("data").getString("message");
                                    Toast.makeText(ActivityBackCheckSKUS.this, message, Toast.LENGTH_SHORT).show();
                                     String json =  keyValueDB.getValue("user" + backCheckRetailAudit.getUserId() + "_region" + region.getId() + "_surveys"+backCheckRetailAudit.getVisitMonth(),"");
                                         List<Shop> shops =   removeCurrentSurvey(json,backCheckRetailAudit.getShopCode());
                                    keyValueDB.save("user" + backCheckRetailAudit.getUserId() + "_region" + region.getId() + "_surveys"+backCheckRetailAudit.getVisitMonth(),
                                            new Gson().toJson(shops));
                                     Intent intent = new Intent(ActivityBackCheckSKUS.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    intent.putExtra("project",project);
                                    intent.putExtra("region", region);
                                    startActivity(intent);
                                    finish();
                                } else if (json.getInt("status") == 400) {
                                    String message = json.getString("error");
                                    Toast.makeText(ActivityBackCheckSKUS.this, message, Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(ActivityBackCheckSKUS.this, "Internal error occured", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception ex) {
                              UIHelper.showError("Exception",ex.getMessage(),ActivityBackCheckSKUS.this);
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

    private void   uploadAudio() {

        File file = Utility.getFile("Audio", backCheckRetailAudit.getAudioPath());
        if (file.exists()) {
            AppLogger.i("File Category Exist");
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

                            //do stuff with result
                            if (result != null && result.get("status").getAsInt() == 200) {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                }
                                String message = result.get("data").getAsJsonObject().get("message").getAsString();
                                String url = result.get("data").getAsJsonObject().get("url").getAsString();
                                backCheckRetailAudit.setAudioPath(url);
                                AppLogger.i(message);
                                Toast.makeText(ActivityBackCheckSKUS.this, message, Toast.LENGTH_SHORT).show();
                                // file.delete();
                                syncBackCheckData();
//

                            } else if (result != null && result.get("status").getAsInt() == 400) {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                }
                                String message = result.get("error").getAsString();
                                Toast.makeText(ActivityBackCheckSKUS.this, message, Toast.LENGTH_SHORT).show();
                                AppLogger.i("Error", message);
                            } else {
                                if (pDialog.isShowing()) {
                                    pDialog.dismiss();
                                    AppLogger.i("Exception category", e.getMessage());
                                }
                            }
                        }
                    });
        } else {
            AppLogger.i("File Not Exist");
            syncBackCheckData();

        }

    }
}