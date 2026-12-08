package com.campus.radarapp.ui;

import android.content.Intent;
import android.os.Bundle;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.UserResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivitySplashBinding;
import com.campus.radarapp.ui.auth.LoginActivity;
import com.campus.radarapp.ui.main.MainActivity;
import com.campus.radarapp.util.UiUtil;

/** Routeur : pas de jeton -> connexion ; jeton -> on vérifie via GET /api/me. */
public class SplashActivity extends BaseActivity {

    private ActivitySplashBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());
        b.btnRetry.setOnClickListener(v -> route());
        route();
    }

    private void route() {
        if (!RadarApp.session().isLoggedIn()) {
            go(LoginActivity.class, null);
            return;
        }
        b.btnRetry.setVisibility(android.view.View.GONE);
        b.progress.setVisibility(android.view.View.VISIBLE);
        b.textMessage.setText("Connexion en cours…");
        RadarApp.api().me().enqueue(new ApiCallback<UserResponse>(this, false) {
            @Override
            public void onSuccess(UserResponse user) {
                if (!"ADMIN".equals(user.role) && "ACTIVE".equals(user.status)) {
                    RadarApp.session().updateUser(user);
                    go(MainActivity.class, null);
                } else {
                    RadarApp.session().clear();
                    go(LoginActivity.class, "ADMIN".equals(user.role)
                            ? "Les comptes administrateurs utilisent l'interface web."
                            : "Ton compte n'est pas actif.");
                }
            }

            @Override
            public void onError(int code, String message) {
                if (code == 401 || code == 403) {
                    RadarApp.session().clear();
                    go(LoginActivity.class, "Session expirée, reconnecte-toi.");
                } else {
                    // Réseau / serveur : on garde la session et on propose de réessayer
                    b.progress.setVisibility(android.view.View.GONE);
                    b.textMessage.setText(message);
                    UiUtil.show(b.btnRetry, true);
                }
            }
        });
    }

    private void go(Class<?> target, String message) {
        Intent i = new Intent(this, target);
        if (message != null) i.putExtra(LoginActivity.EXTRA_MESSAGE, message);
        startActivity(i);
        finish();
    }
}
