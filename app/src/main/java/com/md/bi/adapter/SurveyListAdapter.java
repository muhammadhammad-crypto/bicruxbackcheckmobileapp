package com.md.bi.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.md.bi.Model.DisplayMeta;
import com.md.bi.Model.Shop;
import com.md.bi.Model.Survey;
import com.md.bi.R;
import com.md.bi.helper.Utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SurveyListAdapter extends BaseAdapter {

    Context context;
    List<Survey> surveyList;
    List<Survey> filteredItems;

    private LayoutInflater mInflater;
    public SurveyListAdapter(Context context, List<Survey> surveyList)
    {
        this.context = context;
        this.surveyList = surveyList;
        this.filteredItems = new ArrayList<Survey>();
        this.filteredItems.addAll(this.surveyList);
        mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {

        return surveyList.size();
    }

    @Override
    public Survey getItem(int position) {

        return surveyList.get(position);
    }

    @Override
    public long getItemId(int position) {

        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        convertView = mInflater.inflate(R.layout.list_item_survey,parent, false);
        TextView lblShopCode = (TextView)convertView.findViewById(R.id.lblShopCode);
        TextView lblShopName = (TextView)convertView.findViewById(R.id.lblShopName);
        TextView lblContactNo = (TextView)convertView.findViewById(R.id.lblCOntactNo);
        TextView lblChannelType = (TextView)convertView.findViewById(R.id.lblChannelType);
        TextView lblAddress = (TextView)convertView.findViewById(R.id.lblAddress);
        TextView lblShopClassification = (TextView)convertView.findViewById(R.id.lblShopClassification);
        TextView lblVisitTime = (TextView)convertView.findViewById(R.id.lblVisitDate);
        LinearLayout layoutDisplayMeta = (LinearLayout)convertView.findViewById(R.id.displayMetaLayout);
        ImageView imgLocationImageView = (ImageView)convertView.findViewById(R.id.imgLocation);
        lblShopCode.setText("Survey Code : "+surveyList.get(position).getResponseCode());
        lblShopName.setText("Visit Date  : " + Utility.DateFormatter(surveyList.get(position).getStartDateTime()));
       // lblContactNo.setText("End Time   : " + Utility.DateTimeFormatter(surveyList.get(position).getEndTime()));
      //  lblChannelType.setText("LOI      : " + DateUtils.formatElapsedTime(surveyList.get(position).getLOI()));
        lblAddress.setText("SubArea      : " + surveyList.get(position).getSubAreaName());
        List<DisplayMeta> displayMeta =  surveyList.get(position).getDisplayMeta();
        if (displayMeta != null && displayMeta.size() > 0) {
            for (int i = 0; i < displayMeta.size(); i++) {
                LayoutInflater inflater = LayoutInflater.from(context);
                final View rootView = inflater.inflate(R.layout.display_meta_label_item, null);
                TextView lblLabel = (TextView) rootView.findViewById(R.id.lblLabel);
                lblLabel.setText(displayMeta.get(i).getDisplayLabel() + ": " + (displayMeta.get(i).getDispalyValue() == null?"Not Available":displayMeta.get(i).getDispalyValue()) );
                layoutDisplayMeta.addView(lblLabel);
            }
        }
        imgLocationImageView.setTag(surveyList.get(position));

        imgLocationImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Survey survey = (Survey) view.getTag();
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("http://maps.google.com/maps?q=loc:" + survey.getLat() + "," + survey.getLng()+ " (" + survey.getId() + ")"));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); // Only if initiating from a Broadcast Receiver
                String mapsPackageName = "com.google.android.apps.maps";
                //     if (Utility.isPackageExisted(context, mapsPackageName)) {
                i.setClassName(mapsPackageName, "com.google.android.maps.MapsActivity");
                i.setPackage(mapsPackageName);
                //    }
                context.startActivity(i);
            }
        });
        return convertView;
    }
    public void filter(CharSequence charText) {
        charText = charText.toString().toLowerCase(Locale.getDefault());
        surveyList.clear();
        if (charText.length() == 0) {
            surveyList.addAll(filteredItems);
        } else {
            for (Survey c : filteredItems) {
                String match = String.valueOf(c.getResponseCode());
                if (match.contains(charText)) {
                    surveyList.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }
}
