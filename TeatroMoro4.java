package teatromoro4;

import java.util.Scanner;

public class TeatroMoro4 {

    static String nombreTeatro = "Teatro Moro";
    static int filas = 5;
    static int columnas = 10;
    static int capacidad = filas * columnas;
    static double precioEntrada = 10000.0;

    static String[][] asientos = new String[filas][columnas];
    static int totalReservados = 0;
    static int totalVendidos = 0;
    static String[] entradasCompradas = new String[capacidad];
    static int contadorCompras = 0;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        for(int i=0;i<filas;i++){
            for(int j=0;j<columnas;j++){
                asientos[i][j] = "Libre";
            }
        }

        int opcion;
        do{
            System.out.println("\nSistema De Venta De Entradas Del " + nombreTeatro + "\n");
            System.out.println("1. Reservar asientos");
            System.out.println("2. Modificar una reserva");
            System.out.println("3. Comprar entradas");
            System.out.println("4. Imprimir boleta");
            System.out.println("5. Salir\n");
            System.out.print("Seleccione una opcion: ");
            opcion = sc.nextInt();

            switch(opcion){
                case 1 -> reservarAsientos(sc);
                case 2 -> modificarReserva(sc);
                case 3 -> comprarEntradas(sc);
                case 4 -> imprimirBoleta();
                case 5 -> System.out.println("\nGracias por usar el sistema\n");
                default -> System.out.println("\nOpcion invalida\n");
            }
        }while(opcion!=5);
        sc.close();
    }

    public static void mostrarAsientos(){
        System.out.println("\nDisponibilidad de asientos:\n");
        char letraFila='A';
        for(int i=0;i<filas;i++){
            for(int j=0;j<columnas;j++){
                String simbolo = asientos[i][j].equals("Libre") ? "O" :
                                 asientos[i][j].equals("Reservado") ? "R" : "X";
                System.out.print(letraFila + String.valueOf(j+1) + "[" + simbolo + "] ");
            }
            System.out.println();
            letraFila++;
        }
        System.out.println();
    }

    public static int[] validarAsiento(Scanner sc, String tipo, String mensaje){
        int fila=-1;
        int columna=-1;
        boolean valido=false;
        while(!valido){
            System.out.print(mensaje);
            String asientoID=sc.next();
            fila=asientoID.charAt(0)-'A';
            try{
                columna=Integer.parseInt(asientoID.substring(1))-1;
                if(fila>=0 && fila<filas && columna>=0 && columna<columnas){
                    if(asientos[fila][columna].equals(tipo)) valido=true;
                    else System.out.println("El asiento no esta " + tipo + ". Intente nuevamente.");
                }else System.out.println("El asiento no existe. Intente nuevamente.");
            }catch(Exception e){
                System.out.println("ID invalida. Intente nuevamente.");
            }
        }
        return new int[]{fila,columna};
    }

    public static void reservarAsientos(Scanner sc){
        mostrarAsientos();
        int cantidad=0;
        boolean cantidadValida=false;
        while(!cantidadValida){
            System.out.print("Cuantos asientos desea reservar? ");
            String input=sc.next();
            try{
                cantidad=Integer.parseInt(input);
                if(cantidad>0) cantidadValida=true;
                else System.out.println("Debe ingresar un numero positivo. Intente nuevamente.\n");
            }catch(Exception e){
                System.out.println("Entrada invalida. Ingrese un numero.\n");
            }
        }

        StringBuilder idsReservados = new StringBuilder();
        for(int i=0;i<cantidad;i++){
            //INFO: Depuracion para verificar transicion de Libre a Reservado
            int[] pos=validarAsiento(sc,"Libre","\nIngrese la ID del asiento #" + (i+1) + ": ");
            asientos[pos[0]][pos[1]]="Reservado";
            totalReservados++;
            idsReservados.append((char)('A'+pos[0])).append(pos[1]+1);
            if(i<cantidad-1) idsReservados.append(" - ");
            System.out.println("Asiento " + (char)('A'+pos[0]) + (pos[1]+1) + " reservado con exito\n");
            System.out.println("INFO: Total de asientos reservados hasta ahora: " + totalReservados);
        }
        System.out.println("INFO: Asientos reservados actualmente: " + idsReservados + "\n");
    }

    public static void modificarReserva(Scanner sc){
        mostrarAsientos();
        //INFO: Depuracion para verificar cambio de reserva
        int[] posActual=validarAsiento(sc,"Reservado","\nIngrese la ID del asiento reservado a modificar: ");
        int[] posNuevo=validarAsiento(sc,"Libre","\nIngrese la ID del asiento que desea: ");
        asientos[posActual[0]][posActual[1]]="Libre";
        asientos[posNuevo[0]][posNuevo[1]]="Reservado";
        System.out.println("\nReserva modificada al asiento " + (char)('A'+posNuevo[0]) + (posNuevo[1]+1) + "\n");
        System.out.println("INFO: Total de asientos reservados despues de la modificacion: " + totalReservados + "\n");
    }

    public static void comprarEntradas(Scanner sc){
        int cantidadReservados=0;
        for(int i=0;i<filas;i++){
            for(int j=0;j<columnas;j++){
                if(asientos[i][j].equals("Reservado")) cantidadReservados++;
            }
        }

        if(cantidadReservados==0){
            System.out.println("\nNo hay asientos reservados para comprar.\n");
            return;
        }

        System.out.println("\nAsientos Reservados:");
        double total=0;
        String separador="";
        for(int i=0;i<filas;i++){
            for(int j=0;j<columnas;j++){
                if(asientos[i][j].equals("Reservado")){
                    System.out.print(separador + (char)('A'+i) + (j+1));
                    separador=" - ";
                    total+=precioEntrada;
                }
            }
        }
        System.out.println("\nPrecio total: " + total + " pesos\n");
        System.out.print("Confirma la compra de todos los asientos? (si/no): ");
        String confirmacion=sc.next();
        if(confirmacion.equalsIgnoreCase("si")){
            for(int i=0;i<filas;i++){
                for(int j=0;j<columnas;j++){
                    if(asientos[i][j].equals("Reservado")){
                        asientos[i][j]="Vendido";
                        totalReservados--;
                        totalVendidos++;
                        entradasCompradas[contadorCompras]=(char)('A'+i)+String.valueOf(j+1);
                        contadorCompras++;
                    }
                }
            }
            System.out.println("\nCompra realizada con exito.\n");
            System.out.println("INFO: Total de asientos vendidos: " + totalVendidos);
            System.out.println("INFO: Total de asientos reservados despues de la compra: " + totalReservados + "\n");
        }else System.out.println("\nCompra cancelada.\n");
    }

    public static void imprimirBoleta(){
        //INFO: Depuracion en la generacion de boleta
        System.out.println("INFO: Generando boleta...");
        if(contadorCompras==0){
            System.out.println("\nNo se han comprado entradas\n");
            return;
        }
        System.out.println("\nBoleta de compra del usuario");
        System.out.println("Teatro: " + nombreTeatro + "\n");
        double total=0;
        for(int i=0;i<contadorCompras;i++){
            System.out.println("Asiento: " + entradasCompradas[i] + " - Precio: " + precioEntrada);
            System.out.println("INFO: Asiento procesado: " + entradasCompradas[i] + "\n");
            total+=precioEntrada;
        }
        System.out.println("INFO: Total acumulado antes de mostrar: " + total);
        System.out.println("\nTotal Cancelado: " + total + " pesos\n");
    }
}
