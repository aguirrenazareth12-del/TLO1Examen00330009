package com.example.tl01examen0033;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class ListaContactosActivity extends AppCompatActivity {

    private ListView listViewContactos;
    private Button btnEliminar, btnCompartir, btnVerImagen, btnActualizar, btnAtras;
    private EditText etBuscar;

    private ArrayList<Contacto> contactos;
    private ArrayList<Contacto> contactosFiltrados;
    private ArrayAdapter<String> adapter;

    private DBHelper dbHelper;

    private Contacto contactoSeleccionado;

    private static final int REQUEST_CALL_PERMISSION = 500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_contactos);

        listViewContactos = findViewById(R.id.listViewContactos);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnCompartir = findViewById(R.id.btnCompartir);
        btnVerImagen = findViewById(R.id.btnVerImagen);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnAtras = findViewById(R.id.btnAtras);
        etBuscar = findViewById(R.id.etBuscar);

        dbHelper = new DBHelper(this);

        cargarContactos();

        listViewContactos.setOnItemClickListener((parent, view, position, id) -> {

            contactoSeleccionado = contactosFiltrados.get(position);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Acción");
            builder.setMessage("¿Desea llamar a " + contactoSeleccionado.getNombre() + "?");

            builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());

            builder.setPositiveButton("Yes", (dialog, which) -> {
                realizarLlamada(contactoSeleccionado.getPais() + contactoSeleccionado.getTelefono());
            });

            builder.show();
        });

        btnEliminar.setOnClickListener(v -> {
            if (contactoSeleccionado != null) {
                dbHelper.eliminarContacto(contactoSeleccionado.getId());
                cargarContactos();
                Toast.makeText(this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Seleccione un contacto", Toast.LENGTH_SHORT).show();
            }
        });

        btnCompartir.setOnClickListener(v -> {
            if (contactoSeleccionado != null) {

                String info = "Nombre: " + contactoSeleccionado.getNombre() +
                        "\nTeléfono: " + contactoSeleccionado.getPais() + contactoSeleccionado.getTelefono() +
                        "\nNota: " + contactoSeleccionado.getNota();

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, info);
                startActivity(Intent.createChooser(intent, "Compartir contacto"));

            } else {
                Toast.makeText(this, "Seleccione un contacto", Toast.LENGTH_SHORT).show();
            }
        });

        btnVerImagen.setOnClickListener(v -> {
            if (contactoSeleccionado != null) {

                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(contactoSeleccionado.getNombre());
                builder.setMessage("Nota: " + contactoSeleccionado.getNota());

                ImageView imageView = new ImageView(this);
                byte[] imagenBytes = contactoSeleccionado.getImagen();
                if (imagenBytes != null) {
                    imageView.setImageBitmap(
                            android.graphics.BitmapFactory.decodeByteArray(imagenBytes, 0, imagenBytes.length)
                    );
                }

                builder.setView(imageView);
                builder.setPositiveButton("Cerrar", null);
                builder.show();

            } else {
                Toast.makeText(this, "Seleccione un contacto", Toast.LENGTH_SHORT).show();
            }
        });

        btnActualizar.setOnClickListener(v -> {
            if (contactoSeleccionado != null) {
                Toast.makeText(this, "Función actualizar aquí", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Seleccione un contacto", Toast.LENGTH_SHORT).show();
            }
        });

        btnAtras.setOnClickListener(v -> finish());

        etBuscar.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void realizarLlamada(String numero) {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    REQUEST_CALL_PERMISSION);

        } else {

            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + numero));
            startActivity(intent);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso concedido. Seleccione nuevamente.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permiso para llamar denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cargarContactos() {

        contactos = dbHelper.obtenerContactos();
        contactosFiltrados = new ArrayList<>(contactos);

        ArrayList<String> nombres = new ArrayList<>();
        for (Contacto c : contactosFiltrados) {
            nombres.add(c.getNombre() + " | " + c.getPais() + c.getTelefono());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nombres);
        listViewContactos.setAdapter(adapter);
    }

    private void filtrar(String texto) {

        contactosFiltrados.clear();

        for (Contacto c : contactos) {
            if (c.getNombre().toLowerCase().contains(texto.toLowerCase())) {
                contactosFiltrados.add(c);
            }
        }

        ArrayList<String> nombres = new ArrayList<>();
        for (Contacto c : contactosFiltrados) {
            nombres.add(c.getNombre() + " | " + c.getPais() + c.getTelefono());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nombres);
        listViewContactos.setAdapter(adapter);
    }
}