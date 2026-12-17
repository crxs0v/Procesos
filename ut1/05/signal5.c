#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <signal.h>
#include <sys/types.h>
#include <sys/wait.h>

int fd[2]; 

// números pares
void manejador_par(int sig) {
    int num;
    read(fd[0], &num, sizeof(num));
    printf("Número par %d recibido por el proceso P2 con pid %d\n", num, getpid());
}

//números impares
void manejador_impar(int sig) {
    int num;
    read(fd[0], &num, sizeof(num));
    printf("Número impar %d recibido por el proceso P3 con pid %d\n", num, getpid());
}

int main() {
    pipe(fd);

    pid_t p2, p3;

    p2 = fork();
    if (p2 == 0) {
        // hijo p2 par
        close(fd[1]); // Solo lee del pipe
        signal(SIGUSR1, manejador_par);

        while (1) {
            pause(); // Duerme hasta que P1 le avise con SIGUSR1 (o le termine con SIGTERM)
        }
        exit(0);
    }

    p3 = fork();
    if (p3 == 0) {
        // hijo p3 impar
        close(fd[1]); // Solo lee del pipe
        signal(SIGUSR1, manejador_impar);

        while (1) {
            pause(); // Duerme hasta que P1 le avise con SIGUSR1 (o le termine con SIGTERM)
        }
        exit(0);
    }

    // Padre p1
    close(fd[0]); // Solo escribe en el pipe
    int num;

    do {
        printf("Introduce número: ");
        scanf("%d", &num);

        if (num != 0) {
            write(fd[1], &num, sizeof(num));

            if (num % 2 == 0) {
                kill(p2, SIGUSR1); // Avisar a P2 (par)
            } else {
                kill(p3, SIGUSR1); // Avisar a P3 (impar)
            }

            // Pausa breve para que al hijo le dé tiempo a imprimir antes del siguiente scanf
            usleep(10000); 
        }
    } while (num != 0);

    // al introducir 0, mandamos señal de terminación a ambos hijos
    printf("Mandando señal de terminación al proceso hijo P2 con pid %d\n", p2);
    kill(p2, SIGTERM);

    printf("Mandando señal de terminación al proceso hijo P3 con pid %d\n", p3);
    kill(p3, SIGTERM);

    close(fd[1]);

   
    wait(NULL);
    wait(NULL);

    printf("Fin proceso padre con pid %d\n", getpid());

    return 0;
}
