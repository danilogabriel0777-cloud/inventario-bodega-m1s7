package inventariofundacion_refactorizado;

import java.util.InputMismatchException;
import java.util.Scanner;

/*
 * Proyecto: Sistema de Control de Bodega - Centro Una Familia de Familias
 * Autor: Danilo Gabriel Ramos Estacio
 * Carrera: Ingeniería en Tecnologías de la Información (3er Semestre)
 * Fecha: 01/12/2026
 * Descripción: Refactorización del menú principal separando cada flujo en métodos
 * static modulares y reemplazando los números sueltos por constantes.
 *
 * DECLARACIÓN DE USO DE IA (Herramienta: Google Gemini):
 * 1. Prompt utilizado: "Explícame cómo aplicar las etiquetas Javadoc @param y @return
 *    en métodos static de Java y cómo estructurar constantes static final para
 *    reemplazar números mágicos dentro de un menú switch".
 * 2. Qué solucionó: Me permitió estandarizar la documentación Javadoc de los métodos
 *    extraídos, reemplazar literales numéricos de los menús por constantes static final
 *    y centralizar la validación de lectura entera en el método auxiliar leerEntero.
 * 3. Qué aprendí de ello: Logré aprender el uso formal de @param y @return para documentar
 *    entradas y salidas de cada método, así como la importancia de mantener el método
 *    main limpio delegando responsabilidades específicas a métodos static.
 *
 * NOTA IMPORTANTE DE AUTORÍA: Todo el diseño de las clases del sistema, la lógica de
 * negocio en GestionInventario, la herencia entre Usuario y Empleado, el manejo de
 * listas ArrayList, los flujos del menú y las pruebas de ejecución fueron desarrollados
 * íntegramente por mí aplicando lo aprendido en clase junto con los ejercicios prácticos
 * realizados con el docente, y verificados manualmente en mi entorno de desarrollo.
 */
public class Main {

    // Constantes para evitar "números mágicos" regados por los switch e if
    public static final int OPCION_LOGIN = 1;
    public static final int OPCION_REGISTRO_DONANTE = 2;
    public static final int OPCION_SALIR_SISTEMA = 3;

    public static final int OPCION_DONAR = 1;
    public static final int OPCION_SALIR_DONANTE = 2;
    public static final int STOCK_MINIMO_ESTANDAR = 2;

    public static final int OPCION_SALIR_SUPERVISOR = 6;
    public static final int OPCION_SALIR_EMPLEADO = 5;

    /**
     * Método principal que arranca el programa y mantiene activo el menú de inicio.
     *
     * @param args Argumentos de consola (no se usan aquí).
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        // Instanciamos el controlador que ya trae cargados los datos iniciales
        GestionInventario gestion = new GestionInventario();
        int op = 0;

        System.out.println("=== INVENTARIO BODEGA - CENTRO FAMILIA DE FAMILIAS ===");
        System.out.println("Usuarios prueba -> Jefe: jefe1 / admin123 | Empleado: empleado1 / 1234 | Donante: donante1 / 1234");

        // Ciclo principal: se repite hasta que el usuario elija la constante de salida (3)
        do {
            mostrarMenuAcceso();
            op = leerEntero(sc, "Opción: ");

            switch (op) {
                case OPCION_LOGIN:
                    iniciarSesionMenu(sc, gestion);
                    break;
                case OPCION_REGISTRO_DONANTE:
                    registrarDonanteMenu(sc, gestion);
                    break;
                case OPCION_SALIR_SISTEMA:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    // Si leerEntero devolvió -1 por error de letra, no repetimos doble mensaje
                    if (op != -1) {
                        System.out.println("[ERROR] Opción inválida.");
                    }
            }
        } while (op != OPCION_SALIR_SISTEMA);

        sc.close();
    }

    /**
     * Imprime las opciones de bienvenida antes de entrar con un usuario.
     */
    public static void mostrarMenuAcceso() {
        System.out.println("\n--- ACCESO AL SISTEMA ---");
        System.out.println("1. Iniciar sesión");
        System.out.println("2. Registrarse como Donante");
        System.out.println("3. Salir");
    }

    /**
     * Método auxiliar reutilizable para leer enteros sin que el programa se caiga
     * si el usuario escribe letras por error, y limpiando el salto de línea del Scanner.
     *
     * @param sc      Objeto Scanner activo.
     * @param mensaje Texto que se muestra pidiendo el dato.
     * @return El número entero ingresado, o -1 si ingresaron texto inválido.
     */
    public static int leerEntero(Scanner sc, String mensaje) {
        System.out.print(mensaje);
        try {
            int valor = sc.nextInt();
            sc.nextLine(); // Limpiamos el Enter que queda guardado en el buffer
            return valor;
        } catch (InputMismatchException e) {
            System.out.println("[EXCEPCIÓN] Ingrese un número válido.");
            sc.nextLine(); // Descartamos la palabra errónea para evitar bucle infinito
            return -1;
        }
    }

    /**
     * Pide usuario y contraseña, verifica en GestionInventario y manda al menú
     * según si el objeto devuelto es Empleado (o Jefe) o un Donante normal.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador con la lista de usuarios.
     */
    public static void iniciarSesionMenu(Scanner sc, GestionInventario gestion) {
        System.out.print("Usuario: ");
        String user = sc.nextLine();
        System.out.print("Contraseña: ");
        String pass = sc.nextLine();

        Usuario u = gestion.login(user, pass);
        if (u == null) {
            System.out.println("[ERROR] Credenciales incorrectas.");
        } else if (u instanceof Empleado) {
            // Hacemos casting a Empleado porque ya comprobamos con instanceof que pertenece a esa subclase
            menuEmpleado(sc, gestion, (Empleado) u);
        } else {
            menuDonante(sc, gestion, u);
        }
    }

    /**
     * Pide los datos por teclado para crear una cuenta nueva de Donante.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador donde se guardará el donante.
     */
    public static void registrarDonanteMenu(Scanner sc, GestionInventario gestion) {
        System.out.println("\n--- REGISTRO DE DONANTE ---");
        System.out.print("Cédula o RUC: ");
        String ced = sc.nextLine();
        System.out.print("Nombre completo: ");
        String nom = sc.nextLine();
        System.out.print("Usuario: ");
        String usr = sc.nextLine();
        System.out.print("Contraseña: ");
        String pwd = sc.nextLine();

        if (gestion.registrarDonante(ced, nom, usr, pwd)) {
            System.out.println("[ÉXITO] Registrado. Inicie sesión en la opción 1.");
        } else {
            System.out.println("[ERROR] Datos vacíos o usuario/cédula ya registrados.");
        }
    }

    /**
     * Controla el ciclo del menú cuando inicia sesión un Donante.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param donante Objeto Usuario con los datos del donante logueado.
     */
    public static void menuDonante(Scanner sc, GestionInventario gestion, Usuario donante) {
        int op;
        System.out.println("\nBienvenido/a, " + donante.mostrarPerfil());
        do {
            System.out.println("\n--- MENÚ DONANTE ---");
            System.out.println("1. Donar producto");
            System.out.println("2. Cerrar sesión");
            op = leerEntero(sc, "Opción: ");

            switch (op) {
                case OPCION_DONAR:
                    donarProductoMenu(sc, gestion, donante);
                    break;
                case OPCION_SALIR_DONANTE:
                    System.out.println("Cerrando sesión...");
                    break;
                default:
                    if (op != -1) {
                        System.out.println("[ERROR] Opción inválida.");
                    }
            }
        } while (op != OPCION_SALIR_DONANTE);
    }

    /**
     * Pide los datos del artículo que va a entregar el donante y lo registra
     * con un stock mínimo estándar de 2 unidades.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param donante Donante que realiza la entrega.
     */
    public static void donarProductoMenu(Scanner sc, GestionInventario gestion, Usuario donante) {
        System.out.print(gestion.listarCategorias());
        int cat = leerEntero(sc, "1. Elija categoría (1-3): ");
        if (cat == -1) return;

        // Validamos antes de seguir pidiendo datos si el número de categoría existe
        if (gestion.buscarCategoria(cat) == null) {
            System.out.println("[ERROR] Categoría inválida.");
            return;
        }

        System.out.print("2. Nombre del producto: ");
        String nom = sc.nextLine();
        System.out.print("3. Código (ej. HER-02): ");
        String cod = sc.nextLine();
        int cant = leerEntero(sc, "4. Cantidad a donar: ");
        if (cant == -1) return;

        if (gestion.registrarProducto(cat, nom, cod, cant, STOCK_MINIMO_ESTANDAR, donante.getNombre())) {
            System.out.println("[GRACIAS] Donación registrada en bodega.");
        } else {
            System.out.println("[ERROR] Código repetido o cantidad inválida.");
        }
    }

    /**
     * Menú unificado para el personal interno. Cambia las opciones y el número
     * de salida dependiendo de si el atributo esSupervisor es true o false.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param emp     Empleado o Jefe Supervisor que inició sesión.
     */
    public static void menuEmpleado(Scanner sc, GestionInventario gestion, Empleado emp) {
        int op;
        int opcionSalir = emp.isEsSupervisor() ? OPCION_SALIR_SUPERVISOR : OPCION_SALIR_EMPLEADO;
        String titulo = emp.isEsSupervisor() ? "JEFE SUPERVISOR" : "EMPLEADO";
        System.out.println("\nBienvenido/a, " + emp.mostrarPerfil());

        do {
            mostrarOpcionesEmpleado(emp.isEsSupervisor(), titulo);
            op = leerEntero(sc, "Opción: ");
            if (op == -1) continue;

            // Separamos la ejecución en dos métodos para no tener un switch gigante aquí
            if (emp.isEsSupervisor()) {
                ejecutarOpcionSupervisor(op, sc, gestion, emp);
            } else {
                ejecutarOpcionEmpleadoRegular(op, sc, gestion, emp);
            }
        } while (op != opcionSalir);
    }

    /**
     * Muestra en pantalla las opciones disponibles según el cargo del empleado.
     *
     * @param esSupervisor true si es Jefe Supervisor, false si es empleado normal.
     * @param titulo       Texto del rol para el título del menú.
     */
    public static void mostrarOpcionesEmpleado(boolean esSupervisor, String titulo) {
        System.out.println("\n--- MENÚ BODEGA (" + titulo + ") ---");
        System.out.println("1. Registrar producto");
        System.out.println("2. Registrar entrada de stock");
        if (esSupervisor) {
            System.out.println("3. Aprobar solicitud de despacho");
            System.out.println("4. Ver solicitudes");
            System.out.println("5. Consultar inventario y alertas");
            System.out.println("6. Cerrar sesión");
        } else {
            System.out.println("3. Solicitar despacho (Requiere Jefe Supervisor)");
            System.out.println("4. Consultar inventario y alertas");
            System.out.println("5. Cerrar sesión");
        }
    }

    /**
     * Ejecuta las opciones del menú exclusivas cuando el usuario es Jefe Supervisor.
     *
     * @param op      Opción elegida en el menú.
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param emp     Jefe Supervisor autenticado.
     */
    public static void ejecutarOpcionSupervisor(int op, Scanner sc, GestionInventario gestion, Empleado emp) {
        switch (op) {
            case 1:
                registrarProductoMenu(sc, gestion, emp);
                break;
            case 2:
                registrarEntradaMenu(sc, gestion);
                break;
            case 3:
                aprobarDespachoMenu(sc, gestion, emp);
                break;
            case 4:
                System.out.println(gestion.verSolicitudes());
                break;
            case 5:
                System.out.println(gestion.listarInventario());
                break;
            case OPCION_SALIR_SUPERVISOR:
                System.out.println("Cerrando sesión...");
                break;
            default:
                System.out.println("[ERROR] Opción inválida.");
        }
    }

    /**
     * Ejecuta las opciones del menú cuando el usuario es un Empleado regular.
     *
     * @param op      Opción elegida en el menú.
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param emp     Empleado autenticado.
     */
    public static void ejecutarOpcionEmpleadoRegular(int op, Scanner sc, GestionInventario gestion, Empleado emp) {
        switch (op) {
            case 1:
                registrarProductoMenu(sc, gestion, emp);
                break;
            case 2:
                registrarEntradaMenu(sc, gestion);
                break;
            case 3:
                solicitarDespachoMenu(sc, gestion, emp);
                break;
            case 4:
                System.out.println(gestion.listarInventario());
                break;
            case OPCION_SALIR_EMPLEADO:
                System.out.println("Cerrando sesión...");
                break;
            default:
                System.out.println("[ERROR] Opción inválida.");
        }
    }

    /**
     * Permite al Jefe Supervisor revisar las solicitudes pendientes y autorizar
     * una por su código para descontar el stock real de bodega.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param emp     Jefe Supervisor que aprueba.
     */
    public static void aprobarDespachoMenu(Scanner sc, GestionInventario gestion, Empleado emp) {
        System.out.println(gestion.verSolicitudes());
        System.out.print("ID de solicitud a aprobar (ej. SOL-1): ");
        String idSol = sc.nextLine();
        int res = gestion.aprobarDespacho(idSol, emp);
        if (res >= 0) {
            System.out.println("[AUTORIZADO] Despacho aprobado. Stock restante: " + res);
        } else if (res == GestionInventario.COD_ERROR_STOCK) {
            System.out.println("[ERROR] Stock insuficiente.");
        } else {
            System.out.println("[ERROR] Solicitud no válida o ya aprobada.");
        }
    }

    /**
     * Permite al empleado crear una solicitud de retiro sin descontar todavía
     * las unidades hasta que el jefe la apruebe.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param emp     Empleado que hace el pedido.
     */
    public static void solicitarDespachoMenu(Scanner sc, GestionInventario gestion, Empleado emp) {
        System.out.print("Código del producto a retirar: ");
        String codSol = sc.nextLine();
        int cantSol = leerEntero(sc, "Cantidad: ");
        if (cantSol == -1) return;

        String res = gestion.solicitarDespacho(codSol, cantSol, emp.getNombre());
        System.out.println(res.startsWith("SOL-")
                ? "[ENVIADA] Solicitud " + res + " creada. Esperando al Jefe Supervisor."
                : "[ERROR] No se pudo crear (" + res + ").");
    }

    /**
     * Registra un producto nuevo desde el menú interno; si es Jefe le deja definir
     * el stock mínimo personalizado, si es Empleado usa el valor estándar.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     * @param emp     Personal que realiza el registro.
     */
    public static void registrarProductoMenu(Scanner sc, GestionInventario gestion, Empleado emp) {
        System.out.print(gestion.listarCategorias());
        int cat = leerEntero(sc, "1. Categoría (1-3): ");
        if (cat == -1) return;

        if (gestion.buscarCategoria(cat) == null) {
            System.out.println("[ERROR] Categoría inválida.");
            return;
        }
        System.out.print("2. Nombre: ");
        String nom = sc.nextLine();
        System.out.print("3. Código: ");
        String cod = sc.nextLine();
        int cant = leerEntero(sc, "4. Cantidad: ");
        if (cant == -1) return;

        int min = STOCK_MINIMO_ESTANDAR;
        if (emp.isEsSupervisor()) {
            min = leerEntero(sc, "5. Stock mínimo (Solo Jefe): ");
            if (min == -1) return;
        }

        System.out.print((emp.isEsSupervisor() ? "6. " : "5. ") + "Nombre del donante: ");
        String don = sc.nextLine();

        System.out.println(gestion.registrarProducto(cat, nom, cod, cant, min, don)
                ? "[ÉXITO] Producto registrado." : "[ERROR] Verifique código único y cantidades.");
    }

    /**
     * Suma nuevas unidades al stock de un producto que ya existe en el sistema.
     *
     * @param sc      Objeto Scanner activo.
     * @param gestion Controlador del inventario.
     */
    public static void registrarEntradaMenu(Scanner sc, GestionInventario gestion) {
        System.out.print("Código del producto: ");
        String codEnt = sc.nextLine();
        int cantEnt = leerEntero(sc, "Cantidad a ingresar: ");
        if (cantEnt == -1) return;

        int nuevo = gestion.registrarEntrada(codEnt, cantEnt);
        System.out.println(nuevo != GestionInventario.COD_ERROR_GENERAL
                ? "[ÉXITO] Nuevo stock: " + nuevo
                : "[ERROR] Producto no encontrado o cantidad inválida.");
    }
}