package com.stockhost.app.api;

import android.content.Context;

import com.stockhost.app.BuildConfig;
import com.stockhost.app.util.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Crea (una sola vez) el cliente Retrofit para hablar con el servidor.
 * Añade automáticamente el token JWT a todas las peticiones.
 */
public final class ApiClient {

    private static ApiService servicio;

    private ApiClient() {
    }

    public static synchronized ApiService get(Context context) {
        if (servicio == null) {
            SessionManager sesion = new SessionManager(context);

            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(BuildConfig.DEBUG ? HttpLoggingInterceptor.Level.BASIC : HttpLoggingInterceptor.Level.NONE);

            OkHttpClient cliente = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request.Builder peticion = chain.request().newBuilder();
                        String token = sesion.getToken();
                        if (token != null) {
                            peticion.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(peticion.build());
                    })
                    .addInterceptor(log)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build();

            servicio = new Retrofit.Builder()
                    .baseUrl(BuildConfig.API_URL)
                    .client(cliente)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return servicio;
    }
}
