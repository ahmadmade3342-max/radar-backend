package com.campus.radarapp.ui.slots;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.campus.radarapp.R;
import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.LocationResponse;
import com.campus.radarapp.data.model.SlotRequest;
import com.campus.radarapp.data.model.SlotResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivitySlotEditBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.util.DateUtil;
import com.campus.radarapp.util.Labels;
import com.campus.radarapp.util.UiUtil;
import com.google.gson.Gson;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Création (sans extra) ou modification (EXTRA_SLOT_JSON) d'un créneau. */
public class SlotEditActivity extends BaseActivity {

    public static final String EXTRA_SLOT_JSON = "slotJson";

    private ActivitySlotEditBinding b;
    private SlotResponse editing; // null = création
    private final List<LocationResponse> locations = new ArrayList<>();
    private final List<TextView> chips = new ArrayList<>();
    private String status = "AVAILABLE";
    private int places = 2;
    private LocalDate date;
    private LocalTime start;
    private LocalTime end;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivitySlotEditBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());

        String json = getIntent().getStringExtra(EXTRA_SLOT_JSON);
        if (json != null) editing = new Gson().fromJson(json, SlotResponse.class);

        if (editing != null) {
            b.textTitle.setText("Modifier le créneau");
            b.inputSubject.setText(editing.subject);
            if (editing.note != null) b.inputNote.setText(editing.note);
            status = editing.status;
            places = Math.max(1, Math.min(10, editing.maxParticipants));
            ZonedDateTime s = DateUtil.parse(editing.startTime);
            ZonedDateTime e = DateUtil.parse(editing.endTime);
            date = s.toLocalDate();
            start = s.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
            end = e.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        } else {
            ZonedDateTime base = ZonedDateTime.now().plusHours(1).truncatedTo(ChronoUnit.HOURS);
            date = base.toLocalDate();
            start = base.toLocalTime();
            end = base.plusHours(2).toLocalTime();
            if (!end.isAfter(start)) end = LocalTime.of(23, 59);
        }

        buildChips();
        refreshPickers();
        b.textPlaces.setText(String.valueOf(places));

        b.btnBack.setOnClickListener(v -> finish());
        b.btnMinus.setOnClickListener(v -> setPlaces(places - 1));
        b.btnPlus.setOnClickListener(v -> setPlaces(places + 1));
        b.btnDate.setOnClickListener(v -> new DatePickerDialog(this, (view, y, m, d) -> {
            date = LocalDate.of(y, m + 1, d);
            refreshPickers();
        }, date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth()).show());
        b.btnStart.setOnClickListener(v -> new TimePickerDialog(this, (view, h, m) -> {
            start = LocalTime.of(h, m);
            refreshPickers();
        }, start.getHour(), start.getMinute(), true).show());
        b.btnEnd.setOnClickListener(v -> new TimePickerDialog(this, (view, h, m) -> {
            end = LocalTime.of(h, m);
            refreshPickers();
        }, end.getHour(), end.getMinute(), true).show());
        b.btnSave.setOnClickListener(v -> save());

        loadLocations();
    }

    private void setPlaces(int value) {
        places = Math.max(1, Math.min(10, value));
        b.textPlaces.setText(String.valueOf(places));
    }

    private void refreshPickers() {
        b.btnDate.setText(DateUtil.dayLabel(date) + " (" + date + ")");
        b.btnStart.setText("Début " + String.format(Locale.FRANCE, "%02d:%02d", start.getHour(), start.getMinute()));
        b.btnEnd.setText("Fin " + String.format(Locale.FRANCE, "%02d:%02d", end.getHour(), end.getMinute()));
    }

    private void buildChips() {
        for (String s : Labels.SLOT_STATUS) {
            TextView chip = (TextView) getLayoutInflater().inflate(R.layout.item_chip, b.chipsStatus, false);
            chip.setText(Labels.slotStatus(s));
            chip.setOnClickListener(v -> {
                status = s;
                refreshChips();
            });
            chips.add(chip);
            b.chipsStatus.addView(chip);
        }
        refreshChips();
    }

    private void refreshChips() {
        for (int i = 0; i < chips.size(); i++) {
            UiUtil.styleChip(chips.get(i), Labels.SLOT_STATUS[i].equals(status));
        }
    }

    private void loadLocations() {
        RadarApp.api().locations().enqueue(new ApiCallback<List<LocationResponse>>(this) {
            @Override
            public void onSuccess(List<LocationResponse> body) {
                locations.clear();
                if (body != null) locations.addAll(body);
                b.spinnerLocation.setAdapter(new ArrayAdapter<>(SlotEditActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, locations));
                if (editing != null) {
                    for (int i = 0; i < locations.size(); i++) {
                        if (locations.get(i).id.equals(editing.locationId)) {
                            b.spinnerLocation.setSelection(i);
                        }
                    }
                }
                b.btnSave.setEnabled(!locations.isEmpty());
                if (locations.isEmpty()) {
                    UiUtil.setError(b.textError, "Aucun lieu disponible (table des lieux vide côté serveur).");
                }
            }

            @Override
            public void onError(int code, String message) {
                UiUtil.setError(b.textError, message);
            }
        });
    }

    private void save() {
        String subject = String.valueOf(b.inputSubject.getText()).trim();
        if (subject.isEmpty()) {
            UiUtil.setError(b.textError, "La matière est obligatoire.");
            return;
        }
        int pos = b.spinnerLocation.getSelectedItemPosition();
        if (pos < 0 || pos >= locations.size()) {
            UiUtil.setError(b.textError, "Choisis un lieu.");
            return;
        }
        ZoneId zone = ZoneId.systemDefault();
        ZonedDateTime s = ZonedDateTime.of(date, start, zone);
        ZonedDateTime e = ZonedDateTime.of(date, end, zone);
        if (!e.isAfter(s)) {
            UiUtil.setError(b.textError, "L'heure de fin doit être après l'heure de début.");
            return;
        }
        if (editing == null && e.isBefore(ZonedDateTime.now())) {
            UiUtil.setError(b.textError, "Ce créneau est déjà terminé.");
            return;
        }
        String note = String.valueOf(b.inputNote.getText()).trim();

        SlotRequest body = new SlotRequest();
        body.subject = subject;
        body.locationId = locations.get(pos).id;
        body.status = status;
        body.startTime = DateUtil.toIso(s);
        body.endTime = DateUtil.toIso(e);
        body.note = note.isEmpty() ? null : note;
        body.maxParticipants = places;

        UiUtil.setError(b.textError, null);
        UiUtil.show(b.progress, true);
        b.btnSave.setEnabled(false);

        ApiCallback<SlotResponse> cb = new ApiCallback<SlotResponse>(this) {
            @Override
            public void onSuccess(SlotResponse r) {
                finish();
            }

            @Override
            public void onError(int code, String message) {
                UiUtil.show(b.progress, false);
                b.btnSave.setEnabled(true);
                UiUtil.setError(b.textError, message);
            }
        };
        if (editing == null) RadarApp.api().createSlot(body).enqueue(cb);
        else RadarApp.api().updateSlot(editing.id, body).enqueue(cb);
    }
}
