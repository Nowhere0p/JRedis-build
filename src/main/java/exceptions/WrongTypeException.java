package exceptions;

public class WrongTypeException extends RuntimeException {
    public WrongTypeException(String msg){
        super(msg);
    }
}
