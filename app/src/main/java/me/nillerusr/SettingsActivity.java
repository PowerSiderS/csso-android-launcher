package me.nillerusr;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.preference.PreferenceActivity;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import com.google.android.material.color.DynamicColors;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import me.dmk95.csso.R;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            super.setTheme(R.style.Theme_MyApp);
            DynamicColors.applyToActivitiesIfAvailable(this.getApplication());
        } else {
            super.setTheme(R.style.Theme_MyAppFallback);
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(android.R.id.content, new FilesOperationsFragment())
                .commit();
    }
}
