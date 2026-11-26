Código Java – Invernadero Inteligente
public class InvernaderoInteligente {

    // =====================================
    // CALIBRACION DE SENSORES
    // =====================================

    static final int SUELO_SECO = 3800;
    static final int SUELO_HUMEDO = 2601;
    static final int AGUA_MINIMA = 1500;

    // =====================================
    // VARIABLES DE LOS SENSORES
    // =====================================

    static int sueloRaw1 = 0;
    static int sueloRaw2 = 0;
    static int aguaRaw = 0;

    static int humedadSuelo1 = 0;
    static int humedadSuelo2 = 0;

    // =====================================
    // ESTADOS DE LOS COMPONENTES
    // =====================================

    static boolean hayAgua = false;
    static boolean bomba1Activa = false;
    static boolean bomba2Activa = false;
    static boolean ventiladorActivo = false;
    static boolean buzzerActivo = false;

    // =====================================
    // TIEMPOS
    // =====================================

    static final long TIEMPO_ENCENDIDO = 10000;
    static final long TIEMPO_APAGADO = 4000;

    static long tiempoVentilador = System.currentTimeMillis();

    // =====================================
    // CALCULAR HUMEDAD
    // =====================================

    public static int calcularHumedad(int lectura) {

        int porcentaje = (int) (
            (double) (lectura - SUELO_SECO) /
            (SUELO_HUMEDO - SUELO_SECO) * 100
        );

        return Math.max(0, Math.min(100, porcentaje));
    }

    // =====================================
    // LEER SENSORES
    // =====================================

    public static void leerSensores() {

        // Valores simulados de los sensores
        // En un ESP32 real se obtienen mediante analogRead()

        sueloRaw1 = 3800;
        sueloRaw2 = 2601;
        aguaRaw = 2200;

        humedadSuelo1 = calcularHumedad(sueloRaw1);
        humedadSuelo2 = calcularHumedad(sueloRaw2);

        hayAgua = aguaRaw >= AGUA_MINIMA;
    }

    // =====================================
    // CONTROLAR BOMBAS
    // =====================================

    public static void controlarBombas() {

        if (!hayAgua) {

            bomba1Activa = false;
            bomba2Activa = false;

        } else {

            if (sueloRaw1 >= SUELO_SECO) {
                bomba1Activa = true;
            }

            if (sueloRaw1 <= SUELO_HUMEDO) {
                bomba1Activa = false;
            }

            if (sueloRaw2 >= SUELO_SECO) {
                bomba2Activa = true;
            }

            if (sueloRaw2 <= SUELO_HUMEDO) {
                bomba2Activa = false;
            }
        }
    }

    // =====================================
    // CONTROLAR BUZZER
    // =====================================

    public static void controlarBuzzer() {

        buzzerActivo =
            sueloRaw1 >= SUELO_SECO ||
            sueloRaw2 >= SUELO_SECO;
    }

    // =====================================
    // CONTROLAR VENTILADOR
    // =====================================

    public static void controlarVentilador() {

        long tiempoActual = System.currentTimeMillis();

        if (ventiladorActivo) {

            if (tiempoActual - tiempoVentilador >= TIEMPO_ENCENDIDO) {

                ventiladorActivo = false;
                tiempoVentilador = tiempoActual;
            }

        } else {

            if (tiempoActual - tiempoVentilador >= TIEMPO_APAGADO) {

                ventiladorActivo = true;
                tiempoVentilador = tiempoActual;
            }
        }
    }

    // =====================================
    // MOSTRAR INFORMACION EN LCD SIMULADA
    // =====================================

    public static void mostrarLCD() {

        System.out.println("\n===== INVERNADERO INTELIGENTE =====");

        System.out.println("Suelo 1: " + sueloRaw1);
        System.out.println("Suelo 2: " + sueloRaw2);

        System.out.println("Agua: " + aguaRaw);

        System.out.println("Humedad 1: " + humedadSuelo1 + "%");
        System.out.println("Humedad 2: " + humedadSuelo2 + "%");

        System.out.println("Bomba 1: " +
            (bomba1Activa ? "ENCENDIDA" : "APAGADA"));

        System.out.println("Bomba 2: " +
            (bomba2Activa ? "ENCENDIDA" : "APAGADA"));

        System.out.println("Ventilador: " +
            (ventiladorActivo ? "ENCENDIDO" : "APAGADO"));

        System.out.println("Buzzer: " +
            (buzzerActivo ? "ENCENDIDO" : "APAGADO"));

        System.out.println("Agua detectada: " +
            (hayAgua ? "SI" : "NO"));

        System.out.println("===================================");
    }

    // =====================================
    // PROGRAMA PRINCIPAL
    // =====================================

    public static void main(String[] args) {

        System.out.println("INICIANDO INVERNADERO INTELIGENTE");

        tiempoVentilador = System.currentTimeMillis();

        while (true) {

            leerSensores();

            controlarBombas();

            controlarBuzzer();

            controlarVentilador();

            mostrarLCD();

            try {

                Thread.sleep(2000);

            } catch (InterruptedException e) {

                System.out.println("Error en el proceso");
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
