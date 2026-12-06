package cl.duoc.respawntech.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {

    public static final int MAX_EQUIPOS = 4;

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<EquipoGamer> equipos;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        equipos = new ArrayList<>();
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }

        rut = rut.trim().replace(".", "").toUpperCase();

        if (rut.length() < 9 || rut.length() > 10) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }

        if (rut.charAt(rut.length() - 2) != '-') {
            throw new IllegalArgumentException("Falta el guion antes del dígito verificador (ej: 20556771-2).");
        }

        char dv = rut.charAt(rut.length() - 1);
        if (!Character.isDigit(dv) && dv != 'K') {
            throw new IllegalArgumentException("El dígito verificador debe ser un número o K.");
        }

        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        for (int i = 0; i < nombreCompleto.length(); i++) {
            if (Character.isDigit(nombreCompleto.charAt(i))) {
                throw new IllegalArgumentException("El nombre del cliente no puede contener números.");
            }
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public List<EquipoGamer> getEquipos() {

        return Collections.unmodifiableList(equipos);
    }

    public int getCantidadEquiposActivos() {
        int activos = 0;
        for (EquipoGamer eq : equipos) {
            if (!EquipoGamer.ESTADO_ENTREGADO.equals(eq.getEstado())) {
                activos++;
            }
        }
        return activos;
    }

    public int getCantidadEquiposEntregados() {
        int entregados = 0;
        for (EquipoGamer eq : equipos) {
            if (EquipoGamer.ESTADO_ENTREGADO.equals(eq.getEstado())) {
                entregados++;
            }
        }
        return entregados;
    }

    public void agregarEquipo(EquipoGamer equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (!EquipoGamer.ESTADO_ENTREGADO.equals(equipo.getEstado())
                && getCantidadEquiposActivos() >= MAX_EQUIPOS) {
            throw new IllegalStateException(
                    "El cliente ya tiene el máximo de " + MAX_EQUIPOS + " equipos activos en taller.");
        }
        equipos.add(equipo);
        equipo.setCliente(this);
    }
}
