package cl.duoc.respawntech.model;

public abstract class EquipoGamer {

    public static final int ANNIO_DE_COMPRA_MINIMO = 2015;
    public static final int ANNIO_DE_COMPRA__MAXIMO = 2026;

    public static final String FALLA_ENCENDIDO = "Encendido";
    public static final String FALLA_SOBRECALENTAMIENTO = "Sobrecalentamiento";
    public static final String FALLA_LIMPIEZA = "Limpieza";
    public static final String FALLA_CONECTOR = "Conector";

    public static final String ESTADO_INGRESADO = "Ingresado";
    public static final String ESTADO_EN_DIAGNOSTICO = "En diagnóstico";
    public static final String ESTADO_EN_REPARACION = "En reparación";
    public static final String ESTADO_LISTO = "Listo";
    public static final String ESTADO_ENTREGADO = "Entregado";

    private String codigo;
    private String marca;
    private String modelo;
    private int annioDeCompra;
    private String fallaReportada;
    private String estado;
    private Cliente cliente;

    protected EquipoGamer(String marca, String modelo, int annioDeCompra, String fallaReportada, String estado) {
        setMarca(marca);
        setModelo(modelo);
        setAnnioDeCompra(annioDeCompra);
        setFallaReportada(fallaReportada);
        this.estado= ESTADO_INGRESADO;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (this.codigo != null) {
            throw new IllegalStateException("El código del equipo no se puede modificar.");
        }
        if (codigo == null || !codigo.matches(getPrefijoCodigo() + "-\\d{4}")) {
            throw new IllegalArgumentException("El código del equipo no tiene un formato válido.");
        }
        this.codigo = codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnnioDeCompra() {
        return annioDeCompra;
    }

    public void setAnnioDeCompra(int annioDeCompra) {
        if (annioDeCompra < ANNIO_DE_COMPRA_MINIMO || annioDeCompra > ANNIO_DE_COMPRA__MAXIMO) {
            throw new IllegalArgumentException("El año de compra debe estar entre 2015 y 2026.");
        }
        this.annioDeCompra = annioDeCompra;
    }

    public String getFallaReportada() {
        return fallaReportada;
    }

    public void setFallaReportada(String fallaReportada) {

        if (!FALLA_ENCENDIDO.equals(fallaReportada) && !FALLA_SOBRECALENTAMIENTO.equals(fallaReportada) && !FALLA_LIMPIEZA.equals(fallaReportada) && !FALLA_CONECTOR.equals(fallaReportada)) {
            throw new IllegalArgumentException("La falla reportada debe ser por Encendido, Sobrecalentamiento, Limpieza o Conector.");
        }
        this.fallaReportada = fallaReportada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (ESTADO_ENTREGADO.equals(this.estado)) {
            throw new IllegalStateException(
                    "El equipo " + codigo + " ya fue entregado y no se puede modificar su estado.");
        }
        if (estado == null || (!ESTADO_INGRESADO.equals(estado) && !ESTADO_EN_DIAGNOSTICO.equals(estado) && !ESTADO_EN_REPARACION.equals(estado) && !ESTADO_LISTO.equals(estado) && !ESTADO_ENTREGADO.equals(estado))) {
            throw new IllegalArgumentException("Estado de equipo no válido.");
        }
        this.estado = estado;
    }

    private int ordenEstado(String estado) {
        if (ESTADO_INGRESADO.equals(estado)) return 1;
        if (ESTADO_EN_DIAGNOSTICO.equals(estado)) return 2;
        if (ESTADO_EN_REPARACION.equals(estado)) return 3;
        if (ESTADO_LISTO.equals(estado)) return 4;
        if (ESTADO_ENTREGADO.equals(estado)) return 5;
        return -1;
    }

    public void cambiarEstado(String nuevoEstado) {
        if (ESTADO_ENTREGADO.equals(this.estado)) {
            throw new IllegalStateException(
                    "El equipo " + codigo + " ya fue entregado y no se puede modificar su estado.");
        }
        int actual = ordenEstado(this.estado);
        int siguiente = ordenEstado(nuevoEstado);

        if (siguiente == -1) {
            throw new IllegalArgumentException("Estado de equipo no válido.");
        }
        if (siguiente <= actual) {
            throw new IllegalArgumentException(
                    "No se puede cambiar de \"" + this.estado + "\" a \"" + nuevoEstado + "\". El estado solo puede avanzar.");
        }
        setEstado(nuevoEstado);
    }

    public Cliente getCliente() {
        return cliente;
    }

    void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (this.cliente != null && this.cliente != cliente) {
            throw new IllegalStateException("El equipo ya está asociado a otro cliente.");
        }
        this.cliente = cliente;
    }
    public abstract String getTipo();

    public abstract String getPrefijoCodigo();

    public abstract double calcularCostoReparacion();
}
