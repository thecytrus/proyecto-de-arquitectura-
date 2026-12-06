public class ALU {
    private int out;
    private boolean zr;
    private boolean ng;
    public ALU()
    {
        this.out = out & 0xFFFF;
    }
    public int ejecutar (int x,int y,boolean zx,boolean nx,
        boolean zy,boolean ny,boolean f,boolean no)
    {
         if(zx) x = 0;
        if(nx) x = ~x;

        if(zy) y = 0;
        if(ny) y = ~y;

        if(f)
        {
            this.out = x + y;
        }
        else
        {
            this.out = x & y;
        }

        if(no)
        {
            this.out = ~out;
        }

        this.out &= 0xFFFF;

        zr = (this.out == 0);

        ng = (this.out & 0x8000) != 0;

        return out;
    }
     public boolean isZr()
    {
        return zr;
    }

    public boolean isNg()
    {
        return ng;
    }
    public int getout ()
    {
        return this.out;
    }
}
