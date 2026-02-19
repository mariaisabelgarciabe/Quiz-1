import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class App extends JFrame {

    // ── Variables globales ─────────────────────────────────────────────

    private final int[] denominaciones = {
            50000, 20000, 10000, 5000, 2000,
            1000, 500, 200, 100, 50
    };

    private final int[] existencias = new int[denominaciones.length];

    private final String[] presentacion = new String[denominaciones.length];

    private JComboBox<String> comboDenominacion;
    private JTextField txtExistencia;
    private JTextField txtValorDevolver;
    private DefaultTableModel modeloTabla;
    private JTextArea txtResultado;

    // ── Constructor ─────────────────────────────────────────────────────

    public App() {
        inicializarDatos();
        construirInterfaz();
    }

    // ── Inicializar datos ───────────────────────────────────────────────

    private void inicializarDatos() {
        for (int i = 0; i < denominaciones.length; i++) {
            existencias[i] = 0;
            presentacion[i] = (denominaciones[i] >= 1000)
                    ? "billete"
                    : "moneda";
        }
    }

    // ── Construcción de la interfaz ─────────────────────────────────────

    private void construirInterfaz() {

        setTitle("Caja Registradora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = new JPanel(new GridBagLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Denominación
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelSuperior.add(new JLabel("Denominación"), gbc);

        gbc.gridx = 1;
        String[] items = new String[denominaciones.length];
        for (int i = 0; i < denominaciones.length; i++) {
            items[i] = String.valueOf(denominaciones[i]);
        }

        comboDenominacion = new JComboBox<>(items);
        panelSuperior.add(comboDenominacion, gbc);

        // Actualizar existencia
        gbc.gridx = 0;
        gbc.gridy = 1;
        JButton btnActualizar = new JButton("Actualizar Existencia");
        panelSuperior.add(btnActualizar, gbc);

        gbc.gridx = 1;
        txtExistencia = new JTextField(10);
        panelSuperior.add(txtExistencia, gbc);

        // Valor devolver
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelSuperior.add(new JLabel("Valor a Devolver"), gbc);

        gbc.gridx = 1;
        txtValorDevolver = new JTextField(10);
        panelSuperior.add(txtValorDevolver, gbc);

        gbc.gridx = 2;
        JButton btnDevolver = new JButton("Devolver");
        panelSuperior.add(btnDevolver, gbc);

        add(panelSuperior, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"Cantidad", "Presentación", "Denominación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabla = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        add(scrollTabla, BorderLayout.CENTER);

        // Área de texto
        txtResultado = new JTextArea(6, 40);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollTexto = new JScrollPane(txtResultado);
        scrollTexto.setBorder(
                BorderFactory.createTitledBorder("Detalle de la devuelta"));
        add(scrollTexto, BorderLayout.SOUTH);

        // Eventos
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarExistencia();
            }
        });

        btnDevolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calcularDevuelta();
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Actualizar existencia ───────────────────────────────────────────

    private void actualizarExistencia() {

        int indice = comboDenominacion.getSelectedIndex();
        String texto = txtExistencia.getText().trim();

        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese la cantidad de existencia.");
            return;
        }

        try {
            int cantidad = Integer.parseInt(texto);

            if (cantidad < 0) {
                JOptionPane.showMessageDialog(this,
                        "La existencia no puede ser negativa.");
                return;
            }

            existencias[indice] = cantidad;
            txtExistencia.setText("");

            JOptionPane.showMessageDialog(this,
                    "Existencia actualizada correctamente.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese un número válido.");
        }
    }

    // ── Calcular devuelta ───────────────────────────────────────────────

    private void calcularDevuelta() {

        String texto = txtValorDevolver.getText().trim();

        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese el valor a devolver.");
            return;
        }

        try {

            int valorRestante = Integer.parseInt(texto);

            if (valorRestante <= 0) {
                JOptionPane.showMessageDialog(this,
                        "El valor debe ser mayor que 0.");
                return;
            }

            modeloTabla.setRowCount(0);
            txtResultado.setText("");

            int[] devuelta = new int[denominaciones.length];

            StringBuilder mensaje =
                    new StringBuilder("La devuelta se compone de:\n");

            boolean hayResultado = false;

            for (int i = 0; i < denominaciones.length; i++) {

                if (valorRestante <= 0)
                    break;

                int necesaria = valorRestante / denominaciones[i];
                int usada = Math.min(necesaria, existencias[i]);

                if (usada > 0) {

                    devuelta[i] = usada;
                    valorRestante -= usada * denominaciones[i];
                    existencias[i] -= usada;

                    modeloTabla.addRow(new Object[]{
                            usada,
                            presentacion[i],
                            denominaciones[i]
                    });

                    mensaje.append(usada)
                            .append(" ")
                            .append(presentacion[i])
                            .append(usada > 1 ? "s" : "")
                            .append(" de $ ")
                            .append(String.format("%,d",
                                    denominaciones[i]))
                            .append("\n");

                    hayResultado = true;
                }
            }

            if (valorRestante > 0) {
                mensaje.append("\n⚠ No se pudo completar la devuelta.");
            }

            if (!hayResultado) {
                mensaje = new StringBuilder(
                        "No hay existencias suficientes.");
            }

            txtResultado.setText(mensaje.toString());

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese un número válido.");
        }
    }

    // ── Main ────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new App();
            }
        });
    }
}
