package com.md.bi.ui.projects;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.gson.JsonParser;
import com.md.bi.ActivityRegions;
import com.md.bi.Model.Project;
import com.md.bi.Model.User;
import com.md.bi.R;
import com.md.bi.adapter.ProjectAdapter;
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

public class ProjectFragment extends Fragment {

    ListView listViewProjects;
    KeyValueDB keyValueDB;
    EditText editTextSearch;
    ProjectAdapter projectAdapter;
    SwipeRefreshLayout swipeRefreshLayout;
    TextView lblTotalProjects;
    AppCompatActivity _activity;
    User user;
    private static final String REQUEST_PROJECTS = "PROJECTS";
    private static final String REQUEST_VERSION_CHECK = "VERSION_CHECK";
    private String currentAppVersionName = "";
    private boolean isVersionValid = true;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AppCompatActivity){
            _activity=(AppCompatActivity) context;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        checkAppVersion(false);
    }

    public View onCreateView(@NonNull LayoutInflater inflater,ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_project, container, false);
        listViewProjects = (ListView)root.findViewById(R.id.listViewProjects);
        editTextSearch = (EditText)root.findViewById(R.id.editTextSearch);
        listViewProjects.setSmoothScrollbarEnabled(true);
        lblTotalProjects = (TextView)root.findViewById(R.id.lblTotalProjects);

        keyValueDB  = new KeyValueDB(_activity.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        swipeRefreshLayout = (SwipeRefreshLayout)root.findViewById(R.id.pullToRefresh);

        try {
            PackageInfo pInfo = _activity.getPackageManager().getPackageInfo(_activity.getPackageName(), 0);
            currentAppVersionName = pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            currentAppVersionName = getString(R.string.applicationVersion);
        }

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (projectAdapter != null) projectAdapter.filter(s);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        listViewProjects.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (isVersionValid) {
                    checkAppVersion(true, parent, position);
                } else {
                    showForceUpdateDialog();
                }
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                keyValueDB.clearValue("projectJSON");
                getProjects();
            }
        });
        getUser();
        getProjects();
        checkAppVersion(false);

        return root;
    }

    private void checkAppVersion(boolean isClickAction, AdapterView<?> parent, int position) {
        if (Utility.isNetworkAvailable(_activity)) {
            String url = getString(R.string.baseURL_version)
                    + getString(R.string.apiGetActiveVersion)
                    + getString(R.string.applicationId);
            if(isClickAction) {
                new AsyncHandler(REQUEST_VERSION_CHECK, parent, position).execute(url);
            } else {
                new AsyncHandler(REQUEST_VERSION_CHECK).execute(url);
            }
        }
    }
    private void checkAppVersion(boolean isClickAction) {
        checkAppVersion(isClickAction, null, -1);
    }

    private void showForceUpdateDialog() {
        if (_activity != null && !_activity.isFinishing()) {
            AlertDialog.Builder builder = new AlertDialog.Builder(_activity);
            builder.setTitle("Update Required");
            builder.setMessage("A newer version of the application is available. Please update the app to continue.");
            builder.setCancelable(false);
            builder.setPositiveButton("Close", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    _activity.finishAffinity();
                    System.exit(0);
                }
            });
            AlertDialog dialog = builder.create();
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        }
    }

    private void getUser() {
        user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
    }

    private void getProjects() {
        String json = keyValueDB.getValue("projectJSON","");
        if (json.isEmpty()) {
            if (Utility.isNetworkAvailable(_activity)) {
                String url = getString(R.string.baseURL_mobile)+"getBackCheckProjectsByUserId/"+user.getId();
                Log.i("Url", url);
                new AsyncHandler(REQUEST_PROJECTS).execute(url);
            } else {
                UIHelper.showError("Alert!", "Please check Internet connection", _activity);
            }
        } else {
            renderList(json);
        }
    }

    private void renderList(String Json) {
        List<Project> projectList = Project.ConvertToProjectsEntity(Json);
        if(projectList == null){
            projectList = new ArrayList<>();
        }
        projectAdapter = new ProjectAdapter(_activity,projectList);
        listViewProjects.setAdapter(projectAdapter);
        swipeRefreshLayout.setRefreshing(false);
        lblTotalProjects.setText("Total Projects: " + projectList.size());
    }

    public class AsyncHandler extends AsyncTask<Object, Void, String> {

        ProgressDialog pDialog = null;
        String _request;
        AdapterView<?> _parent;
        int _position;
        AsyncHandler(String request) {
            _request = request;
        }
        AsyncHandler(String request, AdapterView<?> parent, int position) {
            _request = request;
            _parent = parent;
            _position = position;
        }

        @Override
        protected void onPreExecute() {
            if (_request.equalsIgnoreCase(REQUEST_PROJECTS)) {
                pDialog = new ProgressDialog(_activity);
                pDialog.setMessage("Getting Projects");
                pDialog.setIndeterminate(true);
                pDialog.setCancelable(false);
                pDialog.show();
            } else if (_request.equalsIgnoreCase(REQUEST_VERSION_CHECK) && _parent != null) {
                pDialog = new ProgressDialog(_activity);
                pDialog.setMessage("Verifying...");
                pDialog.setCancelable(false);
                pDialog.show();
            }
        }

        @Override
        protected String doInBackground(Object... params) {
            String responseObject = null;
            String url = (String) params[0];
            try {
                if (_request.equalsIgnoreCase(REQUEST_PROJECTS)) {
                    AppLogger.i("Getting Projects");
                    responseObject = new HttpHandler(url, _activity).getResponse();
                    JsonParser parser = new JsonParser();
                    if (responseObject != null && !responseObject.isEmpty()) {
                        String retVal = parser.parse(responseObject).toString();
                        final JSONArray json = new JSONArray(retVal);
                        _activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String projectJSON = json.toString();
                                    keyValueDB.save("projectJSON", projectJSON);
                                    renderList(projectJSON);
                                } catch (Exception e) {
                                    AppLogger.i("Project Exception", e.getMessage());
                                }
                            }
                        });
                    } else {
                        _activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                UIHelper.showError("Error","Please check your internet connectivity",_activity);
                            }
                        });
                    }
                }
                else if (_request.equalsIgnoreCase(REQUEST_VERSION_CHECK)) {
                    responseObject = new HttpHandler(url, _activity).getResponse();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return responseObject;
        }

        @Override
        protected void onPostExecute(String result) {
            if (pDialog != null && pDialog.isShowing()) {
                pDialog.dismiss();
            }

            if (_request.equalsIgnoreCase(REQUEST_VERSION_CHECK)) {
                handleVersionResponse(result);
            }
        }

        private void handleVersionResponse(String response) {
            try {
                if (response != null && !response.isEmpty() && !response.equalsIgnoreCase("null")) {
                    JSONArray jsonArray = new JSONArray(response);
                    boolean isAllowed = false;

                    String localStringVersion = getString(R.string.applicationVersion);
                    String localStringVersionId = getString(R.string.applicationVersionId);

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject versionObj = jsonArray.getJSONObject(i);

                        boolean apiStatus = versionObj.optBoolean("status", false);
                        String apiGradleVersion = versionObj.optString("gradleVersion", "");
                        String apiVersion = versionObj.optString("version", "");
                        int apiId = versionObj.optInt("id", -1);

                        boolean isStatusActive = apiStatus;
                        boolean isGradleMatch = apiGradleVersion.trim().equalsIgnoreCase(currentAppVersionName.trim());
                        boolean isStringVerMatch = apiVersion.trim().equalsIgnoreCase(localStringVersion.trim());
                        boolean isIdMatch = String.valueOf(apiId).equals(localStringVersionId.trim());

                        if (isStatusActive && isGradleMatch && isStringVerMatch && isIdMatch) {
                            isAllowed = true;
                            break;
                        }
                    }

                    isVersionValid = isAllowed;

                    if (isAllowed) {
                        if (_parent != null) {
                            Project project = (Project)_parent.getItemAtPosition(_position);
                            Intent i = new Intent(_activity, ActivityRegions.class);
                            i.putExtra("project", project);
                            startActivity(i);
                        }
                    } else {
                        showForceUpdateDialog();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}