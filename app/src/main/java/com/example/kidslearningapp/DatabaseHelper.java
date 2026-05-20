package com.example.kidslearningapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME =
            "KidsDB";

    public static final String TABLE_NAME =
            "favorites";

    public static final String COL_1 =
            "ID";

    public static final String COL_2 =
            "ANIMAL";

    public DatabaseHelper(Context context) {

        super(context,
                DATABASE_NAME,
                null,
                1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE " + TABLE_NAME +
                        "(ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ANIMAL TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);

        onCreate(db);
    }

    // INSERT FAVORITE
    public boolean insertAnimal(String animal) {

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues contentValues =
                new ContentValues();

        contentValues.put(COL_2, animal);

        long result =
                db.insert(TABLE_NAME,
                        null,
                        contentValues);

        return result != -1;
    }

    // GET FAVORITES
    public Cursor getAllAnimals() {

        SQLiteDatabase db =
                this.getWritableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME,
                null);
    }
}