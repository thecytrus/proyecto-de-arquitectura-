import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ventanaSimulador extends JFrame {

    public ventanaSimulador() {
        setTitle("Simulador doble CPU (Maestro - Esclavo)");
        setSize(900, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Barra superior de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelBotones.add(new JButton("Cargar .hack"));
        panelBotones.add(new JButton("Paso (1 Ciclo)"));
        panelBotones.add(new JButton("Ejecutar Todo"));
        panelBotones.add(new JButton("Pausar"));
        panelBotones.add(new JButton("Reiniciar"));
        add(panelBotones, BorderLayout.NORTH);

        // Panel central dividido en 3 columnas
        JPanel panelCentro = new JPanel(new GridLayout(1, 3, 10, 10));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // Columna izquierda: Tabla ROM
        DefaultTableModel modeloRom = new DefaultTableModel(
                new String[]{"Línea", "Instrucción (16 bits)", "Punteros"}, 0);
        JScrollPane scrollRom = new JScrollPane(new JTable(modeloRom));
        scrollRom.setBorder(BorderFactory.createTitledBorder("Memoria ROM"));
        panelCentro.add(scrollRom);

        // Columna central: Etiquetas de estado de CPUs y BUS
        JPanel panelNucleos = new JPanel(new GridLayout(5, 1, 8, 8));
        panelNucleos.setBorder(BorderFactory.createTitledBorder("Núcleos y BUS"));

        JLabel lblCiclo = new JLabel("Ciclo: 0");
        JLabel lblMaestro = new JLabel("CPU 0 (Maestro): PC=0 | A=0 | D=0");
        JLabel lblEsclavo = new JLabel("CPU 1 (Esclavo): PC=0 | A=0 | D=0");
        JLabel lblBus = new JLabel("BUS: Inactivo");
        JLabel lblEvento = new JLabel("Estado: Listo");

        lblCiclo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblMaestro.setForeground(new Color(0, 90, 180));
        lblEsclavo.setForeground(new Color(0, 140, 60));
        lblBus.setForeground(new Color(180, 80, 0));

        panelNucleos.add(lblCiclo);
        panelNucleos.add(lblMaestro);
        panelNucleos.add(lblEsclavo);
        panelNucleos.add(lblBus);
        panelNucleos.add(lblEvento);
        panelCentro.add(panelNucleos);

        // Columna derecha: Tabla RAM
        DefaultTableModel modeloRam = new DefaultTableModel(
                new String[]{"Dir RAM", "Valor"}, 0);
        JScrollPane scrollRam = new JScrollPane(new JTable(modeloRam));
        scrollRam.setBorder(BorderFactory.createTitledBorder("RAM Compartida"));
        panelCentro.add(scrollRam);

        add(panelCentro, BorderLayout.CENTER);
    }
}