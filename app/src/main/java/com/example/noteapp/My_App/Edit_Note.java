package com.example.noteapp.My_App;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.noteapp.Database.DatabaseHelper;
import com.example.noteapp.Model.NoteModel;
import com.example.noteapp.R;

import java.util.Locale;

public class Edit_Note extends AppCompatActivity implements AdapterView.OnItemSelectedListener {


    EditText title, description;
    Spinner spinner, spinner_note_type;



    String title_str, description_str,note_type_str;

    int color;
    int id;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences sharedPreferences = getSharedPreferences("my_language", MODE_PRIVATE);
        String language = sharedPreferences.getString("language", "en");
        applyLocale(language);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_note);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            getWindow().getDecorView().setLayoutDirection(language.equals("ku") ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }

        if (language.equals("ku")) {
            findViewById(R.id.back_icon).setScaleX(-1);
        }

        title = findViewById(R.id.title);
        description = findViewById(R.id.description);
        spinner = findViewById(R.id.spinner);
        spinner_note_type = findViewById(R.id.spinner_note_type);



        spinner_note_type.setOnItemSelectedListener(this);
        spinner.setOnItemSelectedListener(this);


        String[] note_types = getResources().getStringArray(R.array.note_type);

        // Move the initialization here, inside onCreate
        String[] colors = getResources().getStringArray(R.array.colors_array);



        ArrayAdapter<String> adapter_NOTE = new ArrayAdapter<String>(this, R.layout.spinner_layout, note_types) {
            @Override
            public boolean isEnabled(int position) {
                // Disable the first item (hint) so it's not clickable in the list
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color to gray
                    tv.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
                } else {
                    tv.setTextColor(ContextCompat.getColor(getContext(), R.color.text_main));
                }
                return view;
            }
        };

        adapter_NOTE.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner_note_type.setAdapter(adapter_NOTE);








        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_layout, colors) {
            @Override
            public boolean isEnabled(int position) {
                // Disable the first item (hint) so it's not clickable in the list
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    // Set the hint text color to gray
                    tv.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
                } else {
                    tv.setTextColor(ContextCompat.getColor(getContext(), R.color.text_main));
                }
                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);



        Bundle bundle = getIntent().getExtras();

        if(bundle != null){

            title_str = bundle.getString("title");
            description_str = bundle.getString("description");
            note_type_str = bundle.getString("note_type");
            color = bundle.getInt("color");
            id = bundle.getInt("id");

            title.setText(title_str);
            description.setText(description_str);


            if(note_type_str.equals(getString(R.string.normal_note))){
                spinner_note_type.setSelection(1);
            }else if(note_type_str.equals(getString(R.string.quick_note))){
                spinner_note_type.setSelection(2);
            }else if(note_type_str.equals(getString(R.string.important_note))){
                spinner_note_type.setSelection(3);
            }else if(note_type_str.equals(getString(R.string.side_note))){
                spinner_note_type.setSelection(4);
            }else{
                spinner_note_type.setSelection(1);
            }



            if(color == R.color.card_pink){
                spinner.setSelection(1);
            }else if(color == R.color.card_beige){
                spinner.setSelection(2);
            }else if(color == R.color.card_blue){
                spinner.setSelection(3);
            }else if(color == R.color.card_green){
                spinner.setSelection(4);
            }else{
                spinner.setSelection(1);
            }

        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void applyLocale(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.setLocale(locale);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale);
        }
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }

    public void back(View view) {
        finish();
    }

    public void editNote(View view){

        title_str = title.getText().toString().trim();
        description_str = description.getText().toString().trim();

        if(title_str.isEmpty() || title_str.length() > 15 ){
            title.setError(getResources().getString(R.string.title_is_required));
            return;
        }
        if(description_str.isEmpty()){
            description.setError(getResources().getString(R.string.description_is_required));
            return;
        }

        if(spinner_note_type.getSelectedItemPosition() == 0){

            View selectedView = spinner_note_type.getSelectedView();

            if(selectedView instanceof TextView){
                TextView tv = (TextView) selectedView;
                tv.setError(getResources().getString(R.string.note_type_is_required));
            }
            return;
        }



        if(color == 0){
            color = R.color.card_pink;
        }

        DatabaseHelper db = new DatabaseHelper(this);
        NoteModel note = new NoteModel(id,title_str, description_str, note_type_str, color);
        db.update_note(note);
        finish();



    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


        if(parent.getId() == R.id.spinner_note_type){

            note_type_str = spinner_note_type.getSelectedItem().toString();

        }else if(parent.getId() == R.id.spinner){

            int selectedItemPosition = spinner.getSelectedItemPosition();

            if(selectedItemPosition == 1){
                color = R.color.card_pink;
            }else if(selectedItemPosition == 2){
                color = R.color.card_beige;
            }else if(selectedItemPosition == 3){
                color = R.color.card_blue;
            }else if(selectedItemPosition == 4){
                color = R.color.card_green;
            }
        }






    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }


}
