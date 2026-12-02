package ejercicios;

import java.util.Random;
import java.util.Scanner;
import java.util.InputMismatchException;

public class cineExamen {
	public static void main(String args[]) {
		int filas = 10;
		int columnas = 20;
		int ocupadas = 15;
		int sala [][] = generarSala(filas, columnas, ocupadas);
		imprimirSala(sala); //generarSala
		System.out.println(contarLibres(sala[0])); //contarLibres
		System.out.println(buscarHueco(sala[0], 3)); //buscarHueco
		System.out.println(buscarFilaDisponible(sala, 3)); //buscarFilaDisponible
		reservar(sala, 3);
		imprimirSala(sala); //reservar
		System.out.println(validarNombre("Tobias")); //validarNombre
		int cantidad = leerCantidad(); //leerCantidad
		System.out.println(calcularRecaudacion(sala)); //calcularRecaudacion
		
	}
	public static int [][] generarSala(int filas, int butacasPorFila, int ocupadas){
		Random rd = new Random();
		int [][] sala = new int [filas][butacasPorFila];
		int posx, posy;
		for(int i=0; i<ocupadas; i++) {
			posx = rd.nextInt(filas);
			posy = rd.nextInt(butacasPorFila);
			if(sala[posx][posy]==1)
				i--;
			else
				sala[posx][posy]=1;
		}
		return sala;
	}
	public static int contarLibres(int [] fila) {
		int cont=0;
		for(int i=0; i<fila.length; i++)
			if(fila[i]==0)
				cont++;
		return cont;
	}
	public static int buscarHueco(int [] fila, int cantidad) {
		int cont=0;
		for(int i=0; i<fila.length; i++) {
			if(fila[i]==0)
				cont++;
			else
				cont=0;
			if(cont==cantidad)
				return i-cont+1;
		}
		return -1;
	}
	public static int buscarFilaDisponible(int [][] sala, int cantidad) {
		int adevolver=0;
		for(int i=0; i<sala.length; i++) {
			adevolver = buscarHueco(sala[i], cantidad);
			if(adevolver!=-1)
				return adevolver;
		}
		return -1;
	}
	public static boolean reservar(int [][] sala, int cantidad) {
		int cabeono = buscarFilaDisponible(sala, cantidad);
		int hueco;
		if(cabeono==-1)
			return false;
		else {
			hueco=buscarHueco(sala[cabeono], cantidad);
			for(int i=cantidad; i>0; i--) {
				sala[cabeono][i-1]=1;
			}
		}
		return true;
	}
	public static boolean validarNombre(String nombre) {
		return nombre.matches("[A-Za-zÁÉÍÓÚáéíóúÑñÜü]+");
	}
	public static int leerCantidad() {
		Scanner sc = new Scanner(System.in);
		int adevolver=-1;
		try {
			adevolver = sc.nextInt();
			if(adevolver<0) {
				return -1;
			}
		} catch(InputMismatchException e) {
			System.out.println("No se puede leer ese nombre, lamentablemente.");
		}
		return adevolver;
	}
	public static double calcularRecaudacion(int [][] sala) {
		final double PRECIO = 7.5;
		int libres=0;
		for(int i=0; i<sala.length; i++)
			libres+= contarLibres(sala[i]);
		
		return (double) (sala.length*sala[0].length-libres)*PRECIO;
	}
	//esta funcion no está en el examen, es de debug
	public static void imprimirSala(int [][] sala) {
		for(int i=0; i<sala.length; i++) {
			for(int j=0; j<sala[0].length; j++)
				System.out.print(sala[i][j]);
			System.out.println();
		}
	}
}
