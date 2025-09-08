package com.example.mylist;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mylist.Tache;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Adapter extends FirebaseRecyclerAdapter<Tache, Adapter.NoteViewHolder> {
    Context context;
    FirebaseDatabase database;

   
    public Adapter(@NonNull FirebaseRecyclerOptions<Tache> options, Context context) {
        super(options);
        this.context = context;
        database = FirebaseDatabase.getInstance("https://my-list-b7c6d-default-rtdb.europe-west1.firebasedatabase.app");
    }

    @Override
    protected void onBindViewHolder(@NonNull NoteViewHolder holder, int position, @NonNull Tache tacheItem) {
        holder.titleTextView.setText(tacheItem.getTitre());
        holder.contentTextView.setText(tacheItem.getContenu());

        holder.timestampTextView.setText(tacheItem.getDate());
        int circleColor = getCircleColor(tacheItem.getDate());
        holder.circle.setBackgroundTintList(ContextCompat.getColorStateList(context, circleColor));
    }

    @NonNull
    @Override
    //bch naaml un view holder lkoll element bch mbaad nhothom f recycleview
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //charger xml recycle-note-item w tretounih en view
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_note_item, parent, false);
        return new NoteViewHolder(view);

    }

    class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, contentTextView, timestampTextView;
        View circle;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.note_title_text_view);
            contentTextView = itemView.findViewById(R.id.note_content_text_view);
            timestampTextView = itemView.findViewById(R.id.note_timestamp_text_view);

            circle = itemView.findViewById(R.id.circle_view);

        }
    }
    private int getCircleColor(String taskDate) {
        if (taskDate == null) {
            return R.color.gray;
        }


        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        Date currentDate = new Date();
        String currentDateString = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(currentDate);

        try {

            Date parsedTaskDate = sdf.parse(taskDate);
            Date parsedCurrentDate = sdf.parse(currentDateString);


            if (parsedTaskDate.equals(parsedCurrentDate)) {
                return R.color.yellow;
            } else if (parsedTaskDate.after(parsedCurrentDate)) {
                return R.color.green;
            } else {
                return R.color.red;
            }
        } catch (ParseException e) {
            Log.e("Adapter", "parsing date", e);
        }

        return R.color.gray;
    }

    public void updateItem(String docId) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://my-list-b7c6d-default-rtdb.europe-west1.firebasedatabase.app").getReference("tache");

        if (databaseReference == null) {
            Log.e("Adapter", "reference nulle");
            return;
        }


        databaseReference.child(docId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Tache tacheItem = task.getResult().getValue(Tache.class);
                if (tacheItem == null) {
                    Log.e("Adapter", "tache item est nulle");
                    return;
                }


                Intent intent = new Intent(context, DetailsActivity.class);
                intent.putExtra("title", tacheItem.getTitre());
                intent.putExtra("content", tacheItem.getContenu());
                intent.putExtra("date", tacheItem.getDate());


                intent.putExtra("docId", docId);
                intent.putExtra("isEditMode", true);
                context.startActivity(intent);
            } else {
                Log.e("Adapter", "erreur: ", task.getException());
            }
        });
    }
    public void deleteItem(String docId) {

        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://my-list-b7c6d-default-rtdb.europe-west1.firebasedatabase.app").getReference("tache");

        if (databaseReference == null) {
            Log.e("Adapter", "reference nulle");
            return;
        }


        databaseReference.child(docId)
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    Log.d("Adapter", "document supprime: " + docId);
                })
                .addOnFailureListener(e -> {
                    Log.e("Adapter", "erreur de la suppression du document: ", e);
                });
    }
}