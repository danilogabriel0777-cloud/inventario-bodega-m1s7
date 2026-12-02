package inventariofundacion_refactorizado;

import java.util.ArrayList;

/*
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 26/10/2026
 * Descripción: Clase encargada de manejar las listas (ArrayList) y toda la lógica
 * de negocio del inventario sin mezclar lecturas de teclado.
 */
public class GestionInventario {

    // Constantes para identificar por qué falló una operación sin usar números sueltos
    public static final int COD_ERROR_GENERAL = -1;
    public static final int COD_ERROR_STOCK = -2;
    public static final int COD_ERROR_PERMISOS = -3;

    private ArrayList<Categoria> categorias;
    private ArrayList<Usuario> usuarios; // Guarda tanto Usuario (Donante) como Empleado por herencia
    private ArrayList<Producto> productos;
    private ArrayList<String> solicitudes; // Formato separado por barra: "SOL-1|HER-01|4|Luis Andrade|PENDIENTE"

    /**
     * Constructor que inicializa las listas dinámicas y carga los datos base.
     */
    public GestionInventario() {
        this.categorias = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.solicitudes = new ArrayList<>();
        cargarDatosIniciales();
    }

    /**
     * Carga categorías, usuarios de prueba y productos iniciales para poder probar
     * el sistema apenas arranca.
     */
    private void cargarDatosIniciales() {
        // Definimos las 3 áreas principales de la bodega de la fundación
        Categoria c1 = new Categoria(1, "Herramientas", "Estantería A");
        Categoria c2 = new Categoria(2, "Maquinaria Industrial", "Zona Pesada B");
        Categoria c3 = new Categoria(3, "Materiales / Materia Prima", "Bodega Central C");
        categorias.add(c1);
        categorias.add(c2);
        categorias.add(c3);

        // Creamos un jefe supervisor (true), un empleado normal (false) y un donante
        usuarios.add(new Empleado("SUP-01", "1723456789", "María Torres", "jefe1", "admin123", true));
        usuarios.add(new Empleado("EMP-01", "1719876543", "Luis Andrade", "empleado1", "1234", false));
        usuarios.add(new Usuario("1790012345001", "Ferretería Quito", "donante1", "1234"));

        // Cargamos 3 artículos de ejemplo (dos de ellos con stock bajo para probar alertas)
        productos.add(new Producto("HER-01", "Martillo de uña", c1, 12, 5, "Ferretería Quito"));
        productos.add(new Producto("MAQ-01", "Taladro de pedestal", c2, 2, 2, "Ferretería Quito"));
        productos.add(new Producto("MAT-01", "Tablero MDF 15mm", c3, 4, 5, "Ferretería Quito"));
    }

    /**
     * Busca una categoría por su número de ID.
     *
     * @param id Número identificador de la categoría.
     * @return El objeto Categoria si lo encuentra, o null si no existe.
     */
    public Categoria buscarCategoria(int id) {
        for (Categoria c : categorias) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    /**
     * Arma un texto con todas las categorías disponibles y su ubicación física.
     *
     * @return String listo para imprimir en consola.
     */
    public String listarCategorias() {
        StringBuilder sb = new StringBuilder("Categorías disponibles:\n");
        for (Categoria c : categorias) {
            sb.append("  ").append(c.getId()).append(". ").append(c.getNombre())
                    .append(" (").append(c.getUbicacion()).append(")\n");
        }
        return sb.toString();
    }

    /**
     * Recorre la lista de usuarios comparando usuario (sin espacios extra) y contraseña.
     *
     * @param user Nombre de usuario digitado.
     * @param pass Contraseña digitada.
     * @return El objeto Usuario/Empleado encontrado, o null si no coincide.
     */
    public Usuario login(String user, String pass) {
        for (Usuario u : usuarios) {
            if (u.getUser().equals(user.trim()) && u.getPass().equals(pass)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Valida que no haya campos vacíos ni cédulas/usuarios repetidos antes de registrar
     * un nuevo donante.
     *
     * @param cedula Cédula o RUC del donante.
     * @param nombre Nombre completo.
     * @param user   Usuario para entrar al sistema.
     * @param pass   Clave de acceso.
     * @return true si se registró bien, false si hubo algún dato inválido o repetido.
     */
    public boolean registrarDonante(String cedula, String nombre, String user, String pass) {
        if (cedula.trim().isEmpty() || nombre.trim().isEmpty() || user.trim().isEmpty() || pass.trim().isEmpty()) {
            return false;
        }
        // Revisamos que nadie más tenga el mismo usuario ni la misma cédula
        for (Usuario u : usuarios) {
            if (u.getUser().equalsIgnoreCase(user.trim()) || u.getCedula().equals(cedula.trim())) {
                return false;
            }
        }
        usuarios.add(new Usuario(cedula.trim(), nombre.trim(), user.trim(), pass));
        return true;
    }

    /**
     * Busca un producto en el inventario ignorando mayúsculas/minúsculas en el código.
     *
     * @param codigo Código del producto (ej. "HER-01").
     * @return El objeto Producto si existe, o null si no está registrado.
     */
    public Producto buscarProducto(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Crea y guarda un nuevo producto validando que el código sea único y las cantidades positivas.
     *
     * @param idCategoria ID de la categoría elegida.
     * @param nombre      Nombre del producto.
     * @param codigo      Código único del producto.
     * @param cantidad    Unidades iniciales que entran.
     * @param stockMinimo Límite mínimo para disparar la alerta.
     * @param donante     Nombre de quien donó el artículo.
     * @return true si se guardó correctamente, false si falló alguna validación.
     */
    public boolean registrarProducto(int idCategoria, String nombre, String codigo, int cantidad, int stockMinimo, String donante) {
        Categoria cat = buscarCategoria(idCategoria);
        if (cat == null || nombre.trim().isEmpty() || codigo.trim().isEmpty() || cantidad <= 0 || stockMinimo < 0) {
            return false;
        }
        if (buscarProducto(codigo) != null) {
            return false; // Evitamos duplicar códigos de producto
        }
        productos.add(new Producto(codigo.toUpperCase().trim(), nombre.trim(), cat, cantidad, stockMinimo, donante));
        return true;
    }

    /**
     * Suma nuevas unidades a un producto ya registrado.
     *
     * @param codigo   Código del producto existente.
     * @param cantidad Cantidad positiva a agregar.
     * @return El nuevo stock actualizado, o COD_ERROR_GENERAL si hubo error.
     */
    public int registrarEntrada(String codigo, int cantidad) {
        if (cantidad <= 0) return COD_ERROR_GENERAL;
        Producto p = buscarProducto(codigo);
        if (p == null) return COD_ERROR_GENERAL;

        p.setCantidad(p.getCantidad() + cantidad);
        return p.getCantidad();
    }

    /**
     * Genera una solicitud en estado PENDIENTE cuando un empleado pide retirar material.
     *
     * @param codigo         Código del producto solicitado.
     * @param cantidad       Cantidad que desea retirar.
     * @param nombreEmpleado Nombre del empleado que hace la solicitud.
     * @return El código generado (ej. "SOL-1") o un mensaje corto de error.
     */
    public String solicitarDespacho(String codigo, int cantidad, String nombreEmpleado) {
        if (cantidad <= 0) return "ERROR_CANTIDAD";
        Producto p = buscarProducto(codigo);
        if (p == null) return "ERROR_CODIGO";
        if (p.getCantidad() < cantidad) return "ERROR_STOCK";

        // Generamos un ID correlativo según el tamaño actual de la lista
        String idSol = "SOL-" + (solicitudes.size() + 1);
        solicitudes.add(idSol + "|" + p.getCodigo() + "|" + cantidad + "|" + nombreEmpleado + "|PENDIENTE");
        return idSol;
    }

    /**
     * Aprueba una solicitud pendiente siempre que quien la ejecute sea Jefe Supervisor
     * y aún alcance el stock en bodega.
     *
     * @param idSolicitud ID de la solicitud (ej. "SOL-1").
     * @param emp         Empleado que intenta aprobar.
     * @return El stock que queda tras restar, o un código negativo de error.
     */
    public int aprobarDespacho(String idSolicitud, Empleado emp) {
        if (!emp.isEsSupervisor()) {
            return COD_ERROR_PERMISOS;
        }
        for (int i = 0; i < solicitudes.size(); i++) {
            // Separamos la cadena por el carácter '|' usando split("\\|")
            String[] partes = solicitudes.get(i).split("\\|");
            if (partes[0].equalsIgnoreCase(idSolicitud.trim()) && partes[4].equals("PENDIENTE")) {
                Producto p = buscarProducto(partes[1]);
                int cant = Integer.parseInt(partes[2]);
                if (p == null || p.getCantidad() < cant) {
                    return COD_ERROR_STOCK;
                }
                // Descontamos el stock y actualizamos el estado de la solicitud
                p.setCantidad(p.getCantidad() - cant);
                solicitudes.set(i, partes[0] + "|" + partes[1] + "|" + cant + "|" + partes[3] + "|APROBADA por " + emp.getNombre());
                return p.getCantidad();
            }
        }
        return COD_ERROR_GENERAL;
    }

    /**
     * Devuelve el listado formateado de todas las solicitudes creadas.
     *
     * @return Texto con el detalle de cada solicitud.
     */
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

    /**
     * Construye la tabla general del inventario marcando con alerta los productos
     * cuyo stock actual sea menor o igual a su stock mínimo.
     *
     * @return Tabla formateada lista para imprimir en consola.
     */
    public String listarInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n====================================================================================================\n");
        sb.append(String.format("%-8s | %-20s | %-25s | %-18s | %-5s | %-15s\n",
                "CÓDIGO", "PRODUCTO", "CATEGORÍA", "DONANTE", "STOCK", "ESTADO"));
        sb.append("====================================================================================================\n");
        for (Producto p : productos) {
            // Operador ternario para detectar rápidamente si el stock llegó al mínimo
            String alerta = (p.getCantidad() <= p.getStockMinimo()) ? "ALERTA: STOCK BAJO" : "Normal";
            sb.append(String.format("%-8s | %-20s | %-25s | %-18s | %-5d | %-15s\n",
                    p.getCodigo(), p.getNombre(), p.getCategoria().getNombre(), p.getDonante(), p.getCantidad(), alerta));
        }
        sb.append("====================================================================================================\n");
        return sb.toString();
    }
}