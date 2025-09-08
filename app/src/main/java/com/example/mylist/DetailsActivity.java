package com.example.mylist;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;

public class DetailsActivity extends AppCompatActivity {
    EditText notesTitleText, notesContentText;
    TextView titredepage;
    ImageButton saveNoteBtn;
    int selectedYear, selectedMonth, selectedDay;
    int selectedHour, selectedMinute;

    DatabaseReference databaseReference;
    String docId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);


        notesTitleText = findViewById(R.id.notes_title_text);
        notesContentText = findViewById(R.id.notes_content_text);
        saveNoteBtn = findViewById(R.id.save_note_btn);
        titredepage =findViewById(R.id.pagetitle);
        Intent intent = getIntent();
        boolean isEdit = intent.getBooleanExtra("isEditMode", false);
        if (isEdit) {
            String title = intent.getStringExtra("title");
            String content = intent.getStringExtra("content");
            docId = intent.getStringExtra("docId");

            titredepage.setText("Modifier Tache");
            notesTitleText.setText(title);
            notesContentText.setText(content);
        }

        saveNoteBtn.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            selectedYear = year1;
            selectedMonth = month1;
            selectedDay = dayOfMonth;

            showTimePicker();
        }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute1) -> {
            selectedHour = hourOfDay;
            selectedMinute = minute1;

            saveNote();
        }, hour, minute, true);

        timePickerDialog.show();
    }

    private void saveNote() {
        String titre = notesTitleText.getText().toString().trim();
        String contenu = notesContentText.getText().toString().trim();

        if (titre.isEmpty() || contenu.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateTime = selectedYear + "/" + (selectedMonth + 1) + "/" + selectedDay + " " +
                String.format("%02d:%02d", selectedHour, selectedMinute);

        Log.d("DetailsActivity", "Données à enregistrer : " + titre + ", " + contenu + ", " + dateTime);

        HashMap<String, Object> taskMap = new HashMap<>();
        taskMap.put("titre", titre);
        taskMap.put("contenu", contenu);
        taskMap.put("date", dateTime);


        if (docId != null) {

            DatabaseReference ref = FirebaseDatabase.getInstance("https://my-list-b7c6d-default-rtdb.europe-west1.firebasedatabase.app").getReference("tache").child(docId);
            ref.setValue(taskMap).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "note mise à jour avec succes!", Toast.LENGTH_SHORT). show();
                    finish();
                } else {
                    Toast.makeText(this, "Erreur de la mise à jour!", Toast.LENGTH_SHORT).show();
                }
            });
        } else {

            DatabaseReference ref = FirebaseDatabase.getInstance("https://my-list-b7c6d-default-rtdb.europe-west1.firebasedatabase.app").getReference("tache");
            String key = ref.push().getKey();

            if (key != null) {
                ref.child(key).setValue(taskMap).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Note enregistrée avec succes!", Toast.LENGTH_SHORT).show();
                        notesTitleText.setText("");
                        notesContentText.setText("");
                        finish();
                    } else {
                        Toast.makeText(this, "Erreur de l'enregistrement!", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Impossible de generer une cle pour la tache!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}