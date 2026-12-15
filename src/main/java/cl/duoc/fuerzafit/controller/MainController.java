package cl.duoc.fuerzafit.controller;

import cl.duoc.fuerzafit.dao.*;
import cl.duoc.fuerzafit.model.*;
import cl.duoc.fuerzafit.repository.PlanRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private Label lblEstadoBd;
    @FXML private Label lblTituloForm;
    @FXML private Label lblMensaje;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<String> cmbTipoPlan;
    @FXML private TextField txtNombrePlan;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<EstadoPlan> cmbEstado;

    @FXML private VBox boxPresencial;
    @FXML private TextField txtSesionesSemanales;
    @FXML private ComboBox<String> cmbZona;

    @FXML private VBox boxOnline;
    @FXML private TextField txtHorasSeguimiento;
    @FXML private ComboBox<String> cmbModalidad;

    @FXML private VBox boxMixto;
    @FXML private TextField txtDiasPresenciales;
    @FXML private TextField txtPorcentajeRemoto;

    @FXML private Button btnNuevoSocio;
    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnRefrescar;
    @FXML private Button btnEditar;
    @FXML private Button btnCambiarEstado;
    @FXML private Button btnEliminar;

    @FXML private TextField txtBuscar;
    @FXML private TableView<PlanEntrenamiento> tblPlanes;
    @FXML private TableColumn<PlanEntrenamiento, String> colCodigo;
    @FXML private TableColumn<PlanEntrenamiento, String> colTipo;
    @FXML private TableColumn<PlanEntrenamiento, String> colSocio;
    @FXML private TableColumn<PlanEntrenamiento, String> colNombrePlan;
    @FXML private TableColumn<PlanEntrenamiento, String> colDuracion;
    @FXML private TableColumn<PlanEntrenamiento, String> colValorMensual;
    @FXML private TableColumn<PlanEntrenamiento, String> colEstado;
    @FXML private TableColumn<PlanEntrenamiento, String> colDetalle;

    private final SocioDAO socioDao = new SocioMysqlDAO();
    private final PlanRepository planRepository = new PlanRepository(new PlanMysqlDAO());
    private final FormularioPlanController formularioHelper = new FormularioPlanController();
    private final ObservableList<PlanEntrenamiento> datosTabla = FXCollections.observableArrayList();
    private boolean modoEdicion = false;

    @FXML
    private void onNuevoSocio() {
        Dialog<Socio> dialog = new Dialog<>();
        dialog.setTitle("Registrar nuevo socio");
        dialog.setHeaderText("Ingresa los datos del socio");

        ButtonType guardarType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardarType, ButtonType.CANCEL);

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 18.765.432-1");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo");

        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("correo@ejemplo.cl");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("9 dígitos (ej: 912345678)");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("RUT:"), 0, 0);
        grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(txtNombre, 1, 1);
        grid.add(new Label("Correo:"), 0, 2);
        grid.add(txtCorreo, 1, 2);
        grid.add(new Label("Teléfono:"), 0, 3);
        grid.add(txtTelefono, 1, 3);

        dialog.getDialogPane().setContent(grid);

        javafx.scene.control.Button btnGuardarDialog = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(guardarType);
        btnGuardarDialog.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                String rutIngresado = txtRut.getText() == null ? "" : txtRut.getText().trim();
                if (!rutIngresado.isEmpty() && socioDao.buscarPorRut(rutIngresado) != null) {
                    throw new ValidacionException("Ya existe un socio registrado con ese RUT.");
                }

                Socio nuevoSocio = new Socio(
                        0,
                        rutIngresado,
                        txtNombre.getText(),
                        txtCorreo.getText(),
                        txtTelefono.getText()
                );

                socioDao.insertar(nuevoSocio);
                cargarSocios();

                for (Socio s : cmbSocio.getItems()) {
                    if (s.getRut() != null && s.getRut().equalsIgnoreCase(nuevoSocio.getRut())) {
                        cmbSocio.setValue(s);
                        break;
                    }
                }

                mostrarMensaje("Socio " + nuevoSocio.getNombreCompleto() + " registrado.", false);
            } catch (ValidacionException | PersistenciaException e) {
                event.consume();
                mostrarAlertaError(e.getMessage());
            } catch (Exception e) {
                event.consume();
                mostrarAlertaError("Error al registrar socio: " + e.getMessage());
            }
        });

        dialog.showAndWait();
    }



    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarListeners();
        alternarCamposTipo(null);
        cargarSocios();
        cargarPlanes("");
    }

    private void configurarCombos() {
        cmbTipoPlan.setItems(FXCollections.observableArrayList("PRESENCIAL", "ONLINE", "MIXTO"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPlan.values()));
        cmbEstado.setValue(EstadoPlan.CREADO);

        cmbZona.setItems(FXCollections.observableArrayList(PlanPresencial.ZONAS_VALIDAS));
        cmbModalidad.setItems(FXCollections.observableArrayList(PlanOnline.MODALIDADES_VALIDAS));
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoPlan()));
        colSocio.setCellValueFactory(cell -> {
            Socio socio = cell.getValue().getSocio();
            return new SimpleStringProperty(socio != null ? socio.toString() : "");
        });
        colNombrePlan.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombrePlan()));
        colDuracion.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getDuracionSemanas())));
        colValorMensual.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("$%,.0f", cell.getValue().calcularValorMensual()))
        );
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().getEtiqueta()));
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDetalleEspecifico()));

        tblPlanes.setItems(datosTabla);
    }

    private void configurarListeners() {
        cmbTipoPlan.valueProperty().addListener((obs, oldVal, newVal) -> alternarCamposTipo(newVal));
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> cargarPlanes(newVal));
    }

    private void alternarCamposTipo(String tipo) {
        boolean esPresencial = "PRESENCIAL".equals(tipo);
        boolean esOnline = "ONLINE".equals(tipo);
        boolean esMixto = "MIXTO".equals(tipo);

        boxPresencial.setVisible(esPresencial);
        boxPresencial.setManaged(esPresencial);

        boxOnline.setVisible(esOnline);
        boxOnline.setManaged(esOnline);

        boxMixto.setVisible(esMixto);
        boxMixto.setManaged(esMixto);
    }

    private void cargarSocios() {
        try {
            List<Socio> socios = socioDao.listarTodos();
            cmbSocio.setItems(FXCollections.observableArrayList(socios));
            if (!socios.isEmpty() && cmbSocio.getValue() == null) {
                cmbSocio.setValue(socios.get(0));
            }
            lblEstadoBd.setText("BD: conectada");
        } catch (PersistenciaException e) {
            lblEstadoBd.setText("BD: sin conexión");
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void cargarPlanes(String filtro) {
        try {
            List<PlanEntrenamiento> planes = planRepository.buscarPorFiltro(filtro);
            datosTabla.setAll(planes);
            lblEstadoBd.setText("BD: conectada");
        } catch (PersistenciaException e) {
            lblEstadoBd.setText("BD: error");
            mostrarMensaje(e.getMessage(), true);
        }
    }




    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            Socio socio = cmbSocio.getValue();
            String tipo = cmbTipoPlan.getValue();
            String nombre = txtNombrePlan.getText().trim();
            String duracion = txtDuracion.getText().trim();
            String precioBase = txtPrecioBase.getText().trim();
            EstadoPlan estado = cmbEstado.getValue();

            PlanEntrenamiento plan = formularioHelper.construirPlan(
                    codigo,
                    socio,
                    tipo,
                    nombre,
                    duracion,
                    precioBase,
                    estado,
                    txtSesionesSemanales.getText(),
                    cmbZona.getValue(),
                    txtHorasSeguimiento.getText(),
                    cmbModalidad.getValue(),
                    txtDiasPresenciales.getText(),
                    txtPorcentajeRemoto.getText()
            );

            if (modoEdicion) {
                planRepository.actualizar(plan);
                mostrarMensaje("Plan " + plan.getCodigo() + " actualizado correctamente.", false);
            } else {
                planRepository.insertar(plan);
                mostrarMensaje("Plan " + plan.getCodigo() + " guardado correctamente.", false);
            }

            limpiarFormulario();
            cargarPlanes(txtBuscar.getText());
        } catch (ValidacionException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
            mostrarAlertaError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        lblMensaje.setText("");
    }

    @FXML
    private void onRefrescar() {
        cargarSocios();
        cargarPlanes(txtBuscar.getText());
        mostrarMensaje("Datos actualizados.", false);
    }

    @FXML
    private void onEditarSeleccionado() {
        PlanEntrenamiento seleccionado = tblPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan en la tabla para editar.", true);
            return;
        }

        modoEdicion = true;
        lblTituloForm.setText("Editando Plan: " + seleccionado.getCodigo());
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);

        cmbSocio.setValue(seleccionado.getSocio());
        cmbTipoPlan.setValue(seleccionado.getTipoPlan());
        txtNombrePlan.setText(seleccionado.getNombrePlan());
        txtDuracion.setText(String.valueOf(seleccionado.getDuracionSemanas()));
        txtPrecioBase.setText(String.valueOf(seleccionado.getPrecioBase()));
        cmbEstado.setValue(seleccionado.getEstado());

        txtSesionesSemanales.clear();
        cmbZona.setValue(null);
        txtHorasSeguimiento.clear();
        cmbModalidad.setValue(null);
        txtDiasPresenciales.clear();
        txtPorcentajeRemoto.clear();

        if (seleccionado instanceof PlanPresencial p) {
            txtSesionesSemanales.setText(String.valueOf(p.getSesionesSemanales()));
            cmbZona.setValue(p.getZonaAsignada());
        } else if (seleccionado instanceof PlanOnline o) {
            txtHorasSeguimiento.setText(String.valueOf(o.getHorasSeguimiento()));
            cmbModalidad.setValue(o.getModalidadControl());
        } else if (seleccionado instanceof PlanMixto m) {
            txtDiasPresenciales.setText(String.valueOf(m.getDiasPresenciales()));
            txtPorcentajeRemoto.setText(String.valueOf(m.getPorcentajeRemoto()));
        }

        alternarCamposTipo(seleccionado.getTipoPlan());
        mostrarMensaje("Modo edición activado para " + seleccionado.getCodigo() + ".", false);
    }

    @FXML
    private void onCambiarEstado() {
        PlanEntrenamiento seleccionado = tblPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan en la tabla para cambiar su estado.", true);
            return;
        }

        ChoiceDialog<EstadoPlan> dialogo = new ChoiceDialog<>(seleccionado.getEstado(), EstadoPlan.values());
        dialogo.setTitle("Cambiar estado");
        dialogo.setHeaderText("Plan: " + seleccionado.getCodigo() + " (" + seleccionado.getEstado() + ")");
        dialogo.setContentText("Selecciona el nuevo estado:");

        Optional<EstadoPlan> resultado = dialogo.showAndWait();
        if (resultado.isPresent()) {
            try {
                planRepository.cambiarEstado(seleccionado.getCodigo(), resultado.get());
                cargarPlanes(txtBuscar.getText());
                mostrarMensaje("Estado actualizado a " + resultado.get().getEtiqueta() + ".", false);
            } catch (ValidacionException | PersistenciaException e) {
                mostrarMensaje(e.getMessage(), true);
                mostrarAlertaError(e.getMessage());
            }
        }
    }

    @FXML
    private void onEliminar() {
        PlanEntrenamiento seleccionado = tblPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan en la tabla para eliminar.", true);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar plan " + seleccionado.getCodigo());
        confirmacion.setContentText("¿Seguro que deseas eliminar este plan de entrenamiento?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                planRepository.eliminar(seleccionado.getCodigo());
                cargarPlanes(txtBuscar.getText());
                mostrarMensaje("Plan " + seleccionado.getCodigo() + " eliminado.", false);
            } catch (ValidacionException | PersistenciaException e) {
                mostrarMensaje(e.getMessage(), true);
                mostrarAlertaError(e.getMessage());
            }
        }
    }

    private void limpiarFormulario() {
        modoEdicion = false;
        lblTituloForm.setText("Registrar Plan");
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtNombrePlan.clear();
        txtDuracion.clear();
        txtPrecioBase.clear();
        cmbEstado.setValue(EstadoPlan.CREADO);

        txtSesionesSemanales.clear();
        cmbZona.setValue(null);
        txtHorasSeguimiento.clear();
        cmbModalidad.setValue(null);
        txtDiasPresenciales.clear();
        txtPorcentajeRemoto.clear();

        if (!cmbSocio.getItems().isEmpty()) {
            cmbSocio.setValue(cmbSocio.getItems().get(0));
        }
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #fca5a5;" : "-fx-text-fill: #86efac;");
    }

    private void mostrarAlertaError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
