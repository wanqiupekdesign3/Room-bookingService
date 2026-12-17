package com.example.roombooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ManagerDashboardActivity extends AppCompatActivity {
    private long displayedRequestId = -1;
    private String selectedDate;
    private int startMinutes = -1;
    private int endMinutes = -1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        setContentView(R.layout.managerdashboardactivity);
        View roomResults = findViewById(R.id.roomResults);
        TextView roomStatuses = findViewById(R.id.tvManagerRoomStatuses);
        BookingDbHelper dbHelper = new BookingDbHelper(getApplicationContext());

        new Thread(() -> dbHelper.getWritableDatabase()).start();

        LinearLayout bookingList = findViewById(R.id.managerBookingList);
        View roomsPanel = findViewById(R.id.panelManagerRooms);
        View bookingsPanel = findViewById(R.id.panelManagerBookings);
        View requestsPanel = findViewById(R.id.panelManagerRequests);
        loadManagerBookings(dbHelper, bookingList);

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

        Button dateButton = findViewById(R.id.btnDate);
        Button startButton = findViewById(R.id.btnStartTime);
        Button endButton = findViewById(R.id.btnEndTime);

        dateButton.setOnClickListener(view -> {
            Calendar today = Calendar.getInstance();

            new DatePickerDialog(this, (picker, year, month, day) -> {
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
            if (selectedDate == null || startMinutes < 0 || endMinutes <= startMinutes) {
                Toast.makeText(this, "Choose a date and a valid time range.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String date = selectedDate;
            int start = startMinutes;
            int end = endMinutes;
            roomResults.setVisibility(View.GONE);

            new Thread(() -> {
                StringBuilder results = new StringBuilder(String.format(Locale.ROOT,
                        "%s · %02d:%02d–%02d:%02d",
                        date, start / 60, start % 60, end / 60, end % 60));

                try (Cursor rooms = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT r.room_name, EXISTS ("
                                + "SELECT 1 FROM bookings b "
                                + "WHERE b.room_id = r.room_id AND b.booking_date = ? "
                                + "AND b.status = 'CONFIRMED' "
                                + "AND b.start_minutes < ? AND b.end_minutes > ?"
                                + ") FROM rooms r ORDER BY r.room_id",
                        new String[]{date, String.valueOf(end), String.valueOf(start)})) {
                    while (rooms.moveToNext()) {
                        results.append('\n').append(rooms.getString(0))
                                .append(rooms.getInt(1) == 1 ? " — Booked" : " — Vacant");
                    }
                }

                runOnUiThread(() -> {
                    if (date.equals(selectedDate) && start == startMinutes && end == endMinutes) {
                        roomStatuses.setText(results.toString());
                        roomResults.setVisibility(View.VISIBLE);
                    }
                });
            }).start();
        });


        TextView requestStatus = findViewById(R.id.tvManagerRequestStatus);
        View approveButton = findViewById(R.id.btnApproveRequest);
        View rejectButton = findViewById(R.id.btnRejectRequest);

        View.OnClickListener decideRequest = button -> {
            long requestId = displayedRequestId;
            if (requestId == -1) {
                return;
            }

            boolean approving = button == approveButton;
            approveButton.setEnabled(false);
            rejectButton.setEnabled(false);

            new Thread(() -> {
                ContentValues changes = new ContentValues();
                changes.put("status", approving ? "CONFIRMED" : "REJECTED");

                String condition = "id = ? AND status = 'PENDING'";

                if (approving) {
                    condition += " AND NOT EXISTS ("
                            + "SELECT 1 FROM bookings AS existing "
                            + "WHERE existing.status = 'CONFIRMED' "
                            + "AND existing.room_id = bookings.room_id "
                            + "AND existing.booking_date = bookings.booking_date "
                            + "AND existing.start_minutes < bookings.end_minutes "
                            + "AND existing.end_minutes > bookings.start_minutes)";
                }

                int updated = dbHelper.getWritableDatabase().update(
                        "bookings", changes, condition,
                        new String[]{String.valueOf(requestId)});

                runOnUiThread(() -> {
                    if (displayedRequestId != requestId) {
                        return;
                    }

                    if (updated == 0) {
                        Toast.makeText(this, "Slot is already booked or request was already handled.",
                                Toast.LENGTH_SHORT).show();
                        approveButton.setEnabled(true);
                        rejectButton.setEnabled(true);
                        return;
                    }

                    displayedRequestId = -1;
                    requestStatus.setText("Request #" + requestId
                            + (approving ? " approved" : " rejected"));
                    approveButton.setVisibility(View.GONE);
                    rejectButton.setVisibility(View.GONE);
                });
            }).start();
        };

        approveButton.setOnClickListener(decideRequest);
        rejectButton.setOnClickListener(decideRequest);


        findViewById(R.id.btnManagerRequests).setOnClickListener(view -> {

            roomsPanel.setVisibility(View.GONE);
            bookingsPanel.setVisibility(View.GONE);
            requestsPanel.setVisibility(View.VISIBLE);

            requestStatus.setText("Loading requests…");
            approveButton.setVisibility(View.GONE);
            rejectButton.setVisibility(View.GONE);

            new Thread(() -> {
                String summary = "No pending requests";
                long requestId = -1;

                try (Cursor request = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT b.id, r.room_name, b.booking_date, "
                                + "b.start_minutes, b.end_minutes "
                                + "FROM bookings b JOIN rooms r ON r.room_id = b.room_id "
                                + "WHERE b.status = ? ORDER BY b.id LIMIT 1",
                        new String[]{"PENDING"})) {
                    if (request.moveToFirst()) {
                        requestId = request.getLong(0);
                        int start = request.getInt(3);
                        int end = request.getInt(4);
                        summary = String.format(Locale.getDefault(),
                                "Request #%d\n%s\n%s · %02d:%02d–%02d:%02d\nPending",
                                request.getLong(0), request.getString(1), request.getString(2),
                                start / 60, start % 60, end / 60, end % 60);
                    }
                }

                String displayText = summary;
                long loadedRequestId = requestId;
                runOnUiThread(() -> {
                    displayedRequestId = loadedRequestId;
                    requestStatus.setText(displayText);

                    int visibility = loadedRequestId == -1 ? View.GONE : View.VISIBLE;
                    approveButton.setVisibility(visibility);
                    rejectButton.setVisibility(visibility);
                    approveButton.setEnabled(true);
                    rejectButton.setEnabled(true);
                });
            }).start();
        });

    }
    private void loadManagerBookings(BookingDbHelper dbHelper, LinearLayout list) {
        list.removeAllViews();

        new Thread(() -> {
            ArrayList<BookingRow> bookings = new ArrayList<>();

            try (Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT b.id, r.room_name, b.booking_date, "
                            + "b.start_minutes, b.end_minutes "
                            + "FROM bookings b JOIN rooms r ON r.room_id = b.room_id "
                            + "WHERE b.status = ? "
                            + "ORDER BY b.booking_date, b.start_minutes, b.id",
                    new String[]{"CONFIRMED"})) {
                while (cursor.moveToNext()) {
                    int start = cursor.getInt(3);
                    int end = cursor.getInt(4);
                    String details = String.format(Locale.getDefault(),
                            "%s\n%s · %02d:%02d–%02d:%02d",
                            cursor.getString(1), cursor.getString(2),
                            start / 60, start % 60, end / 60, end % 60);

                    bookings.add(new BookingRow(cursor.getLong(0), details));
                }
            }

            runOnUiThread(() -> {
                list.removeAllViews();

                if (bookings.isEmpty()) {
                    TextView empty = new TextView(this);
                    empty.setText("No confirmed bookings");
                    list.addView(empty);
                    return;
                }

                for (BookingRow booking : bookings) {
                    TextView details = new TextView(this);
                    details.setText(booking.details);
                    list.addView(details);

                    Button cancel = new Button(this);
                    cancel.setText("Cancel booking");
                    cancel.setAllCaps(false);
                    list.addView(cancel);

                    cancel.setOnClickListener(view ->
                            new AlertDialog.Builder(this)
                                    .setTitle("Cancel booking?")
                                    .setMessage(booking.details)
                                    .setNegativeButton("Keep booking", null)
                                    .setPositiveButton("Cancel booking", (dialog, which) ->
                                            cancelManagerBooking(dbHelper, list, booking.id))
                                    .show());
                }
            });
        }).start();
    }

    private void cancelManagerBooking(
            BookingDbHelper dbHelper, LinearLayout list, long bookingId) {
        new Thread(() -> {
            ContentValues changes = new ContentValues();
            changes.put("status", "CANCELLED");

            int updated = dbHelper.getWritableDatabase().update(
                    "bookings", changes, "id = ? AND status = ?",
                    new String[]{String.valueOf(bookingId), "CONFIRMED"});

            runOnUiThread(() -> {
                Toast.makeText(this,
                        updated == 1 ? "Booking cancelled" : "Booking is no longer confirmed",
                        Toast.LENGTH_SHORT).show();
                loadManagerBookings(dbHelper, list);
            });
        }).start();
    }

    private static class BookingRow {
        final long id;
        final String details;

        BookingRow(long id, String details) {
            this.id = id;
            this.details = details;
        }
    }
}
