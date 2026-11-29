package CalculatorApp.app;

import java.util.Scanner;


public class calculator {


    static void sum ( double x , double y , double z ){

        z = x + y;

        System.out.print(x + " plus " + y + " gives " + z);
        System.out.println("\n");

        }
    static void multiply ( double x , double y , double z ){

        z = x * y;

        System.out.print(x + " multiplied by  " + y + " gives " + z);
        System.out.println("\n");

        }
    static void subtraction ( double x , double y , double z ){

        z = x - y;

        System.out.print(x + " minus " + y + " gives " + z);
        System.out.println("\n");

        }

    static void divide ( double x , double y , double z ){

        z = x / y;

        System.out.print(x + " divided by " + y + " gives " + z);
        System.out.println("\n");

        }


    
    public static void main (String [] args )        
    
    throws java.io.IOException {
        

        Scanner sc = new Scanner(System.in);


        double choice, choice2,choice3;

        char sign ;

       

        

        for(;;) {

            choice3 = 0;

        


            System.out.println("\n");
            System.out.println("Hi enter a number ");

            System.out.println("\n");


            choice = sc.nextDouble();


           


            System.out.println("\n");
            
         

           

             System.out.println(" Enter another number ");

            System.out.println("\n");


            choice2 = sc.nextDouble();

        

            System.out.println("\n");

            do {

                System.out.println(" Enter a sign to be applied ");
                System.out.println("\n");
                System.out.println(" + = plus");
                System.out.println(" - = minus");
                System.out.println(" * = multiply");
                System.out.println(" / = divide");
                System.out.println("\n");

                do {

                    sign = (char) System.in.read();
                        
                    System.out.println("\n");

                } while( sign == '\n' | sign == '\r' );

            } while( sign != '+' && sign != '-' && sign != '*' && sign != '/' && sign != 'q');

            if( sign == 'q') break;

            switch(sign) {

            case '+':
            sum (choice,choice2,choice3);
             break;
            case '-':
            subtraction (choice,choice2,choice3);
            break;
            case '*':
            multiply (choice,choice2,choice3);
            break;
            case '/':
            divide (choice,choice2,choice3);
            break;

            }
        }
        
        sc.close();
    }
}
