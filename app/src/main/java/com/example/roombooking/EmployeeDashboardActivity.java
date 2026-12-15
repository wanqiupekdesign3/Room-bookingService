package com.example.roombooking;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;

public class EmployeeDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);
        View findRoomPanel = findViewById(R.id.panelFindRoom);
        View myBookingsPanel = findViewById(R.id.panelMyBookings);

        findViewById(R.id.btnFindRoom).setOnClickListener(view -> {
            findRoomPanel.setVisibility(View.VISIBLE);
            myBookingsPanel.setVisibility(View.GONE);
        });

        findViewById(R.id.btnMyBookings).setOnClickListener(view -> {
            findRoomPanel.setVisibility(View.GONE);
            myBookingsPanel.setVisibility(View.VISIBLE);
        });
    }
}