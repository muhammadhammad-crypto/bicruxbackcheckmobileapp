package com.md.bi.ui.projects;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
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
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);


        if (context instanceof AppCompatActivity){
            _activity=(AppCompatActivity) context;
        }
    }
    public View onCreateView(@NonNull LayoutInflater inflater,ViewGroup container, Bundle savedInstanceState) {

            View root = inflater.inflate(R.layout.fragment_project, container, false);
            listViewProjects = (ListView)root.findViewById(R.id.listViewProjects);
            editTextSearch = (EditText)root.findViewById(R.id.editTextSearch);
            listViewProjects.setSmoothScrollbarEnabled(true);
            lblTotalProjects = (TextView)root.findViewById(R.id.lblTotalProjects);

            keyValueDB  = new KeyValueDB(_activity.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
            swipeRefreshLayout = (SwipeRefreshLayout)root.findViewById(R.id.pullToRefresh);
            editTextSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                    projectAdapter.filter(s);

                }

                @Override
                public void afterTextChanged(Editable s) {

                }
            });

            listViewProjects.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Project project = (Project)parent.getItemAtPosition (position);
                    Intent i = new Intent(_activity, ActivityRegions.class);
                       i.putExtra("project", project);
                        startActivity(i);
//                    if (project.getStudyType().equalsIgnoreCase(_activity.getResources().getString(R.string.SimpleSurvey))) {
//                        Intent i = new Intent(_activity, ActivityProjectDashboard.class);
//                        i.putExtra("project", project);
//                        startActivity(i);
//                    }
//                    if (project.getStudyType().equalsIgnoreCase(_activity.getResources().getString(R.string.ProductTest))) {
//                        Intent i = new Intent(_activity, ActivityProductTestDashboard.class);
//                        i.putExtra("project", project);
//                        startActivity(i);
//                    }
                }
            });
            swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
                @Override
                public void onRefresh() {
                    // your code
                    keyValueDB.clearValue("projectJSON");
                    getProjects();
                }
            });
            getUser();
            getProjects();


            return root;
        }


        private void getUser()
        {
            user =  User.ConvertToUserEntityUser(keyValueDB.getValue("token",""));
        }

        private void getProjects()
        {
            String json = keyValueDB.getValue("projectJSON","");
            if (json.isEmpty()) {
                if (Utility.isNetworkAvailable(_activity)) {
//                    String url = getString(R.string.baseURL) +getString(R.string.apiProjects)+user.getId()+"/"+user.getCompanyId();
//                    String url = "http://167.71.76.48:6050/api/v1/getBackCheckProjectsByUserId/"+user.getId();
                    String url = getString(R.string.baseURL_mobile)+"getBackCheckProjectsByUserId/"+user.getId();
                    Log.i("Url", url);
                    new AsyncHandler().execute(url);
                } else {
                    UIHelper.showError("Alert!", "Please check Internet connection", _activity);
                }
            }
            else
            {

                renderList(json);
            }
        }

        private void renderList(String Json)
        {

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


            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(_activity);
                pDialog.setMessage("Getting Projects");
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
                    AppLogger.i("Getting Projects");

                    responseObject = new HttpHandler(url, _activity).getResponse();
                    JsonParser parser = new JsonParser();
                    if (responseObject != null && responseObject != "") {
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

                    }
                    else
                    {
                        _activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                UIHelper.showError("Error","Please check your internet connectivity",_activity);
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