package ma.hotel;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.*;
@Configuration
public class SoapConfig {
    @Bean(destroyMethod="stop") public Endpoint hotelEndpoint(Bus bus,HotelWSImpl service){
        EndpointImpl endpoint=new EndpointImpl(bus,service);
        endpoint.publish("/hotel");return endpoint;
    }
}
