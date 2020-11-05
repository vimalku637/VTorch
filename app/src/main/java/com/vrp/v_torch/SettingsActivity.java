package com.vrp.v_torch;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Objects;

public class SettingsActivity extends AppCompatActivity implements SeekBar.OnSeekBarChangeListener {
    SeekBar seekBar = null;
    TextView textView = null;
    private Context context=this;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        /*to enable back button*/
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        setTitle("Settings");
        String progress = Global.loadFile(getApplicationContext(), "settings.txt");

        seekBar = (SeekBar) findViewById(R.id.skbThreshold);
        seekBar.setProgress((int) Float.parseFloat(Objects.requireNonNull(progress).replace("f","")));
        seekBar.setOnSeekBarChangeListener(this);

        textView = (TextView) findViewById(R.id.tvThresholdValue);
        textView.setText(progress);

        ImageView imageView = (ImageView) findViewById(R.id.ivShakeGif);
        Glide.with(getApplicationContext())
                .load(R.drawable.chopflashlight)
                .into(imageView);
    }

    public void saveSettings(View view) {
        if (Global.saveFile(getApplicationContext(), "settings.txt", seekBar.getProgress() + "")) {
            Log.i("Flashlight_saveSettings", "File Saved Successfully");
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
        else {
            Log.e("Flashlight_saveSettings", "Error while saving file");
        }
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        textView.setText(new StringBuilder().append(progress));
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        // Unused method
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        // Unused method
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_items, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if(id == R.id.rate_this_app) {
            rateThisApp();
        }
        if(id == R.id.share_this_app) {
            shareThisApp();
        }
        if(id == R.id.settings) {
            Toast.makeText(context, "Working in progress!", Toast.LENGTH_SHORT).show();
        }
        if(id == R.id.exits) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    private void rateThisApp() {
        Uri uri = Uri.parse("market://details?id=" + getPackageName());
        Intent myAppLinkToMarket = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(myAppLinkToMarket);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "unable to find v-torch app", Toast.LENGTH_LONG).show();
        }
    }

    private void shareThisApp() {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My application name");
            String shareMessage= "\nLet me recommend you this application\n\n";
            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID +"\n\n";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            startActivity(Intent.createChooser(shareIntent, "choose one"));
        } catch(Exception e) {
            //e.toString();
        }
    }

    @Override
    public boolean onSupportNavigateUp(){
        finish();
        return true;
    }
}
