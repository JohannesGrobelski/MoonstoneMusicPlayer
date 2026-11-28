/*
 * Copyright (c) 2025 Johannes Grobelski 
 * All rights reserved.
 * 
 * This file is part of MoonStone Music Player and is protected under
 * the proprietary license found in the LICENSE file in the root directory.
 */

package com.example.moonstonemusicplayer.view;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.moonstonemusicplayer.R;
import com.example.moonstonemusicplayer.controller.MainActivity.MainActivityListener;
import com.example.moonstonemusicplayer.view.mainactivity_fragments.FolderFragment;
import com.example.moonstonemusicplayer.view.mainactivity_fragments.MainactivitySectionsPagerAdapter;
import com.example.moonstonemusicplayer.view.mainactivity_fragments.PlayListFragment;
import com.google.android.material.tabs.TabLayout;

import timber.log.Timber;

public class MainActivity extends AppCompatActivity {
  private final int PERMISSION_REQUEST_CODE = 678;
  private final int PERMISSION_REQUEST_MEDIA_AUDIO = 679;
  public static final String SONG_DIRECT_EXTRA = "SONG_DIRECT_EXTRA";

  public SearchView searchView;
  MainActivityListener mainActivityListener;

  public MainactivitySectionsPagerAdapter sectionsPagerAdapter;
  public NonSwipeableViewPager viewPager;
  TabLayout tabs;
  public int tabSelected = -1;

  private ActivityResultLauncher<IntentSenderRequest> deletetionIntentSenderLauncher;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    setContentView(R.layout.activity_main);
    sectionsPagerAdapter = new MainactivitySectionsPagerAdapter(this, getSupportFragmentManager());

    viewPager = findViewById(R.id.view_pager_main);
    viewPager.setAdapter(sectionsPagerAdapter);
    viewPager.setCurrentItem(0);
    tabs = findViewById(R.id.mainactivity_tabs);
    tabs.setupWithViewPager(viewPager);

    tabs.setSelectedTabIndicatorColor(getResources().getColor(R.color.white));

    mainActivityListener = new MainActivityListener(this, sectionsPagerAdapter.getFragments());

    tabs.addOnTabSelectedListener(
        new TabLayout.ViewPagerOnTabSelectedListener(viewPager) {
          @Override
          public void onTabSelected(TabLayout.Tab tab) {
            super.onTabSelected(tab);
            tabSelected = tab.getPosition();
            if(tabSelected == 1){//playlist fragment
              if(sectionsPagerAdapter.getFragments()[1] != null
                  && sectionsPagerAdapter.getFragments()[1] instanceof PlayListFragment){
                    ((PlayListFragment) sectionsPagerAdapter.getFragments()[1])
                      .playlistFragmentListener.reloadPlaylistManager();
              }
            }
          }
        });

    Toolbar toolbar = findViewById(R.id.playlist_toolbar);
    setSupportActionBar(toolbar);

    showMediaAudioPermission();

    PlayListFragment.preloadPlaylistManager(this);

    deletetionIntentSenderLauncher = registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), result -> {
      if (result.getResultCode() == Activity.RESULT_OK) {
        // Handle the successful deletion
        int position = viewPager.getCurrentItem();
        switch (position){
          case 0: {
            ((FolderFragment) sectionsPagerAdapter.getFragments()[position]).refreshFolderList();
            break;
          }
          case 1: {
            ((PlayListFragment) sectionsPagerAdapter.getFragments()[position]).refreshFolderList();
            break;
          }
        }
      } else {
        // Handle the cancellation or failure
      }
    });
  }

  @Override
  public void onDestroy(){
      super.onDestroy();
      mainActivityListener.onDestroy();
  }

  @Override
  protected void onResume() {
    super.onResume();
    mainActivityListener.onResume();
  }

  public void showMediaAudioPermission() {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // For SDK >= 30
        int permissionCheck = ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_MEDIA_AUDIO);
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
          if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                  Manifest.permission.READ_MEDIA_AUDIO)) {
            showMediaLocationExplanation("Permission Needed",
                    "This app needs audio permissions to function properly.",
                    Manifest.permission.READ_MEDIA_AUDIO,
                    PERMISSION_REQUEST_MEDIA_AUDIO);
          } else {
            requestPermission(Manifest.permission.READ_MEDIA_AUDIO, PERMISSION_REQUEST_MEDIA_AUDIO);
          }
        } else {
          Timber.d( "READ_MEDIA_AUDIO Permission (already) Granted!");
        }
      } else { // For SDK < 30
        int permissionCheck = ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_EXTERNAL_STORAGE);
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
          if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                  Manifest.permission.READ_EXTERNAL_STORAGE)) {
            showMediaLocationExplanation("Permission Needed",
                    "This app needs storage access permissions to function properly.",
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    PERMISSION_REQUEST_CODE);
          } else {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE, PERMISSION_REQUEST_CODE);
          }
        } else {
          Timber.d( "READ_EXTERNAL_STORAGE Permission (already) Granted!");
        }
      }
  }

  private void requestPermission(String permissionName, int permissionRequestCode) {
    ActivityCompat.requestPermissions(this,
            new String[]{permissionName}, permissionRequestCode);
  }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    super.onCreateOptionsMenu(menu);
    Timber.d("onCreateOptionsMenu");
    return mainActivityListener.onCreateOptionsMenu(menu);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    return mainActivityListener.onOptionsItemSelected(item);
  }

  @Override
  public void onBackPressed() {
    if (!mainActivityListener.onBackPressed()) {
      super.onBackPressed();
    }
  }

  @Override
  public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == PERMISSION_REQUEST_CODE) {
      if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        Toast.makeText(this, "Permission Granted - Restart App", Toast.LENGTH_LONG).show();
        this.restartApp();
      } else {
        Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
      }
    }
    if (requestCode == PERMISSION_REQUEST_MEDIA_AUDIO) {
      if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        Toast.makeText(this, "Permission Granted - Restart App", Toast.LENGTH_LONG).show();
        this.restartApp();
      } else {
        Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
      }
    }
  }

  public ActivityResultLauncher<IntentSenderRequest> getDeletetionIntentSenderLauncher() {
    return deletetionIntentSenderLauncher;
  }

  private void showMediaLocationExplanation(String title, String message, final String permission, final int permissionRequestCode) {
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
              public void onClick(DialogInterface dialog, int id) {
                requestPermission(permission, permissionRequestCode);
              }
            });
    builder.create().show();
  }

  /** This will restart the app after READ permissions (for storage access)
   *  are granted. This is necessary as without restart the files will not be
   *  shown.
   */
  private void restartApp() {
    Intent intent = new Intent(this, MainActivity.class);
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    this.startActivity(intent);
    android.os.Process.killProcess(android.os.Process.myPid());
  }
}
