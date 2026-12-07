@MAIN
0;JMP

(HANDLER)
@16
M=1
//iret
@31
A=M
0;JMP

//cpu0 se prepara y enciende cpu1
(MAIN)
@16
M=0
@17
M=0
@18
M=1
@WORKER
//fork
D=A
@29
M=D
@FORK_RET_2
D=A
@30
M=D
@29
A=M
0;JMP
(FORK_RET_2)

//cpu0 suma 1 a 50
(LOOP0)
@18
D=M
@51
D=D-A
@ESPERA
D;JGE
@18
D=M
@17
M=D+M
@18
M=M+1
@LOOP0
0;JMP

//cpu0 espera a cpu1
(ESPERA)
@16
D=M
@ESPERA
D;JEQ

//cpu0 suma total
@17
D=M
@19
D=D+M
@20
M=D
//halt
@30
D=M
M=0
@HALT_STOP_3
D;JEQ
A=D
0;JMP
(HALT_STOP_3)
@HALT_STOP_3
0;JMP

//cpu1 suma 51 a 100
(WORKER)
@19
M=0
@51
D=A
@21
M=D
(LOOP1)
@21
D=M
@101
D=D-A
@FIN
D;JGE
@21
D=M
@19
M=D+M
@21
M=M+1
@LOOP1
0;JMP

//cpu1 avisa y termina
(FIN)
//interrupt
@INT_RET_4
D=A
@31
M=D
@HANDLER
0;JMP
(INT_RET_4)
//halt
@30
D=M
M=0
@HALT_STOP_5
D;JEQ
A=D
0;JMP
(HALT_STOP_5)
@HALT_STOP_5
0;JMP
