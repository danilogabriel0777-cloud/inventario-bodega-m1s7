package inventariofundacion_refactorizado;
/*
 * Autor: Danilo Gabriel Ramos Estacio | Fecha: 26/10/2026
 * Subclase que hereda de Usuario y diferencia entre Empleado regular y Jefe Supervisor.
 */
public class Empleado extends Usuario {
    private String codigoEmpleado;
    private boolean esSupervisor; // true = Jefe Supervisor (autoriza), false = Empleado (solo solicita)

    public Empleado(String codigoEmpleado, String cedula, String nombre, String user, String pass, boolean esSupervisor) {
        super(cedula, nombre, user, pass);
        this.codigoEmpleado = codigoEmpleado;
        this.esSupervisor = esSupervisor;
    }

    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public boolean isEsSupervisor() {
        return esSupervisor;
    }

    @Override
    public String mostrarPerfil() {
        String rol = esSupervisor ? "JEFE SUPERVISOR" : "EMPLEADO";
        return "[" + rol + " - " + codigoEmpleado + "] " + nombre;
    }
}