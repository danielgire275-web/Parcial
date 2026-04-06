import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class Logistica {

    // ── Datos ──────────────────────────────────────────────────────────────
    private final ArrayList<Envio> envios = new ArrayList<>();

    // ── Componentes GUI ────────────────────────────────────────────────────
    private JFrame            ventana;
    private JTextField        txtCodigo, txtCliente, txtPeso, txtDistancia;
    private JComboBox<String> cbTipo;
    private DefaultTableModel modeloTabla;
    private JTable            tabla;

    // ── Constructor ────────────────────────────────────────────────────────
    public Logistica() {
        construirVentana();
    }

    private void construirVentana() {
        ventana = new JFrame("Operador Logístico");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(720, 460);
        ventana.setLayout(new BorderLayout(8, 8));

        // ── Toolbar ───────────────────────────────────────────────────────
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnAgregar = new JButton("➕ Agregar");
        JButton btnRetirar = new JButton("➖ Retirar");
        btnAgregar.setFont(new Font("Arial", Font.BOLD, 13));
        btnRetirar.setFont(new Font("Arial", Font.BOLD, 13));
        toolbar.add(btnAgregar);
        toolbar.addSeparator();
        toolbar.add(btnRetirar);

        // ── Formulario ────────────────────────────────────────────────────
        JPanel panelForm = new JPanel(new GridLayout(3, 4, 6, 6));
        panelForm.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        panelForm.add(new JLabel("Número"));
        txtCodigo = new JTextField();
        panelForm.add(txtCodigo);

        panelForm.add(new JLabel("Tipo"));
        cbTipo = new JComboBox<>(new String[]{"Terrestre", "Aéreo", "Marítimo"});
        panelForm.add(cbTipo);

        panelForm.add(new JLabel("Cliente"));
        txtCliente = new JTextField();
        panelForm.add(txtCliente);

        panelForm.add(new JLabel("Distancia en Km"));
        txtDistancia = new JTextField();
        panelForm.add(txtDistancia);

        panelForm.add(new JLabel("Peso"));
        txtPeso = new JTextField();
        panelForm.add(txtPeso);

        JButton btnGuardar  = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        panelForm.add(btnGuardar);
        panelForm.add(btnCancelar);

        // ── Tabla ─────────────────────────────────────────────────────────
        String[] columnas = {"Tipo", "Código", "Cliente", "Peso", "Distancia", "Costo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tabla);

        // ── Panel superior ────────────────────────────────────────────────
        JPanel panelSup = new JPanel(new BorderLayout());
        panelSup.add(toolbar,   BorderLayout.NORTH);
        panelSup.add(panelForm, BorderLayout.CENTER);

        ventana.add(panelSup, BorderLayout.NORTH);
        ventana.add(scroll,   BorderLayout.CENTER);

        // ── Eventos ───────────────────────────────────────────────────────
        btnGuardar.addActionListener(e  -> guardarEnvio());
        btnCancelar.addActionListener(e -> limpiarFormulario());
        btnAgregar.addActionListener(e  -> limpiarFormulario());
        btnRetirar.addActionListener(e  -> retirarEnvio());

        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    // ── Guardar ────────────────────────────────────────────────────────────
    private void guardarEnvio() {
        try {
            String codigo    = txtCodigo.getText().trim();
            String cliente   = txtCliente.getText().trim();
            double peso      = Double.parseDouble(txtPeso.getText().trim());
            double distancia = Double.parseDouble(txtDistancia.getText().trim());
            String tipo      = (String) cbTipo.getSelectedItem();

            if (codigo.isEmpty() || cliente.isEmpty()) {
                JOptionPane.showMessageDialog(ventana,
                        "Código y Cliente son obligatorios.", "Aviso",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (Envio e : envios) {
                if (e.getCodigo().equals(codigo)) {
                    JOptionPane.showMessageDialog(ventana,
                            "Ya existe un envío con ese código.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // Polimorfismo: crear objeto según tipo seleccionado
            Envio nuevo;
            switch (tipo) {
                case "Aéreo":    nuevo = new Aereo(codigo, cliente, peso, distancia);     break;
                case "Marítimo": nuevo = new Maritimo(codigo, cliente, peso, distancia);  break;
                default:         nuevo = new Terrestre(codigo, cliente, peso, distancia); break;
            }

            envios.add(nuevo);
            agregarFila(nuevo, tipo);
            limpiarFormulario();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(ventana,
                    "Peso y Distancia deben ser números válidos.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Retirar ────────────────────────────────────────────────────────────
    private void retirarEnvio() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(ventana,
                    "Seleccione un envío en la tabla para retirarlo.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String codigo = (String) modeloTabla.getValueAt(fila, 1);
        envios.removeIf(e -> e.getCodigo().equals(codigo));
        modeloTabla.removeRow(fila);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private void agregarFila(Envio e, String tipo) {
        modeloTabla.addRow(new Object[]{
            tipo,
            e.getCodigo(),
            e.getCliente(),
            e.getPeso(),
            e.getDistancia(),
            e.calcularTarifa()
        });
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtCliente.setText("");
        txtPeso.setText("");
        txtDistancia.setText("");
        cbTipo.setSelectedIndex(0);
        txtCodigo.requestFocus();
    }

    // ── main ──────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Logistica::new);
    }
}
