package com.md.bi;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.md.bi.Model.BackCheckRetailAudit;
import com.md.bi.Model.Category;
import com.md.bi.Model.Project;
import com.md.bi.Model.SKU;
import com.md.bi.dataaccess.HttpHandler;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.Utility;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ActivitySearchSKU extends AppCompatActivity {

    EditText editTextSearch;
    ListView listViewSearchResults;
    Toolbar toolbar;

    Project project;
    BackCheckRetailAudit backCheckRetailAudit;
    KeyValueDB keyValueDB;

    List<SKU> searchResults = new ArrayList<>();
    List<SKU> allProjectSkus = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_sku);

        toolbar = findViewById(R.id.toolbar);
        editTextSearch = findViewById(R.id.editTextSearch);
        listViewSearchResults = findViewById(R.id.listViewSearchResults);

        project = (Project) getIntent().getSerializableExtra("project");
        backCheckRetailAudit = (BackCheckRetailAudit) getIntent().getSerializableExtra("backCheckRetailAudit");
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        toolbar.setTitle("Search SKUs");
        toolbar.setTitleTextColor(Color.WHITE);
        setSupportActionBar(toolbar);

        fetchAllProjectSkus();

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSkusLocally(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchAllProjectSkus() {
        String cacheKey = "cached_skus_project_" + project.getId();
        String cachedData = keyValueDB.getValue(cacheKey, "");

        if (!cachedData.isEmpty()) {
            processSkuResult(cachedData);
        } else {
            if (Utility.isNetworkAvailable(this)) {
                String url = getString(R.string.baseURL_mobile) + "getCategoriesAndSkuByProjectId/" + project.getId();
                new AsyncHandler().execute(url);
            } else {
                Toast.makeText(this, "Internet not available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void processSkuResult(String result) {
        try {
            JSONObject jsonObject = new JSONObject(result);
            if (jsonObject.has("skus")) {
                List<SKU> fetchedSkus = SKU.ConvertToList(jsonObject.getJSONArray("skus").toString());
                List<Category> allowedCategories = backCheckRetailAudit.getCategoryList();
                allProjectSkus.clear();
                if (allowedCategories != null && fetchedSkus != null) {
                    List<SKU> sampledSkus = backCheckRetailAudit.getBackCheckSKUS();
                    for (SKU sku : fetchedSkus) {
                        boolean isSampled = false;
                        if (sampledSkus != null) {
                            for (SKU ss : sampledSkus) {
                                if (ss.getSkuId() == sku.getSkuId()) {
                                    isSampled = true;
                                    break;
                                }
                            }
                        }
                        if (isSampled) continue;

                        for (Category cat : allowedCategories) {
                            if (sku.getCategory() != null && sku.getCategory().equalsIgnoreCase(cat.getName())) {
                                allProjectSkus.add(sku);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterSkusLocally(String query) {
        if (query.length() < 3) {
            listViewSearchResults.setVisibility(View.GONE);
            return;
        }

        searchResults.clear();
        for (SKU sku : allProjectSkus) {
            String displayName = sku.getSkuDisplayName();
            if (displayName != null && displayName.toLowerCase().contains(query.toLowerCase())) {
                searchResults.add(sku);
            }
        }

        if (!searchResults.isEmpty()) {
            showSearchResults();
        } else {
            listViewSearchResults.setVisibility(View.GONE);
        }
    }

    private void showSearchResults() {
        SearchResultAdapter adapter = new SearchResultAdapter(this, searchResults);
        listViewSearchResults.setAdapter(adapter);
        listViewSearchResults.setVisibility(View.VISIBLE);
    }

    private class AsyncHandler extends AsyncTask<String, Void, String> {
        ProgressDialog pDialog;

        @Override
        protected void onPreExecute() {
            pDialog = new ProgressDialog(ActivitySearchSKU.this);
            pDialog.setMessage("Loading Project SKUs...");
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... params) {
            return new HttpHandler(params[0], ActivitySearchSKU.this).getResponse();
        }

        @Override
        protected void onPostExecute(String result) {
            if (pDialog != null && pDialog.isShowing()) pDialog.dismiss();
            if (result == null || result.isEmpty()) return;
            
            String cacheKey = "cached_skus_project_" + project.getId();
            keyValueDB.save(cacheKey, result);
            processSkuResult(result);
        }
    }

    private class SearchResultAdapter extends ArrayAdapter<SKU> {
        public SearchResultAdapter(Context context, List<SKU> skus) {
            super(context, 0, skus);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_search_result, parent, false);
            }
            final SKU sku = getItem(position);
            TextView tvName = convertView.findViewById(R.id.tvSkuName);
            MaterialButton btnAdd = convertView.findViewById(R.id.btnAddSku);

            tvName.setText(sku.getSkuDisplayName());
            btnAdd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent data = new Intent();
                    data.putExtra("selected_sku", sku);
                    setResult(RESULT_OK, data);
                    finish();
                }
            });

            return convertView;
        }
    }
}
