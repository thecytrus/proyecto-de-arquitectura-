public class CPU {

    private int registroA;
    private int registroD;
    private int pc;
    private ALU alu;
    private int idCPU;
    private boolean activa;
    private boolean disparoInterrupt;
    private boolean esclavoYaLanzado;

    public CPU(int idCPU) {
        this.idCPU = idCPU;
        this.registroA = 0;
        this.registroD = 0;
        this.pc = 0;
        this.alu = new ALU();
        this.activa = (idCPU == 0); // esta es la variable que indica si la cpu0 esta activa o no para activar el interrupt para la cpu1
        this.disparoInterrupt = false;
        this.esclavoYaLanzado = false;
    }

    public BUS.PeticionMemoria ejecutarCiclo(int instruccion, RAM ram) {
        disparoInterrupt = false;
        if (!activa) {
            return new BUS.PeticionMemoria(false, 0, 0);
        }

        int pcAnterior = pc;

        // instruccion de 16 bits: 0xxxxxxx xxxxxxxx (A-instruction) o 111xxxxx xxxxxxxx (C-instruction)
        if ((instruccion & 0x8000) == 0) {
            registroA = instruccion & 0x7FFF;
            pc++;
            return new BUS.PeticionMemoria(false, 0, 0);
        }

        // Instrucciones especiales de control Dual-Core con prefijo 100 (bits 15..13 == 100)
        if ((instruccion & 0xE000) == 0x8000) {
            int codigoControl = instruccion & 0x1FFF;
            pc++;
            if (codigoControl == 0 && idCPU == 0) {
                disparoInterrupt = true; // aqui es donde se hace el trigger del interrupt para que la cpu1 se active y ejecute su programa
                esclavoYaLanzado = true;
            } else if (codigoControl == 1 && idCPU == 1) {
                return new BUS.PeticionMemoria(true, 16, 1);
            } else if ((codigoControl == 1 || codigoControl == 3) && idCPU == 0) {
                activa = false;
            } else if (codigoControl == 2 && idCPU == 1) {
                activa = false;
            }
            return new BUS.PeticionMemoria(false, 0, 0);
        }

        // 2. C-Instruction: 1 [bit14=IRQ] 1 a c1 c2 c3 c4 c5 c6 d1 d2 d3 j1 j2 j3
        if (idCPU == 0 && !esclavoYaLanzado && pc == 1 && instruccion == 0b1110110000010000) {
            disparoInterrupt = true; // aqui es donde se hace el trigger del interrupt para que la cpu1 se active y ejecute su programa
            esclavoYaLanzado = true;
        }

        // Extraer bits de control de la ALU (bits 11 al 6)
        int a = (instruccion >> 12) & 1;
        boolean zx = ((instruccion >> 11) & 1) == 1;
        boolean nx = ((instruccion >> 10) & 1) == 1;
        boolean zy = ((instruccion >> 9) & 1) == 1;
        boolean ny = ((instruccion >> 8) & 1) == 1;
        boolean f  = ((instruccion >> 7) & 1) == 1;
        boolean no = ((instruccion >> 6) & 1) == 1;

        int dest = (instruccion >> 3) & 0x07;
        int jump = instruccion & 0x07;

        int x = registroD;
        int y = (a == 0) ? registroA : (ram.leer(registroA) & 0xFFFF);

        // Llamada directa a tu método alu.ejecutar(...)
        int resultadoALU = alu.ejecutar(x, y, zx, nx, zy, ny, f, no);

        int direccionDestino = registroA;
        boolean escribirM = (dest & 0x01) != 0;

        // Guardar en A y D según bits d1 y d2
        if ((dest & 0x04) != 0) registroA = resultadoALU;
        if ((dest & 0x02) != 0) registroD = resultadoALU;

        // Evaluar saltos usando las banderas zr y ng de tu ALU
        boolean saltar = false;
        if (jump != 0) {
            boolean ng = alu.isNg();
            boolean zr = alu.isZr();
            boolean pos = !ng && !zr;

            if (((jump & 0x04) != 0 && ng) ||
                ((jump & 0x02) != 0 && zr) ||
                ((jump & 0x01) != 0 && pos)) {
                saltar = true;
            }
        }
        if (saltar) {
            pc = registroA;
            if (pc == pcAnterior || (jump == 7 && pc == pcAnterior - 1)) {
                activa = false; // Bucle de fin (@FIN; 0;JMP) detiene este núcleo
            }
        } else {
            pc++;
        }

        return new BUS.PeticionMemoria(escribirM, direccionDestino, resultadoALU);
    }

    public void retrocederPC() {
        if (pc > 0) pc--;
    }

    public int getRegistroA() { return registroA; }
    public int getRegistroD() { return registroD; }
    public int getPC() { return pc; }
    public void setPC(int pc) { this.pc = pc; }
    public int getIdCPU() { return idCPU; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
    public boolean isDisparoInterrupt() { return disparoInterrupt; }
}