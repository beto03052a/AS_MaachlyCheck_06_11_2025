package com.tuempresa.machlycheckplus.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tuempresa.machlycheckplus.R;
import com.tuempresa.machlycheckplus.model.VerificationRecord;
import com.tuempresa.machlycheckplus.utils.Prefs;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listHistory;
    final String KEY_HISTORY = "history_records";
    final Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        listHistory = findViewById(R.id.listHistory);
        loadAndShow();
    }

    private void loadAndShow() {
        String json = Prefs.getString(this, KEY_HISTORY, "[]");
        Type type = new TypeToken<ArrayList<VerificationRecord>>(){}.getType();
        ArrayList<VerificationRecord> list = gson.fromJson(json, type);
        if (list == null) list = new ArrayList<>();

        ArrayList<String> shown = new ArrayList<>();
        for (VerificationRecord r : list) shown.add(r.toString());

        listHistory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, shown));
    }
}
