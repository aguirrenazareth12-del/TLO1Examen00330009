package com.example.tl01examen0033;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "contactos.db";
    private static final int DATABASE_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE contactos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "pais TEXT," +
                "nombre TEXT," +
                "telefono TEXT," +
                "nota TEXT," +
                "imagen BLOB)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS contactos");
        onCreate(db);
    }

    public boolean insertarContacto(Contacto contacto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("pais", contacto.getPais());
        values.put("nombre", contacto.getNombre());
        values.put("telefono", contacto.getTelefono());
        values.put("nota", contacto.getNota());
        values.put("imagen", contacto.getImagen());

        long result = db.insert("contactos", null, values);
        return result != -1;
    }

    public ArrayList<Contacto> obtenerContactos() {
        ArrayList<Contacto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM contactos", null);

        if (cursor.moveToFirst()) {
            do {
                Contacto c = new Contacto();
                c.setId(cursor.getInt(0));
                c.setPais(cursor.getString(1));
                c.setNombre(cursor.getString(2));
                c.setTelefono(cursor.getString(3));
                c.setNota(cursor.getString(4));
                c.setImagen(cursor.getBlob(5));

                lista.add(c);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return lista;
    }

    public void eliminarContacto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("contactos", "id=?", new String[]{String.valueOf(id)});
    }
}
