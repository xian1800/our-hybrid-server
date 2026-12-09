package es.esei.dai.client;

import java.net.MalformedURLException;
import java.net.URL;

import javax.xml.namespace.QName;

import es.esei.dai.CalculusException;
import es.esei.dai.CalculusService;
import jakarta.xml.ws.Service;

public class CalculusClient {
    public static void main(String[] args) {
        try {
            URL url = new URL("http://localhost:6767/calculus?wsdl");
            QName name = new QName("http://dai.esei.es/","CalculusServiceImplementationService");
            Service s = Service.create(url,name);
            CalculusService cs = s.getPort(CalculusService.class);
            System.out.println(cs.factorial(13));
        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CalculusException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
    }
}