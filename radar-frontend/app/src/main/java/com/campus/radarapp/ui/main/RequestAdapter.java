package com.campus.radarapp.ui.main;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.radarapp.data.model.JoinRequestResponse;
import com.campus.radarapp.databinding.ItemRequestBinding;
import com.campus.radarapp.util.Labels;
import com.campus.radarapp.util.UiUtil;

import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.Holder> {

    /** Une demande + le sujet du créneau concerné. */
    public static class Row {
        public final JoinRequestResponse request;
        public final String slotSubject;

        public Row(JoinRequestResponse request, String slotSubject) {
            this.request = request;
            this.slotSubject = slotSubject;
        }
    }

    public interface Listener {
        void onDecision(JoinRequestResponse request, boolean accept);
    }

    private final List<Row> rows = new ArrayList<>();
    private final Listener listener;

    public RequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setRows(List<Row> list) {
        rows.clear();
        rows.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemRequestBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Row row = rows.get(position);
        JoinRequestResponse r = row.request;
        ItemRequestBinding b = h.b;
        b.textStudent.setText(r.studentDisplayName);
        b.textCohort.setText(Labels.cohort(r.filiere, r.niveau));
        b.textSlot.setText("Créneau : " + row.slotSubject);
        b.textStatus.setText(Labels.joinStatus(r.status));
        UiUtil.show(b.rowActions, "PENDING".equals(r.status));
        b.btnAccept.setOnClickListener(v -> listener.onDecision(r, true));
        b.btnDecline.setOnClickListener(v -> listener.onDecision(r, false));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemRequestBinding b;

        Holder(ItemRequestBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
