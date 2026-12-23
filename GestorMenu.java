package UD3_Arrays;

import java.util.Scanner;

//Salta cuando elija un plato que contenga su alérgeno.
class AlergenoDetectadoException extends Exception {
	public AlergenoDetectadoException(String mensaje) {
		super(mensaje);
	}
}

public class GestorMenu {

	public static void main(String[] args) {
	
		programa();


	}

	private static void programa() {
		//######################### Datos iniciales del programa #########################
		
		String[] platos= {"Sopa de marisco","Cordero Asado","Turrón de almendra","Tarta de queso"};
		double[] precios= {12.50,24.00,7.50,8.00};
		String[] intolerancias= {"Gluten","Lactosa","Frutos secos","Marisco"};
		
		boolean[][] contieneAlergeno= {
				{true,false,false,true}, //Sopa de marisco
				{false,false,false,false}, // cordero asado
				{false,false,true,false}, // turrón de almendra
				{true,true,false,false} //Tarta de queso
		};
		
		Scanner sc= new Scanner(System.in);
		int opcion;
		
		//#########################################################################
		
		do {
		System.out.println("\n=== GESTOR DE MENÚ DE NAVIDAD ===");
		System.out.println("1. Mostrar carta completa\n2. Consultar platos aptos para una intolerancia\n3. Calcular precio medio de los platos con un alérgeno\n4. Componer menú de 2 platos\n5. Generar etiqueta de pedido\n0. Salir");	
		System.out.print("Elige una opción: ");
		opcion=sc.nextInt();
		//Restriccion de rango del menú
		while((opcion<0 || opcion >5)){
			System.out.print("Error, opción fuera del rango, por favor elija una entre (0-5):");
			opcion=sc.nextInt();
		}

		switch (opcion) {
		case 1 -> mostrarCarta(platos,precios,intolerancias,contieneAlergeno);
		case 2 -> {
			System.out.print("Introduce el alérgeno a evitar: ");
			platosAptosPara(sc.next(),platos,intolerancias,contieneAlergeno);
		}
		case 3 -> {
			System.out.print("Introduce el alérgeno a calcular el precio medio: ");
			calcularPrecioMedioAlergeno(sc.next(),precios,intolerancias,contieneAlergeno);
		}
		case 4 -> componerMenuComensal(sc,platos,precios,intolerancias,contieneAlergeno);
		case 5 -> generarEtiquetaPedido(sc,platos,precios);		
		default -> {
			
			//Salir del menú
			if(opcion==0) {
				break;
			}
			
		}

		}
		
		}while(opcion!=0);
		System.out.println("\n¡Felices fiestas! Saliendo del programa...");
	}

	private static void generarEtiquetaPedido(Scanner sc, String[] platos, double[] precios) {
		System.out.print("Introduce el pedido (formato idPlato:cantidad):");
		String input=sc.next().trim();
		String[] datos=input.split(":");
		String plato=platos[Integer.parseInt(datos[0])];
		String codigo=platos[Integer.parseInt(datos[0])].substring(0,3).toUpperCase();
		int unidades=Integer.parseInt(datos[1]);
		double precio=unidades*precios[Integer.parseInt(datos[0])];
		
		System.out.println("\n--- ETIQUETA DE COCINA ---");
		System.out.printf("Código: %s | Plato: %s\n",codigo,plato);
		System.out.printf("Unidades: %s | Total: %.2f€\n",unidades,precio);

	}

	private static void componerMenuComensal(Scanner sc, String[] platos, double[] precios, String[] intolerancias,boolean[][] contieneAlergeno) {

		System.out.print("Introduce la intolerancia del comensal (Gluten,Lactosa,Frutos secos,Marisco): ");
		String intolerancia=sc.next();
		int indiceAlergia;
		switch (intolerancia) {
		case "Gluten","gluten" -> indiceAlergia=0;
		case "Lactosa","lactosa" -> indiceAlergia=1;
		case "Frutos secos","frutos secos" -> indiceAlergia=2;
		case "Marisco","marisco" -> indiceAlergia=3;

		default ->throw new IllegalArgumentException("Alergia no encontrada.");
		}
		
		
		int[] seleccion=new int[2];
		for(int i=0;i<2;i++) {
			System.out.printf("Selecciona el plato %s (0-3): ",i+1);
			int idPlato=sc.nextInt();
			
			try {
				validarPlato(idPlato,indiceAlergia,contieneAlergeno);
				seleccion[i]=idPlato;
			} catch (AlergenoDetectadoException e) {
				System.out.print(e.getMessage());
				System.out.printf("%s: contiene %s.\n",platos[idPlato],intolerancias[indiceAlergia]);
				i--;
			}
		
			
		}
		System.out.println("\n--- RESUMEN DEL MENÚ ---");
		System.out.printf("- %s (%.2f€)\n",platos[seleccion[0]],precios[seleccion[0]]);
		System.out.printf("- %s (%.2f€)\n",platos[seleccion[1]],precios[seleccion[1]]);
		System.out.printf("TOTAL A PAGAR: %.2f€\n",precios[seleccion[1]]+precios[seleccion[0]]);
	}

	private static void validarPlato(int idPlato, int idAlergeno, boolean[][] contieneAlergeno) throws AlergenoDetectadoException{

		if(contieneAlergeno[idPlato][idAlergeno]) {
			throw new AlergenoDetectadoException("[ALERTA] No se puede añadir ");
		}
	}

	private static void calcularPrecioMedioAlergeno(String alergeno, double[] precios, String[] intolerancias,
			boolean[][] contieneAlergeno) {

		double precio=0.0;
		int total=0;
		//comprobante de si la alergia existe
		boolean existeAlergia=false;
		for(int i=0;i<intolerancias.length;i++) {
			if(intolerancias[i].equalsIgnoreCase(alergeno)) {
				existeAlergia=true;
			}
		}
		if(!existeAlergia) {
			System.out.printf("\nEl precio medio de los platos con %s es: %.2f€\n",alergeno,total==0?0.0:precio/total);
			return;
		}
		
		//calculador de precios
		
		for(int i=0;i<precios.length;i++) { //recorro por cada plato (por precio)
			boolean puedeComer=true;
			for(int j=0;j<contieneAlergeno.length;j++) { //los alergenos que tiene
				boolean tieneAlergeno=contieneAlergeno[i][j];
				if(tieneAlergeno) {
					String alergenoEncontrado=intolerancias[j];
					if(alergenoEncontrado.equalsIgnoreCase(alergeno)) {
						puedeComer=false;
					}
				}
			}
			if(!puedeComer) {
				precio+=precios[i];
				total++;
			}
		}
		System.out.printf("\nEl precio medio de los platos con %s es: %.2f€",alergeno,total==0?0.0:precio/total);

		System.out.println();
	}

	private static void platosAptosPara(String alergeno, String[] platos, String[] intolerancias,boolean[][] contieneAlergeno) {
		
		//comprobante de si la alergia existe
		boolean existeAlergia=false;
		for(int i=0;i<intolerancias.length;i++) {
			if(intolerancias[i].equalsIgnoreCase(alergeno)) {
				existeAlergia=true;
			}
		}
		if(!existeAlergia) {
			System.out.println("Error, no encontramos ese alérgeno.");
			return;
		}
		//buscador de platos
		System.out.printf("\n--- PLATOS APTOS SIN %s ---",alergeno.toUpperCase());
		
		for(int i=0;i<platos.length;i++) { //recorro por cada plato 
			boolean puedeComer=true;
			for(int j=0;j<contieneAlergeno.length;j++) { //los alergenos que tiene
				boolean tieneAlergeno=contieneAlergeno[i][j];
				if(tieneAlergeno) {
					String alergenoEncontrado=intolerancias[j];
					if(alergenoEncontrado.equalsIgnoreCase(alergeno)) {
						puedeComer=false;
					}
				}
			}
			if(puedeComer) {
				String plato=platos[i];
				System.out.printf("\n- %s",plato);
			}
		}
		System.out.println();
	
	}

	private static void mostrarCarta(String[] platos, double[] precios, String[] intolerancias,boolean[][] contieneAlergeno) {
		System.out.println("\n--- CARTA DE NAVIDAD ---");
		for(int i=0;i<platos.length;i++) {
			String alergenos="";
			for(int j=0;j<contieneAlergeno.length;j++) {
				
				if(contieneAlergeno[i][j]) {
					alergenos=alergenos+intolerancias[j]+",";
				}
			}
			System.out.printf("[%s] %s - %.2f€ | Alérgenos: %s\n",i,platos[i],precios[i],alergenos.equals("")?"Sin alérgenos":alergenos.substring(0, alergenos.length()-1));
		}
		
	}

}
