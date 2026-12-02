package inventariofundacion_original;

import java.util.InputMismatchException;
import java.util.Scanner;
/*
 * Proyecto: Sistema de Control de Bodega - Centro Una Familia de Familias
 * Autor: Danilo Gabriel Ramos Estacio
 * Fecha: 26/10/2026 (Fecha de elaboración del código)
 * NOTA IMPORTANTE: El presente código ya fue revisado para la tarea M1S6 anterior por lo
 * que solo se lo subió junto con el código refactorizado para ver los cambios de mejor
 * manera y entender el programa desde la raíz
 */
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestionInventario gestion = new GestionInventario();
        int op = 0;

        System.out.println("=== INVENTARIO BODEGA - CENTRO FAMILIA DE FAMILIAS ===");
        System.out.println("Usuarios prueba -> Jefe: jefe1 / admin123 | Empleado: empleado1 / 1234 | Donante: donante1 / 1234");

        do {
            System.out.println("\n--- ACCESO AL SISTEMA ---");
            System.out.println("1. Iniciar sesión");
            System.out.println("2. Registrarse como Donante");
            System.out.println("3. Salir");
            System.out.print("Opción: ");

            try {
                op = sc.nextInt();
                sc.nextLine();

                if (op == 1) {
                    System.out.print("Usuario: ");
                    String user = sc.nextLine();
                    System.out.print("Contraseña: ");
                    String pass = sc.nextLine();

                    Usuario u = gestion.login(user, pass);
                    if (u == null) {
                        System.out.println("[ERROR] Credenciales incorrectas.");
                    } else if (u instanceof Empleado) {
                        menuEmpleado(sc, gestion, (Empleado) u);
                    } else {
                        menuDonante(sc, gestion, u);
                    }
                } else if (op == 2) {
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
            } catch (InputMismatchException e) {
                System.out.println("[EXCEPCIÓN] Ingrese un número válido.");
                sc.nextLine();
            }
        } while (op != 3);
        sc.close();
    }

    // Menú Donante: 1. Categoría -> 2. Nombre -> 3. Código -> 4. Cantidad (stock mínimo estándar = 2)
    private static void menuDonante(Scanner sc, GestionInventario gestion, Usuario donante) {
        int op = 0;
        System.out.println("\nBienvenido/a, " + donante.mostrarPerfil());
        do {
            System.out.println("\n--- MENÚ DONANTE ---");
            System.out.println("1. Donar producto");
            System.out.println("2. Cerrar sesión");
            System.out.print("Opción: ");
            try {
                op = sc.nextInt();
                sc.nextLine();
                if (op == 1) {
                    System.out.print(gestion.listarCategorias());
                    System.out.print("1. Elija categoría (1-3): ");
                    int cat = sc.nextInt();
                    sc.nextLine();

                    if (gestion.buscarCategoria(cat) == null) {
                        System.out.println("[ERROR] Categoría inválida.");
                        continue;
                    }

                    System.out.print("2. Nombre del producto: ");
                    String nom = sc.nextLine();
                    System.out.print("3. Código (ej. HER-02): ");
                    String cod = sc.nextLine();
                    System.out.print("4. Cantidad a donar: ");
                    int cant = sc.nextInt();
                    sc.nextLine();

                    if (gestion.registrarProducto(cat, nom, cod, cant, 2, donante.getNombre())) {
                        System.out.println("[GRACIAS] Donación registrada en bodega.");
                    } else {
                        System.out.println("[ERROR] Código repetido o cantidad inválida.");
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("[EXCEPCIÓN] Ingrese un número válido.");
                sc.nextLine();
            }
        } while (op != 2);
    }

    // Menú compartido para Empleado y Jefe Supervisor (solo el Jefe ve y aprueba solicitudes)
    private static void menuEmpleado(Scanner sc, GestionInventario gestion, Empleado emp) {
        int op = 0;
        int opcionSalir = emp.isEsSupervisor() ? 6 : 5;
        String titulo = emp.isEsSupervisor() ? "JEFE SUPERVISOR" : "EMPLEADO";
        System.out.println("\nBienvenido/a, " + emp.mostrarPerfil());

        do {
            System.out.println("\n--- MENÚ BODEGA (" + titulo + ") ---");
            System.out.println("1. Registrar producto");
            System.out.println("2. Registrar entrada de stock");
            if (emp.isEsSupervisor()) {
                System.out.println("3. Aprobar solicitud de despacho");
                System.out.println("4. Ver solicitudes");
                System.out.println("5. Consultar inventario y alertas");
                System.out.println("6. Cerrar sesión");
            } else {
                System.out.println("3. Solicitar despacho (Requiere Jefe Supervisor)");
                System.out.println("4. Consultar inventario y alertas");
                System.out.println("5. Cerrar sesión");
            }
            System.out.print("Opción: ");

            try {
                op = sc.nextInt();
                sc.nextLine();

                if (emp.isEsSupervisor()) {
                    switch (op) {
                        case 1:
                            registrarProductoMenu(sc, gestion, emp);
                            break;
                        case 2:
                            registrarEntradaMenu(sc, gestion);
                            break;
                        case 3:
                            System.out.println(gestion.verSolicitudes());
                            System.out.print("ID de solicitud a aprobar (ej. SOL-1): ");
                            String idSol = sc.nextLine();
                            int res = gestion.aprobarDespacho(idSol, emp);
                            if (res >= 0) {
                                System.out.println("[AUTORIZADO] Despacho aprobado. Stock restante: " + res);
                            } else if (res == -2) {
                                System.out.println("[ERROR] Stock insuficiente.");
                            } else {
                                System.out.println("[ERROR] Solicitud no válida o ya aprobada.");
                            }
                            break;
                        case 4:
                            System.out.println(gestion.verSolicitudes());
                            break;
                        case 5:
                            System.out.println(gestion.listarInventario());
                            break;
                        case 6:
                            System.out.println("Cerrando sesión...");
                            break;
                        default:
                            System.out.println("[ERROR] Opción inválida.");
                    }
                } else {
                    switch (op) {
                        case 1:
                            registrarProductoMenu(sc, gestion, emp);
                            break;
                        case 2:
                            registrarEntradaMenu(sc, gestion);
                            break;
                        case 3:
                            System.out.print("Código del producto a retirar: ");
                            String codSol = sc.nextLine();
                            System.out.print("Cantidad: ");
                            int cantSol = sc.nextInt();
                            sc.nextLine();
                            String res = gestion.solicitarDespacho(codSol, cantSol, emp.getNombre());
                            System.out.println(res.startsWith("SOL-")
                                    ? "[ENVIADA] Solicitud " + res + " creada. Esperando al Jefe Supervisor."
                                    : "[ERROR] No se pudo crear (" + res + ").");
                            break;
                        case 4:
                            System.out.println(gestion.listarInventario());
                            break;
                        case 5:
                            System.out.println("Cerrando sesión...");
                            break;
                        default:
                            System.out.println("[ERROR] Opción inválida.");
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("[EXCEPCIÓN] Ingrese un número válido.");
                sc.nextLine();
            }
        } while (op != opcionSalir);
    }

    // Métodos auxiliares para evitar duplicar código entre Empleado y Jefe Supervisor
    private static void registrarProductoMenu(Scanner sc, GestionInventario gestion, Empleado emp) {
        System.out.print(gestion.listarCategorias());
        System.out.print("1. Categoría (1-3): ");
        int cat = sc.nextInt();
        sc.nextLine();
        if (gestion.buscarCategoria(cat) == null) {
            System.out.println("[ERROR] Categoría inválida.");
            return;
        }
        System.out.print("2. Nombre: ");
        String nom = sc.nextLine();
        System.out.print("3. Código: ");
        String cod = sc.nextLine();
        System.out.print("4. Cantidad: ");
        int cant = sc.nextInt();
        sc.nextLine();

        int min = 2; // Valor estándar para empleados
        if (emp.isEsSupervisor()) {
            System.out.print("5. Stock mínimo (Solo Jefe): ");
            min = sc.nextInt();
            sc.nextLine();
        }

        System.out.print((emp.isEsSupervisor() ? "6. " : "5. ") + "Nombre del donante: ");
        String don = sc.nextLine();

        System.out.println(gestion.registrarProducto(cat, nom, cod, cant, min, don)
                ? "[ÉXITO] Producto registrado." : "[ERROR] Verifique código único y cantidades.");
    }

    private static void registrarEntradaMenu(Scanner sc, GestionInventario gestion) {
        System.out.print("Código del producto: ");
        String codEnt = sc.nextLine();
        System.out.print("Cantidad a ingresar: ");
        int cantEnt = sc.nextInt();
        sc.nextLine();
        int nuevo = gestion.registrarEntrada(codEnt, cantEnt);
        System.out.println(nuevo != -1 ? "[ÉXITO] Nuevo stock: " + nuevo : "[ERROR] Producto no encontrado o cantidad inválida.");
    }
}