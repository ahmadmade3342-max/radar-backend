package com.campus.radarapp.ui.main;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.campus.radarapp.R;
import com.campus.radarapp.databinding.ActivityMainBinding;
import com.campus.radarapp.ui.BaseActivity;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        applyInsets(b.getRoot());

        b.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_slots) f = new SlotListFragment();
            else if (id == R.id.nav_requests) f = new RequestsFragment();
            else f = new ProfileFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, f)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            b.bottomNav.setSelectedItemId(R.id.nav_slots);
        }
    }
}
