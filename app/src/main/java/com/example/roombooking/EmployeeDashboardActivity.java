package com.example.roombooking;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.widget.Button;
import android.widget.Toast;
import java.util.Calendar;
import java.util.Locale;
import android.widget.TextView;

public class EmployeeDashboardActivity extends AppCompatActivity {
    private boolean dateSelected = false;
    private int startMinutes = -1;
    private int endMinutes = -1;
    // Add above onCreate().
    private String selectedDate;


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
        View roomResults = findViewById(R.id.roomResults);



        Button dateButton = findViewById(R.id.btnDate);
        Button startButton = findViewById(R.id.btnStartTime);
        Button endButton = findViewById(R.id.btnEndTime);

        dateButton.setOnClickListener(view -> {
            Calendar today = Calendar.getInstance();

            new DatePickerDialog(this, (picker, year, month, day) -> {
                dateSelected = true;
                selectedDate = String.format(Locale.ROOT, "%04d-%02d-%02d",
                        year, month + 1, day);

                dateButton.setText(String.format(Locale.getDefault(),
                        "%02d/%02d/%04d", day, month + 1, year));
                roomResults.setVisibility(View.GONE);
            }, today.get(Calendar.YEAR), today.get(Calendar.MONTH),
                    today.get(Calendar.DAY_OF_MONTH)).show();
        });

        startButton.setOnClickListener(view ->
                new TimePickerDialog(this, (picker, hour, minute) -> {
                    startMinutes = hour * 60 + minute;
                    startButton.setText(String.format(Locale.getDefault(),
                            "Start: %02d:%02d", hour, minute));
                    roomResults.setVisibility(View.GONE);
                }, 9, 0, true).show());

        endButton.setOnClickListener(view ->
                new TimePickerDialog(this, (picker, hour, minute) -> {
                    endMinutes = hour * 60 + minute;
                    endButton.setText(String.format(Locale.getDefault(),
                            "End: %02d:%02d", hour, minute));
                    roomResults.setVisibility(View.GONE);
                }, 10, 0, true).show());

        findViewById(R.id.btnCheckAvailability).setOnClickListener(view -> {
            if (!dateSelected || startMinutes < 0 || endMinutes < 0) {
                Toast.makeText(this, "Select a date, start time and end time.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (endMinutes <= startMinutes) {
                Toast.makeText(this, "End time must be after start time.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            roomResults.setVisibility(View.VISIBLE);
        });


        TextView pendingBooking = findViewById(R.id.tvPendingBooking);

        findViewById(R.id.btnRequestRoom2).setOnClickListener(view -> {
            String details = String.format(Locale.getDefault(),
                    "Meeting Room 2\n%s · %02d:%02d–%02d:%02d\nPending",
                    selectedDate,
                    startMinutes / 60, startMinutes % 60,
                    endMinutes / 60, endMinutes % 60);

            pendingBooking.setText(details);
            pendingBooking.setVisibility(View.VISIBLE);


            findViewById(R.id.btnMyBookings).performClick();
        });


        TextView bookingStatus = findViewById(R.id.tvConfirmedBookingStatus);
        View cancelButton = findViewById(R.id.btnRequestCancellation);

        cancelButton.setOnClickListener(view ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Request cancellation?")
                        .setMessage("Send a cancellation request for Meeting Room 1?")
                        .setNegativeButton("Keep booking", null)
                        .setPositiveButton("Send request", (dialog, which) -> {
                            bookingStatus.setText("Cancellation requested");
                            cancelButton.setEnabled(false);
                        })
                        .show());
    }

}