package es.esei.dai;

public class CalculusException extends Exception {
    CalculusException(String msg){
        super(msg);
    }
    CalculusException(){
        super("Error de calculo");
    }
}
