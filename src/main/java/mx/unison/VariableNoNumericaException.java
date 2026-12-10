package mx.unison;

/**
 * Excepción lanzada cuando una variable solicitada en el XML contiene un valor no numérico.
 */
public class VariableNoNumericaException extends Exception {
    private final String variable;
    private final String valorInvalido;

    public VariableNoNumericaException(String variable, String valorInvalido) {
        super("La variable '" + variable + "' no es numérica (valor encontrado: '" + valorInvalido + "').");
        this.variable = variable;
        this.valorInvalido = valorInvalido;
    }

    public String getVariable() {
        return variable;
    }

    public String getValorInvalido() {
        return valorInvalido;
    }
}
