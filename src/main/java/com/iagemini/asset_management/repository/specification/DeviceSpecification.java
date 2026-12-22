package com.iagemini.asset_management.repository.specification;

import com.iagemini.asset_management.model.entity.Device;
import com.iagemini.asset_management.model.entity.DeviceStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class DeviceSpecification {


    //costruttore privato per evitare di essere instanziato
    private DeviceSpecification() {
    }

    //Stato del dispositivo: filtro esatto sullo stato (es. solo quelli disponibili, o solo quelli in manutenzione).
    //FILTRO 1: Uguaglianza esatta (es. WHERE status = 'available')
    public static Specification<Device> hasStatus(DeviceStatus status) {
        return new Specification<Device>() {
            @Override
            public Predicate toPredicate(Root<Device> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                if (status == null) return null;
                return criteriaBuilder.equal(root.get("status"), status);
            }
        };
    }

    /*Ricerca testuale sui dati del dispositivo: filtri di ricerca parziale e non sensibili a maiuscole/minuscole
    (es. cercando "mac" deve trovare "MacBook Pro") sui campi descrittivi principali del dispositivo
    (es. marca, modello, numero di serie, categoria/tipo — in base ai campi effettivamente presenti sul tuo modello dati).
     */
    public static Specification<Device> brandContains(String brand) {
        return new Specification<Device>() {
            @Override
            public Predicate toPredicate(Root<Device> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                if (brand == null || brand.isBlank()) return null;
                String pattern = "%" + brand.toLowerCase().trim() + "%";
                return criteriaBuilder.like(criteriaBuilder.lower(root.get("brand")), pattern);
            }
        };

    }

    public static Specification<Device> modelContains(String model) {
        return new Specification<Device>() {
            @Override
            public Predicate toPredicate(Root<Device> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                if (model == null || model.isBlank()) return null;
                String pattern = "%" + model.toLowerCase().trim() + "%";
                return criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), pattern);
            }
        };
    }

    public static Specification<Device> serialNumberContains(String serialNumber) {
        return new Specification<Device>() {
            @Override
            public Predicate toPredicate(Root<Device> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                if (serialNumber == null || serialNumber.isBlank()) return null;
                String pattern = "%" + serialNumber.toLowerCase().trim() + "%";
                return criteriaBuilder.like(criteriaBuilder.lower(root.get("serialNumber")), pattern);
            }
        };
    }

    public static Specification<Device> typeContains(String type) {
        return new Specification<Device>() {
            @Override
            public Predicate toPredicate(Root<Device> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                if (type == null || type.isBlank()) return null;
                String pattern = "%" + type.toLowerCase().trim() + "%";
                return criteriaBuilder.like(criteriaBuilder.lower(root.get("type")), pattern);
            }
        };
    }

}
