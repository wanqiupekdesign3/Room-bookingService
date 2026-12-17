package com.example.roombooking;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BookingDbHelper extends SQLiteOpenHelper {

    public BookingDbHelper(Context context) {
        super(context, "room_booking.db", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE booking_drafts ("
                + "id INTEGER PRIMARY KEY, "
                + "room_name TEXT NOT NULL, "
                + "start_time TEXT NOT NULL, "
                + "end_time TEXT NOT NULL)");

        createRooms(db);
        createBookings(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createRooms(db);
        }
        if (oldVersion < 3) {
            createBookings(db);
        }
    }

    private void createRooms(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE rooms ("
                + "room_id TEXT PRIMARY KEY, "
                + "room_name TEXT NOT NULL)");

        db.execSQL("INSERT INTO rooms (room_id, room_name) VALUES "
                + "('MR1', 'Meeting Room 1'), ('MR2', 'Meeting Room 2'), "
                + "('MR3', 'Meeting Room 3'), ('MR4', 'Meeting Room 4'), "
                + "('MR5', 'Meeting Room 5'), ('SR1', 'Seminar Room 1'), "
                + "('SR2', 'Seminar Room 2')");
    }

    private void createBookings(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bookings ("
                + "id INTEGER PRIMARY KEY, "
                + "room_id TEXT NOT NULL REFERENCES rooms(room_id), "
                + "booking_date TEXT NOT NULL, "
                + "start_minutes INTEGER NOT NULL, "
                + "end_minutes INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "CHECK (start_minutes >= 0 AND end_minutes < 1440 "
                + "AND end_minutes > start_minutes))");
    }
}