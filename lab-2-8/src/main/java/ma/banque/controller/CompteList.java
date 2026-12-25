package ma.banque.controller;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;
import ma.banque.model.Compte;

@JacksonXmlRootElement(localName = "List")
public class CompteList {
    private final List<Compte> comptes;

    public CompteList(List<Compte> comptes) {
        this.comptes = comptes;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "item")
    public List<Compte> getComptes() {
        return comptes;
    }
}
