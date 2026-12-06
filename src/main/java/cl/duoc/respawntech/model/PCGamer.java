package cl.duoc.respawntech.model;

public class PCGamer extends EquipoGamer implements Limpiable{

    public static final int CAPACIDAD_MAXIMA_TALLER = 5;

    public static final String TIPO = "PC Gamer";
    public static final String PREFIJO_CODIGO = "PC";
    public static final String REFRIGERACION_AIRE = "Aire";
    public static final String REFRIGERACION_LIQUIDA = "Líquida";

    public static final int POTENCIA_MINIMA = 450;
    public static final int POTENCIA_MAXIMA = 1600;

    private static final int COSTO_BASE = 40000;
    private static final int COSTO_REFRIGERACION_LIQUIDA = 15000;

    private int potenciaFuente;
    private String refrigeracion;

    public PCGamer(String marca, String modelo, int annioDeCompra, String fallaReportada, String estado, int potenciaFuente, String refrigeracion) {
        super(marca, modelo, annioDeCompra, fallaReportada, estado);
        setPotenciaFuente(potenciaFuente);
        setRefrigeracion(refrigeracion);
    }

    public int getPotenciaFuente() {
        return potenciaFuente;
    }

    public void setPotenciaFuente(int potenciaFuente) {
        if (potenciaFuente < POTENCIA_MINIMA || potenciaFuente > POTENCIA_MAXIMA) {
            throw new IllegalArgumentException("La potencia de la fuente debe estar entre 450 y 1600 Watts.");
        }
        this.potenciaFuente = potenciaFuente;
    }

    public String getRefrigeracion() {
        return refrigeracion;
    }

    public void setRefrigeracion(String refrigeracion) {
        if (!REFRIGERACION_AIRE.equals(refrigeracion) && !REFRIGERACION_LIQUIDA.equals(refrigeracion)) {
            throw new IllegalArgumentException("La refrigeración debe ser aire o líquida.");
        }
        this.refrigeracion = refrigeracion;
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
        double costo = COSTO_BASE;
        if (REFRIGERACION_LIQUIDA.equals(refrigeracion)) {
            costo += COSTO_REFRIGERACION_LIQUIDA;
        }
        return costo;
    }

    @Override
    public boolean requierePastaTermica() {
        return FALLA_SOBRECALENTAMIENTO.equals(getFallaReportada());
    }
}

