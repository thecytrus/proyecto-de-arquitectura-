public class ROM {
    //la memoria rom que se encarga en la lectura de las intrucciones del programa 
    private int[] memoria;
    private int totalInstrucciones;

    public ROM(int bitsDireccion) {
        // 1 << 15 = 32768 instrucciones máximas
        this.memoria = new int[1 << bitsDireccion];
        this.totalInstrucciones = 0;
    }

    public int leer(int direccion) {
        if (direccion < 0 || direccion >= memoria.length) {
            throw new IllegalArgumentException("Direccion invalida en ROM: " + direccion);
        }
        return memoria[direccion];
    }
    // Carga una instruccion en la rom en la direccion especificada asegurando que no se exceda en el tamaño de memoria
    public void cargar(int direccion, int instruccion) {
        if (direccion < 0 || direccion >= memoria.length) {
            throw new IllegalArgumentException("Direccion invalida en ROM: " + direccion);
        }
        memoria[direccion] = instruccion & 0xFFFF;
        if (direccion + 1 > totalInstrucciones) {
            totalInstrucciones = direccion + 1;
        }
    }
    //funcion para limpiar la rom y poder cargar otro programa desde la interfaz grafica 
    public void limpiar_rom() {
        for (int i = 0; i < memoria.length; i++) {
            memoria[i] = 0;
        }
        totalInstrucciones = 0;
    }

    public int getTotalInstrucciones() {
        return totalInstrucciones;
    }
}