package com.campus.radarapp.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.RegisterRequest;
import com.campus.radarapp.data.model.UserResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivityRegisterBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.util.UiUtil;

/** Inscription, aussi utilisée pour "refaire la demande" après un refus (champs préremplis). */
public class RegisterActivity extends BaseActivity {

    public static final String EXTRA_EMAIL = "email";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_FILIERE = "filiere";
    public static final String EXTRA_NIVEAU = "niveau";

    private ActivityRegisterBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());

        b.spinnerNiveau.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"1", "2", "3", "4", "5"}));

        // Préremplissage (nouvelle demande après refus)
        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (email != null) b.inputEmail.setText(email);
        String name = getIntent().getStringExtra(EXTRA_NAME);
        if (name != null) b.inputDisplayName.setText(name);
        String filiere = getIntent().getStringExtra(EXTRA_FILIERE);
        if (filiere != null) b.inputFiliere.setText(filiere);
        int niveau = getIntent().getIntExtra(EXTRA_NIVEAU, 1);
        b.spinnerNiveau.setSelection(Math.max(0, Math.min(4, niveau - 1)));

        b.btnBack.setOnClickListener(v -> finish());
        b.btnSubmit.setOnClickListener(v -> submit());
    }

    private void submit() {
        String email = String.valueOf(b.inputEmail.getText()).trim();
        String name = String.valueOf(b.inputDisplayName.getText()).trim();
        String filiere = String.valueOf(b.inputFiliere.getText()).trim();
        String password = String.valueOf(b.inputPassword.getText());
        int niveau = b.spinnerNiveau.getSelectedItemPosition() + 1;

        String error = null;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) error = "E-mail invalide.";
        else if (name.isEmpty()) error = "Le nom affiché est obligatoire.";
        else if (filiere.isEmpty() || filiere.length() > 80) error = "Filière obligatoire (80 caractères max).";
        else if (password.length() < 8 || password.length() > 72)
            error = "Le mot de passe doit contenir entre 8 et 72 caractères.";
        if (error != null) {
            UiUtil.setError(b.textError, error);
            return;
        }
        UiUtil.setError(b.textError, null);
        UiUtil.show(b.progress, true);
        b.btnSubmit.setEnabled(false);

        RadarApp.api().register(new RegisterRequest(email, name, password, filiere, niveau))
                .enqueue(new ApiCallback<UserResponse>(this, false) {
                    @Override
                    public void onSuccess(UserResponse user) {
                        RadarApp.session().setPending(email, password);
                        startActivity(AuthFlow.statusIntent(RegisterActivity.this, user));
                        finish();
                    }

                    @Override
                    public void onError(int code, String message) {
                        UiUtil.show(b.progress, false);
                        b.btnSubmit.setEnabled(true);
                        UiUtil.setError(b.textError, message);
                    }
                });
    }
}
