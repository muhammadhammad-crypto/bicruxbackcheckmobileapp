package com.md.bi.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;


import com.md.bi.Model.Project;
import com.md.bi.R;
import com.md.bi.helper.Utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProjectAdapter extends BaseAdapter {

    Context context;
    List<Project> projectList;
    List<Project> filteredItems;

    private LayoutInflater mInflater;
    public ProjectAdapter(Context context, List<Project> projectList)
    {
        this.context = context;
        this.projectList = projectList;
        this.filteredItems = new ArrayList<Project>();
        this.filteredItems.addAll(this.projectList);
        mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return projectList.size();
    }

    @Override
    public Project getItem(int position) {
        return projectList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        convertView = mInflater.inflate(R.layout.list_item_project,parent, false);
        TextView lblProjectName = (TextView)convertView.findViewById(R.id.lblProjectName);
        TextView lblProjectCreatedDate = (TextView)convertView.findViewById(R.id.lblProjectCreatedDate);
        TextView lblCreatedBy = (TextView)convertView.findViewById(R.id.CreatedBy);
        lblProjectName.setText(projectList.get(position).getProjectName());
        lblProjectCreatedDate.setText(Utility.DateFormatter(projectList.get(position).getStartingDate()));
//        User[] users = projectList.get(position).getUsers();
        lblCreatedBy.setText("Created By: "+projectList.get(position).getProjectCode());


        return convertView;
    }
    public void filter(CharSequence charText) {
        charText = charText.toString().toLowerCase(Locale.getDefault());
        projectList.clear();
        if (charText.length() == 0) {
            projectList.addAll(filteredItems);
        } else {
            for (Project c : filteredItems) {
                String match = c.getProjectName().toLowerCase() ;
                if (match.contains(charText)) {
                    projectList.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }
}
