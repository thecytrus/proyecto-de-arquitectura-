public class CPU {

    private int registroA;
    private int registroD;
    private int pc;
    private ALU alu;
    private int idCPU;

    public CPU(int idCPU) {
        this.idCPU = idCPU;
        this.registroA = 0;
        this.registroD = 0;
        this.pc = 0;
        this.alu = new ALU();

    }
    
    public int getRegistroA() {
        return registroA;
    }

    public int getRegistroD() {
        return registroD;
    }

    public int getPC() {
        return pc;
    }

    
}