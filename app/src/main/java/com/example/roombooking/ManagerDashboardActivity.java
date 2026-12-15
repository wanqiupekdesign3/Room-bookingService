package com.example.roombooking;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class ManagerDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.managerdashboardactivity);

        View roomsPanel = findViewById(R.id.panelManagerRooms);
        View bookingsPanel = findViewById(R.id.panelManagerBookings);
        View requestsPanel = findViewById(R.id.panelManagerRequests);

        findViewById(R.id.btnManagerBookings).setOnClickListener(view -> {
            roomsPanel.setVisibility(View.GONE);
            bookingsPanel.setVisibility(View.VISIBLE);
            requestsPanel.setVisibility(View.GONE);
        });
        findViewById(R.id.btnManagerRooms).setOnClickListener(view -> {
            roomsPanel.setVisibility(View.VISIBLE);
            bookingsPanel.setVisibility(View.GONE);
            requestsPanel.setVisibility(View.GONE);
        });
        findViewById(R.id.btnManagerRequests).setOnClickListener(view -> {
            roomsPanel.setVisibility(View.GONE);
            bookingsPanel.setVisibility(View.GONE);
            requestsPanel.setVisibility(View.VISIBLE);
        });
    }
}
