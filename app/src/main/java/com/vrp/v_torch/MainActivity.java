package com.vrp.v_torch;

import androidx.appcompat.app.AppCompatActivity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import butterknife.BindDimen;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class MainActivity extends AppCompatActivity {
    @BindView(R.id.iv_power_on)
    ImageView iv_power_on;
    @BindView(R.id.iv_power_off)
    ImageView iv_power_off;
    @BindView(R.id.iv_flashlight_on)
    ImageView iv_flashlight_on;
    @BindView(R.id.iv_flashlight_off)
    ImageView iv_flashlight_off;
    @BindView(R.id.iv_screen_mode_on)
    ImageView iv_screen_mode_on;
    @BindView(R.id.iv_screen_mode_off)
    ImageView iv_screen_mode_off;
    @BindView(R.id.btn_settings)
    Button btn_settings;
    @BindView(R.id.ll_torch_mode)
    LinearLayout ll_torch_mode;
    @BindView(R.id.rl_main)
    RelativeLayout rl_main;
    @BindView(R.id.rl_battery)
    RelativeLayout rl_battery;
    /*normal widgets*/
    private Context context = this;
    Global global;
    boolean isTorchOn = false;
    private Toast exitToast;
    /*for battery*/
    @BindView(R.id.tv_battery_percentage)
    TextView tv_battery_percentage;
    @BindView(R.id.progressBar)
    ProgressBar mBatteryLevelProgress;
    @BindView(R.id.progressBar_full)
    ProgressBar mPlaceholderProgress;

    private BroadcastReceiver mReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("");
        ButterKnife.bind(this);
        global = new Global();
        startService(new Intent(context, ShakeDetectService.class));

        /*for battery*/
        mReceiver = new BatteryBroadcastReceiver();
        mPlaceholderProgress.setProgress(100);
    }

    @OnClick({R.id.iv_power_on,
            R.id.iv_power_off,
            R.id.iv_flashlight_on,
            R.id.iv_flashlight_off,
            R.id.iv_screen_mode_on,
            R.id.iv_screen_mode_off,
            R.id.btn_settings,
            R.id.ll_torch_mode})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_power_on:
                iv_power_off.setVisibility(View.VISIBLE);
                iv_power_on.setVisibility(View.GONE);
                torchToggle("on");
                ll_torch_mode.setVisibility(View.GONE);
                break;
            case R.id.iv_power_off:
                iv_power_on.setVisibility(View.VISIBLE);
                iv_power_off.setVisibility(View.GONE);
                torchToggle("off");
                ll_torch_mode.setVisibility(View.VISIBLE);
                break;
            case R.id.iv_flashlight_on:
                break;
            case R.id.iv_flashlight_off:
                iv_flashlight_off.setVisibility(View.GONE);
                iv_flashlight_on.setVisibility(View.VISIBLE);
                iv_screen_mode_off.setVisibility(View.VISIBLE);
                iv_screen_mode_on.setVisibility(View.GONE);
                /*for torch mode*/
                iv_power_on.setEnabled(true);
                rl_battery.setVisibility(View.VISIBLE);
                btn_settings.setVisibility(View.VISIBLE);
                rl_main.setBackgroundColor(Color.BLACK);
                break;
            case R.id.iv_screen_mode_on:
                break;
            case R.id.iv_screen_mode_off:
                iv_flashlight_on.setVisibility(View.GONE);
                iv_flashlight_off.setVisibility(View.VISIBLE);
                iv_screen_mode_on.setVisibility(View.VISIBLE);
                iv_screen_mode_off.setVisibility(View.GONE);
                /*for screen mode*/
                iv_power_on.setEnabled(false);
                rl_battery.setVisibility(View.GONE);
                btn_settings.setVisibility(View.GONE);
                rl_main.setBackgroundColor(Color.WHITE);
                break;
            case R.id.btn_settings:
                goToSettings();
                break;
        }
    }

    private void torchToggle(String command) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            CameraManager camManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String cameraId = null; // Usually back camera is at 0 position.
            try {
                if (camManager != null) {
                    cameraId = camManager.getCameraIdList()[0];
                }
                if (camManager != null) {
                    if (command.equals("on")) {
                        camManager.setTorchMode(cameraId, true);   // Turn ON
                        isTorchOn = true;
                    } else {
                        camManager.setTorchMode(cameraId, false);  // Turn OFF
                        isTorchOn = false;
                    }
                }
            } catch (CameraAccessException e) {
                e.getMessage();
            }
        }
    }

    public void goToSettings() {
        startActivity(new Intent(context, SettingsActivity.class));
    }

    /*@Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }*/

    /*for buttery*/
    @Override
    protected void onStart() {
        registerReceiver(mReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        super.onStart();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(mReceiver);
        super.onStop();
    }

    private class BatteryBroadcastReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            tv_battery_percentage.setText(level + "%");
            mBatteryLevelProgress.setProgress(level);
        }
    }
    @Override
    public void onBackPressed() {
        if (exitToast == null || exitToast.getView() == null || exitToast.getView().getWindowToken() == null) {
            exitToast = Toast.makeText(this, "Press again to exit", Toast.LENGTH_LONG);
            exitToast.show();
        } else {
            exitToast.cancel();
            super.onBackPressed();
        }
    }
}
