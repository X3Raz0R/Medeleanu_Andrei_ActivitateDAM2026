package com.example.lab5;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MagazinDAO {

    @Insert
    long insertMagazin(Magazin magazin);

    @Query("SELECT * FROM Magazin")
    List<Magazin> getAllMagazine();

    @Query("SELECT * FROM Magazin WHERE nume = :nume LIMIT 1")
    Magazin getMagazinByNume(String nume);

    @Update
    void update(Magazin magazin);

    @Delete
    void delete(Magazin magazin);
}
