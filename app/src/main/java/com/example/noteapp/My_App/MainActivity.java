package com.example.noteapp.My_App;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.appcompat.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieCompositionFactory;
import com.airbnb.lottie.LottieDrawable;
import com.airbnb.lottie.LottieProperty;
import com.airbnb.lottie.model.KeyPath;
import com.example.noteapp.Database.DatabaseHelper;
import com.example.noteapp.Model.NoteModel;
import com.example.noteapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    LottieAnimationView menuIcon, searchIcon;
    FloatingActionButton addNoteButton;
    SearchView searchView;
    TextView hide_zheera;

    DatabaseHelper databaseHelper;
    RecyclerView recyclerView;
    NoteAdapter noteAdapter;
    List<NoteModel> noteList = new ArrayList<>();

    RelativeLayout mainLayout;
    static final float END_SCALE = 0.7f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("isDarkMode", false);
        AppCompatDelegate.setDefaultNightMode(isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        SharedPreferences sharedPreferences = getSharedPreferences("my_language", MODE_PRIVATE);
        String language = sharedPreferences.getString("language", "en");
        applyLocale(language);

        super.onCreate(savedInstanceState);
        setTheme(R.style.Theme_NoteApp);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            getWindow().getDecorView().setLayoutDirection(language.equals("ku") ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }

        databaseHelper = new DatabaseHelper(this);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        mainLayout = findViewById(R.id.main);
        hide_zheera = findViewById(R.id.zheera);
        searchIcon = findViewById(R.id.search_icon_lottie);
        searchView = findViewById(R.id.search_view);
        recyclerView = findViewById(R.id.notesRecyclerView);

        // Setup RecyclerView: Improved performance and list arrangement
        recyclerView.setHasFixedSize(true); // Optimization: fixed size prevents unnecessary layout recalculations
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this)); // Arrange cards in a vertical column
        noteAdapter = new NoteAdapter(noteList, this);
        recyclerView.setAdapter(noteAdapter);

        int searchIconColor = ContextCompat.getColor(this, R.color.text_main);
        searchIcon.addValueCallback(new KeyPath("**"), LottieProperty.COLOR_FILTER, frameInfo -> new PorterDuffColorFilter(searchIconColor, PorterDuff.Mode.SRC_ATOP));

        // Setup Dark Mode Switch inside the Side Menu
        MenuItem darkModeItem = navigationView.getMenu().findItem(R.id.darkMode_nav);
        View actionView = darkModeItem.getActionView();
        if (actionView != null) {
            androidx.appcompat.widget.SwitchCompat drawerSwitch = actionView.findViewById(R.id.drawer_switch);
            if (drawerSwitch != null) {
                drawerSwitch.setChecked(isDark); // Set switch state based on saved preference
                // When toggled, update theme with a small delay for smooth animation
                drawerSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> new Handler().postDelayed(() -> setDarkMode(isChecked), 200));
            }
        }

        searchIcon.setOnClickListener(v -> {
            searchIcon.setVisibility(View.GONE);
            hide_zheera.setVisibility(View.GONE);
            searchView.setVisibility(View.VISIBLE);
            searchView.setAlpha(0f);
            searchView.animate().alpha(1f).setDuration(300).start();
            searchView.onActionViewExpanded();
            searchView.requestFocus();
        });

        searchView.setOnCloseListener(() -> {
            resetSearch();
            return true;
        });

        ImageView closeButton = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        if (closeButton != null) {
            closeButton.setOnClickListener(v -> resetSearch());
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterNotes(newText);
                return true;
            }
        });

        animateNavigationDrawer();
        menuIcon = findViewById(R.id.menu_icon);
        int menuIconColor = ContextCompat.getColor(this, R.color.text_main);
        menuIcon.addValueCallback(new KeyPath("**"), LottieProperty.COLOR_FILTER, frameInfo -> new PorterDuffColorFilter(menuIconColor, PorterDuff.Mode.SRC_ATOP));
        addNoteButton = findViewById(R.id.add_note_button);

        getNotes();
        clickMenu();
        clickAddNote();

        navigationView.post(() -> {
            setupLottieMenuIcon(R.id.home_nav, R.raw.home);
            setupLottieMenuIcon(R.id.addNew_nav, R.raw.add);
            setupLottieMenuIcon(R.id.changeLanguage_nav, R.raw.language);
            setupLottieMenuIcon(R.id.about_nav, R.raw.about);
            setupLottieMenuIcon(R.id.rate_nav, R.raw.rate);
            setupLottieMenuIcon(R.id.exit_nav, R.raw.exit);
            setupLottieMenuIcon(R.id.darkMode_nav, R.raw.dark_mode);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (searchView.getVisibility() == View.VISIBLE) {
                    resetSearch();
                } else {
                    showExitDialog();
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void resetSearch() {
        // Fade out the search bar smoothly
        searchView.animate().alpha(0f).setDuration(300).withEndAction(() -> {
            searchView.setQuery("", false); // Clear search text
            searchView.clearFocus();
            searchView.onActionViewCollapsed();
            searchView.setVisibility(View.GONE);

            // Show the logo/title and search icon again
            searchIcon.setVisibility(View.VISIBLE);
            hide_zheera.setVisibility(View.VISIBLE);

            // Apply the slide animation to the logo and search icon
            Animation textAnim = AnimationUtils.loadAnimation(this, R.anim.text_anim);
            searchIcon.startAnimation(textAnim);
            hide_zheera.startAnimation(textAnim);
        }).start();

        getNotes(); // Refresh list to show all notes again
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.title_warning);
        builder.setMessage(R.string.exit_message);
        builder.setPositiveButton(R.string.yes, (dialogInterface, i) -> finish());
        builder.setNegativeButton(R.string.no, (dialogInterface, i) -> dialogInterface.dismiss());
        builder.show();
    }

    private void setupLottieMenuIcon(int itemId, int rawRes) {
        MenuItem menuItem = navigationView.getMenu().findItem(itemId);
        if (menuItem == null) return;
        LottieDrawable lottieDrawable = new LottieDrawable();
        int iconColor = ContextCompat.getColor(this, R.color.text_main);

        lottieDrawable.setCallback(new Drawable.Callback() {
            @Override public void invalidateDrawable(@NonNull Drawable who) { navigationView.invalidate(); }
            @Override public void scheduleDrawable(@NonNull Drawable who, @NonNull Runnable what, long when) { navigationView.postDelayed(what, when); }
            @Override public void unscheduleDrawable(@NonNull Drawable who, @NonNull Runnable what) { navigationView.removeCallbacks(what); }
        });

        LottieCompositionFactory.fromRawRes(this, rawRes).addListener(composition -> {
            lottieDrawable.setComposition(composition);
            lottieDrawable.addValueCallback(new KeyPath("**"), LottieProperty.COLOR_FILTER, frameInfo -> new PorterDuffColorFilter(iconColor, PorterDuff.Mode.SRC_ATOP));
            lottieDrawable.setRepeatCount(LottieDrawable.INFINITE);
            lottieDrawable.start();
            lottieDrawable.setBounds(0, 0, 80, 80);
            menuItem.setIcon(lottieDrawable);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        
        // If search bar is active, re-filter the notes to ensure changes appear in search results
        if (searchView.getVisibility() == View.VISIBLE && !searchView.getQuery().toString().isEmpty()) {
            filterNotes(searchView.getQuery().toString());
        } else {
            getNotes(); // Otherwise, refresh the full list
        }
        
        animateTitles(); // Trigger the slide-in animation for headers
    }

    private void animateTitles() {
        TextView title = findViewById(R.id.note_title);
        TextView desc = findViewById(R.id.note_title_description);
        Animation textAnim = AnimationUtils.loadAnimation(this, R.anim.text_anim);
        if (title != null) title.startAnimation(textAnim);
        if (desc != null) desc.startAnimation(textAnim);
    }

    public void getNotes() {
        noteList.clear(); // Clear existing data to avoid duplicates
        noteList.addAll(databaseHelper.get_all_notes()); // Reload from DB
        
        // Use filterList to update the adapter's reference to the main noteList.
        noteAdapter.filterList(noteList);

        // Always show the Title and Description headers on the main screen.
        findViewById(R.id.note_title).setVisibility(View.VISIBLE);
        findViewById(R.id.note_title_description).setVisibility(View.VISIBLE);
        
        // Hide the "Not Found" animation on the main screen (it only shows during search)
        findViewById(R.id.not_found_note).setVisibility(View.GONE);
        findViewById(R.id.note_not_found_txt).setVisibility(View.GONE);
    }

    public void clickMenu() {
        navigationView.setNavigationItemSelectedListener(this);
        menuIcon.setOnClickListener(v -> {
            navigationView.setCheckedItem(R.id.home_nav);
            drawerLayout.openDrawer(GravityCompat.START);
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == R.id.home_nav) {
            drawerLayout.closeDrawer(GravityCompat.START);
            animateTitles();
        } else if (itemId == R.id.addNew_nav) {
            startActivity(new Intent(this, AddNote.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (itemId == R.id.darkMode_nav) {
            androidx.appcompat.widget.SwitchCompat drawerSwitch = menuItem.getActionView().findViewById(R.id.drawer_switch);
            boolean newState = !drawerSwitch.isChecked();
            drawerSwitch.setChecked(newState); // Manually toggle the switch
            new Handler().postDelayed(() -> setDarkMode(newState), 250); // Apply theme after a small delay
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (itemId == R.id.changeLanguage_nav) {
            showLanguageDialog();
        } else if (itemId == R.id.about_nav) {
            showAboutDialog();
        } else if (itemId == R.id.rate_nav) {
            showRateDialog();
        } else if (itemId == R.id.exit_nav) {
            showExitDialog();
        }
        return true;
    }

    private void showLanguageDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.title_warning).setMessage(R.string.message_warning);
        builder.setPositiveButton(R.string.yes, (dialog, i) -> {
            SharedPreferences prefs = getSharedPreferences("my_language", MODE_PRIVATE);
            String newLang = prefs.getString("language", "en").equals("en") ? "ku" : "en";
            setLocale(newLang);
            restartApp();
        }).setNegativeButton(R.string.no, (dialog, i) -> dialog.dismiss()).show();
    }

    private void showAboutDialog() {
        View view = getLayoutInflater().inflate(R.layout.about_us, null);
        TextView phone = view.findViewById(R.id.about_phone), fb = view.findViewById(R.id.about_facebook), email = view.findViewById(R.id.about_email);
        int iconColor = ContextCompat.getColor(this, R.color.text_main);
        for (TextView tv : new TextView[]{phone, fb, email}) {
            Drawable d = tv.getCompoundDrawablesRelative()[0];
            if (d != null) d.setColorFilter(new PorterDuffColorFilter(iconColor, PorterDuff.Mode.SRC_ATOP));
        }
        phone.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+9647704630669"))));
        fb.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/share/1FxVDfFPkH/"))));
        email.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:zheerjabar357@gmail.com"))));
        new AlertDialog.Builder(this).setView(view).show();
        drawerLayout.closeDrawer(GravityCompat.START);
    }

    private void showRateDialog() {
        View view = getLayoutInflater().inflate(R.layout.rating_us, null);
        new AlertDialog.Builder(this).setView(view).setTitle(R.string.rate_us)
            .setPositiveButton(R.string.submit, (dialog, i) -> Toast.makeText(this, R.string.toast, Toast.LENGTH_SHORT).show())
            .setNegativeButton(R.string.cancel, (dialog, i) -> dialog.dismiss()).show();
        drawerLayout.closeDrawer(GravityCompat.START);
    }

    private void clickAddNote() {
        addNoteButton.setOnClickListener(v -> {
            startActivity(new Intent(this, AddNote.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void applyLocale(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    private void setLocale(String language) {
        getSharedPreferences("my_language", MODE_PRIVATE).edit().putString("language", language).apply();
    }

    private void restartApp() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Implementation of the "Slide and Scale" drawer animation.
     * Shrinks the main screen and pushes it aside as the drawer opens.
     */
    private void animateNavigationDrawer() {
        drawerLayout.setScrimColor(getResources().getColor(android.R.color.transparent));
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                // Calculate scale factor: Screen shrinks to 70% (END_SCALE)
                float diffScaledOffset = slideOffset * (1 - END_SCALE);
                mainLayout.setScaleX(1 - diffScaledOffset);
                mainLayout.setScaleY(1 - diffScaledOffset);

                // Calculate horizontal translation: Move screen to make room for drawer
                float xTranslation = drawerView.getWidth() * slideOffset - (mainLayout.getWidth() * diffScaledOffset / 2);
                // Handle RTL (Kurdish) vs LTR (English) coordinate flip
                mainLayout.setTranslationX(ViewCompat.getLayoutDirection(drawerLayout) == ViewCompat.LAYOUT_DIRECTION_RTL ? -xTranslation : xTranslation);
            }
        });
    }

    private void setDarkMode(boolean isDark) {
        getSharedPreferences("settings", MODE_PRIVATE).edit().putBoolean("isDarkMode", isDark).apply();
        AppCompatDelegate.setDefaultNightMode(isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    /**
     * Filters notes based on user input and updates the UI accordingly.
     */
    public void filterNotes(String text) {
        if (text.isEmpty()) {
            getNotes();
            return;
        }

        List<NoteModel> filteredList = new ArrayList<>();
        // Check both Title and Description for matches (case-insensitive)
        for (NoteModel note : databaseHelper.get_all_notes()) {
            if (note.getTitle().toLowerCase().contains(text.toLowerCase()) || note.getDescription().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(note);
            }
        }
        noteAdapter.filterList(filteredList); // Update RecyclerView with results

        boolean found = !filteredList.isEmpty();
        
        // Hide headers if no search results are found to make room for the animation
        findViewById(R.id.note_title).setVisibility(found ? View.VISIBLE : View.GONE);
        findViewById(R.id.note_title_description).setVisibility(found ? View.VISIBLE : View.GONE);
        
        // Show "Not Found" animation ONLY if search results are empty
        findViewById(R.id.not_found_note).setVisibility(found ? View.GONE : View.VISIBLE);
        findViewById(R.id.note_not_found_txt).setVisibility(found ? View.GONE : View.VISIBLE);
    }
}
