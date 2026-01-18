//PARTE 1 LIBRERIAS

//Libreria Scanner para poder obtener metodos de entrada del usuario
import java.util.Scanner;
//Libreria DecimalFormat nos ayuda a predefinir una mascara a los numeros periodicos
import java.text.DecimalFormat;


//----------------------------------------------------------------------------------------------------------------------
// PARTE 2 DECLARACION DE LIBRERIAS
public class main {
    //Definimos Scanner para tomar datos del usuario
    private static final Scanner scanner = new Scanner(System.in);
    //Ddefinimos formato decimal para mostrar resultados en tres decimales maximo
    private static final DecimalFormat df = new DecimalFormat("0.000");


    public static void main(String[] args) {

// -----------------------------------------------------------------------------------------------------------------
        // PARTE 3 DATOS DE LA ESCALA DE SAATY

        //Se muestra el menu para elegir valores en la escala de Saaty
        System.out.println("____Toma de Decisiones Bajo Certidumbre - PJA ____");
        //Aqui explico la escala de Saaty para que el usuario eliga
        System.out.println("Escala de Saaty: 1=Igualdad de importancia, 3=Moderado, 5=Mucho más Importante, 7=Muy Fuerte, 9=Extremadamente importante\n");

        // Pido el tamaño de n para poder saber cuantos criterios se van a comparar
        System.out.print("¿Cuántos criterios vas a evaluar? (n): ");
        int numCriterios = scanner.nextInt();
        scanner.nextLine();

        //Se declara el arreglo "nombreCriterios" para los nombres de los criterios
        String[] nombresCriterios = new String[numCriterios];
        // Se recorre el arreglo con el tamaño dado y guardado en la variable "numCriterios"
        for (int i = 0; i < numCriterios; i++) {
            System.out.print("Nombre del Criterio " + (i + 1) + ": ");
            //Cada que se recorre el arreglo se va preguntando el nombre del criterio
            nombresCriterios[i] = scanner.nextLine();
        }


// -----------------------------------------------------------------------------------------------------------------
        //PARTE 4 ALTERNATIVAS

        // Se pasa a la fase de las alternativas de cada criterio
        System.out.print("\n¿Cuántas alternativas tienes?: ");
        //Se crea otra variable para guardar el numero de alternativas en la variable "numAlternativas"
        int numAlternativas = scanner.nextInt();
        scanner.nextLine();

        // Como en el caso anterior se declara el arreglo donde se van a guardar las alternativas en "NombresAlternativas"
        String[] nombresAlternativas = new String[numAlternativas];
        // Se recorre el arreglo con el tamaño dado y guardado en la variable "numAlternativas"
        for (int i = 0; i < numAlternativas; i++) {
            System.out.print("Nombre de la Alternativa " + (i + 1) + ": ");
            nombresAlternativas[i] = scanner.nextLine();
        }

// -----------------------------------------------------------------------------------------------------------------
        // NUEVA PARTE: COMPARACIÓN DE LOS CRITERIOS (FALTABA ESTO)

        System.out.println("\n============================================");
        System.out.println(" PASO 1: COMPARACIÓN DE LOS CRITERIOS");
        System.out.println("============================================");

        // Llamamos a la función para llenar la matriz de criterios
        double[][] matrizCriterios = generarMatrizPorPares(numCriterios, nombresCriterios);

        // Calculamos los pesos globales de los criterios
        System.out.println("-> Calculando pesos globales de los Criterios...");
        double[] pesosCriterios = procesarMatriz(matrizCriterios, nombresCriterios);


// -----------------------------------------------------------------------------------------------------------------
        // PARTE 5: COMPARACIÓN DE ALTERNATIVAS

        // Se crea una matriz para guardar los resultados celda por celda
        // Filas = Alternativas
        // Columnas = Criterios
        double[][] matrizPesosLocales = new double[numAlternativas][numCriterios];

        // Repetimos el proceso para cada criterio (c)
        for (int c = 0; c < numCriterios; c++) {
            System.out.println("\n============================================");
            System.out.println(" " + (c + 1) + ": EVALUANDO ALTERNATIVAS BAJO EL CRITERIO: " + nombresCriterios[c].toUpperCase());
            System.out.println("============================================");
            System.out.println("¿Qué alternativa es mejor para ti considerando solo la " + nombresCriterios[c] + "?");

            // Llamamos la función que definimos abajo para generar la matriz
            double[][] matrizAlternativas = generarMatrizPorPares(numAlternativas, nombresAlternativas);
            //El resultado es una matriz cuadrada pequeña solo para ese criterio


            //Calculamos sus pesos locales con la otra función que declaramos en la parte de abajo
            System.out.println("-> Calculando ranking local para " + nombresCriterios[c] + "...");
            double[] pesosLocales = procesarMatriz(matrizAlternativas, nombresAlternativas);

            //Guardamos los pesos en la matriz declarada arriba para usarlos al final
            for (int a = 0; a < numAlternativas; a++) {
                matrizPesosLocales[a][c] = pesosLocales[a];
            }
        }


// -----------------------------------------------------------------------------------------------------------------
        // PARTE 6 DECISIÓN FINAL (CÁLCULO DE SCORE GLOBAL)

        System.out.println("\n============================================");
        System.out.println("       RESULTADO FINAL DE LA TOMA DE DECISIÓN");
        System.out.println("============================================");

        double maxScore = -1.0;     //Declaramos esta variable para encontrar el puntaje más alto
        int bestIndex = -1;         //Y en esta variable guardamos quién ganó

        // Recorremos cada Alternativa para calcular su nota final
        for (int a = 0; a < numAlternativas; a++) {
            double scoreGlobal = 0; // Declaramos en 0 el score global para que no se sumen las alternativas

            // Suma ponderada: Sumamos (PesoLocal * ImportanciaCriterio), el for recorre cada criterio
            for (int c = 0; c < numCriterios; c++) {
                scoreGlobal += matrizPesosLocales[a][c] * pesosCriterios[c]; //en la variable de "matrizPesosLocales" se obtiene la calificación de cada alternativa en el criterio "c" y y en la variable "pesosCriterio" que tan importante es ese criterio "c"
            } // por ejemplo si la U de A tiene un 0.8 en ubicación y el criterio de de ubicacion vale 0.2 -> suma: 0.8 * 0.2 = 0.16

            // Imprimimos el resultado final de esta alternativa
            System.out.println("Opción [" + nombresAlternativas[a] + "] Nota Final: " + df.format(scoreGlobal) +
                    " (" + df.format(scoreGlobal * 100) + "%)");

            // Revisamos si esta opción "scoreGlobal" es la más alta que el resultado actual "maxScore"
            if (scoreGlobal > maxScore) {
                maxScore = scoreGlobal;
                bestIndex = a;
            }
        }

        System.out.println("--------------------------------------------");
        System.out.println(">> LA MEJOR SELECCIÓN ES: " + nombresAlternativas[bestIndex]);
        System.out.println("============================================");
    }




//--------------------------------------------------------------------------------------------------------------------

    // METODO AUXILIAR QUE RECIBE LOS NOMBRES Y SE ENCARGA DE RELLENAR LA MATRIZ CON LOS PESOS QUE DA EL USUARIO
    public static double[][] generarMatrizPorPares(int n, String[] etiquetas) {
        double[][] matriz = new double[n][n];

        // Lleno la diagonal principal con 1.0
        for(int i=0; i<n; i++) {
            matriz[i][i] = 1.0;
        }

        System.out.println("\n--- Comparación por Pares ---");

        // Paso 2: Recorremos solo el triángulo superior de la matriz
        // (i = fila, j = columna). Empezamos j en i+1 para no comparar lo mismo.
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                System.out.println("\nComparando: [" + etiquetas[i] + "] vs [" + etiquetas[j] + "]");
                System.out.println("   1. " + etiquetas[i] + " es más importante.");
                System.out.println("   2. " + etiquetas[j] + " es más importante.");
                System.out.println("   0. Tienen IGUAL importancia.");
                System.out.print("¿Cuál eliges? (0, 1, 2): ");

                int seleccion = scanner.nextInt();
                double valorSaaty = 1.0;

                if (seleccion == 0) {
                    valorSaaty = 1.0;
                } else {
                    // Si el valor no es igual de importante pedimos la escala del 1 al 9
                    System.out.print("Introduce la intensidad (Escala Saaty 1-9): ");
                    double escala = scanner.nextDouble();

                    // Lógica de asignación y recíproco
                    if (seleccion == 1) {
                        // i es más importante (valor entero)
                        valorSaaty = escala;
                    } else {
                        // j es más importante (fracción inversa)
                        valorSaaty = 1.0 / escala;
                    }
                }

                // Guardamos el valor rellenamos el recíproco
                matriz[i][j] = valorSaaty;        // Ej: A vs B = 5
                matriz[j][i] = 1.0 / valorSaaty;  // Ej: B vs A = 0.2
            }
        }

        //Aqui llamamos a la funcion que imprime la matriz con los pesos relativos
        imprimirMatrizVisual(matriz, etiquetas, "MATRIZ DE COMPARACIÓN (Resultados)");

        // Se devuelve la matriz llena
        return matriz;
    }


// -----------------------------------------------------------------------------------------------------------------
    // MÉTODO AUXILIAR QUE PROCESAR MATRIZ SUMANDO LAS COLUMNAS, NORMALIZANDO Y SACANDO PROMEDIOS POR FILA

    // Se define el metodo que obtiene la matriz de pesos finales, recibiendo ya llena con los pesos y las eqtiquetas (los nombres que dio el usuario)
    public static double[] procesarMatriz(double[][] matriz, String[] etiquetas) {

        //Se crean algunos contenedores vacíos donde se guardaran los cálculos intermedios.
        int n = matriz.length;
        double[] sumasColumnas = new double[n];
        double[][] matrizNormalizada = new double[n][n];
        double[] pesos = new double[n];

        // Sumamos las columnas verticalmente
        for (int j = 0; j < n; j++) { //Recorremos cada columna
            double suma = 0; //Se reinicia la variable "suma" cada que se suma una nueva columna
            for (int i = 0; i < n; i++) {
                suma += matriz[i][j]; //Se va sumando cada valor de la columna
            }
            sumasColumnas[j] = suma; //Guardamos cada suma en el arreglo "sumasColumnas" o sea cada resultado de las columnas
        }

        // En este paso normalizamos y calculamos el promedio por fila
        System.out.println("\n>>____Tabla de pesos Calculados:____");

        // Recorremos fila por fila de la matriz recordando que i son las filas en nuestras matrices
        for (int i = 0; i < n; i++) {
            double sumaFila = 0; //Al igual que con la suma de las columnas, en las filas vamos reiniciando la variable de la suma cada que estamos en una nueva

            //Empezamos con la normalización, volvemos a hacer un ciclo for de las columnas (j)
            for (int j = 0; j < n; j++) {
                // División del valor entre la suma de su columna que habiamos obtenido
                matrizNormalizada[i][j] = matriz[i][j] / sumasColumnas[j]; // Dividimos el  (Valor de la celda / Suma total de su columna)
                sumaFila += matrizNormalizada[i][j]; //Mientras tanto sumamos los valores de la fila para posterior sacar el promedio
            }
            // Sacamos el peso es el promedio de la fila
            pesos[i] = sumaFila / n;

            // Imprimimos el resultado de inmediato para que el usuario lo vea
            System.out.println("   Peso de " + etiquetas[i] + ": " + df.format(pesos[i]) + " (" + df.format(pesos[i]*100) + "%)");
        }

        // En esta parte llamamos a la funcion de visualización de nuestra matriz ya normalizada
        imprimirMatrizVisual(matrizNormalizada, etiquetas, "MATRIZ NORMALIZADA (Detalle)");


        // ************************************************************************************************
        // ************************************************************************************************
        // >>>>>>>> NUEVA FUNCIONALIDAD: CÁLCULO DE CONSISTENCIA (VALIDAR SI LA MATRIZ TIENE LÓGICA) <<<<<<<<
        // ************************************************************************************************
        // ************************************************************************************************

        // Primero comparamos el tamaño de la matriz, si es de dos x dos pues siempre es consistente entonces pasamos directamente al else para decirle al usuario
        if (n > 2) { // Solo tiene sentido calcular consistencia si la matriz es mayor a 2x2

            // En este paso buscamos el valor "Eigenvalue principal" o Autovalor maximo
            double lambdaMax = 0;
            for (int i = 0; i < n; i++) {
                double vectorAxW = 0;
                for (int j = 0; j < n; j++) {
                    // Multiplicamos la matriz original por los pesos obtenidos
                    vectorAxW += matriz[i][j] * pesos[j];
                }
                // Acumulamos el promedio de consistencia
                lambdaMax += vectorAxW / pesos[i];
            }
            lambdaMax = lambdaMax / n; // Promedio final de Lambda




            // Calculamos el indice de consistencia (CI)
            // Fórmula: (LambdaMax - n) / (n - 1)
            double CI = (lambdaMax - n) / (n - 1);




            // Calculamos la relacion de consitencia  (CR)
            // Tabla de Índices Aleatorios (RI) estándar de Saaty, representan cuánto error habría si se llenara la matriz al azar, son elementos precalculados
            double[] RI_Table = {0.0, 0.0, 0.58, 0.90, 1.12, 1.24, 1.32, 1.41, 1.45, 1.49};

            // Obtenemos el RI correspondiente al tamaño n (protegiendo el índice)
            double RI = (n <= 10) ? RI_Table[n - 1] : 1.49; // ocupamos el operador ternario. Si por error ponemos 20 criterios, evita que el programa truene y usa el valor máximo (1.49) por defecto.


            double CR = CI / RI; // División final

            // Mostramos los resultados finales
            System.out.println("\n   [ANÁLISIS DE CONSISTENCIA]");
            System.out.println("   Lambda Max: " + df.format(lambdaMax));
            System.out.println("   Índice de Consistencia (CI): " + df.format(CI));
            System.out.println("   Relación de Consistencia (CR): " + df.format(CR));

            if (CR <= 0.10) {
                System.out.println("   >>> ESTADO: EXCELENTE. La matriz es consistente (CR <= 0.10).");
            } else {
                System.out.println("   >>> ESTADO: CUIDADO. La matriz es inconsistente (CR > 0.10).");
                System.out.println("   >>> SUGERENCIA: Revisa tus comparaciones, pueden ser contradictorias.");
            }


        } else {
            System.out.println("\n   [ANÁLISIS DE CONSISTENCIA]");
            System.out.println("   >>> NOTA: Las matrices de 2x2 o menores siempre se consideran consistentes.");
        }

        // ************************************************************************************************
        // >>>>>>>> FIN DE NUEVA FUNCIONALIDAD <<<<<<<<
        // ************************************************************************************************


        return pesos; // Devolvemos los porcentajes finales
    }





    // -----------------------------------------------------------------------------------------------------------------
    // Este metodo sirve exclusivamente para dibujar las tablas en la consola
    public static void imprimirMatrizVisual(double[][] matriz, String[] etiquetas, String titulo) {
        int n = matriz.length;
        System.out.println("\n------- " + titulo + " -------");

        // Imprimir cabecera de columnas
        System.out.print(String.format("%-15s", " ")); // Espacio esq superior
        for (String etiqueta : etiquetas) {
            // Aqui trunco los nombres largos para que no rompan la tabla
            String nombreCorto = (etiqueta.length() > 10) ? etiqueta.substring(0, 10) : etiqueta;
            System.out.print(String.format("%-12s", nombreCorto));
        }
        System.out.println();

        // Imprimir filas
        for (int i = 0; i < n; i++) {
            // Nombre de la fila
            String nombreCorto = (etiquetas[i].length() > 14) ? etiquetas[i].substring(0, 14) : etiquetas[i];
            System.out.print(String.format("%-15s", nombreCorto));

            // Valores de la fila
            for (int j = 0; j < n; j++) {
                System.out.print(String.format("%-12s", df.format(matriz[i][j])));
            }
            System.out.println();
        }
        System.out.println("-----------------------------------------");
    }
}