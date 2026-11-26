package com.example.noteapp.My_App;

import android.animation.AnimatorInflater;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.TooltipCompat;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieProperty;
import com.airbnb.lottie.model.KeyPath;
import com.example.noteapp.Database.DatabaseHelper;
import com.example.noteapp.Model.NoteModel;
import com.example.noteapp.R;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * NoteAdapter: The bridge between the list of NoteModel data and the RecyclerView UI.
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<NoteModel> noteList; // The data source (list of notes)
    private Context context;          // Reference to the Activity/Context
    private DatabaseHelper db;        // Single instance of DatabaseHelper

    // Constructor to initialize the adapter with data
    public NoteAdapter(List<NoteModel> notes, Context context) {
        this.noteList = notes;
        this.context = context;
        this.db = new DatabaseHelper(context); // Initialize once here
    }

    /**
     * ViewHolder: A container that holds all the UI elements for a single note card.
     */
    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView title, note_type;
        CardView card;
        LottieAnimationView deleteIcon;
        ImageView image;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            // Linking XML IDs to Java variables
            title = itemView.findViewById(R.id.title);
            note_type = itemView.findViewById(R.id.note_type);
            // This line converts the root view (itemView) into a CardView to access card-specific features
            card = (CardView) itemView; 
            deleteIcon = itemView.findViewById(R.id.delete_icon);
            image = itemView.findViewById(R.id.image);

            // Change the color of the Lottie Trash icon once during creation to save memory
            int filterColor = ContextCompat.getColor(itemView.getContext(), R.color.text_main);
            deleteIcon.addValueCallback(
                    new KeyPath("**"),
                    LottieProperty.COLOR_FILTER,
                    frameInfo -> new PorterDuffColorFilter(filterColor, PorterDuff.Mode.SRC_ATOP)
            );
        }
    }

    @NonNull
    @Override
    public NoteAdapter.NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflates the note_card.xml layout file for each row
        View view = LayoutInflater.from(context).inflate(R.layout.note_card, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteAdapter.NoteViewHolder holder, int position) {
        // Get the note data for the current position in the list
        NoteModel noteModel = noteList.get(position);

        // Set the basic text information
        holder.title.setText(noteModel.getTitle());
        holder.note_type.setText(noteModel.getNote_type());
        
        // Show description when the user long-presses the item (Tooltip)
        TooltipCompat.setTooltipText(holder.itemView, noteModel.getDescription());

        // Apply a "pop" animation when the card is clicked (Lollipop and above only)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            holder.card.setStateListAnimator(AnimatorInflater.loadStateListAnimator(context, R.animator.button_pop));
        }

        // Determine the card's background color from the database
        int noteColor;
        try {
            noteColor = ContextCompat.getColor(context, noteModel.getColor());
        } catch (Exception e) {
            // Fallback to pink if the color resource is missing or invalid
            noteColor = ContextCompat.getColor(context, R.color.card_pink);
        }
        holder.card.setCardBackgroundColor(noteColor);

        // Set a unique image (p1, p2, etc.) based on the card's color for branding
        if (noteModel.getColor() == R.color.card_pink) {
            holder.image.setImageResource(R.drawable.p5);
        } else if (noteModel.getColor() == R.color.card_beige) {
            holder.image.setImageResource(R.drawable.p2);
        } else if (noteModel.getColor() == R.color.card_blue) {
            holder.image.setImageResource(R.drawable.p4);
        } else if (noteModel.getColor() == R.color.card_green) {
            holder.image.setImageResource(R.drawable.p1);
        }

        // Play the trash animation when the mouse/finger hovers over it
        holder.deleteIcon.setOnHoverListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_HOVER_ENTER) {
                holder.deleteIcon.playAnimation();
            }
            return false;
        });

        // Handle the Delete action
        holder.deleteIcon.setOnClickListener(v -> {
            int currentPosition = holder.getBindingAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return;

            holder.deleteIcon.playAnimation();
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle(R.string.title_warning);
            builder.setMessage(R.string.delete_note_warning);
            
            // If user clicks "Yes"
            builder.setPositiveButton(R.string.yes, (dialog, which) -> {
                int pos = holder.getBindingAdapterPosition(); // Get fresh position
                if (pos == RecyclerView.NO_POSITION) return;

                db.delete_note(noteModel.getId()); // Remove from Database
                noteList.remove(pos);         // Remove from Java List
                notifyItemRemoved(pos);       // Play "Goodbye" animation

                // Show Snackbar with an Undo button
                Snackbar snackbar = Snackbar.make(((Activity)context).findViewById(android.R.id.content), R.string.snackbar_note_undo, Snackbar.LENGTH_SHORT);
                snackbar.setAction(R.string.yes, view1 -> {
                    long newId = db.add_note(noteModel); // Put back in DB and get ID
                    noteModel.setId((int) newId);       // SYNC THE ID
                    
                    int insertPos = Math.min(pos, noteList.size());
                    noteList.add(insertPos, noteModel);
                    notifyItemInserted(insertPos);
                    Toast.makeText(context, R.string.toast_delete_note_undo, Toast.LENGTH_SHORT).show();
                });
                snackbar.show();
            });
            builder.setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss());
            builder.show();
        });

        // Handle clicking the card to Edit the note
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, Edit_Note.class);
            // Passing data to the Edit_Note activity
            intent.putExtra("title", noteModel.getTitle());
            intent.putExtra("description", noteModel.getDescription());
            intent.putExtra("note_type", noteModel.getNote_type());
            intent.putExtra("color", noteModel.getColor());
            intent.putExtra("id", noteModel.getId());
            context.startActivity(intent);
            
            // Play a smooth screen transition animation
            if (context instanceof Activity) {
                ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });
    }

    @Override
    public int getItemCount() {
        // Tells the RecyclerView how many notes exist in total
        return noteList.size();
    }

    /**
     * Updates the list with filtered search results.
     */
    public void filterList(List<NoteModel> filteredList) {
        this.noteList = filteredList;
        notifyDataSetChanged(); // Refreshes the entire list (used for Search)
    }
}
