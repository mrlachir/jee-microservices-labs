package ma.banque.retrofit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;
import okhttp3.OkHttpClient;

public class ApiClient {
    private static final String BASE_URL = "http://10.0.2.2:8082/";

    public static BanqueApi json() {
        return new Retrofit.Builder().baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build().create(BanqueApi.class);
    }

    public static XmlBanqueApi xml() {
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain ->
                chain.proceed(chain.request().newBuilder().header("Accept", "application/xml").build())
        ).build();
        return new Retrofit.Builder().baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(SimpleXmlConverterFactory.create())
                .build().create(XmlBanqueApi.class);
    }
}
