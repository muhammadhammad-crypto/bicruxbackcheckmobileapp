package com.md.bi.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import com.md.bi.Model.SubArea;
import com.md.bi.R;

import java.util.ArrayList;
import java.util.List;

public class RegionAdapter extends ArrayAdapter<SubArea> {

    Context context;
    List<SubArea> regionList, tempItems, suggestions;


    private LayoutInflater mInflater;

    public RegionAdapter(Context context, int resource, int textViewResourceId, List<SubArea> regionList) {
        super(context, resource, textViewResourceId, regionList);
        this.context = context;
        this.regionList = regionList;
        tempItems = new ArrayList<SubArea>(regionList); // this makes the difference.
        suggestions = new ArrayList<SubArea>();
        mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

    }

    @Override
    public int getCount() {
        return regionList.size();
    }

    @Override
    public SubArea getItem(int position) {
        return regionList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
//        convertView = mInflater.inflate(R.layout.item_region, parent, false);
//        TextView lblName = (TextView) convertView.findViewById(R.id.lblName);
//        lblName.setText(regionList.get(position).getName());


           return rowview(convertView,position);
    }
    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return rowview(convertView,position);
    }
    private View rowview(View convertView , int position){

        convertView = mInflater.inflate(R.layout.item_region, null, false);
        TextView lblName = (TextView) convertView.findViewById(R.id.lblName);
        lblName.setText(regionList.get(position).getName());

        return convertView;
    }

    @Override
    public Filter getFilter() {
        return nameFilter;
    }

    Filter nameFilter = new Filter() {
        @Override
        public CharSequence convertResultToString(Object resultValue) {
           SubArea region =  ((SubArea) resultValue);
            String str = region.getName();
            return str;
        }


        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            if (constraint != null) {
                suggestions.clear();
                for (SubArea region : tempItems) {
                    String item = region.getName() + "";
                    if (item.toLowerCase().contains(constraint.toString().toLowerCase())) {
                        suggestions.add(region);
                    }
                }
                FilterResults filterResults = new FilterResults();
                filterResults.values = suggestions;
                filterResults.count = suggestions.size();
                return filterResults;
            } else {
                return new FilterResults();
            }
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            List<SubArea> filterList = (ArrayList<SubArea>) results.values;
            if (results != null && results.count > 0) {
                clear();
                for (SubArea region : filterList) {
                    add(region);
                    notifyDataSetChanged();
                }
            }
        }
    };
}
