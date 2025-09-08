package com.example.mylist;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Logger;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    FloatingActionButton addNoteBtn;
    RecyclerView recyclerView;
    Adapter noteAdapter;
    DatabaseReference databaseReference;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        recyclerView =findViewById(R.id.recyler_view);
        setupRecyclerView();
        addNoteBtn = findViewById(R.id.add_btn);



        addNoteBtn.setOnClickListener(v -> {

            startActivity(new Intent(MainActivity.this, DetailsActivity.class));
        });



    }
    void setupRecyclerView() {
        databaseReference = FirebaseDatabase.getInstance("https://my-list-b7c6d-default-rtdb.europe-west1.firebasedatabase.app").getReference("tache");
        //requtte mtaa firebase tri par key
        Query query = databaseReference.orderByKey();
       //faire la relation entre realtime database w recyclervien (remplire automatiquement
        FirebaseRecyclerOptions<Tache> options = new FirebaseRecyclerOptions.Builder<Tache>()
                .setQuery(query, Tache.class)
                .build();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteAdapter = new Adapter(options, this);
        recyclerView.setAdapter(noteAdapter);
        //bch ndakhel log mtaa swipe
        Swipe swipeCallback = new Swipe(noteAdapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(swipeCallback);
        itemTouchHelper.attachToRecyclerView(recyclerView);
        noteAdapter.notifyDataSetChanged();
        // pour écouter les donnees pandant le changement
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Log.d("Firebase", "donnees : " + snapshot.getValue());

                } else {
                    Log.e("Firebase", "aucune donnee");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "erreur de base de donnees : " + error.getMessage());
            }
        });
    }
    @Override
    protected void onStart() {
        super.onStart();
        //bch yabda yjib les donner ml firebase
        noteAdapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        //ki tet9as l app maadchbch yjib les donner ml firebase
        noteAdapter.stopListening();
    }

    @Override
    protected void onResume() {
        super.onResume();
        //mise a jour ll affichage des donnee
        noteAdapter.notifyDataSetChanged();
    }
}