package ma.banque.retrofit;

import java.util.List;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

@Root(name = "List", strict = false)
public class CompteList {
    @ElementList(entry = "item", inline = true, required = false)
    public List<Compte> comptes;
}
