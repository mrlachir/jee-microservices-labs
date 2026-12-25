package ma.hotel;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api")
public class RestApi {
    private final HotelService service;
    private final ObjectMapper mapper;
    public RestApi(HotelService service,ObjectMapper mapper){this.service=service;this.mapper=mapper;}
    private Object input(String type,JsonNode json){
        return switch(type){
            case "clients" -> mapper.convertValue(json,Client.class);
            case "chambres" -> mapper.convertValue(json,Chambre.class);
            case "reservations" -> mapper.convertValue(json,Reservation.class);
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
    }
    @GetMapping("/{type}") public List<?> list(@PathVariable String type){return service.list(type);}
    @GetMapping("/{type}/{id}") public Object get(@PathVariable String type,@PathVariable long id){return service.get(type,id);}
    @PostMapping("/{type}") public ResponseEntity<?> create(@PathVariable String type,@RequestBody JsonNode json){
        return ResponseEntity.status(201).body(service.save(type,null,input(type,json)));
    }
    @PutMapping("/{type}/{id}") public Object update(@PathVariable String type,@PathVariable long id,@RequestBody JsonNode json){return service.save(type,id,input(type,json));}
    @DeleteMapping("/{type}/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String type,@PathVariable long id){service.delete(type,id);}
}
