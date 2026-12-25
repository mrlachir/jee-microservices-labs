package ma.sync.client;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.util.List;
@RestController @RequestMapping("/api/clients")
public class ClientController {
    public record Result(long clientId,String strategy,List<Car> cars,double elapsedMs) {}
    private final RestTemplate rest;
    private final CarFeign feign;
    private final WebClient web;
    public ClientController(RestTemplate rest,CarFeign feign,WebClient.Builder web){
        this.rest=rest;this.feign=feign;this.web=web.build();
    }
    @GetMapping("/{id}/car/{strategy}") public Result cars(@PathVariable long id,@PathVariable String strategy){
        if(id<1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid client id");
        long start=System.nanoTime();
        List<Car> cars;
        try {
            cars=switch(strategy){
                case "rest" -> rest.exchange("http://service-voiture/api/cars/byClient/{id}",org.springframework.http.HttpMethod.GET,null,new ParameterizedTypeReference<List<Car>>() {},id).getBody();
                case "feign" -> feign.byClient(id);
                case "webclient" -> web.get().uri("http://service-voiture/api/cars/byClient/{id}",id).retrieve().bodyToFlux(Car.class).collectList().block(Duration.ofSeconds(4));
                default -> throw new IllegalArgumentException("Unknown strategy");
            };
        } catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage(),e);}
        catch(RuntimeException e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Voiture service unavailable",e);}
        return new Result(id,strategy,cars==null?List.of():cars,(System.nanoTime()-start)/1_000_000.0);
    }
}
