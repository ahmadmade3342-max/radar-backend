package com.campus.radarapp.data.network;

import android.content.Context;
import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.ui.auth.LoginActivity;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback unique pour tous les appels :
 *  - ignore la réponse si l'écran a été détruit (pas de crash)
 *  - sur 401 (session expirée) : vide la session et renvoie vers la connexion
 *  - convertit les erreurs en messages français
 */
public abstract class ApiCallback<T> implements Callback<T> {

    private final LifecycleOwner owner;
    private final boolean handle401;

    public ApiCallback(LifecycleOwner owner) {
        this(owner, true);
    }

    public ApiCallback(LifecycleOwner owner, boolean handle401) {
        this.owner = owner;
        this.handle401 = handle401;
    }

    public abstract void onSuccess(T body);

    public abstract void onError(int code, String message);

    private boolean alive() {
        return owner.getLifecycle().getCurrentState() != Lifecycle.State.DESTROYED;
    }

    @Override
    public final void onResponse(Call<T> call, Response<T> response) {
        if (response.code() == 401 && handle401) {
            RadarApp.session().clear();
            Context app = RadarApp.get();
            Intent i = new Intent(app, LoginActivity.class);
            i.putExtra(LoginActivity.EXTRA_MESSAGE, "Session expirée, reconnecte-toi.");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            app.startActivity(i);
            return;
        }
        if (!alive()) return;
        if (response.isSuccessful()) {
            onSuccess(response.body());
        } else {
            String raw = null;
            try {
                if (response.errorBody() != null) raw = response.errorBody().string();
            } catch (IOException ignored) {
            }
            onError(response.code(), ApiErrors.message(response.code(), raw));
        }
    }

    @Override
    public final void onFailure(Call<T> call, Throwable t) {
        if (!alive()) return;
        onError(0, ApiErrors.message(0, null));
    }
}
