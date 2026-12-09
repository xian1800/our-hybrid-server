package es.esei.dai;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;

@WebService
public interface CalculusService {

    @WebMethod
    public boolean isPrime(long num);
    @WebMethod
    public long factorial(long num) throws CalculusException;
    @WebMethod
    public long[] getLowerThan(long num) throws CalculusException;
}
