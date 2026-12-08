package com.campus.radarapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.LoginRequest;
import com.campus.radarapp.data.model.UserResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivityLoginBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.util.UiUtil;

public class LoginActivity extends BaseActivity {

    public static final String EXTRA_MESSAGE = "message";

    private ActivityLoginBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());

        String msg = getIntent().getStringExtra(EXTRA_MESSAGE);
        if (msg != null) UiUtil.setError(b.textError, msg);

        b.btnLogin.setOnClickListener(v -> attempt());
        b.btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void setLoading(boolean loading) {
        UiUtil.show(b.progress, loading);
        b.btnLogin.setEnabled(!loading);
    }

    private void attempt() {
        String email = String.valueOf(b.inputEmail.getText()).trim();
        String password = String.valueOf(b.inputPassword.getText());
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            UiUtil.setError(b.textError, "E-mail invalide.");
            return;
        }
        if (password.isEmpty()) {
            UiUtil.setError(b.textError, "Saisis ton mot de passe.");
            return;
        }
        UiUtil.setError(b.textError, null);
        setLoading(true);

        AuthFlow.login(this, email, password, (code, message) -> {
            if (code == 401 || code == 403) {
                // Compte pas encore actif ? /status répond pour tous les états.
                checkStatus(email, password, message);
            } else {
                setLoading(false);
                UiUtil.setError(b.textError, message);
            }
        });
    }

    private void checkStatus(String email, String password, String loginMessage) {
        RadarApp.api().status(new LoginRequest(email, password))
                .enqueue(new ApiCallback<UserResponse>(this, false) {
                    @Override
                    public void onSuccess(UserResponse user) {
                        setLoading(false);
                        if ("ACTIVE".equals(user.status)) {
                            UiUtil.setError(b.textError, loginMessage);
                            return;
                        }
                        RadarApp.session().setPending(email, password);
                        startActivity(AuthFlow.statusIntent(LoginActivity.this, user));
                    }

                    @Override
                    public void onError(int code, String message) {
                        setLoading(false);
                        UiUtil.setError(b.textError, code == 0 ? message
                                : "E-mail ou mot de passe incorrect.");
                    }
                });
    }
}
