package picking;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lcs {

    // Version A: recursiva directa, sin guardar resultados
    public static int[] recursiva(int[] plan, int[] real) {
        return rec(plan, real, plan.length, real.length);
    }

    static int[] rec(int[] plan, int[] real, int i, int j) {
        if (i == 0 || j == 0) return new int[0];
        if (plan[i - 1] == real[j - 1]) {
            int[] r = rec(plan, real, i - 1, j - 1);
            r = Arrays.copyOf(r, r.length + 1);
            r[r.length - 1] = plan[i - 1];
            return r;
        }
        int[] a = rec(plan, real, i - 1, j);
        int[] b = rec(plan, real, i, j - 1);
        if (a.length >= b.length) return a;
        return b;
    }

    // Version C: programacion dinamica con la tabla completa
    public static int[] dinamica(int[] plan, int[] real) {
        int m = plan.length, n = real.length;
        int[][] L = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (plan[i - 1] == real[j - 1]) L[i][j] = L[i - 1][j - 1] + 1;
                else L[i][j] = Math.max(L[i - 1][j], L[i][j - 1]);
            }
        }
        // recorrer la tabla hacia atras para sacar los picks
        int[] res = new int[L[m][n]];
        int k = res.length - 1, i = m, j = n;
        while (i > 0 && j > 0) {
            if (plan[i - 1] == real[j - 1]) {
                res[k--] = plan[i - 1];
                i--;
                j--;
            } else if (L[i - 1][j] >= L[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        return res;
    }

    // Version B: Hirschberg (divide y venceras)
    public static int[] hirschberg(int[] plan, int[] real) {
        List<Integer> res = new ArrayList<>();
        hirsch(plan, 0, plan.length, real, 0, real.length, res);
        int[] r = new int[res.size()];
        for (int i = 0; i < r.length; i++) r[i] = res.get(i);
        return r;
    }

    static void hirsch(int[] plan, int p1, int p2, int[] real, int r1, int r2, List<Integer> res) {
        if (p2 - p1 == 0 || r2 - r1 == 0) return;
        if (p2 - p1 == 1) {
            for (int j = r1; j < r2; j++) {
                if (real[j] == plan[p1]) {
                    res.add(plan[p1]);
                    return;
                }
            }
            return;
        }
        int mitad = (p1 + p2) / 2;
        int[] f = filaDelante(plan, p1, mitad, real, r1, r2);
        int[] b = filaDetras(plan, mitad, p2, real, r1, r2);

        // buscar donde cortar la parte real
        int corte = 0, mejor = -1;
        for (int j = 0; j <= r2 - r1; j++) {
            if (f[j] + b[j] > mejor) {
                mejor = f[j] + b[j];
                corte = j;
            }
        }
        hirsch(plan, p1, mitad, real, r1, r1 + corte, res);
        hirsch(plan, mitad, p2, real, r1 + corte, r2, res);
    }

    // ultima fila de la tabla pero guardando solo dos filas
    static int[] filaDelante(int[] plan, int p1, int p2, int[] real, int r1, int r2) {
        int n = r2 - r1;
        int[] anterior = new int[n + 1];
        int[] actual = new int[n + 1];
        for (int i = p1; i < p2; i++) {
            actual[0] = 0;
            for (int j = 1; j <= n; j++) {
                if (plan[i] == real[r1 + j - 1]) actual[j] = anterior[j - 1] + 1;
                else actual[j] = Math.max(anterior[j], actual[j - 1]);
            }
            int[] aux = anterior;
            anterior = actual;
            actual = aux;
        }
        return anterior;
    }

    // lo mismo pero empezando por el final
    static int[] filaDetras(int[] plan, int p1, int p2, int[] real, int r1, int r2) {
        int n = r2 - r1;
        int[] anterior = new int[n + 1];
        int[] actual = new int[n + 1];
        for (int i = p2 - 1; i >= p1; i--) {
            actual[n] = 0;
            for (int j = n - 1; j >= 0; j--) {
                if (plan[i] == real[r1 + j]) actual[j] = anterior[j + 1] + 1;
                else actual[j] = Math.max(anterior[j], actual[j + 1]);
            }
            int[] aux = anterior;
            anterior = actual;
            actual = aux;
        }
        return anterior;
    }

    // pasa las ubicaciones a numeros (la misma ubicacion siempre tiene el mismo numero)
    public static int[][] codificar(List<String> plan, List<String> real) {
        Map<String, Integer> ids = new HashMap<>();
        int[] p = new int[plan.size()];
        int[] r = new int[real.size()];
        for (int i = 0; i < p.length; i++) {
            ids.putIfAbsent(plan.get(i), ids.size());
            p[i] = ids.get(plan.get(i));
        }
        for (int i = 0; i < r.length; i++) {
            ids.putIfAbsent(real.get(i), ids.size());
            r[i] = ids.get(real.get(i));
        }
        return new int[][] {p, r};
    }
}
