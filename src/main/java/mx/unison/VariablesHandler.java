package mx.unison;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Manejador SAX encargado de extraer los valores numéricos de una o más variables
 * desde un documento XML utilizando estructuras del Java Collections API.
 */
public class VariablesHandler extends DefaultHandler {

    private final Set<String> variablesBuscadas;
    private final Map<String, List<Double>> datos;
    private final Set<String> etiquetasHoja;

    private String variableActual;
    private String elementoActual;
    private boolean elementoTieneHijos;
    private final StringBuilder bufferTexto;

    public VariablesHandler(String var) {
        this(Collections.singletonList(var));
    }

    public VariablesHandler(String... vars) {
        this(Arrays.asList(vars));
    }

    public VariablesHandler(List<String> vars) {
        super();
        this.variablesBuscadas = new LinkedHashSet<>();
        this.datos = new LinkedHashMap<>();
        this.etiquetasHoja = new TreeSet<>();
        this.bufferTexto = new StringBuilder();

        for (String v : vars) {
            if (v != null && !v.isBlank()) {
                String nombre = v.trim();
                this.variablesBuscadas.add(nombre);
                this.datos.put(nombre, new ArrayList<>());
            }
        }
    }

    @Override
    public void startDocument() throws SAXException {
        super.startDocument();
        variableActual = null;
        elementoActual = null;
        elementoTieneHijos = false;
        bufferTexto.setLength(0);
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        super.startElement(uri, localName, qName, attributes);

        if (variableActual != null) {
            throw new SAXException(new VariableNoNumericaException(
                variableActual, "<" + qName + "> (elemento compuesto)"
            ));
        }

        elementoActual = qName;
        elementoTieneHijos = false;
        bufferTexto.setLength(0);

        if (variablesBuscadas.contains(qName)) {
            variableActual = qName;
        }
    }

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        super.characters(ch, start, length);
        if (variableActual != null) {
            bufferTexto.append(ch, start, length);
        }
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        super.endElement(uri, localName, qName);

        if (!elementoTieneHijos && qName.equals(elementoActual)) {
            etiquetasHoja.add(qName);
        }
        elementoTieneHijos = true;

        if (variableActual != null && variableActual.equals(qName)) {
            String texto = bufferTexto.toString().trim();
            if (texto.isEmpty()) {
                throw new SAXException(new VariableNoNumericaException(variableActual, "(vacío)"));
            }
            try {
                double valor = Double.parseDouble(texto);
                if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                    throw new SAXException(new VariableNoNumericaException(variableActual, texto));
                }
                datos.get(variableActual).add(valor);
            } catch (NumberFormatException e) {
                throw new SAXException(new VariableNoNumericaException(variableActual, texto));
            } finally {
                variableActual = null;
                bufferTexto.setLength(0);
            }
        }
    }

    public List<Double> getValores(String variable) {
        List<Double> lista = datos.get(variable);
        return lista == null ? Collections.emptyList() : Collections.unmodifiableList(lista);
    }

    public Map<String, List<Double>> getDatos() {
        return Collections.unmodifiableMap(datos);
    }

    public Set<String> getEtiquetasDisponibles() {
        return Collections.unmodifiableSet(etiquetasHoja);
    }

    @Override
    public void warning(SAXParseException e) throws SAXException {
        System.err.println("Advertencia XML (línea " + e.getLineNumber() + "): " + e.getMessage());
    }

    @Override
    public void error(SAXParseException e) throws SAXException {
        throw e;
    }

    @Override
    public void fatalError(SAXParseException e) throws SAXException {
        throw e;
    }
}
