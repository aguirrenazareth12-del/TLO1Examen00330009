package com.example.tl01examen0033;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    EditText etNombre, etTelefono, etNota;
    Spinner spinnerPais;
    ImageView imageView;
    Button btnSeleccionarImagen, btnGuardar, btnVerLista;

    byte[] imagenBytes = null;

    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNombre = findViewById(R.id.etNombre);
        etTelefono = findViewById(R.id.etTelefono);
        etNota = findViewById(R.id.etNota);

        spinnerPais = findViewById(R.id.spPais);

        imageView = findViewById(R.id.imgContacto);

        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVerLista = findViewById(R.id.btnVerLista);

        db = new DBHelper(this);

        String[] paises = {"Honduras (+504)", "Guatemala (+502)", "El Salvador (+503)", "México (+52)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, paises);
        spinnerPais.setAdapter(adapter);

        btnSeleccionarImagen.setOnClickListener(v -> verificarPermiso());
        btnGuardar.setOnClickListener(v -> guardarContacto());

        btnVerLista.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListaContactosActivity.class);
            startActivity(intent);
        });
    }

    private void verificarPermiso() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 100);
                return;
            }

        } else {

            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
                return;
            }
        }

        abrirGaleria();
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, 1);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                abrirGaleria();
            } else {
                Toast.makeText(this, "Permiso denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {

            try {
                Uri uri = data.getData();
                InputStream inputStream = getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                imageView.setImageBitmap(bitmap);

                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                imagenBytes = stream.toByteArray();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void guardarContacto() {

        String nombre = etNombre.getText().toString();
        String telefono = etTelefono.getText().toString();
        String nota = etNota.getText().toString();
        String pais = spinnerPais.getSelectedItem().toString();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!telefono.matches("[0-9]{8}")) {
            Toast.makeText(this, "Teléfono inválido (8 dígitos)", Toast.LENGTH_SHORT).show();
            return;
        }

        Contacto contacto = new Contacto(pais, nombre, telefono, nota, imagenBytes);

        if (db.insertarContacto(contacto)) {
            Toast.makeText(this, "Contacto guardado", Toast.LENGTH_SHORT).show();

            etNombre.setText("");
            etTelefono.setText("");
            etNota.setText("");
            imageView.setImageResource(android.R.color.transparent);
            imagenBytes = null;

        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}