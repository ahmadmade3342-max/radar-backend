package com.campus.radarapp.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.DecisionRequest;
import com.campus.radarapp.data.model.JoinRequestResponse;
import com.campus.radarapp.data.model.SlotResponse;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.FragmentRequestsBinding;
import com.campus.radarapp.util.DateUtil;
import com.campus.radarapp.util.UiUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Demandes reçues sur MES créneaux. Le backend n'a pas d'endpoint "toutes mes demandes" :
 * on charge /api/slots, on garde ceux dont authorId == moi, puis on interroge chacun.
 */
public class RequestsFragment extends Fragment {

    private FragmentRequestsBinding b;
    private RequestAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentRequestsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new RequestAdapter(this::decide);
        b.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recycler.setAdapter(adapter);
        b.swipe.setOnRefreshListener(this::load);
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        UiUtil.setError(b.textError, null);
        b.swipe.setRefreshing(true);
        final String myId = RadarApp.session().getUserId();
        RadarApp.api().slots().enqueue(new ApiCallback<List<SlotResponse>>(getViewLifecycleOwner()) {
            @Override
            public void onSuccess(List<SlotResponse> body) {
                List<SlotResponse> mine = new ArrayList<>();
                if (body != null) {
                    for (SlotResponse s : body) {
                        if (s.authorId != null && s.authorId.equals(myId)) mine.add(s);
                    }
                }
                loadRequests(mine);
            }

            @Override
            public void onError(int code, String message) {
                b.swipe.setRefreshing(false);
                UiUtil.setError(b.textError, message);
            }
        });
    }

    private void loadRequests(List<SlotResponse> mine) {
        if (mine.isEmpty()) {
            show(new ArrayList<>());
            return;
        }
        final List<RequestAdapter.Row> rows = new ArrayList<>();
        final int[] remaining = {mine.size()};
        for (SlotResponse slot : mine) {
            RadarApp.api().joinRequests(slot.id)
                    .enqueue(new ApiCallback<List<JoinRequestResponse>>(getViewLifecycleOwner()) {
                        @Override
                        public void onSuccess(List<JoinRequestResponse> body) {
                            if (body != null) {
                                for (JoinRequestResponse r : body) {
                                    rows.add(new RequestAdapter.Row(r, slot.subject));
                                }
                            }
                            done();
                        }

                        @Override
                        public void onError(int code, String message) {
                            done(); // un créneau en erreur ne bloque pas les autres
                        }

                        private void done() {
                            if (--remaining[0] == 0) show(rows);
                        }
                    });
        }
    }

    private void show(List<RequestAdapter.Row> rows) {
        // En attente d'abord, puis les plus récentes
        Collections.sort(rows, (x, y) -> {
            boolean px = "PENDING".equals(x.request.status);
            boolean py = "PENDING".equals(y.request.status);
            if (px != py) return px ? -1 : 1;
            return Long.compare(DateUtil.epoch(y.request.createdAt), DateUtil.epoch(x.request.createdAt));
        });
        b.swipe.setRefreshing(false);
        adapter.setRows(rows);
        UiUtil.show(b.textEmpty, rows.isEmpty());
    }

    private void decide(JoinRequestResponse r, boolean accept) {
        RadarApp.api().decide(r.id, new DecisionRequest(accept ? "ACCEPT" : "DECLINE"))
                .enqueue(new ApiCallback<JoinRequestResponse>(getViewLifecycleOwner()) {
                    @Override
                    public void onSuccess(JoinRequestResponse body) {
                        load();
                    }

                    @Override
                    public void onError(int code, String message) {
                        UiUtil.toast(requireContext(), message);
                        load();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
