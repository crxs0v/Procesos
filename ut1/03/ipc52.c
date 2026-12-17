#include <stdlib.h>
#include <unistd.h>
#include <stdio.h>
#include <sys/types.h>
#include <sys/wait.h>

int main() {
    int fd[2];    // Pipe 1: P1 -> P2 (datos)
    int fdd[2];   // Pipe 2: P1 -> P3 (datos)
    int fddd[2];  // Pipe 3: P2 -> P1 (suma)
    int fdddd[2]; // Pipe 4: P3 -> P1 (producto)

    pipe(fd);
    pipe(fdd);
    pipe(fddd);
    pipe(fdddd);

    pid_t p2, p3;

    p2 = fork();
    if (p2 == -1) {
        printf("ERROR !!! No se ha podido crear el primer hijo...\n");
        return 1;
    } 
    else if (p2 == 0) {
        //suma
        // Cerrar los extremos que P2 no usa
        close(fd[1]);    // Solo lee de Pipe 1
        close(fddd[0]);  // Solo escribe en Pipe 3
        close(fdd[0]);
        close(fdd[1]);
        close(fdddd[0]);
        close(fdddd[1]);

        int num, num2;
        read(fd[0], &num, sizeof(num));
        read(fd[0], &num2, sizeof(num2));
        close(fd[0]);

        int suma = num + num2;

        write(fddd[1], &suma, sizeof(suma));
        close(fddd[1]);
        exit(0);
    } 
    else {
        
        p3 = fork();
        if (p3 == -1) {
            printf("ERROR !!! No se ha podido crear el segundo hijo...\n");
            return 1;
        } 
        else if (p3 == 0) {
            // --- HIJO P3 (Calcula el PRODUCTO) ---
            // Cerrar los extremos que P3 no usa
            close(fdd[1]);   // Solo lee de Pipe 2
            close(fdddd[0]); // Solo escribe en Pipe 4
            close(fd[0]);
            close(fd[1]);
            close(fddd[0]);
            close(fddd[1]);

            int num, num2;
            read(fdd[0], &num, sizeof(num));
            read(fdd[0], &num2, sizeof(num2));
            close(fdd[0]);

            int producto = num * num2;

            write(fdddd[1], &producto, sizeof(producto));
            close(fdddd[1]);
            exit(0);
        } 
        else {
            
            // Cerrar los extremos que P1 no usa
            close(fd[0]);    // Solo escribe en Pipe 1
            close(fdd[0]);   // Solo escribe en Pipe 2
            close(fddd[1]);  // Solo lee de Pipe 3
            close(fdddd[1]); // Solo lee de Pipe 4

            int num, num2;
            printf("Introduzca el número entero 1: ");
            scanf("%d", &num);
            printf("Introduzca el número entero 2: ");
            scanf("%d", &num2);

            // Enviar los dos números a P2 (Pipe 1)
            write(fd[1], &num, sizeof(num));
            write(fd[1], &num2, sizeof(num2));
            close(fd[1]);

            // Enviar los dos números a P3 (Pipe 2)
            write(fdd[1], &num, sizeof(num));
            write(fdd[1], &num2, sizeof(num2));
            close(fdd[1]);

            // Leer resultados de P2 (Pipe 3) y P3 (Pipe 4)
            int suma, producto;
            read(fddd[0], &suma, sizeof(suma));
            close(fddd[0]);

            read(fdddd[0], &producto, sizeof(producto));
            close(fdddd[0]);

            // Esperar a que terminen AMBOS hijos
            wait(NULL);
            wait(NULL);

            printf("El proceso padre recibe %d y %d:\n", num, num2);
            printf(" - Suma calculada por P2: %d + %d = %d\n", num, num2, suma);
            printf(" - Producto calculado por P3: %d * %d = %d\n", num, num2, producto);
        }
    }

    return 0;
}
