package com.stockhost.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.stockhost.app.R;
import com.stockhost.app.api.ApiCallback;
import com.stockhost.app.api.ApiClient;
import com.stockhost.app.databinding.ActivityListaBinding;
import com.stockhost.app.model.Proveedor;
import com.stockhost.app.util.SessionManager;
import com.stockhost.app.util.TextoCambiado;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Listado de proveedores del local. Reutiliza el layout de listado de productos. */
public class ProveedoresActivity extends AppCompatActivity {

    private ActivityListaBinding b;
    private ListaAdapter adapter;
    private List<Proveedor> proveedores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityListaBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.proveedores);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        adapter = new ListaAdapter(this::abrirProveedor);
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        b.swipe.setOnRefreshListener(this::cargar);
        b.editBuscar.addTextChangedListener(new TextoCambiado() {
            @Override
            public void alCambiar(String texto) {
                mostrar();
            }
        });

        b.fab.setVisibility(new SessionManager(this).puedeEditar() ? View.VISIBLE : View.GONE);
        b.fab.setOnClickListener(v -> abrirProveedor(-1));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        b.swipe.setRefreshing(true);
        ApiClient.get(this).proveedores().enqueue(new ApiCallback<List<Proveedor>>(this) {
            @Override
            protected void onExito(List<Proveedor> datos) {
                proveedores = datos != null ? datos : new ArrayList<>();
                mostrar();
            }

            @Override
            protected void onFin() {
                b.swipe.setRefreshing(false);
            }
        });
    }

    private void mostrar() {
        String filtro = b.editBuscar.getText() == null ? "" : b.editBuscar.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<ItemLista> items = new ArrayList<>();
        for (Proveedor p : proveedores) {
            if (!filtro.isEmpty() && !p.getNombre().toLowerCase(Locale.ROOT).contains(filtro)) continue;

            StringBuilder sub = new StringBuilder();
            if (p.getPersonaContacto() != null) sub.append(p.getPersonaContacto());
            if (p.getTelefono() != null) {
                if (sub.length() > 0) sub.append(" · ");
                sub.append(p.getTelefono());
            }
            if (p.getEmail() != null) {
                if (sub.length() > 0) sub.append(" · ");
                sub.append(p.getEmail());
            }
            items.add(new ItemLista(p.getId(), p.getNombre(), sub.toString(), p.getCif()));
        }
        adapter.setItems(items);

        if (items.isEmpty()) {
            b.textoVacio.setText(proveedores.isEmpty() ? R.string.sin_proveedores : R.string.sin_resultados);
            b.textoVacio.setVisibility(View.VISIBLE);
        } else {
            b.textoVacio.setVisibility(View.GONE);
        }
    }

    private void abrirProveedor(long id) {
        Intent i = new Intent(this, ProveedorFormActivity.class);
        i.putExtra(ProveedorFormActivity.EXTRA_ID, id);
        startActivity(i);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
