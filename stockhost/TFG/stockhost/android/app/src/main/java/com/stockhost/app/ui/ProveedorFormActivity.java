package com.stockhost.app.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.stockhost.app.R;
import com.stockhost.app.api.ApiCallback;
import com.stockhost.app.api.ApiClient;
import com.stockhost.app.api.ApiService;
import com.stockhost.app.databinding.ActivityProveedorFormBinding;
import com.stockhost.app.model.Proveedor;
import com.stockhost.app.util.Formato;
import com.stockhost.app.util.SessionManager;

import retrofit2.Call;

/** Formulario de proveedor: alta, edición o consulta (empleado). */
public class ProveedorFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private ActivityProveedorFormBinding b;
    private ApiService api;
    private long id;
    private boolean editando;
    private boolean puedeEditar;
    private String nombreActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityProveedorFormBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        api = ApiClient.get(this);
        id = getIntent().getLongExtra(EXTRA_ID, -1);
        editando = id > 0;
        puedeEditar = new SessionManager(this).puedeEditar();

        if (!puedeEditar) setTitle(R.string.detalle_proveedor);
        else setTitle(editando ? R.string.editar_proveedor : R.string.nuevo_proveedor);

        b.btnGuardar.setVisibility(puedeEditar ? View.VISIBLE : View.GONE);
        b.btnEliminar.setVisibility(editando && puedeEditar ? View.VISIBLE : View.GONE);
        b.btnGuardar.setOnClickListener(v -> guardar());
        b.btnEliminar.setOnClickListener(v -> confirmarEliminar());
        if (!puedeEditar) soloLectura();

        if (editando) cargar();
    }

    private void cargar() {
        cargando(true);
        api.proveedor(id).enqueue(new ApiCallback<Proveedor>(this) {
            @Override
            protected void onExito(Proveedor p) {
                nombreActual = p.getNombre();
                b.editNombre.setText(p.getNombre());
                b.editCif.setText(p.getCif());
                b.editTelefono.setText(p.getTelefono());
                b.editEmail.setText(p.getEmail());
                b.editContacto.setText(p.getPersonaContacto());
            }

            @Override
            protected void onError(String mensaje) {
                super.onError(mensaje);
                finish();
            }

            @Override
            protected void onFin() {
                cargando(false);
            }
        });
    }

    private void soloLectura() {
        b.editNombre.setEnabled(false);
        b.editCif.setEnabled(false);
        b.editTelefono.setEnabled(false);
        b.editEmail.setEnabled(false);
        b.editContacto.setEnabled(false);
    }

    private void guardar() {
        String nombre = Formato.texto(b.editNombre.getText());
        String email = Formato.texto(b.editEmail.getText());

        b.layoutNombre.setError(nombre == null ? getString(R.string.campo_obligatorio) : null);
        boolean emailValido = email == null || Patterns.EMAIL_ADDRESS.matcher(email).matches();
        b.layoutEmail.setError(emailValido ? null : "Email no válido");
        if (nombre == null || !emailValido) return;

        Proveedor p = new Proveedor();
        p.setNombre(nombre);
        p.setCif(Formato.texto(b.editCif.getText()));
        p.setTelefono(Formato.texto(b.editTelefono.getText()));
        p.setEmail(email);
        p.setPersonaContacto(Formato.texto(b.editContacto.getText()));

        Call<Proveedor> llamada = editando ? api.actualizarProveedor(id, p) : api.crearProveedor(p);
        cargando(true);
        llamada.enqueue(new ApiCallback<Proveedor>(this) {
            @Override
            protected void onExito(Proveedor datos) {
                Toast.makeText(ProveedorFormActivity.this, R.string.guardado_ok, Toast.LENGTH_SHORT).show();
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
                .setMessage(getString(R.string.confirmar_eliminar, nombreActual))
                .setPositiveButton(R.string.eliminar, (d, w) -> eliminar())
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void eliminar() {
        cargando(true);
        api.eliminarProveedor(id).enqueue(new ApiCallback<Void>(this) {
            @Override
            protected void onExito(Void datos) {
                Toast.makeText(ProveedorFormActivity.this, R.string.eliminado_ok, Toast.LENGTH_SHORT).show();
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
