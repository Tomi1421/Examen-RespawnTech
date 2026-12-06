package cl.duoc.respawntech.controller;

import cl.duoc.respawntech.dao.ClienteDAO;
import cl.duoc.respawntech.dao.ClienteJdbcDAO;
import cl.duoc.respawntech.dao.EquipoDAO;
import cl.duoc.respawntech.dao.EquipoJdbcDAO;
import cl.duoc.respawntech.dao.PersistenciaException;
import cl.duoc.respawntech.model.Cliente;
import cl.duoc.respawntech.model.Consola;
import cl.duoc.respawntech.model.Control;
import cl.duoc.respawntech.model.EquipoGamer;
import cl.duoc.respawntech.model.Limpiable;
import cl.duoc.respawntech.model.PCGamer;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

public class MainController {

    private final ClienteDAO clienteDAO = new ClienteJdbcDAO();
    private final EquipoDAO equipoDAO = new EquipoJdbcDAO();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // Formulario Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrarCliente;
    @FXML private Button btnEditarCliente;
    @FXML private Button btnActualizarCliente;

    // Formulario Equipo
    @FXML private ComboBox<Cliente> cbClienteEquipo;
    @FXML private ComboBox<String> cbTipoEquipo;
    @FXML private ComboBox<String> cbFalla;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnioCompra;

    // Grupos dinámicos por tipo
    @FXML private VBox grupoConsola;
    @FXML private ComboBox<String> cbGeneracion;
    @FXML private TextField txtAlmacenamiento;

    @FXML private VBox grupoPC;
    @FXML private TextField txtPotenciaFuente;
    @FXML private ComboBox<String> cbRefrigeracion;

    @FXML private VBox grupoControl;
    @FXML private ComboBox<String> cbConectividad;
    @FXML private TextField txtBotonesDanados;

    // Tabla Clientes
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, Integer> colEquiposActivos;
    @FXML private TableColumn<Cliente, Integer> colEquiposEntregados;

    // Tabla Equipos
    @FXML private TableView<EquipoGamer> tablaEquipos;
    @FXML private TableColumn<EquipoGamer, String> colCodigo;
    @FXML private TableColumn<EquipoGamer, String> colTipo;
    @FXML private TableColumn<EquipoGamer, String> colEquipo;
    @FXML private TableColumn<EquipoGamer, String> colClienteEquipo;
    @FXML private TableColumn<EquipoGamer, String> colEstado;
    @FXML private TableColumn<EquipoGamer, String> colPastaTermica;
    @FXML private TableColumn<EquipoGamer, String> colCosto;

    // Acciones inferiores
    @FXML private ComboBox<String> cbNuevoEstado;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        configurarCombos();
        configurarTablas();
        actualizarVisibilidadGrupos();
        recargarDatos();
        Platform.runLater(() -> lblResumen.requestFocus());
    }

    private void configurarCombos() {
        cbTipoEquipo.setItems(FXCollections.observableArrayList(
                Consola.TIPO, PCGamer.TIPO, Control.TIPO));
        cbTipoEquipo.valueProperty().addListener((obs, ant, act) -> actualizarVisibilidadGrupos());

        cbFalla.setItems(FXCollections.observableArrayList(
                EquipoGamer.FALLA_ENCENDIDO,
                EquipoGamer.FALLA_SOBRECALENTAMIENTO,
                EquipoGamer.FALLA_LIMPIEZA,
                EquipoGamer.FALLA_CONECTOR));

        cbGeneracion.setItems(FXCollections.observableArrayList(
                Consola.GENERACION_OCTAVA, Consola.GENERACION_NOVENA));

        cbRefrigeracion.setItems(FXCollections.observableArrayList(
                PCGamer.REFRIGERACION_AIRE, PCGamer.REFRIGERACION_LIQUIDA));

        cbConectividad.setItems(FXCollections.observableArrayList(
                Control.CONECTIVIDAD_CABLEADA, Control.CONECTIVIDAD_INALAMBRICA));

        cbNuevoEstado.setItems(FXCollections.observableArrayList(
                EquipoGamer.ESTADO_EN_DIAGNOSTICO,
                EquipoGamer.ESTADO_EN_REPARACION,
                EquipoGamer.ESTADO_LISTO,
                EquipoGamer.ESTADO_ENTREGADO));

        cbClienteEquipo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getRut() + " — " + c.getNombreCompleto();
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });
    }

    private void configurarTablas() {
        tablaClientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablaEquipos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colEquiposActivos.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getCantidadEquiposActivos()));
        colEquiposEntregados.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getCantidadEquiposEntregados()));

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, seleccionado) -> {
            btnEditarCliente.setDisable(seleccionado == null);
            if (seleccionado == null || !btnActualizarCliente.isDisabled()) {
                txtRut.clear();
                txtRut.setDisable(false);
                txtNombre.clear();
                txtTelefono.clear();
                btnRegistrarCliente.setDisable(false);
                btnActualizarCliente.setDisable(true);
            }
        });

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEquipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colClienteEquipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPastaTermica.setCellValueFactory(c -> {
            EquipoGamer eq = c.getValue();
            if (eq instanceof Limpiable l) {
                return new SimpleStringProperty(l.requierePastaTermica() ? "Sí" : "No");
            }
            return new SimpleStringProperty("No aplica");
        });
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(LOCALE_CL, "$%,.0f", c.getValue().calcularCostoReparacion())));
        tablaEquipos.getSelectionModel().selectedItemProperty().addListener((obs, ant, eq) -> {
            cbNuevoEstado.setValue(null);
            if (eq == null || EquipoGamer.ESTADO_ENTREGADO.equals(eq.getEstado())) {
                cbNuevoEstado.setDisable(true);
                cbNuevoEstado.getItems().clear();
                return;
            }

            cbNuevoEstado.setDisable(false);
            String estadoActual = eq.getEstado();

            if (EquipoGamer.ESTADO_INGRESADO.equals(estadoActual)) {
                cbNuevoEstado.setItems(FXCollections.observableArrayList(
                        EquipoGamer.ESTADO_EN_DIAGNOSTICO,
                        EquipoGamer.ESTADO_EN_REPARACION,
                        EquipoGamer.ESTADO_LISTO,
                        EquipoGamer.ESTADO_ENTREGADO));
            } else if (EquipoGamer.ESTADO_EN_DIAGNOSTICO.equals(estadoActual)) {
                cbNuevoEstado.setItems(FXCollections.observableArrayList(
                        EquipoGamer.ESTADO_EN_REPARACION,
                        EquipoGamer.ESTADO_LISTO,
                        EquipoGamer.ESTADO_ENTREGADO));
            } else if (EquipoGamer.ESTADO_EN_REPARACION.equals(estadoActual)) {
                cbNuevoEstado.setItems(FXCollections.observableArrayList(
                        EquipoGamer.ESTADO_LISTO,
                        EquipoGamer.ESTADO_ENTREGADO));
            } else if (EquipoGamer.ESTADO_LISTO.equals(estadoActual)) {
                cbNuevoEstado.setItems(FXCollections.observableArrayList(
                        EquipoGamer.ESTADO_ENTREGADO));
            }
        });

    }

    private void actualizarVisibilidadGrupos() {
        String tipo = cbTipoEquipo.getValue();
        boolean esConsola = Consola.TIPO.equals(tipo);
        boolean esPC = PCGamer.TIPO.equals(tipo);
        boolean esControl = Control.TIPO.equals(tipo);

        grupoConsola.setVisible(esConsola);
        grupoConsola.setManaged(esConsola);

        grupoPC.setVisible(esPC);
        grupoPC.setManaged(esPC);

        grupoControl.setVisible(esControl);
        grupoControl.setManaged(esControl);
    }

    @FXML
    private void onRegistrarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText());

            clienteDAO.insertar(nuevo);
            recargarDatos();
            limpiarFormularioCliente();
            mostrarExito("Cliente " + nuevo.getNombreCompleto() + " registrado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione primero un cliente de la tabla y luego presione Editar.");
            return;
        }

        txtRut.setText(seleccionado.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());

        btnRegistrarCliente.setDisable(true);
        btnEditarCliente.setDisable(true);
        btnActualizarCliente.setDisable(false);
        mostrarExito("Editando a " + seleccionado.getNombreCompleto() + ". Modifique los datos y presione Actualizar.");
    }

    @FXML
    private void onActualizarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("No hay ningún cliente seleccionado para actualizar.");
            limpiarFormularioCliente();
            return;
        }

        try {
            seleccionado.setNombreCompleto(txtNombre.getText());
            seleccionado.setTelefono(txtTelefono.getText());

            clienteDAO.actualizar(seleccionado);
            recargarDatos();
            limpiarFormularioCliente();
            mostrarExito("Los datos del cliente " + seleccionado.getNombreCompleto() + " han sido actualizados correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para eliminar.");
            return;
        }

        try {
            clienteDAO.eliminar(seleccionado.getRut());
            recargarDatos();
            limpiarFormularioCliente();
            mostrarExito("El cliente " + seleccionado.getNombreCompleto() + " ha sido eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiarFormularioCliente() {
        tablaClientes.getSelectionModel().clearSelection();
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        btnRegistrarCliente.setDisable(false);
        btnEditarCliente.setDisable(true);
        btnActualizarCliente.setDisable(true);
    }

    @FXML
    private void onRegistrarEquipo() {
        try {
            Cliente cliente = cbClienteEquipo.getValue();
            if (cliente == null) {
                throw new IllegalArgumentException("Debe seleccionar un cliente.");
            }

            if (cliente.getCantidadEquiposActivos() >= Cliente.MAX_EQUIPOS
                    || clienteDAO.contarEquipos(cliente.getRut()) >= Cliente.MAX_EQUIPOS) {
                throw new IllegalArgumentException(
                        "No se puede registrar: el cliente " + cliente.getNombreCompleto() + " ya tiene " + Cliente.MAX_EQUIPOS + " equipos activos en taller.");
            }

            String tipo = cbTipoEquipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de equipo.");
            }

            validarCapacidadTaller(tipo);

            String falla = cbFalla.getValue();
            if (falla == null) {
                throw new IllegalArgumentException("Debe seleccionar la falla reportada.");
            }

            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int annio = leerEntero(txtAnioCompra.getText(), "El año de compra debe ser un número entero.");

            EquipoGamer equipo;
            if (Consola.TIPO.equals(tipo)) {
                String generacion = cbGeneracion.getValue();
                if (generacion == null) throw new IllegalArgumentException("Seleccione la generación de la consola.");
                int almacenamiento = leerEntero(txtAlmacenamiento.getText(), "El almacenamiento debe ser un número entero.");
                equipo = new Consola(marca, modelo, annio, falla, EquipoGamer.ESTADO_INGRESADO, generacion, almacenamiento);
            } else if (PCGamer.TIPO.equals(tipo)) {
                int potencia = leerEntero(txtPotenciaFuente.getText(), "La potencia de la fuente debe ser un número entero.");
                String refrigeracion = cbRefrigeracion.getValue();
                if (refrigeracion == null) throw new IllegalArgumentException("Seleccione el tipo de refrigeración.");
                equipo = new PCGamer(marca, modelo, annio, falla, EquipoGamer.ESTADO_INGRESADO, potencia, refrigeracion);
            } else {
                String conectividad = cbConectividad.getValue();
                if (conectividad == null) throw new IllegalArgumentException("Seleccione la conectividad del control.");
                int botones = leerEntero(txtBotonesDanados.getText(), "Los botones dañados deben ser un número entero.");
                equipo = new Control(marca, modelo, annio, falla, EquipoGamer.ESTADO_INGRESADO, conectividad, botones);
            }

            String codigo = equipoDAO.generarSiguienteCodigo(equipo.getPrefijoCodigo());
            equipo.setCodigo(codigo);
            cliente.agregarEquipo(equipo);

            equipoDAO.insertar(equipo);
            recargarDatos();
            onLimpiarEquipo();
            mostrarExito("Equipo " + codigo + " registrado correctamente.");

        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiarEquipo() {
        cbClienteEquipo.setValue(null);
        cbTipoEquipo.setValue(null);
        cbFalla.setValue(null);
        txtMarca.clear();
        txtModelo.clear();
        txtAnioCompra.clear();
        cbGeneracion.setValue(null);
        txtAlmacenamiento.clear();
        txtPotenciaFuente.clear();
        cbRefrigeracion.setValue(null);
        cbConectividad.setValue(null);
        txtBotonesDanados.clear();
        actualizarVisibilidadGrupos();
    }

    @FXML
    private void onActualizarEstado() {
        EquipoGamer seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para actualizar su estado.");
            return;
        }
        if (EquipoGamer.ESTADO_ENTREGADO.equals(seleccionado.getEstado())) {
            mostrarError("El equipo " + seleccionado.getCodigo() + " ya fue entregado y no puede cambiar de estado.");
            return;
        }
        String nuevoEstado = cbNuevoEstado.getValue();
        if (nuevoEstado == null) {
            mostrarError("Seleccione el nuevo estado.");
            return;
        }

        try {
            seleccionado.cambiarEstado(nuevoEstado);
            equipoDAO.actualizarEstado(seleccionado.getCodigo(), nuevoEstado);
            recargarDatos();
            cbNuevoEstado.setValue(null);
            mostrarExito("Estado del equipo " + seleccionado.getCodigo() + " ha sido actualizado a " + nuevoEstado + ".");
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarEquipo() {
        EquipoGamer seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un equipo de la tabla para eliminar.");
            return;
        }

        try {
            equipoDAO.eliminar(seleccionado.getCodigo());
            recargarDatos();
            mostrarExito("Equipo " + seleccionado.getCodigo() + " eliminado correctamente del taller.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void recargarDatos() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            List<EquipoGamer> equipos = equipoDAO.obtenerTodos(clientes);

            tablaClientes.setItems(FXCollections.observableArrayList(clientes));
            cbClienteEquipo.setItems(FXCollections.observableArrayList(clientes));
            tablaEquipos.setItems(FXCollections.observableArrayList(equipos));

            int activos = 0;
            for (EquipoGamer eq : equipos) {
                if (!EquipoGamer.ESTADO_ENTREGADO.equals(eq.getEstado())) {
                    activos++;
                }
            }
            lblResumen.setText("Clientes: " + clientes.size()
                    + "     Equipos registrados: " + equipos.size()
                    + "     Equipos activos en taller: " + activos);
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void validarCapacidadTaller(String tipo) throws PersistenciaException {
        int activosDelTipo = equipoDAO.contarActivosPorTipo(tipo);
        int maximoPermitido;

        if (Consola.TIPO.equals(tipo)) {
            maximoPermitido = Consola.CAPACIDAD_MAXIMA_TALLER;
        } else if (PCGamer.TIPO.equals(tipo)) {
            maximoPermitido = PCGamer.CAPACIDAD_MAXIMA_TALLER;
        } else {
            maximoPermitido = Control.CAPACIDAD_MAXIMA_TALLER;
        }

        if (activosDelTipo >= maximoPermitido) {
            throw new IllegalArgumentException(
                    "Capacidad máxima alcanzada: el taller ya tiene " + activosDelTipo
                            + " equipos de tipo " + tipo + " activos (máximo " + maximoPermitido + ").");
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1e4620;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}