package inventariofundacion_original;

public class Usuario {
    protected String cedula;
    protected String nombre;
    protected String user;
    protected String pass;

    public Usuario(String cedula, String nombre, String user, String pass) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.user = user;
        this.pass = pass;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUser() {
        return user;
    }

    public String getPass() {
        return pass;
    }

    public String mostrarPerfil() {
        return "[DONANTE] " + nombre + " (ID: " + cedula + ")";
    }
}