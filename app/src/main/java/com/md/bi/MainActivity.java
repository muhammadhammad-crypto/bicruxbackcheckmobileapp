package com.md.bi;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.bosphere.filelogger.FL;
import com.bosphere.filelogger.FLConfig;
import com.bosphere.filelogger.FLConst;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.md.bi.Model.User;
import com.md.bi.databinding.ActivityMain2Binding;
import com.md.bi.helper.KeyValueDB;
import com.md.bi.helper.UIHelper;
import com.md.bi.helper.Utility;
import com.md.bi.logger.AppLogger;
import com.md.bi.logger.CustomFormatter;
import com.md.bi.ui.projects.ProjectFragment;
import com.md.bi.ui.logout.logout;
import com.md.bi.ui.settings.SettingsFragment;
import com.md.bi.ui.sync.SyncFragment;

import java.io.File;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{
    Toolbar toolbar;
    private static final int REQUEST_CODE_PERMISSIONS = 0x1;
    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            if (getSupportFragmentManager().getBackStackEntryCount() == 1){

                UIHelper.showExitDialog("Exit","Are you sure do you want to close the app?",MainActivity.this);

            }
            else {
                super.onBackPressed();
            }


        }

    }
    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMain2Binding binding;
    KeyValueDB keyValueDB;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
      getSupportActionBar().setDisplayShowTitleEnabled(false);
        keyValueDB = new KeyValueDB(getSharedPreferences(getResources().getString(R.string.keyValueDB), Context.MODE_PRIVATE));
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        toolbar.setTitleTextColor(Color.WHITE);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        navigationView.setNavigationItemSelectedListener(this);
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = (TextView) headerView.findViewById(R.id.lblUserName);
        TextView navEmail = (TextView) headerView.findViewById(R.id.lblUserEmail);
        TextView tvNavVersion = navigationView.findViewById(R.id.tvNavVersion);

        if (tvNavVersion != null) {
            try {
                PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
                String version = pInfo.versionName;
                tvNavVersion.setText("Version: " + version);
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }

        String token =  keyValueDB.getValue("token","");
        User user = User.ConvertToUserEntityUser(token);

        navUsername.setText(user.getName());
        navEmail.setText(user.getUserName());
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_projects, R.id.nav_settings)
                .setDrawerLayout(drawer)
                .build();
//        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
//        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
//        NavigationUI.setupWithNavController(navigationView, navController);
        toolbar.setTitle("Projects");
        displaySelectedScreen(R.id.nav_projects);
        setPermissions();
        enableLogger(user.getId());
    }
    private void setupDrawerContent(NavigationView navigationView) {
        navigationView.setNavigationItemSelectedListener(
                new NavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(MenuItem menuItem) {
                        //  selectDrawerItem(menuItem);
                        return true;
                    }
                });
    }
    private void setPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            final int checkAudio = ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA);
            final int checkStorage = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
            final int checkTIme = ContextCompat.checkSelfPermission(this, android.Manifest.permission.SET_TIME);
            final int checkLocation = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION);
            final int checkCorse = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION);
            int permissionCheck = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_PHONE_STATE);

            if (checkAudio != PackageManager.PERMISSION_GRANTED || checkStorage != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.RECORD_AUDIO)) {
                    showNeedPermissionsMessage();
                }
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.CAMERA)) {
                    showNeedPermissionsMessage();
                }else if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    showNeedPermissionsMessage();
                } else {
                    requestPermissions(new String[]{
                                    android.Manifest.permission.READ_PHONE_STATE,
                                    android.Manifest.permission.CAMERA,
                                    android.Manifest.permission.RECORD_AUDIO,
                                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.SET_TIME,
                                    Manifest.permission.ACCESS_WIFI_STATE},
                            REQUEST_CODE_PERMISSIONS);
                }
            } else {

            }
        } else {

        }
    }

    private void showNeedPermissionsMessage() {

        message("");
    }
    private void message(String message) {
        Toast.makeText(MainActivity.this,message, Toast.LENGTH_SHORT).show();
    }
    private void enableLogger(int userId)
    {
        Utility.createDirectory("/sdcard/.BiCruxBackCheck/AppLogger/");
        FL.init(new FLConfig.Builder(this)
                .minLevel(FLConst.Level.V)
                .logToFile(true)
                .formatter(new CustomFormatter(""+userId))
                .dir( new File(new File("/sdcard/.BiCruxBackCheck/"), "AppLogger"))
                .retentionPolicy(FLConst.RetentionPolicy.FILE_COUNT)
                .build());
        FL.setEnabled(true);
        AppLogger.i(this.getClass().getName());
    }
//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        // Inflate the menu; this adds items to the action bar if it is present.
//        getMenuInflater().inflate(R.menu.main, menu);
//        return true;
//    }
//
//    @Override
//    public boolean onSupportNavigateUp() {
//        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
//        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
//                || super.onSupportNavigateUp();
//    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();

//        if (id == R.id.nav_projects) {
//            Toast.makeText(getApplicationContext(), "projects is clicked", Toast.LENGTH_SHORT).show();
//        } else if (id == R.id.nav_synchronise) {
//            Toast.makeText(getApplicationContext(), "synchronise is clicked", Toast.LENGTH_SHORT).show();
//        }
//
//        else if (id == R.id.nav_settings) {
//            Toast.makeText(getApplicationContext(), "setting is clicked", Toast.LENGTH_SHORT).show();
//        }
//
//        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
//        drawer.closeDrawer(GravityCompat.START);
        displaySelectedScreen(id);
        return true;
    }

    private void displaySelectedScreen(int itemId) {
        Fragment fragment = null;

        switch (itemId) {
            case R.id.nav_projects:
                fragment = new ProjectFragment();
                toolbar.setTitle("Projects");
                break;
            case R.id.nav_sync:
                // Replace with your actual Sync Fragment or Sync logic
                 fragment = new SyncFragment();
                toolbar.setTitle("Sync");
                Toast.makeText(this, "Syncing data...", Toast.LENGTH_SHORT).show();
                break;
            case R.id.nav_settings:
                fragment = new SettingsFragment();
                toolbar.setTitle("Settings");
                break;
            case R.id.nav_logout:
                fragment = new logout();
                toolbar.setTitle("Logout");
                break;
        }

        if (fragment != null) {
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.content_frame, fragment);
            ft.addToBackStack(null);
            ft.commit();
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
    }
}