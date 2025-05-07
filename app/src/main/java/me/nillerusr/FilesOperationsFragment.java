package me.nillerusr;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceFragmentCompat;
import androidx.core.content.FileProvider;
import androidx.preference.SeekBarPreference;
import androidx.preference.SwitchPreference;

import com.google.android.material.color.DynamicColors;

import me.nillerusr.SettingsActivity;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

import me.dmk95.csso.R;

public class FilesOperationsFragment extends PreferenceFragmentCompat implements View.OnTouchListener  {
    public SharedPreferences mPref;
    public static String cur_dir;
    static LinearLayout body;

    public void openListDialog( View view )
    {
        final Activity a = getActivity();
        getActivity().runOnUiThread( () ->
        {
            final Dialog dialog = new Dialog( a );
            dialog.requestWindowFeature( Window.FEATURE_NO_TITLE ); // hide the dialog title
            dialog.setContentView( R.layout.activity_directory_choice );
            dialog.setCancelable( true );
            dialog.show();
            body = dialog.findViewById( R.id.bodych );
		TextView header = dialog.findViewById( R.id.header_txt );
            dialog.findViewById( R.id.button_choice ).setOnClickListener( v -> dialog.cancel() );

        } );
    }
    @Override
    public boolean onTouch( View v, MotionEvent event )
    {
        if( event.getAction() == MotionEvent.ACTION_UP )
        {
            TextView btn = v.findViewById( R.id.dirname );
			if( cur_dir == null )
				ListDirectory( "" + btn.getText() );
			else
				ListDirectory( cur_dir + "/" + btn.getText() );
        }
        return false;
    }
    public void ListDirectory( String path )
    {
        TextView header = getActivity().findViewById( R.id.header_txt );
        File myDirectory = Environment.getExternalStoragePublicDirectory(path);
        Log.i("path", myDirectory.toString());
        File[] directories = myDirectory.listFiles( File::isDirectory );
        if( directories != null && directories.length > 1 )
        {
            Arrays.sort( directories, Comparator.comparing(object -> object.getName().toUpperCase() ) );
        }

        LayoutInflater ltInflater = getLayoutInflater();
        if( directories == null )
            return;

//        try
//        {
//            cur_dir = myDirectory.getCanonicalPath();
//            header.setText( cur_dir );
//        }
//        catch( IOException e )
//        {
//        }

        body.removeAllViews();
        View view = ltInflater.inflate( R.layout.directory, body, false );
        TextView txt = view.findViewById( R.id.dirname );
        txt.setText( ".." );
        body.addView( view );
        view.setOnTouchListener( this );

        for( File dir : directories )
        {
            view = ltInflater.inflate( R.layout.directory, body, false );
            txt = view.findViewById( R.id.dirname );
            txt.setText( dir.getName() );
            body.addView( view );
            view.setOnTouchListener( this );
        }
    }
    public List< String > getExtStoragePaths()
	{
		List< String > list = new ArrayList<>();
		File fileList[] = new File( "/storage/" ).listFiles();
		if( fileList == null )
			return list;

		for( File file : fileList )
		{
			if( !file.getAbsolutePath().equalsIgnoreCase( Environment.getExternalStorageDirectory().getAbsolutePath() ) && file.isDirectory() && file.canRead() )
				list.add( file.getAbsolutePath() );
		}
		return list;
	}

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {



        setPreferencesFromResource(R.xml.preferences, rootKey);
        mPref = getContext().getSharedPreferences( "mod", 0 );
        Preference openGamefolder = findPreference("openfolder");
        assert openGamefolder != null;
        openGamefolder.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            public boolean onPreferenceClick(@NonNull Preference preference) {
                String path = mPref.getString( "gamepath", LauncherActivity.getDefaultDir() + "/srceng" );
                assert path != null;
                File folder = Environment.getExternalStoragePublicDirectory(path.substring(19));
                Uri uri = FileProvider.getUriForFile(
                        requireContext(),
                        "me.dmk95.csso" + ".fileprovider",
                        folder
                );
                Log.i("uri", uri.toString());
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.setDataAndType(uri, DocumentsContract.Document.MIME_TYPE_DIR);
                startActivity(intent);

                return true;

            }
        });
        Preference customcontents = findPreference("customcontents");
        assert customcontents != null;
        customcontents.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            public boolean onPreferenceClick(@NonNull Preference preference) {
                openListDialog(getView());
                cur_dir = mPref.getString("gamepath", "");
			if( cur_dir == null )
				ListDirectory( "what" );
			else
				ListDirectory( cur_dir.substring(19) + "/csso/custom");
                return true;
            }
        });

        try {

            ConfigParser configParser = new ConfigParser(getContext(), "config.cfg");
            Integer iScreenWidth = configParser.getIntValue("ScreenWidth", 1280);
            Integer iScreenHeight = configParser.getIntValue("ScreenHeight", 720);
            Integer iMatPicmip = configParser.getIntValue("mat_picmip", 2);
            Integer iShaders = configParser.getIntValue("mat_specular", 1);
            EditTextPreference screenWidth = findPreference("screenwidth");
            assert screenWidth != null;
            screenWidth.setSummary(iScreenWidth.toString());
            screenWidth.setOnPreferenceChangeListener( new EditTextPreference.OnPreferenceChangeListener() {
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    configParser.setValue("ScreenWidth", newValue.toString());
                    screenWidth.setSummary(newValue.toString());
                    Log.i("confparse", newValue.toString());
                    try {
                    configParser.saveConfig();
                    } catch (IOException e) {
                        Log.e("cfgparse", "no file bro", e);
                    }
                    return true;
                }
            });
            EditTextPreference screenHeight = findPreference("screenheight");
            assert screenHeight != null;
            screenHeight.setSummary(iScreenHeight.toString());
            screenHeight.setOnPreferenceChangeListener( new EditTextPreference.OnPreferenceChangeListener() {
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    configParser.setValue("screenHeight", newValue.toString());
                    screenHeight.setSummary(newValue.toString());
                    Log.i("confparse", newValue.toString());
                    try {
                        configParser.saveConfig();
                    } catch (IOException e) {
                        Log.e("cfgparse", "no file bro", e);
                    }
                    return true;
                }
            });
            SwitchPreference shaderSwitch = findPreference("shaderspref");
            assert shaderSwitch != null;
            shaderSwitch.setChecked(iShaders == 1);
            shaderSwitch.setOnPreferenceChangeListener( new EditTextPreference.OnPreferenceChangeListener() {
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    Integer nv = (boolean) newValue ? 1 : 0;
                    configParser.setValue("mat_specular", nv.toString());
                    shaderSwitch.setSummary(nv.toString());
                    Log.i("confparse", nv.toString());
                    try {
                        configParser.saveConfig();
                    } catch (IOException e) {
                        Log.e("cfgparse", "no file bro", e);
                    }
                    return true;
                }
            });
            SeekBarPreference picmipSeekbar = findPreference("picmip");
            assert picmipSeekbar != null;
            picmipSeekbar.setValue(iMatPicmip);
            picmipSeekbar.setOnPreferenceChangeListener( new EditTextPreference.OnPreferenceChangeListener() {
                public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
                    configParser.setValue("mat_picmip", newValue.toString());
                    Log.i("confparse", newValue.toString());
                    try {
                        configParser.saveConfig();
                    } catch (IOException e) {
                        Log.e("cfgparse", "no file bro", e);
                    }
                    return true;
                }
            });
        } catch (IOException e) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
            startActivity(intent);
            }
            Log.e("cfgparse", "no file bro", e);
        }
        List< String > l = getExtStoragePaths();
		if( l == null || l.isEmpty() )
		{
			ListDirectory( LauncherActivity.getDefaultDir() );
			return;
		}


		LayoutInflater ltInflater = getLayoutInflater();
		View view = ltInflater.inflate( R.layout.directory, body, false );
		TextView txt = view.findViewById( R.id.dirname );
		txt.setText( LauncherActivity.getDefaultDir() );
		body.addView( view );
		view.setOnTouchListener( this );

		for( String dir : l )
		{
			view = ltInflater.inflate( R.layout.directory, body, false );
			txt = view.findViewById( R.id.dirname );
			txt.setText( dir );
            body.addView( view );
            view.setOnTouchListener( this );
        }

    }

}