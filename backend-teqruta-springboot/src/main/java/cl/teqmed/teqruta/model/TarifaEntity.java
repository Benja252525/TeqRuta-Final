package cl.teqmed.teqruta.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tarifas_teqmed")
public class TarifaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String region;
    private Double precioGasolina95;
    private Double precioDiesel;
    private String ultimaActualizacion;
    private String fuenteOficial;

    public TarifaEntity() {}

    public TarifaEntity(String region, Double precioGasolina95, Double precioDiesel, String ultimaActualizacion, String fuenteOficial) {
        this.region = region;
        this.precioGasolina95 = precioGasolina95;
        this.precioDiesel = precioDiesel;
        this.ultimaActualizacion = ultimaActualizacion;
        this.fuenteOficial = fuenteOficial;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public Double getPrecioGasolina95() { return precioGasolina95; }
    public void setPrecioGasolina95(Double precioGasolina95) { this.precioGasolina95 = precioGasolina95; }

    public Double getPrecioDiesel() { return precioDiesel; }
    public void setPrecioDiesel(Double precioDiesel) { this.precioDiesel = precioDiesel; }

    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

    public String getFuenteOficial() { return fuenteOficial; }
    public void setFuenteOficial(String fuenteOficial) { this.fuenteOficial = fuenteOficial; }
}
