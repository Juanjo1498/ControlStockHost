package com.stockhost.app.api;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.gson.Gson;
import com.stockhost.app.R;
import com.stockhost.app.model.ErrorApi;
import com.stockhost.app.ui.LoginActivity;
import com.stockhost.app.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback común para todas las llamadas a la API:
 * - Si la respuesta es correcta, llama a onExito().
 * - Si el servidor devuelve un error, muestra su mensaje.
 * - Si la sesión ha caducado (401), vuelve a la pantalla de login.
 * - Si no hay conexión, muestra un aviso.
 */
public abstract class ApiCallback<T> implements Callback<T> {

    private final Activity activity;

    protected ApiCallback(Activity activity) {
        this.activity = activity;
    }

    protected abstract void onExito(T datos);

    /** Se llama siempre al terminar (con éxito o con error). Útil para ocultar el progreso. */
    protected void onFin() {
    }

    protected void onError(String mensaje) {
        Toast.makeText(activity, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        onFin();

        if (response.isSuccessful()) {
            onExito(response.body());
        } else if (response.code() == 401 && !(activity instanceof LoginActivity)) {
            sesionCaducada();
        } else {
            onError(mensajeDeError(response));
        }
    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        onFin();
        onError(activity.getString(R.string.error_conexion));
    }

    private String mensajeDeError(Response<T> response) {
        try {
            if (response.errorBody() != null) {
                ErrorApi error = new Gson().fromJson(response.errorBody().charStream(), ErrorApi.class);
                if (error != null && error.getMensaje() != null) {
                    return error.getMensaje();
                }
            }
        } catch (Exception ignorada) {
            // El cuerpo no era JSON: se usa el mensaje genérico
        }
        if (response.code() == 403) {
            return activity.getString(R.string.error_permisos);
        }
        return "Error " + response.code();
    }

    private void sesionCaducada() {
        new SessionManager(activity).cerrar();
        Toast.makeText(activity, R.string.error_sesion, Toast.LENGTH_LONG).show();
        Intent i = new Intent(activity, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(i);
    }
}
