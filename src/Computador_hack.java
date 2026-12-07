import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Computador_hack {
    /* Aquí se juntan las 2 CPUs en arquitectura Maestro-Esclavo */
    private CPU cpu_0; // Maestro
    private CPU cpu_1; // Esclavo
    private RAM ram;
    private ROM rom;
    private BUS bus;
    private String ruta_hack;
    private int ciclo;
    private String ultimoEvento;

    public Computador_hack(String ruta_hack) {
        this.ram = new RAM(15); // 2^15 = 32768 posiciones (RAM16K + Screen + KBD)
        this.rom = new ROM(15); // ROM de 15 bits (32K instrucciones)
        this.bus = new BUS();
        this.ruta_hack = ruta_hack;
        this.cpu_0 = new CPU(0); // Arranca activa (Maestro)
        this.cpu_1 = new CPU(1); // Arranca inactiva esperando interrupción (Esclavo)
        this.ciclo = 0;
        this.ultimoEvento = "Computador inicializado.";

        if (ruta_hack != null && !ruta_hack.isEmpty()) {
            cargar_programa(ruta_hack);
        }
    }

    public void cargar_programa(String ruta_hack) {
        this.ruta_hack = ruta_hack;
        try (BufferedReader br = new BufferedReader(new FileReader(ruta_hack))) {
            String linea;
            int direccion = 0;

            while ((linea = br.readLine()) != null) {
                // Limpiar comentarios inline (ej: "0000000000100010 // @34")
                int idxComentario = linea.indexOf("//");
                if (idxComentario != -1) {
                    linea = linea.substring(0, idxComentario);
                }

                linea = linea.trim();
                if (linea.isEmpty()) continue;

                int instruccion = Integer.parseInt(linea, 2);
                rom.cargar(direccion, instruccion);
                direccion++;
            }

            this.ultimoEvento = "Programa cargado: " + direccion + " instrucciones.";
            System.out.println(this.ultimoEvento);

        } catch (IOException e) {
            this.ultimoEvento = "Error leyendo archivo: " + e.getMessage();
            System.out.println(this.ultimoEvento);
        }
    }

    public boolean ejecutar_ciclo() {
        if (!cpu_0.isActiva() && !cpu_1.isActiva()) {
            ultimoEvento = "Ejecución finalizada en ciclo " + ciclo;
            return false;
        }

        // 1. Fetch: leer instrucción desde ROM según el PC de cada núcleo
        int inst0 = cpu_0.isActiva() ? rom.leer(cpu_0.getPC()) : 0;
        int inst1 = cpu_1.isActiva() ? rom.leer(cpu_1.getPC()) : 0;

        // 2. Decode & Execute: cada CPU ejecuta su ciclo y genera petición de memoria
        BUS.PeticionMemoria req0 = cpu_0.ejecutarCiclo(inst0, ram);
        BUS.PeticionMemoria req1 = cpu_1.ejecutarCiclo(inst1, ram);

        // 3. BUS: resuelve escrituras simultáneas en RAM
        boolean colision = bus.transferirARam(ram, req0, req1);
        if (colision) {
            cpu_1.retrocederPC();
            ultimoEvento = "Ciclo " + ciclo + ": Colisión en RAM[" + req0.direccion + "] -> CPU 1 espera.";
        } else {
            ultimoEvento = "Ciclo " + ciclo + ": Ejecución normal.";
        }

        // 4. Control Maestro -> Esclavo mediante Interrupt (bit 14 en C-instruction)
        if (cpu_0.isDisparoInterrupt() && !cpu_1.isActiva()) {
            bus.enviarInterrupt(cpu_0.getRegistroA());
        }
        if (bus.hayInterruptPendiente()) {
            int dirSubprograma = bus.aceptarInterrupt();
            cpu_1.setPC(dirSubprograma);
            cpu_1.setActiva(true);
            ultimoEvento = "Ciclo " + ciclo + ": [INTERRUPT] Maestro activó Esclavo en ROM[" + dirSubprograma + "]";
            System.out.println(ultimoEvento);
        }

        // 5. Señal de término del Esclavo (ACK en RAM[4] = 1 para que el Maestro consolide)
        if (!cpu_1.isActiva() && bus.isEsclavoOcupado()) {
            bus.notificarFinEsclavo();
            ram.escribir(4, 1);
            ultimoEvento = "Ciclo " + ciclo + ": [ACK] Esclavo terminó su parte (RAM[4] = 1).";
            System.out.println(ultimoEvento);
        }

        // 6. Detener núcleo si llega al final de las instrucciones cargadas sin salto
        if (cpu_0.getPC() >= rom.getTotalInstrucciones()) cpu_0.setActiva(false);
        if (cpu_1.getPC() >= rom.getTotalInstrucciones()) cpu_1.setActiva(false);

        ciclo++;
        return cpu_0.isActiva() || cpu_1.isActiva();
    }

    public void reiniciar() {
        this.ram.limpiar_ram();
        this.rom.limpiar_rom();
        this.bus = new BUS();
        this.cpu_0 = new CPU(0);
        this.cpu_1 = new CPU(1);
        this.ciclo = 0;
        this.ultimoEvento = "Computador reiniciado.";
        if (ruta_hack != null && !ruta_hack.isEmpty()) {
            cargar_programa(ruta_hack);
        }
    }

    // Getters para la interfaz gráfica (VentanaSimulador) y depuración
    public CPU getCpu_0() { return cpu_0; }
    public CPU getCpu_1() { return cpu_1; }
    public RAM getRam() { return ram; }
    public ROM getRom() { return rom; }
    public BUS getBus() { return bus; }
    public int getCiclo() { return ciclo; }
    public String getUltimoEvento() { return ultimoEvento; }
}