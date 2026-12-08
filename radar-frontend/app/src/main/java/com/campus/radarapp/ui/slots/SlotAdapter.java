package com.campus.radarapp.ui.slots;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.radarapp.R;
import com.campus.radarapp.data.model.SlotResponse;
import com.campus.radarapp.databinding.ItemSlotBinding;
import com.campus.radarapp.util.DateUtil;
import com.campus.radarapp.util.Labels;

import java.util.ArrayList;
import java.util.List;

public class SlotAdapter extends RecyclerView.Adapter<SlotAdapter.Holder> {

    public interface OnSlotClick {
        void onClick(SlotResponse slot);
    }

    private final List<SlotResponse> items = new ArrayList<>();
    private final OnSlotClick listener;

    public SlotAdapter(OnSlotClick listener) {
        this.listener = listener;
    }

    public void setItems(List<SlotResponse> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemSlotBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        SlotResponse s = items.get(position);
        ItemSlotBinding b = h.b;
        b.textSubject.setText(s.subject);
        b.textStatus.setText(Labels.slotStatus(s.status));
        b.textTime.setText(DateUtil.range(s.startTime, s.endTime));
        if (s.locationName != null) {
            b.textLocation.setText(s.locationName);
            b.textLocation.setCompoundDrawablesRelative(null, null, null, null);
        } else {
            b.textLocation.setText("Lieu visible après acceptation");
            b.textLocation.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_lock, 0, 0, 0);
        }
        b.textAuthor.setText(s.authorDisplayName + " · " + Labels.cohort(s.filiere, s.niveau));
        b.textPlaces.setText(s.remainingParticipants + " place(s) restante(s) sur " + s.maxParticipants);
        b.getRoot().setOnClickListener(v -> listener.onClick(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemSlotBinding b;

        Holder(ItemSlotBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
