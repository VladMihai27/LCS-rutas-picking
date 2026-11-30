package picking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tests {

    static int ok = 0, fallos = 0;

    static void check(boolean condicion, String mensaje) {
        if (condicion) {
            ok++;
        } else {
            fallos++;
            System.out.println("FALLO: " + mensaje);
        }
    }

    static boolean esSubsecuencia(int[] s, int[] t) {
        int i = 0;
        for (int j = 0; j < t.length && i < s.length; j++) {
            if (s[i] == t[j]) i++;
        }
        return i == s.length;
    }

    // comprueba que las versiones dan la longitud esperada y una subsecuencia valida
    static void comprobar(List<String> plan, List<String> real, int esperado, boolean conA) {
        int[][] c = Lcs.codificar(plan, real);
        List<int[]> resultados = new ArrayList<>();
        resultados.add(Lcs.hirschberg(c[0], c[1]));
        resultados.add(Lcs.dinamica(c[0], c[1]));
        if (conA) resultados.add(Lcs.recursiva(c[0], c[1]));
        for (int[] r : resultados) {
            check(r.length == esperado, "da " + r.length + " y se esperaba " + esperado + " en " + plan + " / " + real);
            check(esSubsecuencia(r, c[0]) && esSubsecuencia(r, c[1]), "no es subsecuencia comun");
        }
    }

    public static void main(String[] args) {
        // casos limite
        comprobar(List.of(), List.of(), 0, true);
        comprobar(List.of("01-01-A", "01-02-A"), List.of(), 0, true);
        comprobar(List.of(), List.of("01-01-A"), 0, true);
        comprobar(List.of("01-01-A"), List.of("01-01-A"), 1, true);
        comprobar(List.of("01-01-A"), List.of("02-01-A"), 0, true);

        // casos de picking hechos a mano
        List<String> plan = List.of("01-03-A", "01-07-B", "02-12-A", "02-05-C", "03-02-A", "03-09-B");
        List<String> alReves = new ArrayList<>(plan);
        Collections.reverse(alReves);
        comprobar(plan, plan, 6, true);
        comprobar(plan, alReves, 1, true);
        comprobar(plan, List.of("01-03-A", "02-12-A", "01-07-B", "02-05-C", "03-02-A", "03-09-B"), 5, true);
        comprobar(plan, List.of("01-03-A", "01-07-B", "02-12-A", "03-02-A", "03-09-B"), 5, true);
        comprobar(plan, List.of("01-03-A", "02-12-A", "02-05-C", "03-02-A", "03-09-B", "01-07-B"), 5, true);

        // el pedido del bar
        comprobar(List.of("COC", "AGU", "ACE", "ARR", "LEJ"), List.of("COC", "ACE", "AGU", "LEJ"), 3, true);

        // informe
        Informe.Resultado inf = Informe.analizar(plan,
                List.of("01-03-A", "02-12-A", "02-05-C", "03-02-A", "04-01-D", "01-07-B"));
        check(inf.enSecuencia == 4, "informe: en secuencia");
        check(inf.fueraSecuencia == 1, "informe: 01-07-B se cogio al final");
        check(inf.noRecogidos == 1, "informe: 03-09-B no se cogio");
        check(inf.noPlanificados == 1, "informe: 04-01-D no estaba en el plan");

        // pedidos simulados: las tres versiones tienen que coincidir
        for (int s = 1; s <= 200; s++) {
            Simulador.Rutas p = Simulador.pedido(4 + s % 9, s);
            int[][] c = Lcs.codificar(p.plan, p.real);
            comprobar(p.plan, p.real, Lcs.dinamica(c[0], c[1]).length, true);
        }
        // turnos grandes: solo B y C
        for (int s = 1; s <= 10; s++) {
            Simulador.Rutas t = Simulador.turno(300 + 50 * s, s);
            int[][] c = Lcs.codificar(t.plan, t.real);
            comprobar(t.plan, t.real, Lcs.dinamica(c[0], c[1]).length, false);
        }

        if (fallos > 0) {
            System.out.println(fallos + " tests han fallado");
            System.exit(1);
        }
        System.out.println("Todos los tests correctos (" + ok + " comprobaciones)");
    }
}
