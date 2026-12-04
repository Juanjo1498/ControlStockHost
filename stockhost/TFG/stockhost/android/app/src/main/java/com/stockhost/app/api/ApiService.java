package com.stockhost.app.api;

import com.stockhost.app.model.Categoria;
import com.stockhost.app.model.LoginRequest;
import com.stockhost.app.model.LoginResponse;
import com.stockhost.app.model.Producto;
import com.stockhost.app.model.ProductoRequest;
import com.stockhost.app.model.Proveedor;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/** Endpoints de la API REST de StockHost (Retrofit genera la implementación). */
public interface ApiService {

    // --- Autenticación ---
    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    // --- Datos auxiliares ---
    @GET("api/categorias")
    Call<List<Categoria>> categorias();

    @GET("api/unidades")
    Call<List<String>> unidades();

    // --- Productos ---
    @GET("api/productos")
    Call<List<Producto>> productos();

    @GET("api/productos/{id}")
    Call<Producto> producto(@Path("id") long id);

    @POST("api/productos")
    Call<Producto> crearProducto(@Body ProductoRequest request);

    @PUT("api/productos/{id}")
    Call<Producto> actualizarProducto(@Path("id") long id, @Body ProductoRequest request);

    @DELETE("api/productos/{id}")
    Call<Void> eliminarProducto(@Path("id") long id);

    // --- Proveedores ---
    @GET("api/proveedores")
    Call<List<Proveedor>> proveedores();

    @GET("api/proveedores/{id}")
    Call<Proveedor> proveedor(@Path("id") long id);

    @POST("api/proveedores")
    Call<Proveedor> crearProveedor(@Body Proveedor request);

    @PUT("api/proveedores/{id}")
    Call<Proveedor> actualizarProveedor(@Path("id") long id, @Body Proveedor request);

    @DELETE("api/proveedores/{id}")
    Call<Void> eliminarProveedor(@Path("id") long id);
}
