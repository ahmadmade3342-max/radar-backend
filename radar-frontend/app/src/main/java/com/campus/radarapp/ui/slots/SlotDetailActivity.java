package com.campus.radarapp.ui.slots;

import android.content.Intent;
import android.os.Bundle;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.JoinRequestResponse;
import com.campus.radarapp.data.model.SlotResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivitySlotDetailBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.ui.report.ReportActivity;
import com.campus.radarapp.util.DateUtil;
import com.campus.radarapp.util.Labels;
import com.campus.radarapp.util.UiUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;

/**
 * Détail d'un créneau.
 * Le serveur masque lieu + note (null) tant que la demande n'est pas acceptée :
 * l'écran se contente d'afficher ce qu'il reçoit.
 */
public class SlotDetailActivity extends BaseActivity {

    public static final String EXTRA_SLOT_ID = "slotId";

    private ActivitySlotDetailBinding b;
    private String slotId;
    private SlotResponse slot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivitySlotDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());
        slotId = getIntent().getStringExtra(EXTRA_SLOT_ID);
        b.btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        load(); // recharge après une modification
    }

    private void load() {
        RadarApp.api().slot(slotId).enqueue(new ApiCallback<SlotResponse>(this) {
            @Override
            public void onSuccess(SlotResponse body) {
                UiUtil.show(b.progress, false);
                slot = body;
                render();
            }

            @Override
            public void onError(int code, String message) {
                UiUtil.show(b.progress, false);
                if (code == 404) {
                    UiUtil.toast(SlotDetailActivity.this, message);
                    finish();
                } else {
                    UiUtil.setError(b.textError, message);
                }
            }
        });
    }

    private boolean isOwner() {
        return slot.authorId != null && slot.authorId.equals(RadarApp.session().getUserId());
    }

    private void render() {
        UiUtil.setError(b.textError, null);
        b.textSubject.setText(slot.subject);
        b.textStatus.setText(Labels.slotStatus(slot.status));
        b.textTime.setText(DateUtil.range(slot.startTime, slot.endTime));
        b.textAuthor.setText("Par " + slot.authorDisplayName + " · " + Labels.cohort(slot.filiere, slot.niveau));
        b.textPlaces.setText(slot.remainingParticipants + " place(s) restante(s) sur " + slot.maxParticipants);

        boolean hasPrivate = slot.locationName != null || slot.note != null;
        UiUtil.show(b.cardPrivate, hasPrivate);
        UiUtil.show(b.textLocked, !hasPrivate && !isOwner());
        if (hasPrivate) {
            b.textLocation.setText(slot.locationName != null ? slot.locationName : "—");
            boolean hasNote = slot.note != null && !slot.note.isEmpty();
            UiUtil.show(b.labelNote, hasNote);
            UiUtil.show(b.textNote, hasNote);
            if (hasNote) b.textNote.setText(slot.note);
        }

        UiUtil.show(b.btnPrimary, true);
        UiUtil.show(b.btnSecondary, true);
        if (isOwner()) {
            UiUtil.show(b.btnBlock, false);
            b.btnPrimary.setText("Modifier");
            b.btnPrimary.setOnClickListener(v -> {
                Intent i = new Intent(this, SlotEditActivity.class);
                i.putExtra(SlotEditActivity.EXTRA_SLOT_JSON, new Gson().toJson(slot));
                startActivity(i);
            });
            b.btnSecondary.setText("Annuler le créneau");
            b.btnSecondary.setOnClickListener(v -> confirmCancel());
        } else {
            UiUtil.show(b.btnBlock, true);
            b.btnPrimary.setText("Demander à rejoindre");
            b.btnPrimary.setEnabled(slot.remainingParticipants > 0);
            b.btnPrimary.setOnClickListener(v -> requestJoin());
            b.btnSecondary.setText("Signaler");
            b.btnSecondary.setOnClickListener(v -> {
                Intent i = new Intent(this, ReportActivity.class);
                i.putExtra(ReportActivity.EXTRA_USER_ID, slot.authorId);
                i.putExtra(ReportActivity.EXTRA_SLOT_ID, slot.id);
                startActivity(i);
            });
            b.btnBlock.setOnClickListener(v -> confirmBlock());
        }
    }

    private void requestJoin() {
        b.btnPrimary.setEnabled(false);
        RadarApp.api().requestToJoin(slot.id).enqueue(new ApiCallback<JoinRequestResponse>(this) {
            @Override
            public void onSuccess(JoinRequestResponse body) {
                UiUtil.setError(b.textError, null);
                b.btnPrimary.setText("Demande envoyée");
                UiUtil.toast(SlotDetailActivity.this,
                        "Demande envoyée. Le créateur doit l'accepter pour que le lieu soit révélé.");
            }

            @Override
            public void onError(int code, String message) {
                b.btnPrimary.setEnabled(true);
                UiUtil.setError(b.textError, code == 409
                        ? "Tu as déjà une demande pour ce créneau, ou il est complet." : message);
            }
        });
    }

    private void confirmCancel() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Annuler ce créneau ?")
                .setMessage("Les demandes en cours seront perdues.")
                .setNegativeButton("Non", null)
                .setPositiveButton("Annuler le créneau", (d, w) ->
                        RadarApp.api().cancelSlot(slot.id).enqueue(new ApiCallback<Void>(this) {
                            @Override
                            public void onSuccess(Void body) {
                                finish();
                            }

                            @Override
                            public void onError(int code, String message) {
                                UiUtil.setError(b.textError, message);
                            }
                        }))
                .show();
    }

    private void confirmBlock() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Bloquer " + slot.authorDisplayName + " ?")
                .setMessage("Vous ne verrez plus vos créneaux respectifs.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Bloquer", (d, w) ->
                        RadarApp.api().block(slot.authorId).enqueue(new ApiCallback<Void>(this) {
                            @Override
                            public void onSuccess(Void body) {
                                UiUtil.toast(SlotDetailActivity.this, "Étudiant bloqué.");
                                finish();
                            }

                            @Override
                            public void onError(int code, String message) {
                                UiUtil.setError(b.textError, message);
                            }
                        }))
                .show();
    }
}
