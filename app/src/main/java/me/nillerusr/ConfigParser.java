package me.nillerusr;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class ConfigParser {
    private final Map<String, String> configMap;
    private final List<String> originalLines;
    private final Context context;
    private final String configFileName;
    public SharedPreferences mPref;
    public ConfigParser(Context context, String configFileName) throws IOException {
        this.context = context;
        this.configFileName = configFileName;
        this.configMap = new HashMap<>();
        this.originalLines = new ArrayList<>();
        parseConfigFile();
    }

    private void parseConfigFile() throws IOException {
        mPref = context.getSharedPreferences( "mod", 0 );
        File file = new File(mPref.getString("gamepath", "") + "/csso/videoconfig_linux.cfg");
        Log.i("path", file.toString());
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                originalLines.add(line);
                line = line.trim();
                if (line.isEmpty() || line.startsWith("//")) {
                    continue;
                }

                parseRegularConfig(line);
            }
        }
    }


    private void parseRegularConfig(String line) {
        String[] parts = line.split("\"\\s*\"");
        if (parts.length == 2) {
            String key = parts[0].replaceAll("\"", "").trim();
            String value = parts[1].replaceAll("\"", "").trim();
            configMap.put(key, value);
        }
    }

    public String getStringValue(String key) {
        return configMap.get(key);
    }

    public int getIntValue(String key, int defaultValue) {
        try {
            return Integer.parseInt(configMap.get(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }


    public void setValue(String key, String value) {
        configMap.put(key, value);
    }


    public void saveConfig() throws IOException {
        List<String> newLines = new ArrayList<>();

        for (String originalLine : originalLines) {
            String line = originalLine;
            String trimmedLine = originalLine.trim();
            if (!trimmedLine.isEmpty() && !trimmedLine.startsWith("//")) {
                String[] parts = trimmedLine.split("\"\\s*\"");
                if (parts.length == 2) {
                    String key = parts[0].replace("\"", "").trim();
                    if (configMap.containsKey(key)) {
                        line = originalLine.replace(
                                "\"" + parts[1].replace("\"", "") + "\"",
                                "\"" + configMap.get(key) + "\""
                        );
                    }
                }
            }

            newLines.add(line);
        }


        mPref = context.getSharedPreferences( "mod", 0 );
        File outputStream = new File(mPref.getString("gamepath", "")+ "/csso/videoconfig_linux.cfg");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputStream))) {
            for (String line : newLines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}