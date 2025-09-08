package com.example.mylist;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

public class Swipe extends ItemTouchHelper.SimpleCallback {

    private final Adapter mAdapter;

    public Swipe (Adapter adapter) {
        super(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);
        mAdapter = adapter;
    }



    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView,
                          @NonNull RecyclerView.ViewHolder viewHolder,
                          @NonNull RecyclerView.ViewHolder target) {
        return true;
    }

    @Override


    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        int position = viewHolder.getAdapterPosition();

        if (position != RecyclerView.NO_POSITION) {
            String dockey = mAdapter.getSnapshots().getSnapshot(position).getKey();

            if (dockey != null) {
                if (direction == ItemTouchHelper.LEFT) {

                    mAdapter.deleteItem(dockey);
                } else if (direction == ItemTouchHelper.RIGHT) {
                   mAdapter.updateItem(dockey);
                }
            } else {
                Log.e("Swipe", "docId est null");
            }
        } else {
            Log.e("Swipe", "Position invalide");
        }
    }

}


