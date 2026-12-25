package ma.banque.retrofit;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface BanqueApi {
    @GET("banque/comptes")
    Call<List<Compte>> all();

    @GET("banque/comptes/{id}")
    Call<Compte> get(@Path("id") long id);

    @POST("banque/comptes")
    Call<Compte> create(@Body Compte compte);

    @PUT("banque/comptes/{id}")
    Call<Compte> update(@Path("id") long id, @Body Compte compte);

    @DELETE("banque/comptes/{id}")
    Call<Void> delete(@Path("id") long id);
}
