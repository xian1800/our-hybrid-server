package es.esei.dai;

import java.util.ArrayList;
import java.util.List;

import jakarta.jws.WebService;
@WebService(endpointInterface = "es.esei.dai.CalculusService")
public class CalculusServiceImplementation implements CalculusService {

    @Override
    public boolean isPrime(long num) {
        if (num < 2) {
            return false;
        }
        for (int i = 2; i < num/2; i++) {
            if (num%i == 0) {
                return false;
            }
        }
        return true;
        
    }

    @Override
    public long factorial(long num) throws CalculusException {
        if (num < 0) {
            throw new CalculusException("No existen factoriales de numeros negativos");
        }
        if (num <= 0) {
            return 1;
        }
        return factorial(num -1) * num;
    }

    @Override
    public long[] getLowerThan(long num) throws CalculusException {
        if (num < 0) {
            throw new CalculusException("No existen factoriales de numeros negativos");
        }
        List<Long> l = new ArrayList<>();
        for (long i = 0; i < num; i++) {
            if (isPrime(i)) {
                l.add(i);
            }
        }
        return l.stream().mapToLong(Long::longValue).toArray();
    }
    
}
