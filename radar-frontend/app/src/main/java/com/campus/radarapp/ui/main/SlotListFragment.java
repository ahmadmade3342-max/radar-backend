package com.campus.radarapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.SlotResponse;
import com.campus.radarapp.data.model.UserResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.FragmentSlotListBinding;
import com.campus.radarapp.ui.slots.SlotAdapter;
import com.campus.radarapp.ui.slots.SlotDetailActivity;
import com.campus.radarapp.ui.slots.SlotEditActivity;
import com.campus.radarapp.util.DateUtil;
import com.campus.radarapp.util.Labels;
import com.campus.radarapp.util.UiUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Liste des créneaux : filtres statut + recherche matière, tri "ma promo d'abord". */
public class SlotListFragment extends Fragment {

    private FragmentSlotListBinding b;
    private SlotAdapter adapter;
    private final List<SlotResponse> all = new ArrayList<>();
    private final List<TextView> chips = new ArrayList<>();
    private String statusFilter = null; // null = tous
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentSlotListBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new SlotAdapter(slot -> {
            Intent i = new Intent(requireContext(), SlotDetailActivity.class);
            i.putExtra(SlotDetailActivity.EXTRA_SLOT_ID, slot.id);
            startActivity(i);
        });
        b.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recycler.setAdapter(adapter);

        buildChips();

        b.inputSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            @Override
            public void onTextChanged(CharSequence s, int st, int bf, int c) {
                query = s.toString().trim().toLowerCase();
                apply();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        b.swipe.setOnRefreshListener(this::load);
        b.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SlotEditActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        load(); // recharge au retour d'un détail / d'une création
    }

    private void buildChips() {
        String[] values = {null, "AVAILABLE", "QUIET", "IN_CLASS", "BREAK"};
        for (String value : values) {
            TextView chip = (TextView) getLayoutInflater()
                    .inflate(com.campus.radarapp.R.layout.item_chip, b.chipsContainer, false);
            chip.setText(value == null ? "Tous" : Labels.slotStatus(value));
            chip.setOnClickListener(v -> {
                statusFilter = value;
                refreshChips();
                apply();
            });
            chips.add(chip);
            b.chipsContainer.addView(chip);
        }
        refreshChips();
    }

    private void refreshChips() {
        String[] values = {null, "AVAILABLE", "QUIET", "IN_CLASS", "BREAK"};
        for (int i = 0; i < chips.size(); i++) {
            String v = values[i];
            boolean on = (v == null && statusFilter == null) || (v != null && v.equals(statusFilter));
            UiUtil.styleChip(chips.get(i), on);
        }
    }

    private void load() {
        UiUtil.setError(b.textError, null);
        b.swipe.setRefreshing(true);
        RadarApp.api().slots().enqueue(new ApiCallback<List<SlotResponse>>(getViewLifecycleOwner()) {
            @Override
            public void onSuccess(List<SlotResponse> body) {
                b.swipe.setRefreshing(false);
                all.clear();
                if (body != null) all.addAll(body);
                apply();
            }

            @Override
            public void onError(int code, String message) {
                b.swipe.setRefreshing(false);
                UiUtil.setError(b.textError, message);
            }
        });
    }

    private void apply() {
        if (b == null) return;
        UserResponse me = RadarApp.session().getUser();
        List<SlotResponse> shown = new ArrayList<>();
        for (SlotResponse s : all) {
            if (DateUtil.isPast(s.endTime)) continue;
            if (statusFilter != null && !statusFilter.equals(s.status)) continue;
            if (!query.isEmpty() && (s.subject == null || !s.subject.toLowerCase().contains(query))) continue;
            shown.add(s);
        }
        Collections.sort(shown, (x, y) -> {
            boolean cx = sameCohort(me, x);
            boolean cy = sameCohort(me, y);
            if (cx != cy) return cx ? -1 : 1;
            return Long.compare(DateUtil.epoch(x.endTime), DateUtil.epoch(y.endTime));
        });
        adapter.setItems(shown);
        UiUtil.show(b.textEmpty, shown.isEmpty());
    }

    private static boolean sameCohort(UserResponse me, SlotResponse s) {
        return me != null && me.filiere != null && me.filiere.equalsIgnoreCase(s.filiere)
                && me.niveau == s.niveau;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
