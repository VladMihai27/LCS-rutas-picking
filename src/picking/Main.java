package picking;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

// Lanza todos los experimentos y guarda los resultados en la carpeta results
public class Main {

    static String[] series = {
        "1. Pedidos pequeños (horeca)",
        "2. Ruta invertida (peor caso de A)",
        "3. Turnos de un preparador (1000 picks = 1 dia, 5000 = 1 semana)"
    };
    static String[] tipos = {"pedido", "invertida", "turno"};
    static int[][] tamanos = {
        {6, 8, 10, 12, 14, 16},
        {6, 8, 10, 12, 14},
        {1000, 2000, 3000, 4000, 5000}
    };
    static int LIMITE = 120; // segundos

    public static void main(String[] args) throws Exception {
        List<String> csv = new ArrayList<>();
        csv.add("serie;version;picks_plan;picks_reales;en_secuencia;cumplimiento;cpu_ms;mem_KB");
        List<String> md = new ArrayList<>();

        for (int s = 0; s < series.length; s++) {
            String[] versiones = {"A", "B", "C"};
            if (tipos[s].equals("turno")) versiones = new String[] {"B", "C"}; // A no acabaria nunca

            System.out.println("\n" + series[s]);
            md.add("");
            md.add("### " + series[s]);
            md.add("");
            md.add("| Picks plan | Picks reales | En secuencia | Cumplimiento | CPU A (ms) | CPU B (ms) | CPU C (ms) | Mem A (KB) | Mem B (KB) | Mem C (KB) |");
            md.add("|---|---|---|---|---|---|---|---|---|---|");

            for (int n : tamanos[s]) {
                Map<String, String[]> res = new HashMap<>();
                for (String v : versiones) {
                    String[] r = medir(v, n, tipos[s]);
                    res.put(v, r);
                    if (r == null) {
                        System.out.println("  " + v + "  n=" + n + "  mas de " + LIMITE + " s");
                        csv.add(series[s] + ";" + v + ";" + n + ";;;;> " + LIMITE + " s;");
                    } else {
                        System.out.println("  " + v + "  n=" + n + "  lcs=" + r[1] + "  cpu=" + r[3] + " ms  mem=" + r[4] + " KB");
                        csv.add(series[s] + ";" + v + ";" + n + ";" + String.join(";", r));
                    }
                }
                String[] c = res.get("C");
                md.add("| " + n + " | " + c[0] + " | " + c[1] + " | " + c[2] + " % | "
                        + celda(res, "A", 3) + " | " + celda(res, "B", 3) + " | " + celda(res, "C", 3) + " | "
                        + celda(res, "A", 4) + " | " + celda(res, "B", 4) + " | " + celda(res, "C", 4) + " |");
            }
        }

        Files.createDirectories(Path.of("results"));
        Files.write(Path.of("results", "resultados.csv"), csv);
        Files.write(Path.of("results", "resultados.md"), md);
        for (String linea : md) System.out.println(linea);
        System.out.println("\nResultados guardados en results/");
    }

    static String celda(Map<String, String[]> res, String v, int campo) {
        if (!res.containsKey(v)) return "—";
        if (res.get(v) == null) return "> " + LIMITE + " s";
        return res.get(v)[campo];
    }

    // lanza Medir en otra JVM. Devuelve {picksReales, lcs, cumplimiento, cpuMs, memKB}
    // o null si tarda mas del limite
    static String[] medir(String v, int n, String tipo) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process p = new ProcessBuilder(java, "-XX:+UseSerialGC", "-Xmn8m", "-Xmx1g",
                "-cp", System.getProperty("java.class.path"), "picking.Medir", v, "" + n, tipo).start();
        if (!p.waitFor(LIMITE, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            return null;
        }
        return new String(p.getInputStream().readAllBytes()).trim().split(";");
    }
}
