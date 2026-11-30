package picking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

// Simula rutas de picking de un almacen (datos inventados).
// Ubicaciones PP-MM-N: 20 pasillos, 30 modulos y 4 niveles.
// Los 4 primeros pasillos son los de mas rotacion y se llevan el 60% de los picks.
// La ruta planificada va en S y el preparador a veces no la sigue.
public class Simulador {

    static String[] NIVELES = {"A", "B", "C", "D"};

    public static class Rutas {
        public List<String> plan = new ArrayList<>();
        public List<String> real = new ArrayList<>();
        public List<Rutas> pedidos = new ArrayList<>();
    }

    static int[] ubicacionAlAzar(Random rnd) {
        int pasillo;
        if (rnd.nextDouble() < 0.6) pasillo = 1 + rnd.nextInt(4);
        else pasillo = 5 + rnd.nextInt(16);
        return new int[] {pasillo, 1 + rnd.nextInt(30), rnd.nextInt(4)};
    }

    static String codigo(int[] u) {
        return String.format("%02d-%02d-%s", u[0], u[1], NIVELES[u[2]]);
    }

    // orden de la ruta en S: en los pasillos impares se sube y en los pares se baja
    static int compararRuta(int[] a, int[] b) {
        if (a[0] != b[0]) return a[0] - b[0];
        if (a[1] != b[1]) {
            if (a[0] % 2 == 1) return a[1] - b[1];
            else return b[1] - a[1];
        }
        return a[2] - b[2];
    }

    static List<String> planPedido(int lineas, Random rnd) {
        List<int[]> ubis = new ArrayList<>();
        Set<String> usadas = new HashSet<>();
        while (ubis.size() < lineas) {
            int[] u = ubicacionAlAzar(rnd);
            if (usadas.add(codigo(u))) ubis.add(u);
        }
        ubis.sort(Simulador::compararRuta);
        List<String> plan = new ArrayList<>();
        for (int[] u : ubis) plan.add(codigo(u));
        return plan;
    }

    // lo que hace de verdad el preparador
    static List<String> recorridoReal(List<String> plan, Random rnd) {
        List<String> real = new ArrayList<>();
        List<String> paraElFinal = new ArrayList<>();
        for (String u : plan) {
            double r = rnd.nextDouble();
            if (r < 0.02) continue;                                     // rotura de stock (2%)
            else if (r < 0.04) real.add(codigo(ubicacionAlAzar(rnd)));  // otra ubicacion (2%)
            else if (r < 0.07) paraElFinal.add(u);                      // lo deja para el final (3%)
            else real.add(u);
        }
        // coge antes el siguiente (8%)
        for (int j = 0; j < real.size() - 1; j++) {
            if (rnd.nextDouble() < 0.08) {
                Collections.swap(real, j, j + 1);
                j++;
            }
        }
        real.addAll(paraElFinal);
        return real;
    }

    public static Rutas pedido(int lineas, long semilla) {
        Random rnd = new Random(semilla);
        Rutas r = new Rutas();
        r.plan = planPedido(lineas, rnd);
        r.real = recorridoReal(r.plan, rnd);
        return r;
    }

    // el preparador hace la ruta al reves (peor caso para la version A)
    public static Rutas rutaInvertida(int lineas, long semilla) {
        Rutas r = new Rutas();
        r.plan = planPedido(lineas, new Random(semilla));
        r.real = new ArrayList<>(r.plan);
        Collections.reverse(r.real);
        return r;
    }

    // turno: pedidos de 10 a 40 lineas seguidos hasta llegar a los picks pedidos
    public static Rutas turno(int picks, long semilla) {
        Random rnd = new Random(semilla);
        Rutas t = new Rutas();
        while (t.plan.size() < picks) {
            int lineas = Math.min(10 + rnd.nextInt(31), picks - t.plan.size());
            Rutas p = new Rutas();
            p.plan = planPedido(lineas, rnd);
            p.real = recorridoReal(p.plan, rnd);
            t.pedidos.add(p);
            t.plan.addAll(p.plan);
            t.real.addAll(p.real);
        }
        return t;
    }
}
