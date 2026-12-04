package com.example.controlstockhost;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class NuevoProductoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_nuevo_producto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        EditText editNombre = findViewById(R.id.editNombre);
        EditText editCategoria = findViewById(R.id.editCategoria);
        EditText editPrecio = findViewById(R.id.editPrecio);
        CheckBox checkPerecedero = findViewById(R.id.checkPerecedero);
        Button btnGuardar = findViewById(R.id.btnGuardar);

        btnGuardar.setOnClickListener(v -> {
            String nombre = editNombre.getText().toString().trim();
            String categoria = editCategoria.getText().toString().trim();
            String textoPrecio = editPrecio.getText().toString().trim().replace(',', '.');

            if (nombre.isEmpty()) {
                editNombre.setError("Escribe el nombre");
                return;
            }
            if (categoria.isEmpty()) {
                editCategoria.setError("Escribe la categoría");
                return;
            }

            double precio;
            try {
                precio = Double.parseDouble(textoPrecio);
            } catch (NumberFormatException e) {
                editPrecio.setError("Escribe un precio válido");
                return;
            }

            Producto nuevo = new Producto(nombre, categoria, precio, checkPerecedero.isChecked());
            Almacen.anadir(nuevo);

            Toast.makeText(this, "Producto guardado", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}