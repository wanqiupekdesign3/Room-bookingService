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
import android.content.ContentValues;
import android.database.Cursor;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import java.util.ArrayList;



public class EmployeeDashboardActivity extends AppCompatActivity {
    private boolean dateSelected = false;
    private int startMinutes = -1;
    private int endMinutes = -1;
    private String selectedDate;
    private long displayedDraftId = -1; private String displayedDraftStart;
    private static class RoomChoice {
        final String id;
        final String name;

        RoomChoice(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }


    private long displayedBookingId = -1;
    private int displayedBookingStart = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {



        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);
        BookingDbHelper dbHelper = new BookingDbHelper(getApplicationContext());
        View findRoomPanel = findViewById(R.id.panelFindRoom);
        View myBookingsPanel = findViewById(R.id.panelMyBookings);
        Spinner roomChoice = findViewById(R.id.spRoomChoice);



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

            String date = selectedDate;
            int start = startMinutes;
            int end = endMinutes;

            roomResults.setVisibility(View.GONE);



            new Thread(() -> {
                ArrayList<RoomChoice> availableRooms = new ArrayList<>();

                try (Cursor rooms = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT r.room_id, r.room_name FROM rooms r "
                                + "WHERE NOT EXISTS (SELECT 1 FROM bookings b "
                                + "WHERE b.room_id = r.room_id AND b.booking_date = ? "
                                + "AND b.status = 'CONFIRMED' "
                                + "AND b.start_minutes < ? AND b.end_minutes > ?) "
                                + "ORDER BY r.room_id",
                        new String[]{date, String.valueOf(end), String.valueOf(start)})) {
                    while (rooms.moveToNext()) {
                        availableRooms.add(new RoomChoice(rooms.getString(0), rooms.getString(1)));
                    }
                }

                runOnUiThread(() -> {
                    if (!date.equals(selectedDate) || start != startMinutes || end != endMinutes) {
                        return;
                    }

                    if (availableRooms.isEmpty()) {
                        Toast.makeText(this, "No rooms available for this slot.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    ArrayAdapter<RoomChoice> adapter = new ArrayAdapter<>(
                            this, android.R.layout.simple_spinner_item, availableRooms);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    roomChoice.setAdapter(adapter);
                    roomResults.setVisibility(View.VISIBLE);
                });
            }).start();
        });





        TextView pendingBooking = findViewById(R.id.tvPendingBooking);

        findViewById(R.id.btnRequestRoom2).setOnClickListener(view -> {
            if (selectedDate == null || startMinutes < 0 || endMinutes <= startMinutes) {
                Toast.makeText(this, "Select a date and a valid time range.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            RoomChoice chosenRoom = (RoomChoice) roomChoice.getSelectedItem();
            if (chosenRoom == null) {
                return;
            }

            ContentValues request = new ContentValues();
            request.put("room_id", chosenRoom.id);
            request.put("booking_date", selectedDate);
            request.put("start_minutes", startMinutes);
            request.put("end_minutes", endMinutes);
            request.put("status", "PENDING");

            String details = String.format(Locale.getDefault(),
                    "Meeting Room 2\n%s · %02d:%02d–%02d:%02d\nPending",
                    selectedDate, startMinutes / 60, startMinutes % 60,
                    endMinutes / 60, endMinutes % 60);

            view.setEnabled(false);
            new Thread(() -> {
                long id = dbHelper.getWritableDatabase().insert("bookings", null, request);

                runOnUiThread(() -> {
                    view.setEnabled(true);
                    if (id == -1) {
                        Toast.makeText(this, "Could not save request.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    pendingBooking.setText(details);
                    pendingBooking.setVisibility(View.VISIBLE);
                    findViewById(R.id.btnMyBookings).performClick();
                });
            }).start();
        });




        TextView latestDraft = findViewById(R.id.tvLatestDraft);

        findViewById(R.id.btnMyBookings).setOnClickListener(view -> {
            findRoomPanel.setVisibility(View.GONE);
            myBookingsPanel.setVisibility(View.VISIBLE);

            new Thread(() -> {
                String summary = "No saved draft";
                long draftId = -1;String draftStart = null;

                try (Cursor draft = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT room_name, start_time, end_time, id "
                                + "FROM booking_drafts ORDER BY id DESC LIMIT 1",
                        null)) {
                    if (draft.moveToFirst()) {
                        summary = "Saved draft\n" + draft.getString(0)
                                + "\nStart: " + draft.getString(1)
                                + "\nEnd: " + draft.getString(2);
                        draftId = draft.getLong(3);
                        draftStart = draft.getString(1);
                    }
                }

                String displayText = summary;
                long loadedDraftId = draftId;
                String loadedDraftStart = draftStart;

                String bookingSummary = null;

                try (Cursor booking = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT r.room_name, b.booking_date, b.start_minutes, "
                                + "b.end_minutes, b.status "
                                + "FROM bookings b JOIN rooms r ON r.room_id = b.room_id "
                                + "ORDER BY b.id DESC LIMIT 1",
                        null)) {
                    if (booking.moveToFirst()) {
                        int start = booking.getInt(2);
                        int end = booking.getInt(3);

                        bookingSummary = String.format(Locale.getDefault(),
                                "%s\n%s · %02d:%02d–%02d:%02d\n%s",
                                booking.getString(0), booking.getString(1),
                                start / 60, start % 60, end / 60, end % 60,
                                booking.getString(4));
                    }
                }

                String latestBookingText = bookingSummary;

                runOnUiThread(() -> {
                    displayedDraftId = loadedDraftId;
                    displayedDraftStart = loadedDraftStart;
                    latestDraft.setText(displayText);
                    findViewById(R.id.btnDiscardDraft).setEnabled(loadedDraftId != -1);
                    findViewById(R.id.btnEditDraft).setEnabled(loadedDraftId != -1);
                    pendingBooking.setText(latestBookingText);
                    pendingBooking.setVisibility(
                            latestBookingText == null ? View.GONE : View.VISIBLE);
                });
            }).start();
        });




        findViewById(R.id.btnSaveDraft).setOnClickListener(view -> {
            if (selectedDate == null || startMinutes < 0 || endMinutes <= startMinutes) {
                Toast.makeText(this, "Select a date and a valid time range.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            RoomChoice chosenRoom = (RoomChoice) roomChoice.getSelectedItem();
            if (chosenRoom == null) {
                return;
            }

            ContentValues draft = new ContentValues();
            draft.put("room_name", chosenRoom.name);
            draft.put("start_time", String.format(Locale.ROOT, "%s %02d:%02d",
                    selectedDate, startMinutes / 60, startMinutes % 60));
            draft.put("end_time", String.format(Locale.ROOT, "%s %02d:%02d",
                    selectedDate, endMinutes / 60, endMinutes % 60));

            new Thread(() -> {
                long id = dbHelper.getWritableDatabase()
                        .insert("booking_drafts", null, draft);

                runOnUiThread(() -> {
                    if (id == -1) {
                        Toast.makeText(this, "Could not save draft", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    findViewById(R.id.btnMyBookings).performClick();
                });
            }).start();
        });





            findViewById(R.id.btnDiscardDraft).setOnClickListener(view -> {
                long draftId = displayedDraftId;
                if (draftId == -1) {
                    return;
                }

                view.setEnabled(false);
                new Thread(() -> {
                    dbHelper.getWritableDatabase().delete(
                            "booking_drafts", "id = ?", new String[]{String.valueOf(draftId)});

                    runOnUiThread(() -> findViewById(R.id.btnMyBookings).performClick());
                }).start();
            });




        findViewById(R.id.btnEditDraft).setOnClickListener(view -> {
            long draftId = displayedDraftId;
            String savedStart = displayedDraftStart;
            if (draftId == -1 || savedStart == null) {
                return;
            }
            String date = savedStart.substring(0, 10);
            int startHour = Integer.parseInt(savedStart.substring(11, 13));
            int startMinute = Integer.parseInt(savedStart.substring(14, 16));

            new TimePickerDialog(this, (picker, hour, minute) -> {
                if (hour * 60 + minute <= startHour * 60 + startMinute) {
                    Toast.makeText(this, "End time must be after start time.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                ContentValues changes = new ContentValues();
                changes.put("end_time", String.format(Locale.ROOT,
                        "%s %02d:%02d", date, hour, minute));

                new Thread(() -> {
                    int updated = dbHelper.getWritableDatabase().update(
                            "booking_drafts", changes, "id = ?",
                            new String[]{String.valueOf(draftId)});

                    runOnUiThread(() -> {
                        Toast.makeText(this, updated == 1 ? "Draft updated" : "Draft not found",
                                Toast.LENGTH_SHORT).show();
                        findViewById(R.id.btnMyBookings).performClick();
                    });
                }).start();
            }, startHour, startMinute, true).show();
        });

    }

}