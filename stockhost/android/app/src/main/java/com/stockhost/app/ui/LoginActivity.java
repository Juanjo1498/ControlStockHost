package com.stockhost.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.stockhost.app.R;
import com.stockhost.app.api.ApiCallback;
import com.stockhost.app.api.ApiClient;
import com.stockhost.app.databinding.ActivityLoginBinding;
import com.stockhost.app.model.LoginRequest;
import com.stockhost.app.model.LoginResponse;
import com.stockhost.app.util.Formato;
import com.stockhost.app.util.SessionManager;

/** Pantalla de inicio de sesión. Si ya hay una sesión guardada, pasa directamente al menú. */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding b;
    private SessionManager sesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sesion = new SessionManager(this);

        if (sesion.haySesion()) {
            irAlMenu();
            return;
        }

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnEntrar.setOnClickListener(v -> entrar());
        b.editPassword.setOnEditorActionListener((v, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                entrar();
                return true;
            }
            return false;
        });
    }

    private void entrar() {
        String email = Formato.texto(b.editEmail.getText());
        String password = b.editPassword.getText() == null ? "" : b.editPassword.getText().toString();

        b.layoutEmail.setError(email == null ? getString(R.string.error_email_vacio) : null);
        b.layoutPassword.setError(password.isEmpty() ? getString(R.string.error_password_vacia) : null);
        if (email == null || password.isEmpty()) return;

        cargando(true);
        ApiClient.get(this).login(new LoginRequest(email, password)).enqueue(new ApiCallback<LoginResponse>(this) {
            @Override
            protected void onExito(LoginResponse datos) {
                sesion.guardar(datos);
                irAlMenu();
            }

            @Override
            protected void onFin() {
                cargando(false);
            }
        });
    }

    private void cargando(boolean si) {
        b.progreso.setVisibility(si ? View.VISIBLE : View.GONE);
        b.btnEntrar.setEnabled(!si);
    }

    private void irAlMenu() {
        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }
}
