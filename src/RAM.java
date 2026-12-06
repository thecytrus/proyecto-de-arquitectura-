public class RAM {
    /*La ram que eratacompratida entre las 2 cpus  */
    private int[] memoria;

    public RAM (int TAMAÑO_RAM)
    {
        //En la practica lo que va a pasar es que vamos a hacer una RAM 2**15
        //Basicamente la memoria de 15 bits de dirección 
        //RECORDAR EL TAMAÑO DE RAM AL INSTANCIAR DEBE SER 32768
        this.memoria = new int[1 << TAMAÑO_RAM];

    }

    /*ACCIONES DE LA RAM 
        LEER 
        ESCRIBIR 
        LIMPIAR LA RAM 
    */
   public int leer(int dirección)
   {
        return memoria[dirección];
   }
   public void escribir (int dirección,int valor)
   {
        memoria[dirección] = valor;
   }
   public void limpiar_ram ()
   {
        for (int i=0 ; i < memoria.length ; i++)
        {
            memoria[i] = 0 ;
        }
   }
   
}
