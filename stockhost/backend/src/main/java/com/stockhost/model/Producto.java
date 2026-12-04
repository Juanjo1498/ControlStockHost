package com.stockhost.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Producto del catálogo de un local.
 * El stock real se calculará a partir de los lotes (Incremento 2);
 * aquí se guardan los datos maestros del producto.
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Unidad unidad;

    @Column(name = "precio_coste", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioCoste;

    @Column(name = "stock_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal stockMinimo;

    @Column(nullable = false)
    private boolean perecedero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_habitual_id")
    private Proveedor proveedorHabitual;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @Column(nullable = false)
    private boolean activo = true;

    public Producto() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Unidad getUnidad() { return unidad; }
    public void setUnidad(Unidad unidad) { this.unidad = unidad; }
    public BigDecimal getPrecioCoste() { return precioCoste; }
    public void setPrecioCoste(BigDecimal precioCoste) { this.precioCoste = precioCoste; }
    public BigDecimal getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(BigDecimal stockMinimo) { this.stockMinimo = stockMinimo; }
    public boolean isPerecedero() { return perecedero; }
    public void setPerecedero(boolean perecedero) { this.perecedero = perecedero; }
    public Proveedor getProveedorHabitual() { return proveedorHabitual; }
    public void setProveedorHabitual(Proveedor proveedorHabitual) { this.proveedorHabitual = proveedorHabitual; }
    public Local getLocal() { return local; }
    public void setLocal(Local local) { this.local = local; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
