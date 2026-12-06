package cl.duoc.respawntech.model;

public class Consola extends EquipoGamer implements Limpiable{

    public static final int CAPACIDAD_MAXIMA_TALLER = 6;

    public static final String TIPO = "Consola";
    public static final String PREFIJO_CODIGO = "CO";
    public static final String GENERACION_OCTAVA = "Octava";
    public static final String GENERACION_NOVENA = "Novena";
    public static final int ALMACENAMIENTO_MINIMO = 500;
    public static final int ALMACENAMIENTO_MAXIMO = 4000;
    private static final int COSTO_BASE = 30000;
    private static final int COSTO_NOVENA_GENERACION = 10000;

    private String generacion;
    private int almacenamiento;

    public Consola(String marca, String modelo, int annioDeCompra, String fallaReportada, String estado, String generacion, int almacenamiento) {
        super(marca, modelo, annioDeCompra, fallaReportada, estado);
        setGeneracion(generacion);
        setAlmacenamiento(almacenamiento);
    }

    public String getGeneracion() {
        return generacion;
    }

    public void setGeneracion(String generacion) {
        if (!GENERACION_OCTAVA.equals(generacion) && !GENERACION_NOVENA.equals(generacion)) {
            throw new IllegalArgumentException("La generación debe ser octava o novena.");
        }
        this.generacion = generacion;
    }

    public int getAlmacenamiento() {
        return almacenamiento;
    }

    public void setAlmacenamiento(int almacenamiento) {
        if (almacenamiento < ALMACENAMIENTO_MINIMO || almacenamiento > ALMACENAMIENTO_MAXIMO) {
            throw new IllegalArgumentException("El almacenamiento debe estar entre 500 y 4000 GB.");
        }
        this.almacenamiento = almacenamiento;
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
        if (GENERACION_NOVENA.equals(generacion)) {
            costo += COSTO_NOVENA_GENERACION;
        }
        return costo;
    }

    @Override
    public boolean requierePastaTermica() {
        return FALLA_SOBRECALENTAMIENTO.equals(getFallaReportada());
    }
}