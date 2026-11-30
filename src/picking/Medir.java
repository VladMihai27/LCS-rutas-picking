package picking;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Mide una version con un tamaño. Main lo lanza en una JVM aparte para que
// la memoria de una prueba no afecte a la siguiente.
// Uso: java picking.Medir A|B|C n pedido|invertida|turno
public class Medir {

    public static void main(String[] args) {
        String version = args[0];
        int n = Integer.parseInt(args[1]);
        String tipo = args[2];

        Simulador.Rutas datos;
        if (tipo.equals("pedido")) datos = Simulador.pedido(n, n);
        else if (tipo.equals("invertida")) datos = Simulador.rutaInvertida(n, n);
        else datos = Simulador.turno(n, n);
        int[][] c = Lcs.codificar(datos.plan, datos.real);

        // memoria: pico del heap en la primera ejecucion
        List<MemoryPoolMXBean> pools = new ArrayList<>();
        for (MemoryPoolMXBean p : ManagementFactory.getMemoryPoolMXBeans()) {
            if (p.getType() == MemoryType.HEAP) pools.add(p);
        }
        System.gc();
        long antes = 0;
        for (MemoryPoolMXBean p : pools) {
            antes += p.getUsage().getUsed();
            p.resetPeakUsage();
        }
        int[] lcs = ejecutar(version, c[0], c[1]);
        long pico = 0;
        for (MemoryPoolMXBean p : pools) pico += p.getPeakUsage().getUsed();
        long memKB = Math.max(0, pico - antes) / 1024;

        // tiempo de CPU: media de varias repeticiones (minimo 3 y 500 ms, como mucho 5 s)
        ThreadMXBean hilo = ManagementFactory.getThreadMXBean();
        long t0 = hilo.getCurrentThreadCpuTime();
        int reps = 0;
        double ms = 0;
        while ((reps < 3 || ms < 500) && ms < 5000) {
            ejecutar(version, c[0], c[1]);
            reps++;
            ms = (hilo.getCurrentThreadCpuTime() - t0) / 1e6;
        }

        Locale es = Locale.forLanguageTag("es-ES");
        double cumplimiento = 100.0 * lcs.length / c[0].length;
        System.out.println(c[1].length + ";" + lcs.length + ";" + String.format(es, "%.1f", cumplimiento)
                + ";" + String.format(es, "%.3f", ms / reps) + ";" + memKB);
    }

    static int[] ejecutar(String version, int[] plan, int[] real) {
        if (version.equals("A")) return Lcs.recursiva(plan, real);
        if (version.equals("B")) return Lcs.hirschberg(plan, real);
        return Lcs.dinamica(plan, real);
    }
}
