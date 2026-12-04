package com.stockhost.app.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.stockhost.app.R;
import com.stockhost.app.databinding.ActivityMenuBinding;
import com.stockhost.app.util.SessionManager;

/** Menú principal: muestra el usuario conectado y da acceso a cada módulo. */
public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMenuBinding b = ActivityMenuBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        SessionManager sesion = new SessionManager(this);
        b.textoSaludo.setText(getString(R.string.saludo, sesion.getNombre()));
        b.textoInfo.setText(getString(R.string.info_usuario, sesion.getRolLegible(), sesion.getLocal()));

        b.btnProductos.setOnClickListener(v -> startActivity(new Intent(this, ProductosActivity.class)));
        b.btnProveedores.setOnClickListener(v -> startActivity(new Intent(this, ProveedoresActivity.class)));
        b.btnCerrarSesion.setOnClickListener(v -> {
            sesion.cerrar();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
