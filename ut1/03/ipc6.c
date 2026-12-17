#include <stdlib.h>
#include <unistd.h>
#include <stdio.h>
#include <sys/types.h>
#include <sys/wait.h>

#define NUM_ALUMNOS 10

int main() {
    int fd[2];    // Pipe 1: P1 -> P2 (envía las 10 notas)
    int fdd[2];   // Pipe 2: P1 -> P3 (envía las 10 notas)
    int fddd[2];  // Pipe 3: P2 -> P1 (devuelve media y máxima)
    int fdddd[2]; // Pipe 4: P3 -> P1 (devuelve aprobados y suspensos)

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
        //Hijo p2 calcula la nota media y la máxima
        close(fd[1]);    // Solo lee de Pipe 1
        close(fddd[0]);  // Solo escribe en Pipe 3
        close(fdd[0]);
        close(fdd[1]);
        close(fdddd[0]);
        close(fdddd[1]);

        float notas[NUM_ALUMNOS];
        read(fd[0], notas, sizeof(notas));
        close(fd[0]);

        float suma = 0;
        float maxima = notas[0];
        for (int i = 0; i < NUM_ALUMNOS; i++) {
            suma += notas[i];
            if (notas[i] > maxima) {
                maxima = notas[i];
            }
        }
        float media = suma / NUM_ALUMNOS;

        // Devolvemos la media y la máxima a P1 por Pipe 3
        write(fddd[1], &media, sizeof(media));
        write(fddd[1], &maxima, sizeof(maxima));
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
            // hijo p3  calcula aprobadosS y suspensos
            close(fdd[1]);   // Solo lee de Pipe 2
            close(fdddd[0]); // Solo escribe en Pipe 4
            close(fd[0]);
            close(fd[1]);
            close(fddd[0]);
            close(fddd[1]);

            float notas[NUM_ALUMNOS];
            read(fdd[0], notas, sizeof(notas));
            close(fdd[0]);

            int aprobados = 0;
            int suspensos = 0;
            for (int i = 0; i < NUM_ALUMNOS; i++) {
                if (notas[i] >= 5.0) {
                    aprobados++;
                } else {
                    suspensos++;
                }
            }

            // Devolvemos aprobados y suspensos a P1 por Pipe 4
            write(fdddd[1], &aprobados, sizeof(aprobados));
            write(fdddd[1], &suspensos, sizeof(suspensos));
            close(fdddd[1]);
            exit(0);
        } 
        else {
            
            close(fd[0]);    // Solo escribe en Pipe 1
            close(fdd[0]);   // Solo escribe en Pipe 2
            close(fddd[1]);  // Solo lee de Pipe 3
            close(fdddd[1]); // Solo lee de Pipe 4

            float notas[NUM_ALUMNOS];
            printf("Introduce las notas de los %d alumnos (entre 0 y 10):\n", NUM_ALUMNOS);
            for (int i = 0; i < NUM_ALUMNOS; i++) {
                do {
                    printf("Alumno %d: ", i + 1);
                    scanf("%f", &notas[i]);
                    if (notas[i] < 0 || notas[i] > 10) {
                        printf("Nota no valida. Debe estar entre 0 y 10.\n");
                    }
                } while (notas[i] < 0 || notas[i] > 10);
            }

            // Enviar el array completo de notas a P2 pipe 1 y a P3 pipe 2
            write(fd[1], notas, sizeof(notas));
            close(fd[1]);

            write(fdd[1], notas, sizeof(notas));
            close(fdd[1]);

            // Recibir resultados de P2 pipe 3
            float media, maxima;
            read(fddd[0], &media, sizeof(media));
            read(fddd[0], &maxima, sizeof(maxima));
            close(fddd[0]);

            // Recibir resultados de P3 (Pipe 4)
            int aprobados, suspensos;
            read(fdddd[0], &aprobados, sizeof(aprobados));
            read(fdddd[0], &suspensos, sizeof(suspensos));
            close(fdddd[0]);

            // Esperar a que terminen ambos hijos
            wait(NULL);
            wait(NULL);

            printf("\n RESULTADOS \n");
            printf("Nota media: %.2f\n", media);
            printf("Nota maxima: %.2f\n", maxima);
            printf("Aprobados: %d\n", aprobados);
            printf("Suspensos: %d\n", suspensos);
        }
    }

    return 0;
}
