package es.esei.dai.server;

import es.esei.dai.CalculusServiceImplementation;
import jakarta.xml.ws.Endpoint;

/**
 * Hello world!
 * Main del servidor
 */
public class CalculusServer {
    public static void main(String[] args) {
        System.out.println("Hello World!");
        String address = "http://localhost:6767/calculus";
        Endpoint.publish(address, new CalculusServiceImplementation());

    }
}
