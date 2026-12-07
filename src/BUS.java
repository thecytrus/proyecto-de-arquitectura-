public class BUS {

    // esta es la estructura planificada que usariamos para transportar que haria cada cpu en la ram y resuelve el problema de sobreescritura a la misma celda de memoria 
    public static class PeticionMemoria {
        public boolean escribir;
        public int direccion;
        public short valor;

        public PeticionMemoria(boolean escribir, int direccion, short valor) {
            this.escribir = escribir;
            this.direccion = direccion;
            this.valor = valor;
        }
    }

    // Líneas de control del bus (Maestro <-> Esclavo)
    private boolean lineaInterrupt = false; // Maestro pide despertar al Esclavo
    private int direccionArranqueEsclavo = 0;
    private boolean esclavoOcupado = false;

    // Resuelve las escrituras de ambas CPUs en la RAM compartida.
    // Devuelve true si hubo colisión en la misma celda y CPU 1 debe esperar 1 ciclo.
    public boolean transferirARam(RAM ram, PeticionMemoria req0, PeticionMemoria req1) {
        if (req0.escribir && req1.escribir && req0.direccion == req1.direccion) {
            // Prioridad al Maestro (CPU 0)
            ram.escribir(req0.direccion, req0.valor);
            return true; // CPU 1 entra en espera (stall)
        }

        if (req0.escribir) {
            ram.escribir(req0.direccion, req0.valor);
        }
        if (req1.escribir) {
            ram.escribir(req1.direccion, req1.valor);
        }
        return false;
    }

    // Señalización Maestro -> Esclavo
    public void enviarInterrupt(int direccionROM) {
        this.lineaInterrupt = true;
        this.direccionArranqueEsclavo = direccionROM;
        this.esclavoOcupado = true;
    }

    public boolean hayInterruptPendiente() {
        return lineaInterrupt;
    }

    public int aceptarInterrupt() {
        this.lineaInterrupt = false; // El esclavo atendió la interrupción
        return direccionArranqueEsclavo;
    }

    // Señalización Esclavo -> Maestro
    public void notificarFinEsclavo() {
        this.esclavoOcupado = false;
    }

    public boolean isEsclavoOcupado() {
        return esclavoOcupado;
    }
}