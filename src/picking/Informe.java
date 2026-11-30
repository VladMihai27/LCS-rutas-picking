package picking;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Informe de cumplimiento de ruta.
// Sin argumentos usa un turno simulado. Con dos ficheros (plan y real, una ubicacion
// por linea) analiza esos datos.
public class Informe {

    public static class Resultado {
        int planificados, confirmados, enSecuencia, fueraSecuencia, noRecogidos, noPlanificados;
        double cumplimiento, ms;
        List<String> estados = new ArrayList<>();
    }

    static List<String> leerFichero(String nombre) throws IOException {
        List<String> res = new ArrayList<>();
        for (String linea : Files.readAllLines(Path.of(nombre))) {
            String u = linea.split("[;,]")[0].trim();
            if (!u.isEmpty() && !u.startsWith("#") && !u.equalsIgnoreCase("ubicacion")) res.add(u);
        }
        return res;
    }

    // marca que posiciones de la secuencia forman parte de la lcs
    static boolean[] marcar(int[] lcs, int[] sec) {
        boolean[] marcas = new boolean[sec.length];
        int k = 0;
        for (int j = 0; j < sec.length && k < lcs.length; j++) {
            if (sec[j] == lcs[k]) {
                marcas[j] = true;
                k++;
            }
        }
        return marcas;
    }

    public static Resultado analizar(List<String> planTxt, List<String> realTxt) {
        int[][] c = Lcs.codificar(planTxt, realTxt);
        int[] plan = c[0], real = c[1];
        Resultado res = new Resultado();

        long t0 = System.nanoTime();
        int[] lcs = Lcs.hirschberg(plan, real);
        res.ms = (System.nanoTime() - t0) / 1e6;

        boolean[] okPlan = marcar(lcs, plan);
        boolean[] okReal = marcar(lcs, real);

        // picks reales que se han quedado fuera de la lcs
        Map<Integer, Integer> sobran = new HashMap<>();
        for (int j = 0; j < real.length; j++) {
            if (!okReal[j]) sobran.put(real[j], sobran.getOrDefault(real[j], 0) + 1);
        }

        for (int i = 0; i < plan.length; i++) {
            if (okPlan[i]) {
                res.estados.add("en secuencia");
            } else if (sobran.getOrDefault(plan[i], 0) > 0) {
                // se recogio pero en otro momento
                sobran.put(plan[i], sobran.get(plan[i]) - 1);
                res.estados.add("fuera de secuencia");
                res.fueraSecuencia++;
            } else {
                res.estados.add("no recogido");
                res.noRecogidos++;
            }
        }
        for (int x : sobran.values()) res.noPlanificados += x;

        res.planificados = plan.length;
        res.confirmados = real.length;
        res.enSecuencia = lcs.length;
        if (plan.length == 0) res.cumplimiento = 100;
        else res.cumplimiento = 100.0 * lcs.length / plan.length;
        return res;
    }

    static void imprimir(Resultado r, String titulo) {
        System.out.println("\n=== " + titulo + " ===");
        System.out.println("Picks planificados:          " + r.planificados);
        System.out.println("Picks confirmados:           " + r.confirmados);
        System.out.println("En el orden planificado:     " + r.enSecuencia);
        System.out.printf("Cumplimiento de ruta:        %.1f %%%n", r.cumplimiento);
        System.out.println("Fuera de secuencia:          " + r.fueraSecuencia);
        System.out.println("No recogidos:                " + r.noRecogidos);
        System.out.println("Ubicaciones no planificadas: " + r.noPlanificados);
        System.out.printf("Tiempo de calculo:           %.1f ms%n", r.ms);
    }

    public static void main(String[] args) throws IOException {
        if (args.length >= 2) {
            imprimir(analizar(leerFichero(args[0]), leerFichero(args[1])), args[0] + " / " + args[1]);
            return;
        }
        Simulador.Rutas turno = Simulador.turno(1000, 2026);
        imprimir(analizar(turno.plan, turno.real), "Turno simulado de 1000 picks");

        Simulador.Rutas p = turno.pedidos.get(0);
        Resultado r = analizar(p.plan, p.real);
        imprimir(r, "Primer pedido del turno");
        System.out.println("\n  N   Plan      Real      Estado");
        for (int i = 0; i < Math.max(p.plan.size(), p.real.size()); i++) {
            String pl = i < p.plan.size() ? p.plan.get(i) : "";
            String re = i < p.real.size() ? p.real.get(i) : "";
            String es = i < r.estados.size() ? r.estados.get(i) : "";
            System.out.printf("  %-3d %-8s  %-8s  %s%n", i + 1, pl, re, es);
        }
    }
}
