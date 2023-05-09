package com.md.bi.ui.settings;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.md.bi.R;
import com.md.bi.helper.KeyValueDB;

import java.util.Arrays;

public class SettingsFragment extends Fragment {

    AppCompatActivity _activity;
    Switch textAlignmentASwitch,fontASwitch,switchLocation;
    KeyValueDB keyValueDB;
    Spinner spinnerFontSize;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);


        if (context instanceof AppCompatActivity){
            _activity=(AppCompatActivity) context;
        }
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        textAlignmentASwitch = (Switch)root.findViewById(R.id.switchRightAlignment);
        fontASwitch = (Switch)root.findViewById(R.id.switchFont);
        spinnerFontSize = (Spinner)root.findViewById(R.id.spinnerFontSize);
        switchLocation = (Switch)root.findViewById(R.id.switchLocation);
        keyValueDB = new KeyValueDB(_activity.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));

        String[] fontSizes = getResources().getStringArray(R.array.arrayFontSize);
        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(_activity, R.layout.spinner_item,R.id.lblName, fontSizes);//selected item will look like a spinner set from XML
        spinnerArrayAdapter.setDropDownViewResource(R.layout.spinner_item);
        spinnerFontSize.setAdapter(spinnerArrayAdapter);
        String fontSize =  keyValueDB.getValue("fontSize","").isEmpty()?"14": keyValueDB.getValue("fontSize","");
        int index =  Arrays.asList(fontSizes).indexOf(fontSize);
        spinnerFontSize.setSelection(index);
        if (Boolean.parseBoolean(keyValueDB.getValue("textAlignment", "")))
        {
            textAlignmentASwitch.setChecked(true);
        }
        else
        {
            textAlignmentASwitch.setChecked(false);
        }
        if (Boolean.parseBoolean(keyValueDB.getValue("urduFont", "")))
        {
            fontASwitch.setChecked(true);
        }
        else
        {
            fontASwitch.setChecked(false);
        }

        if (Boolean.parseBoolean(keyValueDB.getValue("googleLocation", "").isEmpty()?"false":keyValueDB.getValue("googleLocation", "")))
        {
            switchLocation.setChecked(true);
        }
        else
        {
            switchLocation.setChecked(false);
        }
        textAlignmentASwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                if (isChecked) {
                    keyValueDB.save("textAlignment", "true");
                }
                else
                {
                    keyValueDB.save("textAlignment", "false");
                }
            }
        });
        fontASwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                if (isChecked) {
                    keyValueDB.save("urduFont", "true");
                }
                else
                {
                    keyValueDB.save("urduFont", "false");
                }
            }
        });

        spinnerFontSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position != 0) {

                    keyValueDB.save("fontSize", (String) parent.getItemAtPosition(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        switchLocation.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    keyValueDB.save("googleLocation", "true");
                }
                else
                {
                    keyValueDB.save("googleLocation", "false");
                }
            }
        });
        return root;
    }
}