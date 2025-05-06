package me.nillerusr;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceFragmentCompat;
import androidx.core.content.FileProvider;
import me.nillerusr.SettingsActivity;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

import me.dmk95.csso.R;

public class FilesOperationsFragment extends PreferenceFragmentCompat implements View.OnTouchListener  {
    public SharedPreferences mPref;
    public static String cur_dir;
    static LinearLayout body;
    public static String getDefaultDir()
    {
        File dir = Environment.getExternalStorageDirectory();
        if( dir == null || !dir.exists() )
            return "/sdcard/";
        return dir.getPath();
    }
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
                ListDirectory( );
            else
                ListDirectory( );
        }
        return false;
    }
    public void ListDirectory( )
    {
        TextView header = getActivity().findViewById( R.id.header_txt );
        File myDirectory = new File( mPref.getString("gamedir", "") );

        File[] directories = myDirectory.listFiles( File::isDirectory );

        if( directories != null && directories.length > 1 )
        {
            Arrays.sort( directories, Comparator.comparing(object -> object.getName().toUpperCase() ) );
        }

        LayoutInflater ltInflater = getLayoutInflater();
        if( directories == null )
            return;

        try
        {
            cur_dir = myDirectory.getCanonicalPath();
            header.setText( cur_dir );
        }
        catch( IOException e )
        {
        }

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
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
        mPref = getContext().getSharedPreferences("gamepath", Context.MODE_PRIVATE);
        Preference openGamefolder = findPreference("openfolder");
        assert openGamefolder != null;
        openGamefolder.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            public boolean onPreferenceClick(@NonNull Preference preference) {
                String path = mPref.getString( "gamepath", getDefaultDir() + "/srceng" );
                assert path != null;
                File folder = Environment.getExternalStoragePublicDirectory(path.substring(19));
                Uri uri = FileProvider.getUriForFile(
                        requireContext(),
                        "me.dmk95.csso" + ".fileprovider", // Должно совпадать с authorities в манифесте
                        folder
                );
                Log.i("uri", uri.toString());
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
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
                return true;
            }
        });

    }

}
