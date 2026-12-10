package mx.unison;

import java.util.Collections;
import java.util.List;

/**
 * Utilidad para el cálculo de estadísticas descriptivas y correlación de Pearson
 * sobre listas numéricas del Java Collections API.
 */
public final class Estadisticas {

    private Estadisticas() {
    }

    public static double calcularMedia(List<Double> valores) {
        validarListaNoVacia(valores);
        double suma = 0.0;
        for (double v : valores) {
            suma += v;
        }
        return suma / valores.size();
    }

    /**
     * Calcula la varianza muestral (n - 1 en el denominador para n > 1; 0.0 si n == 1).
     */
    public static double calcularVarianza(List<Double> valores) {
        validarListaNoVacia(valores);
        if (valores.size() == 1) {
            return 0.0;
        }
        double media = calcularMedia(valores);
        double sumaCuadrados = 0.0;
        for (double v : valores) {
            double diff = v - media;
            sumaCuadrados += diff * diff;
        }
        return sumaCuadrados / (valores.size() - 1);
    }

    public static double calcularDesviacionEstandar(List<Double> valores) {
        return Math.sqrt(calcularVarianza(valores));
    }

    public static double calcularMaximo(List<Double> valores) {
        validarListaNoVacia(valores);
        return Collections.max(valores);
    }

    public static double calcularMinimo(List<Double> valores) {
        validarListaNoVacia(valores);
        return Collections.min(valores);
    }

    /**
     * Calcula el coeficiente de correlación lineal de Pearson entre dos variables.
     */
    public static double calcularCorrelacion(List<Double> x, List<Double> y) {
        validarListaNoVacia(x);
        validarListaNoVacia(y);
        if (x.size() != y.size()) {
            throw new IllegalArgumentException(
                "Las variables tienen diferente cantidad de observaciones ("
                + x.size() + " vs " + y.size() + ")."
            );
        }
        if (x.size() < 2) {
            throw new IllegalArgumentException(
                "Se requieren al menos 2 observaciones para calcular la correlación."
            );
        }

        double mediaX = calcularMedia(x);
        double mediaY = calcularMedia(y);

        double sumXY = 0.0;
        double sumX2 = 0.0;
        double sumY2 = 0.0;

        for (int i = 0; i < x.size(); i++) {
            double dx = x.get(i) - mediaX;
            double dy = y.get(i) - mediaY;
            sumXY += dx * dy;
            sumX2 += dx * dx;
            sumY2 += dy * dy;
        }

        double denominador = Math.sqrt(sumX2 * sumY2);
        if (denominador == 0.0) {
            throw new IllegalArgumentException(
                "No se puede calcular la correlación porque al menos una variable es constante (desviación estándar = 0)."
            );
        }

        return sumXY / denominador;
    }

    private static void validarListaNoVacia(List<Double> valores) {
        if (valores == null || valores.isEmpty()) {
            throw new IllegalArgumentException("La lista de valores no puede estar vacía.");
        }
    }
}
