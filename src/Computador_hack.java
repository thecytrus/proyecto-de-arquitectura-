import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Computador_hack {
    /*Aqui se juntan las 2 Cpus */
    private CPU cpu_0;
    private CPU cpu_1;
    private RAM ram;
    private ROM rom;
    private String ruta_hack;

    public Computador_hack (String ruta_hack)
    {
        this.ram = new RAM(15); //Al ser un computaor Hack no dare la opción de modificar el tamaño solo lo dejare en 2**15
        this.rom = new ROM(15); // rom de 15 bits HACKSTYLE
        this.ruta_hack = ruta_hack; 
        this.cpu_0 = new CPU(0);
        this.cpu_1 = new CPU(1);

    }
    public void cargar_programa()
{
    try (BufferedReader br = new BufferedReader(new FileReader(this.ruta_hack)))
    {
        String linea;
        int direccion = 0;

        while ((linea = br.readLine()) != null)
        {
            linea = linea.trim();

            int instruccion = Integer.parseInt(linea, 2);

            rom.cargar(direccion, instruccion);

            direccion++;
        }

        System.out.println("Programa cargado: " + direccion + " instrucciones");

    }
    catch (IOException e)
    {
        System.out.println("Error leyendo archivo: " + e.getMessage());
    }
    
}
    public void ejecutar(int ciclos)
{
    for(int i = 0; i < ciclos; i++)
    {
        cpu_0.ejecutarCiclo(ram, rom);

        cpu_1.ejecutarCiclo(ram, rom);
    }
}
}
