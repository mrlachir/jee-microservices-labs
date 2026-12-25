package ma.benchmark;
import ma.benchmark.model.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.validation.Valid;
import org.springframework.context.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;
import org.glassfish.jersey.server.ResourceConfig;
import jakarta.ws.rs.ext.*;
@Configuration @Profile("jersey")
class JerseyConfig extends ResourceConfig {
    JerseyConfig(){register(JerseyCatalog.class); register(StatusMapper.class);}
}
@Provider
class StatusMapper implements ExceptionMapper<ResponseStatusException> {
    public Response toResponse(ResponseStatusException e){
        return Response.status(e.getStatusCode().value()).entity(e.getReason()).build();
    }
}
@Component @Profile("jersey") @Path("/") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class JerseyCatalog {
    private final CatalogService service;
    public JerseyCatalog(CatalogService service){this.service=service;}
    private PageRequest page(int p,int s){
        if(p<0||s<1||s>1000) throw new BadRequestException("Invalid page or size");
        return PageRequest.of(p,s);
    }
    @GET @Path("categories") public Object categories(@QueryParam("page") @DefaultValue("0") int p,@QueryParam("size") @DefaultValue("20") int s){return service.categories(page(p,s));}
    @GET @Path("categories/{id}") public Category category(@PathParam("id") long id){return service.category(id);}
    @POST @Path("categories") public Response createCategory(@Valid CatalogService.CategoryInput body){return Response.status(201).entity(service.saveCategory(null,body)).build();}
    @PUT @Path("categories/{id}") public Category updateCategory(@PathParam("id") long id,@Valid CatalogService.CategoryInput body){return service.saveCategory(id,body);}
    @DELETE @Path("categories/{id}") public Response deleteCategory(@PathParam("id") long id){service.deleteCategory(id);return Response.noContent().build();}
    @GET @Path("items") public Object items(@QueryParam("categoryId") Long id,@QueryParam("page") @DefaultValue("0") int p,@QueryParam("size") @DefaultValue("20") int s){return service.items(id,page(p,s));}
    @GET @Path("categories/{id}/items") public Object categoryItems(@PathParam("id") long id,@QueryParam("page") @DefaultValue("0") int p,@QueryParam("size") @DefaultValue("20") int s){return service.items(id,page(p,s));}
    @GET @Path("items/{id}") public Item item(@PathParam("id") long id){return service.item(id);}
    @POST @Path("items") public Response createItem(@Valid CatalogService.ItemInput body){return Response.status(201).entity(service.saveItem(null,body)).build();}
    @PUT @Path("items/{id}") public Item updateItem(@PathParam("id") long id,@Valid CatalogService.ItemInput body){return service.saveItem(id,body);}
    @DELETE @Path("items/{id}") public Response deleteItem(@PathParam("id") long id){service.deleteItem(id);return Response.noContent().build();}
}
