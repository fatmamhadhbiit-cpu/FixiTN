package com.fixitn.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    // Valeurs identiques à la colonne users.role dans MySQL
    private static final String ROLE_CLIENT = "client";
    private static final String ROLE_PROVIDER = "provider";

    private String selectedRole = ROLE_CLIENT;

    private LinearLayout roleClient, roleProvider;
    private TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        roleClient = findViewById(R.id.roleClient);
        roleProvider = findViewById(R.id.roleProvider);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        MaterialButton btnRegister = findViewById(R.id.btnRegister);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.tvLogin).setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        roleClient.setOnClickListener(v -> selectRole(ROLE_CLIENT));
        roleProvider.setOnClickListener(v -> selectRole(ROLE_PROVIDER));

        btnRegister.setOnClickListener(v -> attemptRegister());

        animateIn(findViewById(R.id.headerText), 0);
        animateIn(findViewById(R.id.formCard), 200);
    }

    private void selectRole(String role) {
        selectedRole = role;
        boolean isClient = ROLE_CLIENT.equals(role);
        roleClient.setBackgroundResource(isClient ? R.drawable.bg_role_selected : R.drawable.bg_role_normal);
        roleProvider.setBackgroundResource(isClient ? R.drawable.bg_role_normal : R.drawable.bg_role_selected);
    }

    private String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = text(etName);
        String email = text(etEmail);
        String phone = text(etPhone).replaceAll("\\s", "");
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        boolean valid = true;

        if (name.length() < 3) {
            tilName.setError(getString(R.string.error_name));
            valid = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email));
            valid = false;
        }
        // 8 chiffres, avec ou sans +216
        if (!phone.matches("^(\\+216)?[0-9]{8}$")) {
            tilPhone.setError(getString(R.string.error_phone));
            valid = false;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.error_password_match));
            valid = false;
        }
        if (!valid) return;

        // TODO: appel API PHP (register.php) avec :
        // full_name = name, email = email, phone = phone,
        // password = password, role = selectedRole
        Toast.makeText(this, "OK : " + name + " (" + selectedRole + ")", Toast.LENGTH_SHORT).show();
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(550).start();
    }
}