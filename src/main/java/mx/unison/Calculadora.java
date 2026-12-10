package mx.unison;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.SAXException;

public class Calculadora {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        if (args.length == 0) {
            System.err.println("Error: No se proporcionaron los argumentos requeridos.");
            mostrarUso();
            System.exit(1);
        }

        if (args.length == 1) {
            System.err.println("Error: Debes incluir al menos el nombre de una variable.");
            mostrarUso();
            System.exit(2);
        }

        if (args.length > 3) {
            System.err.println("Error: Se aceptan como máximo dos variables.");
            mostrarUso();
            System.exit(3);
        }

        Path rutaXml = Path.of(args[0]);
        List<String> variablesSolicitadas = new ArrayList<>();
        variablesSolicitadas.add(args[1].trim());
        if (args.length == 3) {
            variablesSolicitadas.add(args[2].trim());
        }

        if (!Files.exists(rutaXml)) {
            System.err.println("Error: No se puede abrir el documento XML. El archivo no existe: " + rutaXml);
            System.exit(4);
        }

        if (!Files.isRegularFile(rutaXml) || !Files.isReadable(rutaXml)) {
            System.err.println("Error: La ruta no corresponde a un archivo legible: " + rutaXml);
            System.exit(4);
        }

        VariablesHandler handler = new VariablesHandler(variablesSolicitadas);

        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser saxParser = factory.newSAXParser();
            saxParser.parse(rutaXml.toFile(), handler);
        } catch (SAXException e) {
            Throwable causa = e.getCause();
            if (causa == null) {
                causa = e.getException();
            }
            if (causa instanceof VariableNoNumericaException) {
                System.err.println("Error: " + causa.getMessage());
                System.exit(6);
            }
            System.err.println("Error al procesar el documento XML: " + e.getMessage());
            System.exit(7);
        } catch (IOException e) {
            System.err.println("Error: No se puede abrir o leer el documento XML: " + e.getMessage());
            System.exit(4);
        } catch (ParserConfigurationException e) {
            System.err.println("Error de configuración del parser SAX: " + e.getMessage());
            System.exit(7);
        }

        // Verificar que todas las variables solicitadas existan en el XML
        List<String> variablesFaltantes = new ArrayList<>();
        for (String var : variablesSolicitadas) {
            if (handler.getValores(var).isEmpty()) {
                variablesFaltantes.add(var);
            }
        }

        if (!variablesFaltantes.isEmpty()) {
            System.err.println("Error: No se encontró la(s) variable(s) en el documento XML: " + variablesFaltantes);
            Set<String> disponibles = handler.getEtiquetasDisponibles();
            if (!disponibles.isEmpty()) {
                System.err.println("Variables detectadas en el documento: " + disponibles);
            }
            System.exit(5);
        }

        System.out.println("====================================================");
        System.out.println("  CALCULADORA ESTADÍSTICA XML");
        System.out.println("====================================================");
        System.out.println("Archivo: " + rutaXml.getFileName());
        System.out.println();

        for (String var : variablesSolicitadas) {
            mostrarEstadisticas(var, handler.getValores(var));
        }

        if (variablesSolicitadas.size() == 2) {
            String var1 = variablesSolicitadas.get(0);
            String var2 = variablesSolicitadas.get(1);
            List<Double> valores1 = handler.getValores(var1);
            List<Double> valores2 = handler.getValores(var2);

            try {
                double correlacion = Estadisticas.calcularCorrelacion(valores1, valores2);
                System.out.println("----------------------------------------------------");
                System.out.printf("Correlación de Pearson (%s vs %s): %.6f%n", var1, var2, correlacion);
                System.out.println("----------------------------------------------------");
            } catch (IllegalArgumentException e) {
                System.err.println("Error al calcular la correlación: " + e.getMessage());
                System.exit(8);
            }
        }
    }

    private static void mostrarEstadisticas(String variable, List<Double> valores) {
        double media = Estadisticas.calcularMedia(valores);
        double varianza = Estadisticas.calcularVarianza(valores);
        double desviacion = Estadisticas.calcularDesviacionEstandar(valores);
        double maximo = Estadisticas.calcularMaximo(valores);
        double minimo = Estadisticas.calcularMinimo(valores);

        System.out.println("Variable: " + variable + " (n = " + valores.size() + ")");
        System.out.printf("  Media:               %.4f%n", media);
        System.out.printf("  Varianza:            %.4f%n", varianza);
        System.out.printf("  Desviación estándar: %.4f%n", desviacion);
        System.out.printf("  Valor máximo:        %.4f%n", maximo);
        System.out.printf("  Valor mínimo:        %.4f%n", minimo);
        System.out.println();
    }

    private static void mostrarUso() {
        System.err.println("Uso: java mx.unison.Calculadora <archivo.xml> <variable1> [variable2]");
    }
}
