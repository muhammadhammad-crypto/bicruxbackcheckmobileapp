package com.md.bi;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.Category;
import com.md.bi.Model.Project;
import com.md.bi.Model.SKU;
import com.md.bi.Model.Shop;
import com.md.bi.Model.SubArea;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ActivityCategories extends AppCompatActivity {
    MaterialButton btnNext;
    KeyValueDB keyValueDB;
    Project project;
    LinearLayout categoryLayout;
    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 101;
    private int CAMERA_PIC_REQUEST = 699;
    private View currentView;
    private Uri mImageCaptureUri;
    Toolbar toolbar;
    Shop shop;
    BackCheckRetailAudit backCheckRetailAudit;
    List<Category> categoryList;
    List<Category> uploadedCategories;
    SubArea region;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        btnNext = (MaterialButton) findViewById(R.id.btnNext);
        toolbar = (Toolbar)findViewById(R.id.toolbar);
        categoryLayout = (LinearLayout)findViewById(R.id.categoryLayout);
        btnNext.setOnClickListener(btnNext_OnClickListener);
        project = (Project)getIntent().getSerializableExtra("project");
        shop = (Shop) getIntent().getSerializableExtra("shop");
        Log.d("hello", String.valueOf(shop.getId())+"////:"+shop.getVisitMonth());
        region = (SubArea) getIntent().getSerializableExtra("region");
        backCheckRetailAudit = (BackCheckRetailAudit) getIntent().getSerializableExtra("backCheckRetailAudit");
        toolbar.setTitle("Categories");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setSubtitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        getCategories();
    }

    private View.OnClickListener btnNext_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (validate()) {

                addCategories();
                uploadImage();

            }
        }
    };

    private void renderCategoryLayout(List<Category> categoryList)
    {
        categoryLayout.removeAllViews();
        for (int i =0; i < categoryList.size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(ActivityCategories.this);
            final View rootView = inflater.inflate(R.layout.item_category, null);
            CheckBox checkBox = (CheckBox) rootView.findViewById(R.id.lblCategory);
            ImageView categoryImage = (ImageView) rootView.findViewById(R.id.imgCategory);
            Button btnImageCapture = (Button)rootView.findViewById(R.id.btnCategoryImage);
            btnImageCapture.setTag(rootView);
            btnImageCapture.setOnClickListener(categoryImage_OnClickListener);
            Category category = categoryList.get(i);
            checkBox.setText(category.getName());
            btnImageCapture.setEnabled(false);
            categoryImage.setEnabled(false);
            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ViewGroup viewGroup = (ViewGroup) buttonView.getParent();
                    CheckBox checkBox = (CheckBox) viewGroup.findViewById(R.id.lblCategory);
                    ImageView categoryImage = (ImageView) viewGroup.findViewById(R.id.imgCategory);
                    Button btnImageCapture = (Button)viewGroup.findViewById(R.id.btnCategoryImage);
                    if (isChecked) {
                        btnImageCapture.setEnabled(true);
                        categoryImage.setEnabled(true);
                    } else {
                        btnImageCapture.setEnabled(false);
                        categoryImage.setEnabled(false);
                    }
                }
            });
            categoryLayout.addView(rootView);
        }
    }
    private void setImage(String path, Bitmap bitmap)
    {
        final View rootView = currentView;
        CheckBox checkBox = (CheckBox) rootView.findViewById(R.id.lblCategory);
        ImageView categoryImage = (ImageView) rootView.findViewById(R.id.imgCategory);
        Button btnImageCapture = (Button)findViewById(R.id.btnCategoryImage);
        categoryImage.setImageBitmap(bitmap);
        checkBox.setTag(path);

    }
    private void  addCategories()
    {
        categoryList = new ArrayList<>();
        for (int i = 0; i < categoryLayout.getChildCount(); i++) {
            final View rootView = categoryLayout.getChildAt(i);
            Category category = new Category();
            CheckBox checkBox = (CheckBox) rootView.findViewById(R.id.lblCategory);
            if (checkBox.isChecked()) {
                category.setName(checkBox.getText().toString());
                category.setFileName(checkBox.getTag().toString());
                categoryList.add(category);
            }
        }
        uploadedCategories = new ArrayList<>();

    }

    private void getCategories() {
        String json = keyValueDB.getValue("project" + project.getId() + "_categories", "");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(ActivityCategories.this)) {
                String url = getString(R.string.baseURL_mobile) +
                        getString(R.string.apiGetSKUByDailyRecordId) + shop.getId() +"/" + shop.getVisitMonth();

                Log.i("Url", url);

                new AsyncHandler().execute(url);

            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", ActivityCategories.this);
            }
        } else {

        }
    }

    private boolean validate() {
        boolean isAvailable = false;
        for (int k = 0; k < categoryLayout.getChildCount(); k++) {
            final View rootView = categoryLayout.getChildAt(k);
            CheckBox checkBox = (CheckBox) rootView.findViewById(R.id.lblCategory);
            ImageView categoryImage = (ImageView) rootView.findViewById(R.id.imgCategory);
            if (checkBox.isChecked()) {
                isAvailable = true;
                if (categoryImage.getDrawable().getConstantState() == getResources().getDrawable(R.drawable.ic_baseline_camera_alt_24).getConstantState()) {
                    Toast.makeText(ActivityCategories.this, "Please Capture  " + checkBox.getText().toString(), Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        }
        if (!isAvailable) {
            Toast.makeText(ActivityCategories.this, "Please Select Category", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
    private View.OnClickListener categoryImage_OnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if(checkAndRequestPermissions(ActivityCategories.this)){
                currentView = (View)v.getTag();
                selectImage();
            }

        }
    };

    private void selectImage() {
        final CharSequence[] items = {"Take Photo", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(
                ActivityCategories.this);
        builder.setTitle("Add Photo!");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                if (items[item].equals("Take Photo")) {

                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.TITLE, "New Picture");
                    try {
                        values.put(MediaStore.Images.Media.DESCRIPTION, Utility.createTransactionID());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    mImageCaptureUri = getContentResolver().insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, mImageCaptureUri);
                    startActivityForResult(intent, CAMERA_PIC_REQUEST);
                //    activityState = "comingFromCamera";

                }  else if (items[item].equals("Cancel")) {
                    dialog.dismiss();
                }

            }
        });
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == CAMERA_PIC_REQUEST) {

                if (mImageCaptureUri == null) {
                    Toast.makeText(ActivityCategories.this, "Image URI is null", Toast.LENGTH_SHORT).show();
                    return;
                }
                String path = Utility.getRealPathFromURI(mImageCaptureUri,ActivityCategories.this);
                Bitmap newBitmap = Utility.rotateBitmapOrientation(path);
                int nh = (int) (newBitmap.getHeight() * (512.0 / newBitmap.getWidth()));
                Bitmap scaled = Bitmap.createScaledBitmap(newBitmap, 512, nh, true);

                Utility.ImageCompression imageCompression = new Utility().new ImageCompression(ActivityCategories.this);
                String path1 = null;
                try {
                    path1 = Utility.createTransactionID() ;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                imageCompression.execute(path, Utility.imageFolderPath("Category"), path1);
                setImage(path1+ ".jpg",scaled);
                //  imagePath = path1 + ".jpg";

            }
        }
    }
    public static boolean checkAndRequestPermissions(final Activity context) {
        int ExtstorePermission = ContextCompat.checkSelfPermission(context,
                android.Manifest.permission.READ_EXTERNAL_STORAGE);
        int cameraPermission = ContextCompat.checkSelfPermission(context,
                android.Manifest.permission.CAMERA);
        List<String> listPermissionsNeeded = new ArrayList<>();
        if (cameraPermission != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(android.Manifest.permission.CAMERA);
        }
//        if (ExtstorePermission != PackageManager.PERMISSION_GRANTED) {
//            listPermissionsNeeded
//                    .add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
//        }
        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(context, listPermissionsNeeded
                            .toArray(new String[listPermissionsNeeded.size()]),
                    REQUEST_ID_MULTIPLE_PERMISSIONS);
            return false;
        }
        return true;
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_ID_MULTIPLE_PERMISSIONS:
                if (ContextCompat.checkSelfPermission(ActivityCategories.this,
                        Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getApplicationContext(),
                            "FlagUp Requires Access to Camera.", Toast.LENGTH_SHORT)
                            .show();
                    finish();
                } else if (ContextCompat.checkSelfPermission(ActivityCategories.this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getApplicationContext(),
                            "FlagUp Requires Access to Your Storage.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    //doWork();
                }
                break;
        }
    }
    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;



        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(ActivityCategories.this);
            pDialog.setMessage("Getting Categories");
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

                    responseObject = new HttpHandler(url, ActivityCategories.this).getResponse();
                    JsonParser parser = new JsonParser();
                    String retVal = parser.parse(responseObject).toString();
                    Log.d("hello",retVal);
                    final JSONObject json = new JSONObject(retVal);
                    final Gson gson = new Gson();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONArray jsonArray =    json.getJSONArray("Skus");
                                List<SKU> skus =   SKU.ConvertToList(jsonArray.toString());
                                List<Category> categoryList = convertSKUListToDistinctCategoryList(skus);
Log.d("Category",categoryList.toString());
                                renderCategoryLayout(categoryList);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });

                }
             catch (JSONException e) {
                e.printStackTrace();
            }


            return responseObject;
        }
    }

    private void uploadImage() {
        ProgressDialog pDialog = new ProgressDialog(ActivityCategories.this);
        if (categoryList.size() > 0) {
            File file = Utility.getFile("Category", categoryList.get(0).getFileName());
            if (file.exists()) {
                AppLogger.i("File Category Exist");
                if (!pDialog.isShowing()) {
                    pDialog.setIndeterminate(true);
                    pDialog.setMessage("Upload category Images");
                    pDialog.setCancelable(false);
                    pDialog.show();
                }
                Ion.with(ActivityCategories.this)
                        .load(getString(R.string.R3baseURL) + "uploadImages/uploadBackCheckImage")
                        .setMultipartFile("image", "image/jpeg", file)
                        .asJsonObject()
                        .setCallback(new FutureCallback<JsonObject>() {
                            @Override
                            public void onCompleted(Exception e, JsonObject result) {

                                //do stuff with result
                                if (result != null && result.get("status").getAsInt() == 200) {

                                    String message = result.get("data").getAsJsonObject().get("message").getAsString();
                                    String url = result.get("data").getAsJsonObject().get("url").getAsString();
                                    categoryList.get(0).setImageUrl(url);
                                    uploadedCategories.add(categoryList.get(0));
                                    categoryList.remove(0);
                                    AppLogger.i(message);
                                    AppLogger.i(url);
                                    Toast.makeText(ActivityCategories.this, message, Toast.LENGTH_SHORT).show();
                                    if (pDialog.isShowing()) {
                                        pDialog.dismiss();
                                    }
                                    uploadImage();

                                } else if (result != null && result.get("status").getAsInt() == 400) {
                                    if (pDialog.isShowing()) {
                                        pDialog.dismiss();
                                    }
                                    String message = result.get("error").getAsString();
                                    Toast.makeText(ActivityCategories.this, message, Toast.LENGTH_SHORT).show();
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
            backCheckRetailAudit.setCategoryList(uploadedCategories);
            backCheckRetailAudit.setCategoryJSON(new Gson().toJson(uploadedCategories));
            Intent i = new Intent(ActivityCategories.this, ActivityBackCheckSKUS.class);
            i.putExtra("project", project);
            i.putExtra("shop", shop);
            i.putExtra("region", region);
            i.putExtra("backCheckRetailAudit", backCheckRetailAudit);
            startActivity(i);
        }
    }
    public List<Category> convertSKUListToDistinctCategoryList(List<SKU> skus) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return skus.stream()
                    .map(sku -> {
                        Category cat = new Category();
                        cat.setId(sku.getSetupCategoryId());
                        cat.setName(sku.getCategory());
                        return cat;
                    })
                    .filter(distinctByKey(Category::getId))
                    .collect(Collectors.toList());
        } else {
            // Legacy support for versions below Nougat
            Map<Integer, Category> distinctMap = new LinkedHashMap<>();

            for (SKU sku : skus) {
                int categoryId = sku.getSetupCategoryId();

                // Only add if we haven't seen this ID yet
                if (!distinctMap.containsKey(categoryId)) {
                    Category cat = new Category();
                    cat.setId(categoryId);
                    cat.setName(sku.getCategory());
                    distinctMap.put(categoryId, cat);
                }
            }

            return new ArrayList<>(distinctMap.values());
        }
    }

        public static <T> java.util.function.Predicate<T> distinctByKey(java.util.function.Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
        }
            return null;
        }

}