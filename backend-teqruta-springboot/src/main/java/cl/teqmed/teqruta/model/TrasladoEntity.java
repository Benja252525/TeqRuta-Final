package cl.teqmed.teqruta.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "traslados_teqmed")
public class TrasladoEntity {

    @Id
    private String id;

    @Column(name = "id_tecnico")
    private String idTecnico;

    @Column(name = "nombre_tecnico")
    private String nombreTecnico;

    @Column(name = "patente_vehiculo")
    private String patenteVehiculo;

    @Column(name = "tipo_vehiculo")
    private String tipoVehiculo;

    @Column(name = "destino_nombre")
    private String destinoNombre;

    @Column(name = "distancia_declarada_km")
    private Double distanciaDeclaradaKm;

    @Column(name = "distancia_oficial_km")
    private Double distanciaOficialKm;

    @Column(name = "costo_total_calculado")
    private Double costoTotalCalculado;

    @Column(name = "estado")
    private String estado;

    @Column(name = "observaciones_supervisor")
    private String observacionesSupervisor;

    @Column(name = "validado_por")
    private String validadoPor;

    public TrasladoEntity() {}

    public TrasladoEntity(String id, String idTecnico, String nombreTecnico, String patenteVehiculo,
                          String tipoVehiculo, String destinoNombre, Double distanciaDeclaradaKm,
                          Double distanciaOficialKm, Double costoTotalCalculado, String estado) {
        this.id = id;
        this.idTecnico = idTecnico;
        this.nombreTecnico = nombreTecnico;
        this.patenteVehiculo = patenteVehiculo;
        this.tipoVehiculo = tipoVehiculo;
        this.destinoNombre = destinoNombre;
        this.distanciaDeclaradaKm = distanciaDeclaradaKm;
        this.distanciaOficialKm = distanciaOficialKm;
        this.costoTotalCalculado = costoTotalCalculado;
        this.estado = estado;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdTecnico() { return idTecnico; }
    public void setIdTecnico(String idTecnico) { this.idTecnico = idTecnico; }

    public String getNombreTecnico() { return nombreTecnico; }
    public void setNombreTecnico(String nombreTecnico) { this.nombreTecnico = nombreTecnico; }

    public String getPatenteVehiculo() { return patenteVehiculo; }
    public void setPatenteVehiculo(String patenteVehiculo) { this.patenteVehiculo = patenteVehiculo; }

    public String getTipoVehiculo() { return tipoVehiculo; }
    public void setTipoVehiculo(String tipoVehiculo) { this.tipoVehiculo = tipoVehiculo; }

    public String getDestinoNombre() { return destinoNombre; }
    public void setDestinoNombre(String destinoNombre) { this.destinoNombre = destinoNombre; }

    public Double getDistanciaDeclaradaKm() { return distanciaDeclaradaKm; }
    public void setDistanciaDeclaradaKm(Double distanciaDeclaradaKm) { this.distanciaDeclaradaKm = distanciaDeclaradaKm; }

    public Double getDistanciaOficialKm() { return distanciaOficialKm; }
    public void setDistanciaOficialKm(Double distanciaOficialKm) { this.distanciaOficialKm = distanciaOficialKm; }

    public Double getCostoTotalCalculado() { return costoTotalCalculado; }
    public void setCostoTotalCalculado(Double costoTotalCalculado) { this.costoTotalCalculado = costoTotalCalculado; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservacionesSupervisor() { return observacionesSupervisor; }
    public void setObservacionesSupervisor(String observacionesSupervisor) { this.observacionesSupervisor = observacionesSupervisor; }

    public String getValidadoPor() { return validadoPor; }
    public void setValidadoPor(String validadoPor) { this.validadoPor = validadoPor; }
}
