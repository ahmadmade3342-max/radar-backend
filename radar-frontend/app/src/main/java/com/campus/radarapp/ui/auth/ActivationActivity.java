package com.campus.radarapp.ui.auth;

import android.os.Bundle;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.local.SessionManager;
import com.campus.radarapp.data.model.ActivateRequest;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivityActivationBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.util.UiUtil;

/** Saisie du code à 6 chiffres ; après succès, connexion automatique. */
public class ActivationActivity extends BaseActivity {

    private ActivityActivationBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityActivationBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());
        b.btnBack.setOnClickListener(v -> finish());
        b.btnActivate.setOnClickListener(v -> activate());
    }

    private void activate() {
        SessionManager s = RadarApp.session();
        if (!s.hasPending()) {
            UiUtil.setError(b.textError, "Session perdue : reconnecte-toi depuis l'écran de connexion.");
            return;
        }
        String code = String.valueOf(b.inputCode.getText()).trim();
        if (!code.matches("\\d{6}")) {
            UiUtil.setError(b.textError, "Le code contient exactement 6 chiffres.");
            return;
        }
        UiUtil.setError(b.textError, null);
        UiUtil.show(b.progress, true);
        b.btnActivate.setEnabled(false);

        RadarApp.api().activate(new ActivateRequest(s.getPendingEmail(), code))
                .enqueue(new ApiCallback<Void>(this, false) {
                    @Override
                    public void onSuccess(Void body) {
                        AuthFlow.login(ActivationActivity.this, s.getPendingEmail(),
                                s.getPendingPassword(), (c, m) -> {
                                    UiUtil.show(b.progress, false);
                                    b.btnActivate.setEnabled(true);
                                    UiUtil.setError(b.textError,
                                            "Compte activé, mais connexion impossible : " + m);
                                });
                    }

                    @Override
                    public void onError(int c, String message) {
                        UiUtil.show(b.progress, false);
                        b.btnActivate.setEnabled(true);
                        UiUtil.setError(b.textError, message);
                    }
                });
    }
}
