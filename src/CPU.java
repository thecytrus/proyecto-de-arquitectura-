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
    public void ejecutarCiclo(RAM ram, ROM rom)
    {
        int instruccion = rom.leer(pc);

        boolean saltoRealizado = false;
        if(ejecutarInstruccionEspecial(instruccion))
    {
        pc++;
        return;
    }

        if(esAInstruction(instruccion))
        {
            ejecutarAInstruction(instruccion);
        }
        else
        {
            saltoRealizado =
                    ejecutarCInstruction(
                            instruccion,
                            ram);
        }

        if(!saltoRealizado)
        {
            pc++;
        }
    }
    public boolean esAInstruction(int instruccion)
    {
        return (instruccion & 0x8000) == 0;
    }
    public void ejecutarAInstruction(int instruccion)
    {
        registroA = instruccion & 0x7FFF;
    }
    public  boolean ejecutarCInstruction(
            int instruccion,
            RAM ram)
    {
        int comp =
                (instruccion >> 6) & 0b1111111;

        int dest =
                (instruccion >> 3) & 0b111;

        int jump =
                instruccion & 0b111;

        int resultado =
                calcular(comp, ram);

        guardar(dest, resultado, ram);

        return aplicarSalto(jump);
    }
    public  int calcular(int comp, RAM ram)
    {
        int M = ram.leer(registroA);

    switch(comp)
    {
        case 0b0101010: // 0
            return alu.ejecutar(
                0,0,
                true,false,
                true,false,
                true,false
            );

        case 0b0111111: // 1
            return alu.ejecutar(
                0,0,
                true,true,
                true,true,
                true,true
            );

        case 0b0111010: // -1
            return alu.ejecutar(
                0,0,
                true,true,
                true,false,
                true,false
            );

        case 0b0001100: // D
            return alu.ejecutar(
                registroD,0,
                false,false,
                true,false,
                true,false
            );

        case 0b0110000: // A
            return alu.ejecutar(
                0,registroA,
                true,false,
                false,false,
                true,false
            );

        case 0b1110000: // M
            return alu.ejecutar(
                0,M,
                true,false,
                false,false,
                true,false
            );

        case 0b0000010: // D+A
            return alu.ejecutar(
                registroD,
                registroA,
                false,false,
                false,false,
                true,false
            );

        case 0b1000010: // D+M
            return alu.ejecutar(
                registroD,
                M,
                false,false,
                false,false,
                true,false
            );

        case 0b0000000: // D&A
            return alu.ejecutar(
                registroD,
                registroA,
                false,false,
                false,false,
                false,false
            );

        case 0b1000000: // D&M
            return alu.ejecutar(
                registroD,
                M,
                false,false,
                false,false,
                false,false
            );
        
        default:
            throw new RuntimeException(
                "COMP no implementado: " +
                Integer.toBinaryString(comp)
            );
    }
        }
    public  void guardar(
            int dest,
            int resultado,
            RAM ram)
    {
        int direccionOriginal = registroA;

        if((dest & 0b100) != 0)
        {
            registroA = resultado;
        }

        if((dest & 0b010) != 0)
        {
            registroD = resultado;
        }

        if((dest & 0b001) != 0)
        {
            ram.escribir(
                    direccionOriginal,
                    resultado
            );
        }
    }
    public boolean ejecutarInstruccionEspecial(int instruccion)
{
    switch(instruccion)
    {
        //Aqui estan las instrucciones especiales ahora realmente no hacen nada más que pronunciarse 
        case 0x8000: // FORK

            System.out.println(
                "CPU " + idCPU +
                " ejecutó FORK"
            );

            return true;

        case 0x8001: // HALT

            System.out.println(
                "CPU " + idCPU +
                " ejecutó HALT"
            );

            return true;

        case 0x8002: // INTERRUPT

            System.out.println(
                "CPU " + idCPU +
                " ejecutó INTERRUPT"
            );

            return true;

        case 0x8003: // IRET

            System.out.println(
                "CPU " + idCPU +
                " ejecutó IRET"
            );

            return true;
    }

    return false;
}   
    public boolean aplicarSalto(int jump)
    {
        switch(jump)
        {
            case 0b000: // null
                return false;

            case 0b001: // JGT
                if(!alu.isZr() && !alu.isNg())
                {
                    pc = registroA;
                    return true;
                }
                break;

            case 0b010: // JEQ
                if(alu.isZr())
                {
                    pc = registroA;
                    return true;
                }
                break;

            case 0b011: // JGE
                if(alu.isZr() || !alu.isNg())
                {
                    pc = registroA;
                    return true;
                }
                break;

            case 0b100: // JLT
                if(alu.isNg())
                {
                    pc = registroA;
                    return true;
                }
                break;

            case 0b101: // JNE
                if(!alu.isZr())
                {
                    pc = registroA;
                    return true;
                }
                break;

            case 0b110: // JLE
                if(alu.isNg() || alu.isZr())
                {
                    pc = registroA;
                    return true;
                }
                break;

            case 0b111: // JMP
                pc = registroA;
                return true;
        }

        return false;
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