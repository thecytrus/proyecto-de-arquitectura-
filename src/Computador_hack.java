import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Computador_hack {
    //aqui es donde se controla y se juntan las partes del computador como tal, cpu, ram y rom con la logica de ejecucion de cada ciclo
    private CPU cpu_0; // esta es la cpu que hace de maestro segun nuestra planificacion
    private CPU cpu_1; // y esta es la cpu que hace de esclavo segun nuestra planificacion
    private RAM ram;
    private ROM rom;
    private BUS bus;
    private String ruta_hack;
    private int ciclo;
    private String ultimoEvento;

    public Computador_hack(String ruta_hack) {
        this.ram = new RAM(15); // 2^15 = 32768 posiciones 
        this.rom = new ROM(15); // ROM de 15 bits
        this.bus = new BUS();
        this.ruta_hack = ruta_hack;
        this.cpu_0 = new CPU(0); // arranque de cpu 0 como maestro 
        this.cpu_1 = new CPU(1); // Arranque de cpu 1 como inactiva hasta que el interrupt del maestro la despierte
        this.ciclo = 0;
        this.ultimoEvento = "Computador inicializado.";

        if (ruta_hack != null && !ruta_hack.isEmpty()) {
           this.cargar_programa(ruta_hack);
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

        // fetch de entradas de cada cpu desde la rom, si la cpu esta activa se lee las intrucciones, si no esta activa se le asigna el 0 para que no haga nada 
        int inst0 = cpu_0.isActiva() ? rom.leer(cpu_0.getPC()) : 0;
        int inst1 = cpu_1.isActiva() ? rom.leer(cpu_1.getPC()) : 0;

        // decode y execute: cada cpu ejecuta su ciclo y genera petición de memoria 
        BUS.PeticionMemoria req0 = cpu_0.ejecutarCiclo(inst0, ram);
        BUS.PeticionMemoria req1 = cpu_1.ejecutarCiclo(inst1, ram);

        // Bus: esta es la zona en donde se resuelve las peticiones de memoria de ambas cpu y la sobreescritura si fueran a pedir a la misma celda de memoria ram 
        boolean colision = bus.transferirARam(ram, req0, req1);
        if (colision) {
            cpu_1.retrocederPC();
            ultimoEvento = "Ciclo " + ciclo + ": Colisión en RAM[" + req0.direccion + "] -> CPU 1 espera.";
        } else {
            ultimoEvento = "Ciclo " + ciclo + ": Ejecución normal.";
        }

        // control de interrupt: aqui es donde se genera la señal del interrupt de la cpu 0 a la cpu1 para ejecutar su subprograma y se inicie su ejecucicon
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

        // esto para controlar que el cpu 1 termino su programa y se envie una señal a la cpu 0 para que continue con la ejecucion normal 
        if (!cpu_1.isActiva() && bus.isEsclavoOcupado()) {
            bus.notificarFinEsclavo();
            ram.escribir(4, 1);
            ultimoEvento = "Ciclo " + ciclo + ": [ACK] Esclavo terminó su parte (RAM[4] = 1).";
            System.out.println(ultimoEvento);
        }

        // esto actualiza el estado de las cpu y si ya terminaron su ejecucion para que no sigan ejecutando mas intrucciones y se detenga el computador
        if (cpu_0.getPC() >= rom.getTotalInstrucciones()) cpu_0.setActiva(false);
        if (cpu_1.getPC() >= rom.getTotalInstrucciones()) cpu_1.setActiva(false);

        ciclo++;
        return cpu_0.isActiva() || cpu_1.isActiva();
    }
    // esto es una funcion para reiniciar el computador y limpiar la ram, rom y reiniciar las cpu para que se pueda cargar otro programa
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

    // estos son los getters para acceder a las partes del computador desde la interfaz grafica y mostrar todo desde ahi 
    public CPU getCpu_0() { return cpu_0; }
    public CPU getCpu_1() { return cpu_1; }
    public RAM getRam() { return ram; }
    public ROM getRom() { return rom; }
    public BUS getBus() { return bus; }
    public int getCiclo() { return ciclo; }
    public String getUltimoEvento() { return ultimoEvento; }
}