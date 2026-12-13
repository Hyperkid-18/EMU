package com.orbit.catalog;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(32, 35, 47);
    private static final int MUTED = Color.rgb(133, 137, 152);
    private static final int PURPLE = Color.rgb(118, 88, 232);
    private static final int PURPLE_PALE = Color.rgb(238, 234, 255);
    private static final int LINE = Color.rgb(236, 238, 243);
    private static final int CANVAS = Color.rgb(245, 246, 250);
    private static final String[] CATEGORIES = {
            "All apps", "Lifestyle", "Tools", "Creativity", "Wellbeing"
    };

    private final List<AppInfo> apps = new ArrayList<>();
    private final Set<String> savedApps = new HashSet<>();
    private final Set<String> libraryApps = new HashSet<>();
    private LinearLayout results;
    private LinearLayout chips;
    private EditText searchField;
    private String category = "All";
    private String page = "Discover";
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.WHITE);
        window.setNavigationBarColor(Color.WHITE);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        preferences = getSharedPreferences("orbit_collection", MODE_PRIVATE);
        loadApps();
        loadSelections("saved_", savedApps);
        loadSelections("library_", libraryApps);
        setContentView(buildScreen());
        renderResults();
    }

    private void loadApps() {
        apps.add(new AppInfo("morrow", "Morrow",
                "A gentler planner for the things you want to make time for.",
                "Lifestyle", "4.9", "18 MB", "☀", 0xFFFFF0DC, 0xFFB97431));
        apps.add(new AppInfo("still", "Still",
                "Find a quiet moment with guided breathing and soft sounds.",
                "Wellbeing", "4.8", "32 MB", "❋", 0xFFE0F8F0, 0xFF319A79));
        apps.add(new AppInfo("little-note", "Little Note",
                "Catch thoughts, lists and little sparks before they drift away.",
                "Tools", "4.7", "12 MB", "N", 0xFFE8F0FF, 0xFF5578CF));
        apps.add(new AppInfo("pocket-light", "Pocket Light",
                "A simple camera companion for everyday little wonders.",
                "Creativity", "4.9", "24 MB", "◉", 0xFFFFE9F0, 0xFFD96188));
        apps.add(new AppInfo("tide", "Tidepool",
                "A tiny window into the weather, tides and sky around you.",
                "Lifestyle", "4.6", "21 MB", "≈", 0xFFEDEAFF, 0xFF6855CD));
        apps.add(new AppInfo("daylight", "Daylight",
                "Keep your routines kind, flexible and refreshingly simple.",
                "Wellbeing", "4.8", "16 MB", "✧", 0xFFFFEAE5, 0xFFD45D55));
    }

    private View buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(CANVAS);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(14), dp(20), dp(12));
        header.setBackgroundColor(Color.WHITE);

        TextView mark = text("✦", 20, Color.WHITE, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(PURPLE, dp(12)));
        header.addView(mark, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, 0, 0);
        brand.addView(text("orbit", 19, INK, true));
        brand.addView(text("YOUR APP SPACE", 9, MUTED, true));
        header.addView(brand, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView profile = text("JD", 12, 0xFF9C5634, true);
        profile.setGravity(Gravity.CENTER);
        profile.setBackground(round(0xFFFFE4D6, dp(18)));
        header.addView(profile, new LinearLayout.LayoutParams(dp(36), dp(36)));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(22), dp(20), dp(24));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        TextView eyebrow = text("A LITTLE MORE YOU", 10, PURPLE, true);
        eyebrow.setLetterSpacing(0.13f);
        content.addView(eyebrow);
        TextView headline = text("Find your next favorite.", 28, INK, true);
        LinearLayout.LayoutParams headlineParams = margins(0, 5, 0, 4);
        content.addView(headline, headlineParams);
        content.addView(text("Thoughtful apps for a more personal, peaceful phone.",
                13, MUTED, false));

        content.addView(buildHero(), margins(0, 20, 0, 22));

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        section.setOrientation(LinearLayout.VERTICAL);
        section.addView(text("Made for your day", 18, INK, true));
        TextView subtitle = text("A few lovely places to start.", 11, MUTED, false);
        section.addView(subtitle, margins(0, 3, 0, 0));
        content.addView(section, margins(0, 0, 0, 14));

        searchField = new EditText(this);
        searchField.setSingleLine(true);
        searchField.setTextSize(14);
        searchField.setTextColor(INK);
        searchField.setHintTextColor(MUTED);
        searchField.setHint("⌕   Search apps...");
        searchField.setPadding(dp(14), 0, dp(14), 0);
        searchField.setBackground(round(Color.WHITE, dp(11), LINE, dp(1)));
        content.addView(searchField, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));

        HorizontalScrollView categoryScroller = new HorizontalScrollView(this);
        categoryScroller.setHorizontalScrollBarEnabled(false);
        chips = new LinearLayout(this);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        for (final String item : CATEGORIES) {
            final String value = item.equals("All apps") ? "All" : item;
            TextView chip = text(item, 11, value.equals(category) ? Color.WHITE : MUTED, true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(13), 0, dp(13), 0);
            chip.setBackground(round(value.equals(category) ? PURPLE : Color.WHITE, dp(9),
                    value.equals(category) ? PURPLE : LINE, dp(1)));
            chip.setTag(value);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    category = value;
                    updateChips();
                    renderResults();
                }
            });
            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(35));
            chipParams.rightMargin = dp(7);
            chips.addView(chip, chipParams);
        }
        categoryScroller.addView(chips);
        content.addView(categoryScroller, margins(0, 12, 0, 14));

        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);

        TextView safety = text(
                "◈  Orbit is a regular app catalog. It does not change device settings or install apps.",
                11, 0xFF777486, false);
        safety.setPadding(dp(13), dp(12), dp(13), dp(12));
        safety.setBackground(round(0xFFFBFAFF, dp(11), 0xFFE8E7F2, dp(1)));
        content.addView(safety, margins(0, 18, 0, 0));

        root.addView(buildNavigation());
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                renderResults();
            }

            @Override
            public void afterTextChanged(Editable value) { }
        });
        return root;
    }

    private View buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20), dp(19), dp(20), dp(19));
        hero.setBackground(gradient(0xFF242043, 0xFF6350A8, dp(18)));

        TextView kicker = text("THE EVERYDAY EDIT  ·  06 APPS", 9, 0xFFC8BAFF, true);
        kicker.setLetterSpacing(0.08f);
        hero.addView(kicker);
        hero.addView(text("Make room for good things.", 21, Color.WHITE, true),
                margins(0, 8, 0, 5));
        hero.addView(text("Small discoveries for a more personal, peaceful phone.",
                12, 0xFFD3CFE8, false));

        TextView explore = text("Explore the collection   →", 11, 0xFF443778, true);
        explore.setGravity(Gravity.CENTER);
        explore.setPadding(dp(13), 0, dp(13), 0);
        explore.setBackground(round(Color.WHITE, dp(9)));
        hero.addView(explore, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
        explore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                category = "All";
                page = "Discover";
                searchField.setText("");
                updateChips();
                updateNavigation();
                renderResults();
            }
        });
        return hero;
    }

    private View buildNavigation() {
        LinearLayout navigation = new LinearLayout(this);
        navigation.setBackgroundColor(Color.WHITE);
        navigation.setPadding(dp(10), dp(7), dp(10), dp(7));
        navigation.setElevation(dp(8));
        final String[] pages = {"Discover", "Saved", "Library"};
        for (final String item : pages) {
            TextView button = text(item, 11, item.equals(page) ? PURPLE : MUTED, true);
            button.setGravity(Gravity.CENTER);
            button.setPadding(0, dp(9), 0, dp(9));
            button.setTag(item);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    page = item;
                    category = "All";
                    updateChips();
                    updateNavigation();
                    renderResults();
                }
            });
            navigation.addView(button, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        return navigation;
    }

    private void updateNavigation() {
        View root = getWindow().getDecorView();
        updateNavigationIn(root);
    }

    private void updateNavigationIn(View view) {
        if (view instanceof TextView && view.getTag() instanceof String) {
            String value = (String) view.getTag();
            if (value.equals("Discover") || value.equals("Saved") || value.equals("Library")) {
                ((TextView) view).setTextColor(value.equals(page) ? PURPLE : MUTED);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                updateNavigationIn(group.getChildAt(i));
            }
        }
    }

    private void updateChips() {
        if (chips == null) return;
        for (int i = 0; i < chips.getChildCount(); i++) {
            TextView chip = (TextView) chips.getChildAt(i);
            boolean selected = category.equals(chip.getTag());
            chip.setTextColor(selected ? Color.WHITE : MUTED);
            chip.setBackground(round(selected ? PURPLE : Color.WHITE, dp(9),
                    selected ? PURPLE : LINE, dp(1)));
        }
    }

    private void renderResults() {
        if (results == null) return;
        results.removeAllViews();
        String query = searchField.getText().toString().trim().toLowerCase();
        int count = 0;
        for (AppInfo app : apps) {
            if (!category.equals("All") && !app.category.equals(category)) continue;
            if (page.equals("Saved") && !savedApps.contains(app.id)) continue;
            if (page.equals("Library") && !libraryApps.contains(app.id)) continue;
            String searchable = (app.name + " " + app.description + " " + app.category)
                    .toLowerCase();
            if (!searchable.contains(query)) continue;
            results.addView(buildAppCard(app), margins(0, 0, 0, 11));
            count++;
        }
        if (count == 0) {
            TextView empty = text("No apps found here yet. Try another search or category.",
                    13, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(18), dp(28), dp(18), dp(28));
            empty.setBackground(round(Color.WHITE, dp(13), LINE, dp(1)));
            results.addView(empty);
        }
    }

    private View buildAppCard(final AppInfo app) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(14), dp(15), dp(13));
        card.setBackground(round(Color.WHITE, dp(13), LINE, dp(1)));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text(app.glyph, 21, app.iconInk, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(app.iconBackground, dp(13)));
        top.addView(icon, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView save = text(savedApps.contains(app.id) ? "♥" : "♡",
                21, savedApps.contains(app.id) ? 0xFFE46483 : MUTED, true);
        save.setGravity(Gravity.CENTER);
        top.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        top.addView(save, new LinearLayout.LayoutParams(dp(38), dp(42)));
        save.setContentDescription(savedApps.contains(app.id)
                ? "Remove " + app.name + " from saved apps" : "Save " + app.name);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSelection("saved_", savedApps, app.id);
                renderResults();
                Toast.makeText(MainActivity.this,
                        savedApps.contains(app.id) ? "Saved to your collection"
                                : "Removed from saved apps", Toast.LENGTH_SHORT).show();
            }
        });
        card.addView(top);

        card.addView(text(app.name, 14, INK, true), margins(0, 11, 0, 2));
        card.addView(text(app.description, 11, MUTED, false));
        card.addView(text("★ " + app.rating + "   ·   " + app.size + "   ·   Everyone",
                10, 0xFF9296A2, false), margins(0, 10, 0, 10));

        View divider = new View(this);
        divider.setBackgroundColor(0xFFF0F1F5);
        card.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.addView(text(app.category, 10, MUTED, false),
                new LinearLayout.LayoutParams(0, dp(37), 1));
        TextView add = text(libraryApps.contains(app.id) ? "Added ✓" : "Add",
                11, libraryApps.contains(app.id) ? 0xFF47966B : PURPLE, true);
        add.setGravity(Gravity.CENTER);
        add.setPadding(dp(14), 0, dp(14), 0);
        add.setBackground(round(libraryApps.contains(app.id) ? 0xFFEDF7F1 : PURPLE_PALE,
                dp(8)));
        footer.addView(add, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleSelection("library_", libraryApps, app.id);
                renderResults();
                Toast.makeText(MainActivity.this,
                        libraryApps.contains(app.id) ? "Added to your Orbit library"
                                : "Removed from your library", Toast.LENGTH_SHORT).show();
            }
        });
        card.addView(footer);
        return card;
    }

    private void toggleSelection(String prefix, Set<String> selected, String id) {
        if (selected.contains(id)) {
            selected.remove(id);
            preferences.edit().remove(prefix + id).apply();
        } else {
            selected.add(id);
            preferences.edit().putBoolean(prefix + id, true).apply();
        }
    }

    private void loadSelections(String prefix, Set<String> selected) {
        for (AppInfo app : apps) {
            if (preferences.getBoolean(prefix + app.id, false)) selected.add(app.id);
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private GradientDrawable round(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable drawable = round(color, radius);
        drawable.setStroke(strokeWidth, strokeColor);
        return drawable;
    }

    private GradientDrawable gradient(int start, int end, int radius) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, new int[]{start, end});
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private LinearLayout.LayoutParams margins(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class AppInfo {
        final String id;
        final String name;
        final String description;
        final String category;
        final String rating;
        final String size;
        final String glyph;
        final int iconBackground;
        final int iconInk;

        AppInfo(String id, String name, String description, String category,
                String rating, String size, String glyph, int iconBackground, int iconInk) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.rating = rating;
            this.size = size;
            this.glyph = glyph;
            this.iconBackground = iconBackground;
            this.iconInk = iconInk;
        }
    }
}
