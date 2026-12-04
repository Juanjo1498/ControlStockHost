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
import com.stockhost.app.model.Producto;
import com.stockhost.app.util.Formato;
import com.stockhost.app.util.SessionManager;
import com.stockhost.app.util.TextoCambiado;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Listado del catálogo de productos con búsqueda por nombre o categoría. */
public class ProductosActivity extends AppCompatActivity {

    private ActivityListaBinding b;
    private ListaAdapter adapter;
    private List<Producto> productos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityListaBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.productos);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        adapter = new ListaAdapter(this::abrirProducto);
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        b.swipe.setOnRefreshListener(this::cargar);
        b.editBuscar.addTextChangedListener(new TextoCambiado() {
            @Override
            public void alCambiar(String texto) {
                mostrar();
            }
        });

        // El empleado solo consulta: no ve el botón de alta
        boolean puedeEditar = new SessionManager(this).puedeEditar();
        b.fab.setVisibility(puedeEditar ? View.VISIBLE : View.GONE);
        b.fab.setOnClickListener(v -> abrirProducto(-1));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();   // Se recarga al volver del formulario
    }

    private void cargar() {
        b.swipe.setRefreshing(true);
        ApiClient.get(this).productos().enqueue(new ApiCallback<List<Producto>>(this) {
            @Override
            protected void onExito(List<Producto> datos) {
                productos = datos != null ? datos : new ArrayList<>();
                mostrar();
            }

            @Override
            protected void onFin() {
                b.swipe.setRefreshing(false);
            }
        });
    }

    /** Aplica el filtro de búsqueda y actualiza la lista. */
    private void mostrar() {
        String filtro = b.editBuscar.getText() == null ? "" : b.editBuscar.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<ItemLista> items = new ArrayList<>();
        for (Producto p : productos) {
            boolean coincide = filtro.isEmpty()
                    || p.getNombre().toLowerCase(Locale.ROOT).contains(filtro)
                    || p.getCategoriaNombre().toLowerCase(Locale.ROOT).contains(filtro);
            if (!coincide) continue;

            String subtitulo = p.getCategoriaNombre()
                    + " · " + Formato.euros(p.getPrecioCoste()) + "/" + Formato.unidad(p.getUnidad())
                    + " · Mín. " + Formato.numero(p.getStockMinimo());
            items.add(new ItemLista(p.getId(), p.getNombre(), subtitulo,
                    p.isPerecedero() ? getString(R.string.perecedero) : null));
        }
        adapter.setItems(items);

        if (items.isEmpty()) {
            b.textoVacio.setText(productos.isEmpty() ? R.string.sin_productos : R.string.sin_resultados);
            b.textoVacio.setVisibility(View.VISIBLE);
        } else {
            b.textoVacio.setVisibility(View.GONE);
        }
    }

    private void abrirProducto(long id) {
        Intent i = new Intent(this, ProductoFormActivity.class);
        i.putExtra(ProductoFormActivity.EXTRA_ID, id);
        startActivity(i);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
