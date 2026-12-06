public class main {
    public static void main(String[] args) {

        for (int i = 0; i < args.length ; i++)
        {
            if (args[i].equals("-p"))
            {
                String ruta_hack = args[++i]; 
                    Computador_hack computador_hack = new Computador_hack(ruta_hack);
                        computador_hack.cargar_programa();
                            computador_hack.ejecutar(20);


            }
            
        }
    }
}
