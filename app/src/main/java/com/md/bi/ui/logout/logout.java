package com.md.bi.ui.logout;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.md.bi.ActivityLogin;
import com.md.bi.R;
import com.md.bi.databinding.FragmentSlideshowBinding;
import com.md.bi.helper.KeyValueDB;

public class logout extends Fragment {

    private SlideshowViewModel slideshowViewModel;
    AppCompatActivity _activity;
    public void onAttach(Context context) {
        super.onAttach(context);


        if (context instanceof AppCompatActivity){
            _activity=(AppCompatActivity) context;
        }
    }
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_slideshow, container, false);
        showDialog("Are you Sure Do you Want to LogOut?");
        return root;
    }

    private void showDialog(String message) {
        final AlertDialog.Builder builder =
                new AlertDialog.Builder(_activity);
        builder.setTitle("Alert!");
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
                KeyValueDB keyValueDB = new KeyValueDB(_activity.getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
                keyValueDB.clear();
                //    stopAlarm();
                Intent intent = new Intent(_activity, ActivityLogin.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                _activity.startActivity(intent);

            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
                getActivity().getFragmentManager().popBackStack();
                _activity.onBackPressed();
            }
        });

        builder.show();
    }
}