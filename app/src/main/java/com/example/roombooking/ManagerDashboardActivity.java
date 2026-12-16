package com.example.roombooking;
import android.widget.TextView;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;




public class ManagerDashboardActivity extends AppCompatActivity {
    private boolean room2Approved;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.managerdashboardactivity);
        BookingDbHelper dbHelper = new BookingDbHelper(getApplicationContext());
        new Thread(() -> dbHelper.getWritableDatabase()).start();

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
        TextView requestStatus = findViewById(R.id.tvManagerRequestStatus);
        View approveButton = findViewById(R.id.btnApproveRequest);
        View rejectButton = findViewById(R.id.btnRejectRequest);

        approveButton.setOnClickListener(view -> {
            requestStatus.append("\nDecision: Approved");
            approveButton.setEnabled(false);
            rejectButton.setEnabled(false);
            TextView roomStatuses = findViewById(R.id.tvManagerRoomStatuses);

            String updatedStatuses = roomStatuses.getText().toString()
                    .replace("Meeting Room 2 — Vacant", "Meeting Room 2 — Booked");

            roomStatuses.setText(updatedStatuses);
            findViewById(R.id.btnRequestRoom2).setEnabled(false);
            room2Approved = true;
        });

        rejectButton.setOnClickListener(view -> {
            requestStatus.append("\nDecision: Rejected");
            approveButton.setEnabled(false);
            rejectButton.setEnabled(false);
        });

        View roomResults = findViewById(R.id.roomResults);

        TextView roomStatuses = findViewById(R.id.tvManagerRoomStatuses);

        findViewById(R.id.btnCheckAvailability).setOnClickListener(view -> {
            boolean room2Booked = room2Approved;

            new Thread(() -> {
                StringBuilder results = new StringBuilder();

                try (Cursor rooms = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT room_id, room_name FROM rooms ORDER BY room_id", null)) {
                    while (rooms.moveToNext()) {
                        String id = rooms.getString(0);
                        String name = rooms.getString(1);
                        boolean booked = id.equals("MR1") || id.equals("MR4")
                                || (id.equals("MR2") && room2Booked);

                        if (results.length() > 0) {
                            results.append('\n');
                        }
                        results.append(name).append(booked ? " — Booked" : " — Vacant");
                    }
                }

                runOnUiThread(() -> {
                    roomStatuses.setText(results.toString());
                    roomResults.setVisibility(View.VISIBLE);
                });
            }).start();
        });
    }
}
