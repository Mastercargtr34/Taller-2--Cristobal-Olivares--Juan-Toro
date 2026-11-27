import java.io.*;
import java.util.*;

/**
 * Resuelve el puzzle deslizante 3×3 (panel de MU/TH/UR 6000)
 * mediante backtracking con poda de movimiento inverso.
 */
public class PuzzleNostromo {

    private static final int[][] OBJETIVO = {
        {1, 2, 3},
        {4, 5, 6},
        {7, 8, 0}
    };

    private static final String[] DIRECCIONES = {"DERECHA", "ABAJO", "IZQUIERDA", "ARRIBA"};
    private static final int[] DF = {0, 1, 0, -1};
    private static final int[] DC = {1, 0, -1, 0};
    private static final int MAX_PROFUNDIDAD = 40;

    private static String nombreArchivoSeleccionado;

    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE DESBLOQUEO MU/TH/UR 6000 ===");
        System.out.println("USCSS Nostromo - Protocolo de emergencia\n");

        File archivoSeleccionado = seleccionarArchivoAleatorio();
        if (archivoSeleccionado == null) {
            System.out.println("ERROR: No se encontraron archivos de prueba (.txt).");
            return;
        }

        nombreArchivoSeleccionado = archivoSeleccionado.getName();
        System.out.println("Archivo seleccionado: " + nombreArchivoSeleccionado);

        int[][] tablero;
        try {
            tablero = leerTablero(archivoSeleccionado);
        } catch (IOException e) {
            System.out.println("ERROR de lectura: " + e.getMessage());
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR de formato: " + e.getMessage());
            return;
        }

        System.out.println("\nEstado inicial del panel:");
        imprimirTablero(tablero);

        if (!tieneSolucion(tablero)) {
            System.out.println("\nEl tablero no tiene solución (paridad impar de inversiones).");
            System.out.println("Consola bloqueada por seguridad.");
            return;
        }

        List<String> secuencia = new ArrayList<>();
        Set<String> visitados = new HashSet<>();
        visitados.add(tableroAString(tablero));

        boolean encontrado = resolver(tablero, -1, secuencia, visitados, 0);

        System.out.println("\n========== RESULTADO ==========");
        System.out.println("Archivo cargado: " + nombreArchivoSeleccionado);

        if (encontrado) {
            System.out.println("Secuencia de movimientos: " + formatearSecuencia(secuencia));
            System.out.println("Número total de pasos: " + secuencia.size());
            System.out.println("\nMatriz final (estado resuelto):");
            imprimirTablero(tablero);   // imprime el tablero real
            System.out.println("\n¡Panel desbloqueado! Acceso a MU/TH/UR 6000 concedido.");
        } else {
            System.out.println("No se encontró solución dentro del límite de profundidad (" + MAX_PROFUNDIDAD + ").");
        }
        System.out.println("===============================");
    }

    /**
     * Selecciona aleatoriamente un archivo .txt que comience con "tablero".
     * @return el archivo elegido o null si no hay ninguno
     */
    private static File seleccionarArchivoAleatorio() {
        File dir = new File(".");
        File[] archivos = dir.listFiles((d, n) ->
            n.toLowerCase().endsWith(".txt") && n.toLowerCase().startsWith("tablero"));

        if (archivos == null || archivos.length == 0) {
            archivos = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".txt"));
        }
        if (archivos == null || archivos.length == 0) return null;

        return archivos[new Random().nextInt(archivos.length)];
    }

    /**
     * Aqui lee y valida un tablero 3×3 desde un archivo de texto.
     */
    private static int[][] leerTablero(File archivo) throws IOException {
        int[][] tablero = new int[3][3];
        Set<Integer> vistos = new HashSet<>();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            for (int i = 0; i < 3; i++) {
                String linea = br.readLine();
                if (linea == null) throw new IllegalArgumentException("Menos de 3 líneas.");
                String[] partes = linea.trim().split("\\s+");
                if (partes.length != 3) throw new IllegalArgumentException("Línea " + (i+1) + " no tiene 3 números.");

                for (int j = 0; j < 3; j++) {
                    int val = Integer.parseInt(partes[j]);
                    if (val < 0 || val > 8) throw new IllegalArgumentException("Valor fuera de rango: " + val);
                    if (!vistos.add(val)) throw new IllegalArgumentException("Valor duplicado: " + val);
                    tablero[i][j] = val;
                }
            }
        }
        if (vistos.size() != 9) throw new IllegalArgumentException("No contiene todos los números 0-8.");
        return tablero;
    }

  
    private static boolean resolver(int[][] tablero, int movimientoPrevio,
                                    List<String> camino, Set<String> visitados,
                                    int profundidad) {

        if (esObjetivo(tablero)) return true;
        if (profundidad >= MAX_PROFUNDIDAD) return false;

        int f = -1, c = -1;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (tablero[i][j] == 0) { f = i; c = j; break; }
            }
            if (f != -1) break;
        }

        for (int dir = 0; dir < 4; dir++) {
            if (esMovimientoInverso(movimientoPrevio, dir)) continue;

            int nf = f + DF[dir];
            int nc = c + DC[dir];
            if (nf < 0 || nf >= 3 || nc < 0 || nc >= 3) continue;

            intercambiar(tablero, f, c, nf, nc);
            String estado = tableroAString(tablero);

            if (!visitados.contains(estado)) {
                visitados.add(estado);
                camino.add(DIRECCIONES[dir]);

                if (resolver(tablero, dir, camino, visitados, profundidad + 1)) {
                    return true; // no deshacemos: dejamos el tablero resuelto
                }

                camino.remove(camino.size() - 1);
                visitados.remove(estado);
            }

            intercambiar(tablero, f, c, nf, nc); // deshacer
        }
        return false;
    }

    /** Comprueba si el tablero es solucionable (paridad de inversiones). */
    private static boolean tieneSolucion(int[][] m) {
        int inv = 0;
        for (int i = 0; i < 9; i++) {
            int a = m[i / 3][i % 3];
            if (a == 0) continue;
            for (int j = i + 1; j < 9; j++) {
                int b = m[j / 3][j % 3];
                if (b != 0 && a > b) inv++;
            }
        }
        return inv % 2 == 0;
    }

    private static boolean esMovimientoInverso(int previo, int actual) {
        if (previo == -1) return false;
        return (previo == 0 && actual == 2) || (previo == 2 && actual == 0) ||
               (previo == 1 && actual == 3) || (previo == 3 && actual == 1);
    }

    private static void intercambiar(int[][] t, int f1, int c1, int f2, int c2) {
        int tmp = t[f1][c1];
        t[f1][c1] = t[f2][c2];
        t[f2][c2] = tmp;
    }

    private static boolean esObjetivo(int[][] t) {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (t[i][j] != OBJETIVO[i][j]) return false;
        return true;
    }

    private static String tableroAString(int[][] t) {
        StringBuilder sb = new StringBuilder(9);
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(t[i][j]);
        return sb.toString();
    }

    private static void imprimirTablero(int[][] t) {
        System.out.println("+---+---+---+");
        for (int i = 0; i < 3; i++) {
            System.out.print("|");
            for (int j = 0; j < 3; j++) {
                System.out.print(t[i][j] == 0 ? "   |" : " " + t[i][j] + " |");
            }
            System.out.println("\n+---+---+---+");
        }
    }

    private static String formatearSecuencia(List<String> movs) {
        return movs.isEmpty() ? "(ya estaba resuelto)" : String.join(" -> ", movs);
    }
}