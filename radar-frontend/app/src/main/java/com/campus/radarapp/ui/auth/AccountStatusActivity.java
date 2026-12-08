package com.campus.radarapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.local.SessionManager;
import com.campus.radarapp.data.model.LoginRequest;
import com.campus.radarapp.data.model.UserResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivityAccountStatusBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.util.UiUtil;
import com.google.gson.Gson;

/** Affiche l'état du compte : PENDING / APPROVED / REJECTED / SUSPENDED (/ ACTIVE). */
public class AccountStatusActivity extends BaseActivity {

    public static final String EXTRA_USER = "user";

    private ActivityAccountStatusBinding b;
    private UserResponse user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAccountStatusBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());

        user = new Gson().fromJson(getIntent().getStringExtra(EXTRA_USER), UserResponse.class);
        if (user == null) {
            finish();
            return;
        }
        b.btnRefresh.setOnClickListener(v -> refresh());
        b.btnLogin.setOnClickListener(v -> toLogin());
        render();
    }

    private void toLogin() {
        RadarApp.session().clearPending();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void render() {
        UiUtil.setError(b.textError, null);
        UiUtil.show(b.cardReason, false);
        UiUtil.show(b.btnPrimary, true);
        UiUtil.show(b.btnRefresh, true);

        String status = user.status == null ? "" : user.status;
        switch (status) {
            case "PENDING":
                b.textTitle.setText("Demande en cours d'examen");
                b.textBody.setText("Un administrateur vérifie ta demande. Tu recevras un code d'activation par e-mail dès qu'elle sera acceptée.");
                UiUtil.show(b.btnPrimary, false);
                break;
            case "APPROVED":
                b.textTitle.setText("Demande acceptée");
                b.textBody.setText("Un code à 6 chiffres a été envoyé à " + user.email + ". Saisis-le pour activer ton compte.");
                b.btnPrimary.setText("Saisir mon code");
                b.btnPrimary.setOnClickListener(v ->
                        startActivity(new Intent(this, ActivationActivity.class)));
                break;
            case "REJECTED":
                b.textTitle.setText("Demande refusée");
                b.textBody.setText("Tu peux corriger tes informations et refaire une demande (3 par jour maximum).");
                if (user.rejectionReason != null && !user.rejectionReason.isEmpty()) {
                    b.textReason.setText(user.rejectionReason);
                    UiUtil.show(b.cardReason, true);
                }
                b.btnPrimary.setText("Refaire une demande");
                b.btnPrimary.setOnClickListener(v -> {
                    Intent i = new Intent(this, RegisterActivity.class);
                    i.putExtra(RegisterActivity.EXTRA_EMAIL, user.email);
                    i.putExtra(RegisterActivity.EXTRA_NAME, user.displayName);
                    i.putExtra(RegisterActivity.EXTRA_FILIERE, user.filiere);
                    i.putExtra(RegisterActivity.EXTRA_NIVEAU, user.niveau);
                    startActivity(i);
                });
                break;
            case "SUSPENDED":
                b.textTitle.setText("Compte suspendu");
                b.textBody.setText("Ton accès a été suspendu. Contacte un administrateur pour en savoir plus.");
                UiUtil.show(b.btnPrimary, false);
                break;
            case "ACTIVE":
                b.textTitle.setText("Compte actif");
                b.textBody.setText("Ton compte est activé, tu peux te connecter.");
                b.btnPrimary.setText("Entrer dans l'app");
                b.btnPrimary.setOnClickListener(v -> autoLogin());
                UiUtil.show(b.btnRefresh, false);
                break;
            default:
                b.textTitle.setText("Statut inconnu");
                b.textBody.setText(status);
        }
    }

    private void refresh() {
        SessionManager s = RadarApp.session();
        if (!s.hasPending()) {
            toLogin();
            return;
        }
        UiUtil.show(b.progress, true);
        RadarApp.api().status(new LoginRequest(s.getPendingEmail(), s.getPendingPassword()))
                .enqueue(new ApiCallback<UserResponse>(this, false) {
                    @Override
                    public void onSuccess(UserResponse u) {
                        UiUtil.show(b.progress, false);
                        user = u;
                        render();
                    }

                    @Override
                    public void onError(int code, String message) {
                        UiUtil.show(b.progress, false);
                        UiUtil.setError(b.textError, message);
                    }
                });
    }

    private void autoLogin() {
        SessionManager s = RadarApp.session();
        if (!s.hasPending()) {
            toLogin();
            return;
        }
        UiUtil.show(b.progress, true);
        AuthFlow.login(this, s.getPendingEmail(), s.getPendingPassword(), (code, message) -> {
            UiUtil.show(b.progress, false);
            UiUtil.setError(b.textError, message);
        });
    }
}
