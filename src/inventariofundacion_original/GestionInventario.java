package inventariofundacion_original;

import java.util.ArrayList;

public class GestionInventario {
    private ArrayList<Categoria> categorias;
    private ArrayList<Usuario> usuarios; // Almacena Donantes (Usuario) y Personal (Empleado)
    private ArrayList<Producto> productos;
    private ArrayList<String> solicitudes; // Formato: "SOL-1|HER-01|4|Luis Andrade|PENDIENTE"

    public GestionInventario() {
        this.categorias = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.solicitudes = new ArrayList<>();
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        // Las 3 categorías de la bodega
        Categoria c1 = new Categoria(1, "Herramientas", "Estantería A");
        Categoria c2 = new Categoria(2, "Maquinaria Industrial", "Zona Pesada B");
        Categoria c3 = new Categoria(3, "Materiales / Materia Prima", "Bodega Central C");
        categorias.add(c1);
        categorias.add(c2);
        categorias.add(c3);

        // Usuarios iniciales (Jefe Supervisor, Empleado y Donante)
        usuarios.add(new Empleado("SUP-01", "1723456789", "María Torres", "jefe1", "admin123", true));
        usuarios.add(new Empleado("EMP-01", "1719876543", "Luis Andrade", "empleado1", "1234", false));
        usuarios.add(new Usuario("1790012345001", "Ferretería Quito", "donante1", "1234"));

        // Productos iniciales
        productos.add(new Producto("HER-01", "Martillo de uña", c1, 12, 5, "Ferretería Quito"));
        productos.add(new Producto("MAQ-01", "Taladro de pedestal", c2, 2, 2, "Ferretería Quito"));
        productos.add(new Producto("MAT-01", "Tablero MDF 15mm", c3, 4, 5, "Ferretería Quito"));
    }

    public Categoria buscarCategoria(int id) {
        for (Categoria c : categorias) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public String listarCategorias() {
        StringBuilder sb = new StringBuilder("Categorías disponibles:\n");
        for (Categoria c : categorias) {
            sb.append("  ").append(c.getId()).append(". ").append(c.getNombre())
                    .append(" (").append(c.getUbicacion()).append(")\n");
        }
        return sb.toString();
    }

    public Usuario login(String user, String pass) {
        for (Usuario u : usuarios) {
            if (u.getUser().equals(user.trim()) && u.getPass().equals(pass)) {
                return u;
            }
        }
        return null;
    }

    public boolean registrarDonante(String cedula, String nombre, String user, String pass) {
        if (cedula.trim().isEmpty() || nombre.trim().isEmpty() || user.trim().isEmpty() || pass.trim().isEmpty()) {
            return false;
        }
        for (Usuario u : usuarios) {
            if (u.getUser().equalsIgnoreCase(user.trim()) || u.getCedula().equals(cedula.trim())) {
                return false;
            }
        }
        usuarios.add(new Usuario(cedula.trim(), nombre.trim(), user.trim(), pass));
        return true;
    }

    public Producto buscarProducto(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    // Registrar producto donado
    public boolean registrarProducto(int idCategoria, String nombre, String codigo, int cantidad, int stockMinimo, String donante) {
        Categoria cat = buscarCategoria(idCategoria);
        if (cat == null || nombre.trim().isEmpty() || codigo.trim().isEmpty() || cantidad <= 0 || stockMinimo < 0) {
            return false;
        }
        if (buscarProducto(codigo) != null) {
            return false;
        }
        productos.add(new Producto(codigo.toUpperCase().trim(), nombre.trim(), cat, cantidad, stockMinimo, donante));
        return true;
    }

    // Registrar entrada de stock
    public int registrarEntrada(String codigo, int cantidad) {
        if (cantidad <= 0) return -1;
        Producto p = buscarProducto(codigo);
        if (p == null) return -1;

        p.setCantidad(p.getCantidad() + cantidad);
        return p.getCantidad();
    }

    // El empleado solo envía solicitud de despacho
    public String solicitarDespacho(String codigo, int cantidad, String nombreEmpleado) {
        if (cantidad <= 0) return "ERROR_CANTIDAD";
        Producto p = buscarProducto(codigo);
        if (p == null) return "ERROR_CODIGO";
        if (p.getCantidad() < cantidad) return "ERROR_STOCK";

        String idSol = "SOL-" + (solicitudes.size() + 1);
        solicitudes.add(idSol + "|" + p.getCodigo() + "|" + cantidad + "|" + nombreEmpleado + "|PENDIENTE");
        return idSol;
    }

    // El jefe supervisor aprueba solicitud y descuenta stock
    public int aprobarDespacho(String idSolicitud, Empleado emp) {
        if (!emp.isEsSupervisor()) {
            return -3; // Restringido: solo Jefe Supervisor
        }
        for (int i = 0; i < solicitudes.size(); i++) {
            String[] partes = solicitudes.get(i).split("\\|");
            if (partes[0].equalsIgnoreCase(idSolicitud.trim()) && partes[4].equals("PENDIENTE")) {
                Producto p = buscarProducto(partes[1]);
                int cant = Integer.parseInt(partes[2]);
                if (p == null || p.getCantidad() < cant) {
                    return -2;
                }
                p.setCantidad(p.getCantidad() - cant);
                solicitudes.set(i, partes[0] + "|" + partes[1] + "|" + cant + "|" + partes[3] + "|APROBADA por " + emp.getNombre());
                return p.getCantidad();
            }
        }
        return -1;
    }

    public String verSolicitudes() {
        if (solicitudes.isEmpty()) return "No hay solicitudes registradas.";
        StringBuilder sb = new StringBuilder("\n--- SOLICITUDES DE DESPACHO ---\n");
        for (String s : solicitudes) {
            String[] p = s.split("\\|");
            sb.append(p[0]).append(" | Prod: ").append(p[1]).append(" | Cant: ").append(p[2])
                    .append(" | Solicitó: ").append(p[3]).append(" | Estado: ").append(p[4]).append("\n");
        }
        return sb.toString();
    }

    // Listar el inventario con alerta de stock mínimo
    public String listarInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n====================================================================================================\n");
        sb.append(String.format("%-8s | %-20s | %-25s | %-18s | %-5s | %-15s\n",
                "CÓDIGO", "PRODUCTO", "CATEGORÍA", "DONANTE", "STOCK", "ESTADO"));
        sb.append("====================================================================================================\n");
        for (Producto p : productos) {
            String alerta = (p.getCantidad() <= p.getStockMinimo()) ? "ALERTA: STOCK BAJO" : "Normal";
            sb.append(String.format("%-8s | %-20s | %-25s | %-18s | %-5d | %-15s\n",
                    p.getCodigo(), p.getNombre(), p.getCategoria().getNombre(), p.getDonante(), p.getCantidad(), alerta));
        }
        sb.append("====================================================================================================\n");
        return sb.toString();
    }
}