package com.campus.radarapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.PasswordRequest;
import com.campus.radarapp.data.model.UserResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.DialogChangePasswordBinding;
import com.campus.radarapp.databinding.FragmentProfileBinding;
import com.campus.radarapp.ui.auth.LoginActivity;
import com.campus.radarapp.util.Labels;
import com.campus.radarapp.util.UiUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentProfileBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        bind(RadarApp.session().getUser());
        b.btnLogout.setOnClickListener(v -> logout(null));
        b.btnChangePassword.setOnClickListener(v -> showPasswordDialog());

        RadarApp.api().me().enqueue(new ApiCallback<UserResponse>(getViewLifecycleOwner()) {
            @Override
            public void onSuccess(UserResponse user) {
                RadarApp.session().updateUser(user);
                bind(user);
            }

            @Override
            public void onError(int code, String message) {
                // on garde les infos en cache
            }
        });
    }

    private void bind(UserResponse u) {
        if (u == null) return;
        String name = u.displayName == null ? "?" : u.displayName;
        b.textAvatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        b.textName.setText(name);
        b.textEmail.setText(u.email);
        b.textCohort.setText(Labels.cohort(u.filiere, u.niveau));
    }

    private void showPasswordDialog() {
        DialogChangePasswordBinding d = DialogChangePasswordBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Changer le mot de passe")
                .setView(d.getRoot())
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Valider", null)
                .create();
        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String current = String.valueOf(d.inputCurrent.getText());
                    String next = String.valueOf(d.inputNew.getText());
                    if (current.isEmpty()) {
                        UiUtil.setError(d.textError, "Saisis ton mot de passe actuel.");
                        return;
                    }
                    if (next.length() < 8 || next.length() > 72) {
                        UiUtil.setError(d.textError, "Le nouveau mot de passe doit faire 8 à 72 caractères.");
                        return;
                    }
                    RadarApp.api().changePassword(new PasswordRequest(current, next))
                            .enqueue(new ApiCallback<Void>(getViewLifecycleOwner(), false) {
                                @Override
                                public void onSuccess(Void body) {
                                    dialog.dismiss();
                                    // Le backend invalide les anciens jetons : on se reconnecte.
                                    logout("Mot de passe modifié, reconnecte-toi.");
                                }

                                @Override
                                public void onError(int code, String message) {
                                    UiUtil.setError(d.textError, code == 400 || code == 401 || code == 403
                                            ? "Mot de passe actuel incorrect ou nouveau mot de passe invalide."
                                            : message);
                                }
                            });
                }));
        dialog.show();
    }

    private void logout(String message) {
        RadarApp.session().clear();
        Intent i = new Intent(requireContext(), LoginActivity.class);
        if (message != null) i.putExtra(LoginActivity.EXTRA_MESSAGE, message);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
