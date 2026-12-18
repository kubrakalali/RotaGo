package acenta.model;

import java.io.Serializable;

public interface Identifiable extends Serializable {
    Long getID();
    void setID(Long id); 
}