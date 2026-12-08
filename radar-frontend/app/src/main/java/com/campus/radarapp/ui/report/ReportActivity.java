package com.campus.radarapp.ui.report;

import android.os.Bundle;

import com.campus.radarapp.R;
import com.campus.radarapp.RadarApp;
import com.campus.radarapp.data.model.ReportRequest;
import com.campus.radarapp.data.network.ApiCallback;
import com.campus.radarapp.databinding.ActivityReportBinding;
import com.campus.radarapp.ui.BaseActivity;
import com.campus.radarapp.util.UiUtil;

public class ReportActivity extends BaseActivity {

    public static final String EXTRA_USER_ID = "targetUserId";
    public static final String EXTRA_SLOT_ID = "targetSlotId";

    private ActivityReportBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityReportBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());
        b.btnBack.setOnClickListener(v -> finish());
        b.btnSend.setOnClickListener(v -> send());
    }

    private String reason() {
        int id = b.radioGroup.getCheckedRadioButtonId();
        if (id == R.id.radio_fake_profile) return "FAKE_PROFILE";
        if (id == R.id.radio_spam) return "SPAM";
        if (id == R.id.radio_other) return "OTHER";
        return "INAPPROPRIATE";
    }

    private void send() {
        String comment = String.valueOf(b.inputComment.getText()).trim();
        ReportRequest body = new ReportRequest(
                getIntent().getStringExtra(EXTRA_USER_ID),
                getIntent().getStringExtra(EXTRA_SLOT_ID),
                reason(),
                comment.isEmpty() ? null : comment);
        UiUtil.show(b.progress, true);
        b.btnSend.setEnabled(false);
        RadarApp.api().report(body).enqueue(new ApiCallback<Void>(this) {
            @Override
            public void onSuccess(Void r) {
                UiUtil.toast(ReportActivity.this, "Signalement envoyé. Merci.");
                finish();
            }

            @Override
            public void onError(int code, String message) {
                UiUtil.show(b.progress, false);
                b.btnSend.setEnabled(true);
                UiUtil.setError(b.textError, message);
            }
        });
    }
}
