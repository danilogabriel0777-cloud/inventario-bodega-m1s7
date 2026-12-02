package inventariofundacion_refactorizado;
/*
 * Autor: Danilo Gabriel Ramos Estacio | Fecha: 26/10/2026
 * Representa cada categoría física de almacenamiento dentro de la bodega.
 */
public class Categoria {
    private int id;
    private String nombre;
    private String ubicacion;

    public Categoria(int id, String nombre, String ubicacion) {
        this.id = id;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }
}