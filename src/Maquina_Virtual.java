public class Maquina_Virtual {
    /*Aqui se juntan las 2 Cpus */
    private CPU cpu_0;
    private CPU cpu_1;
    private RAM ram;
    private ROM rom;
    private ALU alu;

    public Maquina_Virtual ()
    {
        this.ram = new RAM(32768); //Al ser un computaor Hack no dare la opción de modificar el tamaño solo lo dejare en 2**15

        
    }

}
