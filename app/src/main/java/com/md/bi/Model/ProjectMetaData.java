package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ProjectMetaData {

    public String metaname;
    public String displaylabel;
    public String type;
    public Options[] options;
    public String selectedValue;

    public String getMetaname() {
        return metaname;
    }

    public void setMetaname(String metaname) {
        this.metaname = metaname;
    }

    public String getDisplaylabel() {
        return displaylabel;
    }

    public void setDisplaylabel(String displaylabel) {
        this.displaylabel = displaylabel;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Options[] getOptions() {
        return options;
    }

    public void setOptions(Options[] options) {
        this.options = options;
    }
    public String getSelectedValue() {
        return selectedValue;
    }

    public void setSelectedValue(String selectedValue) {
        this.selectedValue = selectedValue;
    }
    public static ArrayList<ProjectMetaData> ConvertToEntity(String json)
    {
        ArrayList<ProjectMetaData> projectMetaDataArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<ProjectMetaData>>() {
            }.getType();
            projectMetaDataArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return projectMetaDataArrayList;

    }


    public static List<ProjectMetaData> CreateProjectMetaData(String answerJSON,List<ProjectMetaData> projectMetaDataList)
    {
        List<ProjectMetaData> projectMetaDataArrayList =  projectMetaDataList;
        try {
            JSONObject jsonObject = new JSONObject(answerJSON);

        for (ProjectMetaData item : projectMetaDataArrayList) {
            if (jsonObject.has(item.metaname)) {
                if (item.options == null) {
                    item.selectedValue = jsonObject.getString(item.metaname);
                }
                else
                {
                  Options[] options =   item.options;
                  for (int i =0; i < options.length;i++)
                  {
                      if(options[i].key.equalsIgnoreCase(jsonObject.getString(item.metaname)))
                      {
                          item.selectedValue = options[i].value;
                      }
                  }
                }

            }

        }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        return projectMetaDataArrayList;
    }
}
