public class BUS {
    public static class peticionMemoria {
        public boolean escritura;
        public int direccion;
        public int valor;

        public peticionMemoria(boolean escritura, int direccion, int valor) {
            this.escritura = escritura;
            this.direccion = direccion;
            this.valor = valor;
        }
    }
}
