package com.example.lab5;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Magazin.class}, version = 1)
public abstract class MagazinDatabase extends RoomDatabase {
    public abstract MagazinDAO magazinDAO();
}
