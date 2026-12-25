package ma.soapAcount.ws;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;
import ma.soapAcount.model.Compte;
import ma.soapAcount.model.TypeCompte;

@WebService(name = "BanqueWS", targetNamespace = "http://ws.soapAcount/")
public interface BanqueWS {
    @WebMethod
    List<Compte> getComptes();

    @WebMethod
    Compte getCompteById(@WebParam(name = "id") Long id);

    @WebMethod
    Compte createCompte(@WebParam(name = "solde") double solde, @WebParam(name = "type") TypeCompte type);

    @WebMethod
    boolean deleteCompte(@WebParam(name = "id") Long id);
}
