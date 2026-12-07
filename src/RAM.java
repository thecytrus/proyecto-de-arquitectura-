public class RAM {
    //esta es la memoria ram que se encarga de almacenar los datos que den las cpu que se comparten entre ellas 
    private int[] memoria;

    public RAM(int TAMAÑO_RAM) {
        // 1 << 15 = 32768 posiciones (0..16383 RAM16K, 16384..24575 Screen, 24576 KBD)
        this.memoria = new int[1 << TAMAÑO_RAM];
    }
    //funcion para leer la ram y devolver el valor de la poscicion de memoria que se le pase como parametro 
    public int leer(int direccion) {
        if (direccion < 0 || direccion >= memoria.length) {
            return 0;
        }
        return memoria[direccion];
    }
    //funcion dedicada para escribir en la ram y guardar en la posicion de memoria que se le pase como parametro
    public void escribir(int direccion, int valor) {
        if (direccion >= 0 && direccion < memoria.length) {
            // Mantiene el estándar de 16 bits de Hack (0 a 65535)
            memoria[direccion] = valor & 0xFFFF;
        }
    }
    //funcion para limpiar la ram y poder cargar otro programa desde la interfaz grafica
    public void limpiar_ram() {
        for (int i = 0; i < memoria.length; i++) {
            memoria[i] = 0;
        }
    }

    public int getTamano() {
        return memoria.length;
    }
}