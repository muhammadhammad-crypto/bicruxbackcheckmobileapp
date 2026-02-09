package com.md.bi.Model;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class Interviewer {
    private int id;
    private String name;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }

    public static ArrayList<Interviewer> convertJSONtoList(String JSON){
        ArrayList<Interviewer> interviewers = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Interviewer>>() {
            }.getType();
            interviewers = gson.fromJson(JSON, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return interviewers;
    }
}
