import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

class VentanaSimulador extends JFrame {
    private Computador_hack comp;
    private final Timer timer;

    // Estas son las etiquetas que se actualizan en tiempo real, muestran que ocurren en cada ciclo de clock y el estado de cada CPU y del BUS
    private final JLabel lblCiclo = new JLabel("Ciclo: 0");
    private final JLabel lblEstadoMaestro = new JLabel("CPU 0 (Maestro): ACTIVA | PC: 0 | A: 0 | D: 0");
    private final JLabel lblEstadoEsclavo = new JLabel("CPU 1 (Esclavo): ESPERANDO | PC: 0 | A: 0 | D: 0");
    private final JLabel lblSenalesBus = new JLabel("BUS: Inactivo | Esclavo Ocupado: NO");
    private final JLabel lblEvento = new JLabel("Evento: Listo.");

    // Esto es para el modelo de las tablas de rom y ram  que se van actualizando con cada ciclo mostrando el estado de cada celda 
    private final DefaultTableModel modeloRom = new DefaultTableModel(
            new String[]{"Línea", "Instrucción (16 bits)", "Punteros"}, 0);
    private final DefaultTableModel modeloRam = new DefaultTableModel(
            new String[]{"Dir RAM", "Descripción", "Valor"}, 0);

    public VentanaSimulador() {
        setTitle("Simulador Hack Dual-Core (Maestro - Esclavo)");
        setSize(950, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Esto es la barra superior de botones que se genera para controlar la simulación, cargar programas, ejecutar paso a paso, correr todo, pausar y reiniciar
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton btnCargar = new JButton("Cargar .hack");
        JButton btnPaso = new JButton("Paso (1 Ciclo)");
        JButton btnCorrer = new JButton("Ejecutar Todo");
        JButton btnPausar = new JButton("Pausar");
        JButton btnReiniciar = new JButton("Reiniciar");
        JSlider sliderVelocidad = new JSlider(10, 500, 100);
        sliderVelocidad.setToolTipText("Velocidad de simulación (ms por ciclo)");

        panelControles.add(btnCargar);
        panelControles.add(btnPaso);
        panelControles.add(btnCorrer);
        panelControles.add(btnPausar);
        panelControles.add(btnReiniciar);
        panelControles.add(new JLabel("Retardo (ms):"));
        panelControles.add(sliderVelocidad);
        add(panelControles, BorderLayout.NORTH);

        // Esto es el panel central que contiene la tabla de ROM a la izquierda, el estado de las CPUs y BUS en el centro, y la tabla de RAM compartida a la derecha
        JPanel panelCentro = new JPanel(new GridLayout(1, 3, 10, 10));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // Esto genera el lado izquierdo como tal, la tabla rom que muestra las instrucciones del .hack que hayas cargado y se vean visualmente como se ejecuta 
        JTable tablaRom = new JTable(modeloRom);
        tablaRom.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaRom.getColumnModel().getColumn(1).setPreferredWidth(135);
        JScrollPane scrollRom = new JScrollPane(tablaRom);
        scrollRom.setBorder(BorderFactory.createTitledBorder("Memoria ROM (Programa)"));
        panelCentro.add(scrollRom);

        // esto es lo que genera el panel central en donde se muestra el estado de los cpu y el movimiento del bus en cada ciclo 
        JPanel panelNucleos = new JPanel(new GridLayout(5, 1, 8, 8));
        panelNucleos.setBorder(BorderFactory.createTitledBorder("Arquitectura Dual-Core & BUS"));

        lblCiclo.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblEstadoMaestro.setForeground(new Color(0, 90, 180));
        lblEstadoMaestro.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblEstadoEsclavo.setForeground(new Color(0, 140, 60));
        lblEstadoEsclavo.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblSenalesBus.setForeground(new Color(180, 80, 0));
        lblSenalesBus.setFont(new Font("SansSerif", Font.BOLD, 12));

        panelNucleos.add(lblCiclo);
        panelNucleos.add(lblEstadoMaestro);
        panelNucleos.add(lblEstadoEsclavo);
        panelNucleos.add(lblSenalesBus);
        panelNucleos.add(lblEvento);
        panelCentro.add(panelNucleos);

        // esta parte es para que genere la tabla de ram a la derecha y mueste el estado de las posiciones de memoria compartida entre los dos 
        JTable tablaRam = new JTable(modeloRam);
        tablaRam.getColumnModel().getColumn(0).setPreferredWidth(55);
        tablaRam.getColumnModel().getColumn(2).setPreferredWidth(65);
        JScrollPane scrollRam = new JScrollPane(tablaRam);
        scrollRam.setBorder(BorderFactory.createTitledBorder("RAM Compartida (0..25)"));
        panelCentro.add(scrollRam);

        add(panelCentro, BorderLayout.CENTER);

        // Temporizador de ejecución continua
        timer = new Timer(100, e -> {
            if (!comp.ejecutar_ciclo()) {
                ((Timer) e.getSource()).stop();
            }
            actualizarVista();
        });

        sliderVelocidad.addChangeListener(e -> timer.setDelay(sliderVelocidad.getValue()));

        // Eventos de botones
        btnCargar.addActionListener(e -> seleccionarArchivo());
        btnPaso.addActionListener(e -> {
            comp.ejecutar_ciclo();
            actualizarVista();
        });
        btnCorrer.addActionListener(e -> timer.start());
        btnPausar.addActionListener(e -> timer.stop());
        btnReiniciar.addActionListener(e -> {
            timer.stop();
            comp.reiniciar();
            actualizarVista();
        });
        // esto inicia el computador vacio para que pueda cargar el programa de donde sea desde el boton "cargar .hack" y se ejecute
        comp = new Computador_hack(null);
        actualizarVista();
    }

    private void seleccionarArchivo() {
        timer.stop();
        JFileChooser chooser = new JFileChooser("Archivos_hack");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            comp = new Computador_hack(chooser.getSelectedFile().getAbsolutePath());
            actualizarVista();
        }
    }

    private void actualizarVista() {
        if (comp == null) return;

        CPU c0 = comp.getCpu_0();
        CPU c1 = comp.getCpu_1();
        BUS bus = comp.getBus();

        lblCiclo.setText("Ciclo de reloj: " + comp.getCiclo());
        lblEstadoMaestro.setText(String.format("CPU 0 (Maestro) [%s] | PC=%d | A=%d | D=%d",
                c0.isActiva() ? "ON" : "FIN", c0.getPC(), c0.getRegistroA(), c0.getRegistroD()));
        lblEstadoEsclavo.setText(String.format("CPU 1 (Esclavo) [%s] | PC=%d | A=%d | D=%d",
                c1.isActiva() ? "ON" : "OFF", c1.getPC(), c1.getRegistroA(), c1.getRegistroD()));

        String estadoBus = bus.isEsclavoOcupado() ? "Esclavo TRABAJANDO" : "Esclavo LIBRE";
        lblSenalesBus.setText("BUS Control: " + estadoBus + " | ACK (RAM[4])=" + comp.getRam().leer(4));
        lblEvento.setText("<html><b>Estado:</b> " + comp.getUltimoEvento() + "</html>");

        // Actualizar tabla ROM con los valores en tiempo real y los punteros de pc en cada cpu con su rol aplicado (podemos cambiarlo si se necesita)
        modeloRom.setRowCount(0);
        int totalInst = comp.getRom().getTotalInstrucciones();
        for (int i = 0; i < totalInst; i++) {
            String bin = String.format("%16s", Integer.toBinaryString(comp.getRom().leer(i) & 0xFFFF)).replace(' ', '0');
            String punteros = "";
            if (c0.isActiva() && c0.getPC() == i) punteros += "◀ MAESTRO ";
            if (c1.isActiva() && c1.getPC() == i) punteros += "◀ ESCLAVO";
            modeloRom.addRow(new Object[]{i, bin, punteros});
        }

        // Actualizar tabla RAM (posiciones 0 a 25) lo mismo para este caso que si desean se puede cambiar los nombres para poder tener nombres mas claros
        modeloRam.setRowCount(0);
        for (int i = 0; i <= 25; i++) {
            String desc = switch (i) {
                case 1 -> "Parcial Maestro";
                case 2 -> "Parcial Esclavo";
                case 3 -> "Total Final";
                case 4 -> "Bandera ACK";
                case 10 -> "Contador i (CPU0)";
                case 20 -> "Contador j (CPU1)";
                default -> "";
            };
            modeloRam.addRow(new Object[]{i, desc, comp.getRam().leer(i)});
        }
    }
}