package com.example.smartreminderapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ViewRemindersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_reminders);

        ListView listView = findViewById(R.id.listViewReminders);
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<String> reminders = dbHelper.getAllReminders();

        if (reminders.isEmpty()) {
            reminders.add("No reminders found.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                R.layout.list_item_reminder,
                R.id.tvReminderItem,
                reminders);

        listView.setAdapter(adapter);
    }
}