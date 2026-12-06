package cl.duoc.respawntech.model;

public class Control extends EquipoGamer{

    public static final int CAPACIDAD_MAXIMA_TALLER = 10;

    public static final String TIPO = "Control";
    public static final String PREFIJO_CODIGO = "CT";
    public static final String CONECTIVIDAD_CABLEADA = "Cableado";
    public static final String CONECTIVIDAD_INALAMBRICA = "Inalámbrico";

    public static final int BOTONES_MINIMO = 0;
    public static final int BOTONES_MAXIMO = 16;

    private static final double COSTO_BASE = 15000;
    private static final double COSTO_POR_BOTON = 2000;

    private String conectividad;
    private int botonesDanados;

    public Control(String marca, String modelo, int annioDeCompra, String fallaReportada, String estado, String conectividad, int botonesDanados) {
        super(marca, modelo, annioDeCompra, fallaReportada, estado);
        setConectividad(conectividad);
        setBotonesDanados(botonesDanados);
    }

    public String getConectividad() {
        return conectividad;
    }

    public void setConectividad(String conectividad) {
        if (!CONECTIVIDAD_CABLEADA.equals(conectividad)
                && !CONECTIVIDAD_INALAMBRICA.equals(conectividad)) {
            throw new IllegalArgumentException("La conectividad debe ser cableada o inalámbrica.");
        }
        this.conectividad = conectividad;
    }

    public int getBotonesDanados() {
        return botonesDanados;
    }

    public void setBotonesDanados(int botonesDanados) {
        if (botonesDanados < BOTONES_MINIMO || botonesDanados > BOTONES_MAXIMO) {
            throw new IllegalArgumentException("La cantidad de botones dañados debe estar entre 0 y 16.");
        }
        this.botonesDanados = botonesDanados;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijoCodigo() {
        return PREFIJO_CODIGO;
    }

    @Override
    public double calcularCostoReparacion() {
        return COSTO_BASE + COSTO_POR_BOTON * botonesDanados;
    }
}
