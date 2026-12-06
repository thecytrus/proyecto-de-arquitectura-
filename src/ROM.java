public class ROM {
    /*En esta clase va a ocurrir bastante magia lo que vamos a hacer es leer el archivo HACK 
    que nos va a pasar el team A y Aunque con lo hablado con el profe nuestro proyecto no se 
    limita a hacer el programa que acordamos hacer como equipo sino que es de proposito general  */
    private int[] memoria;
     public ROM(int bitsDireccion) {
        memoria = new int[1 << bitsDireccion];
        /*1 << bitsDirección = 2**bitsDirección (estrategia permite no usar doubles) */
    }
    
    public int leer(int direccion) {

        if(direccion < 0 || direccion >= memoria.length)
        throw new IllegalArgumentException(
            "Direccion invalida: " + direccion);
            
        return memoria[direccion];

    }
    public void cargar(int direccion, int instruccion) {

        if(direccion < 0 || direccion >= memoria.length)
        throw new IllegalArgumentException(
            "Direccion invalida: " + direccion);

        memoria[direccion] = instruccion;

    }

}
