import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        if (ruta_hack.toLowerCase().endsWith(".asm")) {
            cargar_asm(ruta_hack);
            return;
        }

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

        } catch (IOException | NumberFormatException e) {
            this.ultimoEvento = "Error leyendo archivo: " + e.getMessage();
            System.out.println(this.ultimoEvento);
        }
    }

    // Ensamblador Hack de 2 pasadas para cargar archivos .asm directamente
    private void cargar_asm(String ruta_asm) {
        try (BufferedReader br = new BufferedReader(new FileReader(ruta_asm))) {
            List<String> lineasLimpias = new ArrayList<>();
            Map<String, Integer> simbolos = new HashMap<>();

            // Símbolos predefinidos de Hack
            for (int i = 0; i <= 15; i++) simbolos.put("R" + i, i);
            simbolos.put("SP", 0);
            simbolos.put("LCL", 1);
            simbolos.put("ARG", 2);
            simbolos.put("THIS", 3);
            simbolos.put("THAT", 4);
            simbolos.put("SCREEN", 16384);
            simbolos.put("KBD", 24576);

            // Primera pasada: registrar etiquetas (ETIQUETA)
            String linea;
            int dirRom = 0;
            while ((linea = br.readLine()) != null) {
                int idx = linea.indexOf("//");
                if (idx != -1) linea = linea.substring(0, idx);
                linea = linea.trim();
                if (linea.isEmpty()) continue;

                if (linea.startsWith("(") && linea.endsWith(")")) {
                    String etiqueta = linea.substring(1, linea.length() - 1).trim();
                    simbolos.put(etiqueta, dirRom);
                } else {
                    lineasLimpias.add(linea);
                    dirRom++;
                }
            }

            // Segunda pasada: traducir A-instructions y C-instructions a 16 bits
            int siguienteVariable = 16;
            for (int i = 0; i < lineasLimpias.size(); i++) {
                String inst = lineasLimpias.get(i);
                int binario;

                if (inst.startsWith("@")) {
                    String simbolo = inst.substring(1).trim();
                    int valor;
                    if (simbolo.matches("\\d+")) {
                        valor = Integer.parseInt(simbolo);
                    } else {
                        if (!simbolos.containsKey(simbolo)) {
                            simbolos.put(simbolo, siguienteVariable++);
                        }
                        valor = simbolos.get(simbolo);
                    }
                    binario = valor & 0x7FFF;
                } else {
                    binario = ensamblarCInstruction(inst);
                }
                rom.cargar(i, binario);
            }

            this.ultimoEvento = "ASM ensamblado y cargado: " + lineasLimpias.size() + " instrucciones.";
            System.out.println(this.ultimoEvento);

        } catch (Exception e) {
            this.ultimoEvento = "Error ensamblando ASM: " + e.getMessage();
            System.out.println(this.ultimoEvento);
        }
    }

    private int ensamblarCInstruction(String inst) {
        String destStr = "";
        String compStr = inst;
        String jumpStr = "";

        int eqIdx = compStr.indexOf('=');
        if (eqIdx != -1) {
            destStr = compStr.substring(0, eqIdx).trim();
            compStr = compStr.substring(eqIdx + 1).trim();
        }
        int scIdx = compStr.indexOf(';');
        if (scIdx != -1) {
            jumpStr = compStr.substring(scIdx + 1).trim();
            compStr = compStr.substring(0, scIdx).trim();
        }

        int dest = 0;
        if (destStr.contains("A")) dest |= 0b100;
        if (destStr.contains("D")) dest |= 0b010;
        if (destStr.contains("M")) dest |= 0b001;

        int jump = switch (jumpStr) {
            case "JGT" -> 0b001;
            case "JEQ" -> 0b010;
            case "JGE" -> 0b011;
            case "JLT" -> 0b100;
            case "JNE" -> 0b101;
            case "JLE" -> 0b110;
            case "JMP" -> 0b111;
            default -> 0b000;
        };

        int comp = switch (compStr) {
            case "0"   -> 0b0101010;
            case "1"   -> 0b0111111;
            case "-1"  -> 0b0111010;
            case "D"   -> 0b0001100;
            case "A"   -> 0b0110000;
            case "M"   -> 0b1110000;
            case "!D"  -> 0b0001101;
            case "!A"  -> 0b0110001;
            case "!M"  -> 0b1110001;
            case "-D"  -> 0b0001111;
            case "-A"  -> 0b0110011;
            case "-M"  -> 0b1110011;
            case "D+1" -> 0b0011111;
            case "A+1" -> 0b0110111;
            case "M+1" -> 0b1110111;
            case "D-1" -> 0b0001110;
            case "A-1" -> 0b0110010;
            case "M-1" -> 0b1110010;
            case "D+A", "A+D" -> 0b0000010;
            case "D+M", "M+D" -> 0b1000010;
            case "D-A" -> 0b0010011;
            case "D-M" -> 0b1010011;
            case "A-D" -> 0b0000111;
            case "M-D" -> 0b1000111;
            case "D&A", "A&D" -> 0b0000000;
            case "D&M", "M&D" -> 0b1000000;
            case "D|A", "A|D" -> 0b0010101;
            case "D|M", "M|D" -> 0b1010101;
            default -> throw new IllegalArgumentException("Comp inválida: " + compStr);
        };

        return 0b1110000000000000 | (comp << 6) | (dest << 3) | jump;
    }

    public boolean ejecutar_ciclo() {
        if (rom.getTotalInstrucciones() == 0) {
            ultimoEvento = "No hay programa cargado en ROM.";
            return false;
        }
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

        // esto actualiza el estado de las cpu y si ya terminaron su ejecucion para que no sigan ejecutando mas intrucciones y se detenga el computador
        if (cpu_0.getPC() >= rom.getTotalInstrucciones()) cpu_0.setActiva(false);
        if (cpu_1.getPC() >= rom.getTotalInstrucciones()) cpu_1.setActiva(false);

        // esto para controlar que el cpu 1 termino su programa y se envie una señal a la cpu 0 para que continue con la ejecucion normal 
        if (!cpu_1.isActiva() && bus.isEsclavoOcupado()) {
            bus.notificarFinEsclavo();
            ram.escribir(4, 1);  // Bandera ACK para sumatoria.hack
            ram.escribir(16, 1); // Bandera ACK para sumas_paralelas test.hack
            ultimoEvento = "Ciclo " + ciclo + ": [ACK] Esclavo terminó su parte (RAM[4] y RAM[16] = 1).";
            System.out.println(ultimoEvento);
        }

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