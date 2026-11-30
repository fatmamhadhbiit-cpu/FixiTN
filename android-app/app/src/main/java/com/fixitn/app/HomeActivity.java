package com.fixitn.app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setNestedScrollingEnabled(false);

        adapter = new CategoryAdapter(buildCategories(), category ->
                // TODO: ouvrir la liste des prestataires de cette catégorie
                Toast.makeText(this, category.getName(), Toast.LENGTH_SHORT).show());
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // TODO: ouvrir l'écran "Créer une demande" (US07)
        findViewById(R.id.btnCreateRequest).setOnClickListener(v ->
                Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT).show());

        // TODO: ouvrir l'écran profil
        findViewById(R.id.imgAvatar).setOnClickListener(v ->
                Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT).show());

        animateIn(findViewById(R.id.headerRow), 0);
        animateIn(findViewById(R.id.searchCard), 150);
        animateIn(findViewById(R.id.rvCategories), 300);
        animateIn(findViewById(R.id.promoBanner), 450);
    }

    // Données d'exemple : à remplacer par l'API (categories.php) de Aya
    private List<Category> buildCategories() {
        List<Category> list = new ArrayList<>();
        list.add(new Category(1, "Plomberie", "🔧"));
        list.add(new Category(2, "Électricité", "⚡"));
        list.add(new Category(3, "Climatisation", "❄️"));
        list.add(new Category(4, "Peinture", "🎨"));
        list.add(new Category(5, "Menuiserie", "🔨"));
        list.add(new Category(6, "Serrurerie", "🔑"));
        list.add(new Category(7, "Nettoyage", "🧹"));
        list.add(new Category(8, "Jardinage", "🌿"));
        return list;
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(500).start();
    }
}