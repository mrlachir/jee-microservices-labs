package ma.hotel;
import io.grpc.*;
import jakarta.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
@Component
public class GrpcServer extends ma.hotel.grpc.HotelServiceGrpc.HotelServiceImplBase {
    private final HotelService service;
    private final int port;
    private Server server;
    public GrpcServer(HotelService service,@Value("${grpc.port}") int port){this.service=service;this.port=port;}
    @PostConstruct public void start() throws java.io.IOException {server=ServerBuilder.forPort(port).addService(this).build().start();}
    @PreDestroy public void stop(){if(server!=null) server.shutdown();}
    private void fail(io.grpc.stub.StreamObserver<?> out,RuntimeException e){
        Status status=Status.INTERNAL;
        if(e instanceof ResponseStatusException r) status=switch(r.getStatusCode().value()){
            case 400 -> Status.INVALID_ARGUMENT; case 404 -> Status.NOT_FOUND; case 409 -> Status.FAILED_PRECONDITION; default -> Status.INTERNAL;
        };
        out.onError(status.withDescription(status==Status.INTERNAL?"Internal error":e.getMessage()).asRuntimeException());
    }
    private Client fromClient(ma.hotel.grpc.Client p){ma.hotel.Client v=new ma.hotel.Client(); v.nom=p.getNom(); v.email=p.getEmail(); v.prenom=p.getPrenom(); v.telephone=p.getTelephone(); v.notes=p.getNotes();return v;}
    private ma.hotel.grpc.Client toClient(ma.hotel.Client v){return ma.hotel.grpc.Client.newBuilder().setId(v.id==null?0:v.id).setNom(v.nom==null?"":v.nom).setEmail(v.email==null?"":v.email).setPrenom(v.prenom==null?"":v.prenom).setTelephone(v.telephone==null?"":v.telephone).setNotes(v.notes==null?"":v.notes).build();}
    @Override public void listClient(com.google.protobuf.Empty req,io.grpc.stub.StreamObserver<ma.hotel.grpc.ClientList> out){
        var b=ma.hotel.grpc.ClientList.newBuilder(); for(Object v:service.list("clients")) b.addItems(toClient((ma.hotel.Client)v)); out.onNext(b.build());out.onCompleted();
    }
    @Override public void getClient(ma.hotel.grpc.Id req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Client> out){
        try {out.onNext(toClient((ma.hotel.Client)service.get("clients",req.getId())));out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    @Override public void saveClient(ma.hotel.grpc.Client req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Client> out){
        try {out.onNext(toClient((ma.hotel.Client)service.save("clients",req.getId()==0?null:req.getId(),fromClient(req))));out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    @Override public void deleteClient(ma.hotel.grpc.Id req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Deleted> out){
        try {service.delete("clients",req.getId());out.onNext(ma.hotel.grpc.Deleted.newBuilder().setSuccess(true).build());out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    private Chambre fromChambre(ma.hotel.grpc.Chambre p){ma.hotel.Chambre v=new ma.hotel.Chambre(); v.numero=p.getNumero(); v.type=p.getType(); v.prix=java.math.BigDecimal.valueOf(p.getPrix()); v.disponible=p.hasDisponible()?p.getDisponible():true; v.notes=p.getNotes();return v;}
    private ma.hotel.grpc.Chambre toChambre(ma.hotel.Chambre v){return ma.hotel.grpc.Chambre.newBuilder().setId(v.id==null?0:v.id).setNumero(v.numero==null?"":v.numero).setType(v.type==null?"":v.type).setPrix(v.prix.doubleValue()).setDisponible(v.disponible==null||v.disponible).setNotes(v.notes==null?"":v.notes).build();}
    @Override public void listChambre(com.google.protobuf.Empty req,io.grpc.stub.StreamObserver<ma.hotel.grpc.ChambreList> out){
        var b=ma.hotel.grpc.ChambreList.newBuilder(); for(Object v:service.list("chambres")) b.addItems(toChambre((ma.hotel.Chambre)v)); out.onNext(b.build());out.onCompleted();
    }
    @Override public void getChambre(ma.hotel.grpc.Id req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Chambre> out){
        try {out.onNext(toChambre((ma.hotel.Chambre)service.get("chambres",req.getId())));out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    @Override public void saveChambre(ma.hotel.grpc.Chambre req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Chambre> out){
        try {out.onNext(toChambre((ma.hotel.Chambre)service.save("chambres",req.getId()==0?null:req.getId(),fromChambre(req))));out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    @Override public void deleteChambre(ma.hotel.grpc.Id req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Deleted> out){
        try {service.delete("chambres",req.getId());out.onNext(ma.hotel.grpc.Deleted.newBuilder().setSuccess(true).build());out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    private Reservation fromReservation(ma.hotel.grpc.Reservation p){ma.hotel.Reservation v=new ma.hotel.Reservation(); v.clientId=p.getClientId(); v.chambreId=p.getChambreId(); v.debut=p.getDebut(); v.fin=p.getFin(); v.notes=p.getNotes();return v;}
    private ma.hotel.grpc.Reservation toReservation(ma.hotel.Reservation v){return ma.hotel.grpc.Reservation.newBuilder().setId(v.id==null?0:v.id).setClientId(v.clientId==null?0:v.clientId).setChambreId(v.chambreId==null?0:v.chambreId).setDebut(v.debut==null?"":v.debut).setFin(v.fin==null?"":v.fin).setNotes(v.notes==null?"":v.notes).build();}
    @Override public void listReservation(com.google.protobuf.Empty req,io.grpc.stub.StreamObserver<ma.hotel.grpc.ReservationList> out){
        var b=ma.hotel.grpc.ReservationList.newBuilder(); for(Object v:service.list("reservations")) b.addItems(toReservation((ma.hotel.Reservation)v)); out.onNext(b.build());out.onCompleted();
    }
    @Override public void getReservation(ma.hotel.grpc.Id req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Reservation> out){
        try {out.onNext(toReservation((ma.hotel.Reservation)service.get("reservations",req.getId())));out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    @Override public void saveReservation(ma.hotel.grpc.Reservation req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Reservation> out){
        try {out.onNext(toReservation((ma.hotel.Reservation)service.save("reservations",req.getId()==0?null:req.getId(),fromReservation(req))));out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
    @Override public void deleteReservation(ma.hotel.grpc.Id req,io.grpc.stub.StreamObserver<ma.hotel.grpc.Deleted> out){
        try {service.delete("reservations",req.getId());out.onNext(ma.hotel.grpc.Deleted.newBuilder().setSuccess(true).build());out.onCompleted();} catch(RuntimeException e){fail(out,e);}
    }
}
