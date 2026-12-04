package com.stockhost.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.stockhost.app.R;
import com.stockhost.app.api.ApiCallback;
import com.stockhost.app.api.ApiClient;
import com.stockhost.app.api.ApiService;
import com.stockhost.app.databinding.ActivityProductoFormBinding;
import com.stockhost.app.model.Categoria;
import com.stockhost.app.model.Producto;
import com.stockhost.app.model.ProductoRequest;
import com.stockhost.app.model.Proveedor;
import com.stockhost.app.util.Formato;
import com.stockhost.app.util.SessionManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;

/**
 * Formulario de producto. Sirve para:
 * - Alta (sin id)
 * - Edición (con id) para propietario y encargado
 * - Consulta en solo lectura para el empleado
 */
public class ProductoFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private ActivityProductoFormBinding b;
    private ApiService api;
    private long id;
    private boolean editando;
    private boolean puedeEditar;

    // Datos que se cargan del servidor antes de mostrar el formulario
    private List<Categoria> categorias;
    private List<String> unidades;
    private List<Proveedor> proveedores;
    private Producto producto;
    private int pendientes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityProductoFormBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        api = ApiClient.get(this);
        id = getIntent().getLongExtra(EXTRA_ID, -1);
        editando = id > 0;
        puedeEditar = new SessionManager(this).puedeEditar();

        if (!puedeEditar) setTitle(R.string.detalle_producto);
        else setTitle(editando ? R.string.editar_producto : R.string.nuevo_producto);

        b.btnGuardar.setOnClickListener(v -> guardar());
        b.btnEliminar.setOnClickListener(v -> confirmarEliminar());

        cargarDatos();
    }

    /** Carga en paralelo categorías, unidades, proveedores y (si se edita) el producto. */
    private void cargarDatos() {
        cargando(true);
        pendientes = editando ? 4 : 3;

        api.categorias().enqueue(new Carga<List<Categoria>>() {
            @Override
            protected void onExito(List<Categoria> datos) { categorias = datos; }
        });
        api.unidades().enqueue(new Carga<List<String>>() {
            @Override
            protected void onExito(List<String> datos) { unidades = datos; }
        });
        api.proveedores().enqueue(new Carga<List<Proveedor>>() {
            @Override
            protected void onExito(List<Proveedor> datos) {
                proveedores = new ArrayList<>();
                proveedores.add(new Proveedor(null, getString(R.string.sin_proveedor)));
                if (datos != null) proveedores.addAll(datos);
            }
        });
        if (editando) {
            api.producto(id).enqueue(new Carga<Producto>() {
                @Override
                protected void onExito(Producto datos) { producto = datos; }
            });
        }
    }

    /** Callback de carga: cuando terminan todas las llamadas se rellena el formulario. */
    private abstract class Carga<T> extends ApiCallback<T> {
        Carga() {
            super(ProductoFormActivity.this);
        }

        @Override
        protected void onFin() {
            pendientes--;
            if (pendientes == 0) datosCargados();
        }
    }

    private void datosCargados() {
        if (categorias == null || unidades == null || proveedores == null || (editando && producto == null)) {
            finish();   // El error ya se ha mostrado al usuario
            return;
        }
        b.spinnerCategoria.setAdapter(adaptador(categorias));
        b.spinnerUnidad.setAdapter(adaptador(unidades));
        b.spinnerProveedor.setAdapter(adaptador(proveedores));

        if (editando) rellenar(producto);

        b.btnEliminar.setVisibility(editando && puedeEditar ? View.VISIBLE : View.GONE);
        b.btnGuardar.setVisibility(puedeEditar ? View.VISIBLE : View.GONE);
        if (!puedeEditar) soloLectura();
        cargando(false);
    }

    private <T> ArrayAdapter<T> adaptador(List<T> lista) {
        ArrayAdapter<T> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, lista);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private void rellenar(Producto p) {
        b.editNombre.setText(p.getNombre());
        b.editPrecio.setText(Formato.numeroCampo(p.getPrecioCoste()));
        b.editStockMinimo.setText(Formato.numeroCampo(p.getStockMinimo()));
        b.switchPerecedero.setChecked(p.isPerecedero());

        for (int i = 0; i < categorias.size(); i++) {
            if (Objects.equals(categorias.get(i).getId(), p.getCategoriaId())) b.spinnerCategoria.setSelection(i);
        }
        int posUnidad = unidades.indexOf(p.getUnidad());
        if (posUnidad >= 0) b.spinnerUnidad.setSelection(posUnidad);
        for (int i = 0; i < proveedores.size(); i++) {
            if (Objects.equals(proveedores.get(i).getId(), p.getProveedorId())) b.spinnerProveedor.setSelection(i);
        }
    }

    private void soloLectura() {
        b.editNombre.setEnabled(false);
        b.editPrecio.setEnabled(false);
        b.editStockMinimo.setEnabled(false);
        b.switchPerecedero.setEnabled(false);
        for (Spinner s : new Spinner[]{b.spinnerCategoria, b.spinnerUnidad, b.spinnerProveedor}) {
            s.setEnabled(false);
        }
    }

    private void guardar() {
        String nombre = Formato.texto(b.editNombre.getText());
        BigDecimal precio = Formato.leerNumero(b.editPrecio.getText());
        BigDecimal minimo = Formato.leerNumero(b.editStockMinimo.getText());

        b.layoutNombre.setError(nombre == null ? getString(R.string.campo_obligatorio) : null);
        b.layoutPrecio.setError(precio == null ? getString(R.string.numero_no_valido) : null);
        b.layoutStockMinimo.setError(minimo == null ? getString(R.string.numero_no_valido) : null);
        if (nombre == null || precio == null || minimo == null) return;

        Categoria categoria = (Categoria) b.spinnerCategoria.getSelectedItem();
        String unidad = (String) b.spinnerUnidad.getSelectedItem();
        Proveedor proveedor = (Proveedor) b.spinnerProveedor.getSelectedItem();

        ProductoRequest req = new ProductoRequest(nombre, categoria.getId(), unidad, precio, minimo,
                b.switchPerecedero.isChecked(), proveedor.getId());

        Call<Producto> llamada = editando ? api.actualizarProducto(id, req) : api.crearProducto(req);
        cargando(true);
        llamada.enqueue(new ApiCallback<Producto>(this) {
            @Override
            protected void onExito(Producto datos) {
                Toast.makeText(ProductoFormActivity.this, R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            protected void onFin() {
                cargando(false);
            }
        });
    }

    private void confirmarEliminar() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.confirmar_eliminar, producto.getNombre()))
                .setPositiveButton(R.string.eliminar, (d, w) -> eliminar())
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void eliminar() {
        cargando(true);
        api.eliminarProducto(id).enqueue(new ApiCallback<Void>(this) {
            @Override
            protected void onExito(Void datos) {
                Toast.makeText(ProductoFormActivity.this, R.string.eliminado_ok, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            protected void onFin() {
                cargando(false);
            }
        });
    }

    private void cargando(boolean si) {
        b.progreso.setVisibility(si ? View.VISIBLE : View.GONE);
        b.btnGuardar.setEnabled(!si);
        b.btnEliminar.setEnabled(!si);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
