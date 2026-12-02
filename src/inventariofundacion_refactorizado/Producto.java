package inventariofundacion_refactorizado;
/*
 * Autor: Danilo Gabriel Ramos Estacio | Fecha: 26/10/2026
 * Modela cada artículo o herramienta registrada en el inventario con su stock mínimo.
 */
public class Producto {
    private String codigo;
    private String nombre;
    private Categoria categoria;
    private int cantidad;
    private int stockMinimo;
    private String donante;

    public Producto(String codigo, String nombre, Categoria categoria, int cantidad, int stockMinimo, String donante) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.stockMinimo = stockMinimo;
        this.donante = donante;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public String getDonante() {
        return donante;
    }
}