# Calculadora Estadística XML

Aplicación de consola en Java que analiza documentos XML mediante **SAX** (`SAXParser` + `DefaultHandler`), almacena los datos numéricos con el **Java Collections API** (`Map`, `List`, `Set`, `ArrayList`, `LinkedHashMap`, `LinkedHashSet`, `TreeSet`, `Collections`) y calcula estadísticas descriptivas para una o dos variables (incluyendo el coeficiente de correlación lineal de Pearson cuando se proporcionan dos variables).

## Estructura del proyecto

```text
calculadora_xml/
├── build.gradle
├── settings.gradle
├── README.md
├── startup_profits.xml
├── startup_profits.xsd
├── user_behavior_dataset.xml
├── user_behavior_dataset.xsd
└── src/
    └── main/
        └── java/
            └── mx/
                └── unison/
                    ├── Calculadora.java
                    ├── VariablesHandler.java
                    ├── Estadisticas.java
                    └── VariableNoNumericaException.java
```

## Clases principales

- **`mx.unison.VariablesHandler`**: extiende `DefaultHandler` (SAX) para leer en una sola pasada una o dos variables del XML, acumulando caracteres en un `StringBuilder`, almacenando valores en `Map<String, List<Double>>` (`LinkedHashMap` + `ArrayList`), registrando las etiquetas hoja disponibles en un `TreeSet<String>` y lanzando `VariableNoNumericaException` si encuentra un valor no numérico o un elemento compuesto.
- **`mx.unison.Estadisticas`**: calcula:
  - Media aritmética ($\bar{x}$)
  - Varianza muestral ($s^2$, con denominador $n - 1$ para $n > 1$)
  - Desviación estándar muestral ($s = \sqrt{s^2}$)
  - Valor máximo (`Collections.max`) y valor mínimo (`Collections.min`)
  - Coeficiente de correlación de Pearson ($r$) entre dos variables
- **`mx.unison.VariableNoNumericaException`**: excepción personalizada para reportar valores no numéricos junto con el nombre de la variable y el texto inválido detectado.
- **`mx.unison.Calculadora`**: punto de entrada CLI con validación de argumentos, verificación del archivo XML, invocación del parser SAX y manejo detallado de excepciones.

## Compilación y ejecución

### Con `javac` y `java`

```bash
javac -encoding UTF-8 -d build/classes/java/main src/main/java/mx/unison/*.java
```

Una variable:

```bash
java -cp build/classes/java/main mx.unison.Calculadora startup_profits.xml profit
```

Dos variables (estadísticas individuales + correlación de Pearson):

```bash
java -cp build/classes/java/main mx.unison.Calculadora startup_profits.xml rd_spend profit
java -cp build/classes/java/main mx.unison.Calculadora user_behavior_dataset.xml screen_time_hours battery_drain
```

## Ejemplos de salida verificados

### `startup_profits.xml` (`rd_spend` y `profit`, `n = 50`)

```text
====================================================
  CALCULADORA ESTADÍSTICA XML
====================================================
Archivo: startup_profits.xml

Variable: rd_spend (n = 50)
  Media:               73721.6156
  Varianza:            2107017150.1675
  Desviación estándar: 45902.2565
  Valor máximo:        165349.2000
  Valor mínimo:        0.0000

Variable: profit (n = 50)
  Media:               112012.6392
  Varianza:            1624588173.4112
  Desviación estándar: 40306.1803
  Valor máximo:        192261.8300
  Valor mínimo:        14681.4000

----------------------------------------------------
Correlación de Pearson (rd_spend vs profit): 0.972900
----------------------------------------------------
```

### `user_behavior_dataset.xml` (`screen_time_hours` y `battery_drain`, `n = 700`)

```text
Variable: screen_time_hours (n = 700)
  Media:               5.2727
  Varianza:            9.4162
  Desviación estándar: 3.0686
  Valor máximo:        12.0000
  Valor mínimo:        1.0000

Variable: battery_drain (n = 700)
  Media:               1525.1586
  Varianza:            670984.4655
  Desviación estándar: 819.1364
  Valor máximo:        2993.0000
  Valor mínimo:        302.0000

Correlación de Pearson (screen_time_hours vs battery_drain): 0.948983
```

## Manejo de errores y códigos de salida

| Código | Situación detectada | Ejemplo de prueba |
|---|---|---|
| `1` | No se proporcionaron argumentos | `java -cp ... mx.unison.Calculadora` |
| `2` | Falta el nombre de la variable | `java -cp ... mx.unison.Calculadora startup_profits.xml` |
| `3` | Más de dos variables especificadas | `java -cp ... mx.unison.Calculadora startup_profits.xml a b c` |
| `4` | El archivo XML no existe o no se puede leer | `java -cp ... mx.unison.Calculadora no_existe.xml profit` |
| `5` | Variable inexistente (lista las etiquetas detectadas en el XML) | `java -cp ... mx.unison.Calculadora startup_profits.xml ganancias` |
| `6` | Variable no numérica o elemento compuesto | `java -cp ... mx.unison.Calculadora startup_profits.xml state` |
| `7` | Error al parsear el documento XML | XML mal formado o fallo de configuración SAX |
| `8` | No es posible calcular correlación (distinto `n`, `n < 2` o desviación estándar `0`) | Variables con distinta cantidad de registros |
