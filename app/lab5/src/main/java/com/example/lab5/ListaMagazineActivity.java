package com.example.lab5;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.ArrayList;

public class ListaMagazineActivity extends AppCompatActivity {

    private ArrayList<Magazin> listaMagazine;
    private MagazinAdapter adapter;
    private int idModificat = 0;
    private MagazinDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lista_magazine);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ArrayList<Magazin> primita =
                getIntent().getParcelableArrayListExtra(MainActivity.LISTA_MAGAZINE);
        listaMagazine = primita != null ? primita : new ArrayList<>();

        database = Room.databaseBuilder(
                this,
                MagazinDatabase.class,
                "MagazinDatabase"
        ).allowMainThreadQueries().build();
        adaugaDinBazaDeDate();

        ListView lvMagazine = findViewById(R.id.lvMagazine);
        adapter = new MagazinAdapter(listaMagazine, this, R.layout.row_magazin);
        lvMagazine.setAdapter(adapter);

        EditText etCauta = findViewById(R.id.etCauta);
        Button btnCauta = findViewById(R.id.btnCauta);
        btnCauta.setOnClickListener(v -> {
            String nume = etCauta.getText().toString().trim();
            Magazin gasit = database.magazinDAO().getMagazinByNume(nume);
            String mesaj = gasit != null ? gasit.toString() : getString(R.string.magazin_negasit, nume);
            Toast.makeText(ListaMagazineActivity.this, mesaj, Toast.LENGTH_LONG).show();
        });

        ActivityResultLauncher<Intent> modificaLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Magazin modificat = result.getData().getParcelableExtra("MAGAZIN_EXTRA");
                        if (modificat != null) {
                            listaMagazine.set(idModificat, modificat);
                            adapter.notifyDataSetChanged();
                            trimiteListaInapoi();
                        }
                    }
                }
        );

        lvMagazine.setOnItemClickListener((parent, view, position, id) -> {
            idModificat = position;
            Intent intent = new Intent(ListaMagazineActivity.this, AddMagazinActivity.class);
            intent.putExtra("MAGAZIN_EXTRA", listaMagazine.get(position));
            modificaLauncher.launch(intent);
        });

        lvMagazine.setOnItemLongClickListener((parent, view, position, id) -> {
            Magazin sters = listaMagazine.remove(position);
            database.magazinDAO().delete(sters);
            adapter.notifyDataSetChanged();
            Toast.makeText(ListaMagazineActivity.this, getString(R.string.magazin_sters, sters.getNume()),
                    Toast.LENGTH_SHORT).show();
            trimiteListaInapoi();
            return true;
        });
    }

    // magazinele adaugate acum sunt si in lista primita, si in baza de date, deci le sarim dupa id
    private void adaugaDinBazaDeDate() {
        for (Magazin dinBaza : database.magazinDAO().getAllMagazine()) {
            boolean existaDeja = false;
            for (Magazin magazin : listaMagazine) {
                if (magazin.getId() == dinBaza.getId()) {
                    existaDeja = true;
                    break;
                }
            }
            if (!existaDeja) {
                listaMagazine.add(dinBaza);
            }
        }
    }

    private void trimiteListaInapoi() {
        Intent intent = new Intent();
        intent.putParcelableArrayListExtra(MainActivity.LISTA_MAGAZINE, listaMagazine);
        setResult(RESULT_OK, intent);
    }
}
