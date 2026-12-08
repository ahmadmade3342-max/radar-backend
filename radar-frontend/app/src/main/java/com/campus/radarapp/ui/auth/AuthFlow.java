package com.campus.radarapp.ui.auth;

import android.content.Intent;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.AuthResponse;
import com.campus.radarapp.data.model.LoginRequest;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.ui.main.MainActivity;
import com.google.gson.Gson;

/** Logique partagée : connexion, aller à l'accueil, ouvrir l'écran de statut. */
final class AuthFlow {

    interface Result {
        void onFailure(int code, String message);
    }

    private AuthFlow() {
    }

    /** Connexion ; en cas de succès va directement à l'écran principal. */
    static void login(BaseActivity act, String email, String password, Result result) {
        RadarApp.api().login(new LoginRequest(email, password))
                .enqueue(new ApiCallback<AuthResponse>(act, false) {
                    @Override
                    public void onSuccess(AuthResponse body) {
                        if ("ADMIN".equals(body.user.role)) {
                            RadarApp.session().clear();
                            result.onFailure(403,
                                    "Les comptes administrateurs utilisent l'interface web.");
                            return;
                        }
                        RadarApp.session().save(body.accessToken, body.user);
                        RadarApp.session().clearPending();
                        goMain(act);
                    }

                    @Override
                    public void onError(int code, String message) {
                        result.onFailure(code, message);
                    }
                });
    }

    static void goMain(BaseActivity act) {
        Intent i = new Intent(act, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        act.startActivity(i);
        act.finish();
    }

    static Intent statusIntent(BaseActivity act, com.campus.radarapp.data.model.UserResponse user) {
        Intent i = new Intent(act, AccountStatusActivity.class);
        i.putExtra(AccountStatusActivity.EXTRA_USER, new Gson().toJson(user));
        return i;
    }
}
