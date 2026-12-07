public class RAM {
    /* La RAM compartida entre las 2 CPUs (Maestro y Esclavo) */
    private int[] memoria;

    public RAM(int TAMAÑO_RAM) {
        // 1 << 15 = 32768 posiciones (0..16383 RAM16K, 16384..24575 Screen, 24576 KBD)
        this.memoria = new int[1 << TAMAÑO_RAM];
    }

    public int leer(int direccion) {
        if (direccion < 0 || direccion >= memoria.length) {
            return 0;
        }
        return memoria[direccion];
    }

    public void escribir(int direccion, int valor) {
        if (direccion >= 0 && direccion < memoria.length) {
            // Mantiene el estándar de 16 bits de Hack (0 a 65535)
            memoria[direccion] = valor & 0xFFFF;
        }
    }

    public void limpiar_ram() {
        for (int i = 0; i < memoria.length; i++) {
            memoria[i] = 0;
        }
    }

    public int getTamano() {
        return memoria.length;
    }
}