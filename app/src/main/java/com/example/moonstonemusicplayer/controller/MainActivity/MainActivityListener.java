/*
 * Copyright (c) 2025 Johannes Grobelski 
 * All rights reserved.
 * 
 * This file is part of MoonStone Music Player and is protected under
 * the proprietary license found in the LICENSE file in the root directory.
 */

package com.example.moonstonemusicplayer.controller.MainActivity;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import com.example.moonstonemusicplayer.R;
import com.example.moonstonemusicplayer.controller.PlayListActivity.MediaPlayerService;
import com.example.moonstonemusicplayer.model.PlayListActivity.Song;
import com.example.moonstonemusicplayer.view.MainActivity;
import com.example.moonstonemusicplayer.view.SettingsActivity;
import com.example.moonstonemusicplayer.view.mainactivity_fragments.FolderFragment;
import com.example.moonstonemusicplayer.view.mainactivity_fragments.PlayListFragment;
import com.example.moonstonemusicplayer.view.settingsactivity_fragments.SettingsFragment;

import timber.log.Timber;

/** Init the views from mainactivity and implement actions on them (mostly based on which fragment is active):
 *  options menu:
 *  define actions for menu items clicked (onOptionsItemSelected)
 *  implement a request for runtime storage permissions (requestForPermission)
 *  search view:
 *  define what happens on input for search view (implementation onQueryTextChange) and
 *  defines what happens if back button is pressed
 */
public class MainActivityListener implements SearchView.OnQueryTextListener {
  private static final boolean DEBUG = true;
  

  private final MainActivity mainActivity;
  private final Fragment[] fragments;

  private MediaPlayerService mediaPlayerService;
  private boolean serviceBound = false;

  private Handler seekBarHandler = new Handler();
  private Runnable seekBarRunnable;

  // Create ServiceConnection to bind to MediaPlayerService
  private ServiceConnection serviceConnection = new ServiceConnection() {
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
      MediaPlayerService.LocalBinder binder = (MediaPlayerService.LocalBinder) service;
      mediaPlayerService = binder.getService();
      serviceBound = true;
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
      serviceBound = false;
    }
  };

  /** Init fields, ask for permissions (@this. requests runtime storage permissions)
   *
   * @param mainActivity
   * @param fragments
   */
  public MainActivityListener(MainActivity mainActivity,Fragment[] fragments) {
    this.mainActivity = mainActivity;
    this.fragments = fragments;
    if(DEBUG)Timber.d("fragments null: "+ (fragments == null));

    // Bind to MediaPlayerService
    Intent playerIntent = new Intent(mainActivity, MediaPlayerService.class);
    mainActivity.bindService(playerIntent, serviceConnection, Context.BIND_AUTO_CREATE);
  }

  // Clean up when activity is destroyed
  public void onDestroy() {
    stopSeekBarUpdate();
    if (serviceBound) {
      mainActivity.unbindService(serviceConnection);
      serviceBound = false;
    }
  }

  public void onResume(){
  }

  /** Init options menu and search view.
   *
   * @param menu
   * @return
   */
  public boolean onCreateOptionsMenu(Menu menu) {
    //create options menu
    mainActivity.getMenuInflater().inflate(R.menu.options_menu_mainactivity,menu);

    //create searchview
    MenuItem searchItem = menu.findItem(R.id.miSearch);
    mainActivity.searchView = (SearchView) searchItem.getActionView();
    mainActivity.searchView.setOnQueryTextListener(this);

    return true;
  }

  /** Define actions that are taken dependend on selected menu item in menu (these include all options across different fragments).
   *  In all cases there is an action method called in the corresponding fragment.
   *  Breakdown of the actions taken for a selected option:
   *  - load locale audio file: create a dialog and a positive response action (Folderfragment reload Allmusic)
   *  - sort name, artist, duration, genre, reverse: call sort method of fragment
   * @param item
   * @return if menu item exists
   */
  public boolean onOptionsItemSelected(MenuItem item) {
    switch (item.getItemId()) {
      case R.id.miSortNameMain: {
        int currentItem = mainActivity.viewPager.getCurrentItem();
        switch (currentItem) {
          case 0: {
            ((FolderFragment) fragments[0]).sortSongsByName();
            break;
          }
          case 2: {
            ((PlayListFragment) fragments[2]).sortSongsByName();
            break;
          }
        }
        break;
      }
      case R.id.miSortArtistMain: {
        int currentItem = mainActivity.viewPager.getCurrentItem();
        switch (currentItem) {
          case 0: {
            ((FolderFragment) fragments[0]).sortSongsByArtist();
            break;
          }
          case 2: {
            ((PlayListFragment) fragments[2]).sortSongsByArtist();
            break;
          }
        }
        break;
      }
      case R.id.miSortDurationMain: {
        int currentItem = mainActivity.viewPager.getCurrentItem();
        switch (currentItem) {
          case 0: {
            ((FolderFragment) fragments[0]).sortSongsByDuration();
            break;
          }
          case 2: {
            ((PlayListFragment) fragments[2]).sortSongsByDuration();
            break;
          }
        }
        break;
      }
      case R.id.miSortGenreMain: {
        int currentItem = mainActivity.viewPager.getCurrentItem();
        switch (currentItem) {
          case 0: {
            ((FolderFragment) fragments[0]).sortSongsByGenre();
            break;
          }
          case 2: {
            ((PlayListFragment) fragments[2]).sortSongsByGenre();
            break;
          }
        }
        break;
      }
      case R.id.miReverseMain: {
        int currentItem = mainActivity.viewPager.getCurrentItem();
        switch (currentItem) {
          case 0: {
            ((FolderFragment) fragments[0]).reverse();
            break;
          }
          case 2: {
            ((PlayListFragment) fragments[2]).reverse();
            break;
          }
        }
        break;
      }
      case R.id.miOpenSettings:{
        Intent settingsIntent = new Intent(mainActivity, SettingsActivity.class);
        mainActivity.startActivity(settingsIntent);
        break;
      }
    }
    return true;
  }

  @Override
  public boolean onQueryTextSubmit(String query) {
    return false;
  }

  /**
   *
   * @param query
   * @return
   */
  @Override
  public boolean onQueryTextChange(String query) {
    //search in different fragments

    //Fragment currentFragment = mainActivity.getSupportFragmentManager().findFragmentById(R.id.view_pager_main);
    int currentItem = mainActivity.viewPager.getCurrentItem();
    Timber.d("in fragment: "+currentItem);
    switch(currentItem){
      case 0: {
        Timber.v("search the current fragment FolderFragment");
        ((FolderFragment) fragments[0]).searchMusic(query);
        break;
      }
      case 2: {
        Timber.v("search the current fragment PlayListFragment");
        ((PlayListFragment) fragments[2]).searchMusic(query);
        break;
      }
    }
    return false;
  }



  /**
   * @return false if nothing was done => normal onBackPressed behavior
   */
  public boolean onBackPressed() {
    int currentItem = mainActivity.viewPager.getCurrentItem();
    if (isSearchBarOpen()) {
      closeSearchBar();
      return true;
    } else {
      switch(currentItem){
        case 0: {
          return ((FolderFragment) fragments[0]).onBackpressed();
        }
        case 2: {
          return ((PlayListFragment) fragments[2]).onBackpressed();
        }
        case 3: {
          return false;
        }
      }
    }
    return false;
  }

  private void closeSearchBar() {
    if(mainActivity.searchView != null) {
      mainActivity.searchView.setIconified(true);
      mainActivity.searchView.clearFocus();
    }
  }

  private void handlePlayPause() {
    if (serviceBound && mediaPlayerService != null) {
      if (mediaPlayerService.isPlayingMusic()) {
        mediaPlayerService.pause();
      } else {
        mediaPlayerService.resume();
      }
    }
  }

  private void startSeekBarUpdate() {
    seekBarRunnable = new Runnable() {
      @Override
      public void run() {
        if (serviceBound && mediaPlayerService != null) {
          int currentPosition = mediaPlayerService.getCurrentPosition();
          // Update every 1000ms (1 second)
          seekBarHandler.postDelayed(this, 1000);
        }
      }
    };
    seekBarHandler.post(seekBarRunnable);
  }

  private void stopSeekBarUpdate() {
    seekBarHandler.removeCallbacks(seekBarRunnable);
  }

  private boolean isSearchBarOpen() {
    return !mainActivity.searchView.isIconified();
  }

}
