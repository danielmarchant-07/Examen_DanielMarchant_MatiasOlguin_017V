package barberia;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class FormularioServicio extends JDialog {
    private JTextField txtCodigo = new JTextField(12);
    private JTextField txtFecha = new JTextField(LocalDate.now().toString(), 12);
    private JTextField txtHora = new JTextField("10:00", 12);
    private JTextField txtDuracion = new JTextField("30", 12);
    private JTextField txtRut = new JTextField(12);
    private JTextField txtNombre = new JTextField(15);
    private JTextField txtTelefono = new JTextField(12);
    private JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Corte de pelo", "Corte de barba"});
    private JComboBox<String> cbEstilo = new JComboBox<>(new String[]{"Degradado", "Clásico", "Rapado"});
    private JCheckBox chkDiseno = new JCheckBox("Incluye diseño");
    private JComboBox<String> cbBarba = new JComboBox<>(new String[]{"Perfilado", "Afeitado"});
    private JCheckBox chkToalla = new JCheckBox("Incluye toalla caliente y aceite");
    private JPanel panelPelo = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private JPanel panelBarba = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private boolean editar;

    public FormularioServicio(JFrame padre, String codigo) {
        super(padre, true);
        editar = codigo != null;
        setTitle(editar ? "Editar servicio" : "Registrar servicio");
        setSize(480, 560);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        JPanel datos = new JPanel(new GridLayout(0, 2, 8, 8));
        datos.setBorder(BorderFactory.createEmptyBorder(15, 18, 10, 18));
        agregar(datos, "Código", txtCodigo);
        agregar(datos, "Fecha (AAAA-MM-DD)", txtFecha);
        agregar(datos, "Hora (HH:MM)", txtHora);
        agregar(datos, "Duración (15 a 90 min)", txtDuracion);
        agregar(datos, "Tipo de servicio", cbTipo);
        agregar(datos, "RUT / ID ficticio", txtRut);
        agregar(datos, "Nombre del cliente", txtNombre);
        agregar(datos, "Teléfono (9 dígitos)", txtTelefono);
        panelPelo.add(new JLabel("Estilo de corte")); panelPelo.add(cbEstilo); panelPelo.add(chkDiseno);
        panelBarba.add(new JLabel("Tipo de arreglo")); panelBarba.add(cbBarba); panelBarba.add(chkToalla);
        datos.add(new JLabel("Opciones de pelo")); datos.add(panelPelo);
        datos.add(new JLabel("Opciones de barba")); datos.add(panelBarba);
        add(datos, BorderLayout.CENTER);
        JButton guardar = new JButton("Guardar");
        JButton cancelar = new JButton("Cancelar");
        JPanel botones = new JPanel(); botones.add(guardar); botones.add(cancelar); add(botones, BorderLayout.SOUTH);
        cbTipo.addActionListener(e -> actualizarTipo());
        guardar.addActionListener(e -> guardar());
        cancelar.addActionListener(e -> dispose());
        if (editar) cargar(codigo);
        actualizarTipo();
    }

    private void agregar(JPanel panel, String texto, JComponent campo) {
        panel.add(new JLabel(texto)); panel.add(campo);
    }

    private void actualizarTipo() {
        boolean pelo = cbTipo.getSelectedItem().equals("Corte de pelo");
        panelPelo.setVisible(pelo); panelBarba.setVisible(!pelo);
        revalidate(); repaint();
    }

    private void cargar(String codigo) {
        try (Connection con = Conexion.conectar()) {
            var rs = ServicioDAO.buscar(codigo, con);
            if (rs.next()) {
                txtCodigo.setText(rs.getString("codigo")); txtCodigo.setEnabled(false);
                txtFecha.setText(rs.getDate("fecha").toString()); txtHora.setText(rs.getTime("hora").toString().substring(0, 5));
                txtDuracion.setText(String.valueOf(rs.getInt("duracion")));
                cbTipo.setSelectedItem(rs.getString("tipo")); txtRut.setText(rs.getString("cliente_rut"));
                txtNombre.setText(rs.getString("nombre")); txtTelefono.setText(rs.getString("telefono"));
                if (rs.getString("tipo").equals("Corte de pelo")) {
                    cbEstilo.setSelectedItem(rs.getString("estilo_pelo")); chkDiseno.setSelected(rs.getBoolean("diseno"));
                } else {
                    cbBarba.setSelectedItem(rs.getString("tipo_barba")); chkToalla.setSelected(rs.getBoolean("toalla_aceite"));
                }
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "No se pudieron cargar los datos: " + e.getMessage()); }
    }

    private void guardar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String tipo = cbTipo.getSelectedItem().toString();
            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            if (codigo.isEmpty() || txtFecha.getText().trim().isEmpty() || txtHora.getText().trim().isEmpty() ||
                    txtDuracion.getText().trim().isEmpty() || rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
                throw new Exception("Todos los campos son obligatorios.");
            }
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            LocalTime hora = LocalTime.parse(txtHora.getText().trim());
            int duracion = Integer.parseInt(txtDuracion.getText().trim());
            String estilo = cbEstilo.getSelectedItem().toString();
            String tipoBarba = cbBarba.getSelectedItem().toString();
            boolean diseno = chkDiseno.isSelected();
            boolean toalla = chkToalla.isSelected();
            Cliente cliente = new Cliente(rut, nombre, telefono);
            Servicio servicio;
            if (tipo.equals("Corte de pelo")) servicio = new CortePelo(codigo, fecha, hora, duracion, "Reservado", cliente, estilo, diseno);
            else servicio = new CorteBarba(codigo, fecha, hora, duracion, "Reservado", cliente, tipoBarba, toalla);
            if (!editar && !servicio.confirmarReserva()) throw new Exception("Ese horario no está disponible. Seleccione otra hora.");
            ServicioDAO.guardar(codigo, fecha, hora, duracion, tipo, rut, nombre, telefono, estilo, diseno, tipoBarba, toalla, editar);
            JOptionPane.showMessageDialog(this, "Servicio guardado correctamente. Precio: $" + (int) servicio.calcularPrecio());
            dispose();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Revise el formato de fecha (AAAA-MM-DD) y hora (HH:MM).");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La duración debe ser un número.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
